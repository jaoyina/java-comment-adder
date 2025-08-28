package com.deloitte.tms.base.core.extensions.rule.dataimport;

import com.deloitte.tms.base.core.extensions.rule.IDataStructurematchService;
import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.rulesetting.dto.BaseStructureMatchDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseStructureMatchService;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImport;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.StringWriter;
import java.util.*;


/**
 * Created by breeze on 2022/5/27.
 */
@Component("BASE_DATASTR_MATCH_DEDATAIMPORT_DATAIMPORT")
@Slf4j
public class BaseDataStrMatchDataImportRuntime extends BaseUploadDataImportRuntime {


    @Autowired
    IBaseStructureMatchService iDataStructureMatchService;

    /*** 获取PSDEDataImport的值
 * @return 返回IPSDEDataImport类型的对象
 */
    @Override
    public IPSDEDataImport getPSDEDataImport(){
        try {
            return iDataStructureMatchService.getDataEntityRuntime().getDefaultPSDEDataImport();
        } catch (Throwable e) {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    @Override
    protected void onInit() throws Exception {
        this.strPageDataEntityId = this.getDataEntityRuntime().getName();
        strKeyName = this.getDataEntityRuntime().getPSDataEntity().getKeyPSDEField().getName();
        if (org.apache.commons.lang3.StringUtils.isEmpty(strPageDataEntityId)) {
            throw new Exception(StringUtil.format("没有指定实体编号"));
        }
        this.setDataEntityRuntimeBase(getSystemRuntime().getDataEntityRuntime(strPageDataEntityId));

    }

    /**
     * 进行数据保存，可重写自行进行数据保存
     *
     * @param dataEntities
     * @return
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected boolean doSaveDatas(Vector<IEntity> dataEntities) throws Throwable {
        if (!onBeforeSaveDataStructureMatch(dataEntities)) {
            return false;
        }

        Vector<BaseStructureMatchDTO> dataEntitiesInsert = new Vector<>();
        Vector<BaseStructureMatchDTO> dataEntitiesUpdate = new Vector<>();
        try {
            for (int i = 0; i < dataEntities.size(); i++) {
                IEntity dataEntity = dataEntities.get(i);
                BaseStructureMatchDTO dto = (BaseStructureMatchDTO)dataEntity;
                int nCheckState = iDataStructureMatchService.checkKey(dto);
                if (nCheckState == 2) {
                    this.addProcessError("COMMON.EIT.MESSAGE.LINE_DATA_INVALID", "行数据[%1$s]无效，该数据已经被删除!数据无法保存!",
                            nRowIndex2 + 1);
                    continue;
                }

                boolean bInsert = (nCheckState == 0);
                if (bInsert) {
                    iDataStructureMatchService.getDraft(dto);
                }

                if (bInsert) {
                    // 新建时，判断是否填入父数据
                    fillDataEntityParentInfo(dto);

                    // 进行数据插入
                    try {
                        onSaveDataBeforeInsert(dto);
                    } catch (Exception ex) {
                        log.error(ex.getMessage(), ex);
                        this.addProcessError("COMMON.EIT.MESSAGE.FAIL_SAVE", "行数据[%1$s]保存失败，%2$s!", nRowIndex2 + 1,
                                String.format("数据无法保存，%1$s", ex.getMessage()));
                        continue;
                    }

                } else {
                    try {
                        onSaveDataBeforeUpdate(dto);
                    } catch (Exception ex) {
                        log.error(ex.getMessage(), ex);
                        this.addProcessError("COMMON.EIT.MESSAGE.FAIL_SAVE", "行数据[%1$s]保存失败，%2$s!", nRowIndex2 + 1,
                                String.format("数据无法保存，%1$s", ex.getMessage()));
                        continue;
                    }
                }

                if (bInsert) {
                    dataEntity.set(strKeyName, UuidGenerator.getUUID());
                    dataEntitiesInsert.add(dto);
                } else {
                    dataEntitiesUpdate.add(dto);
                }
                nRowIndex2++;
            }

            if (!this.processSucceed) {
                return false;
            }

            try {
                if (dataEntitiesInsert.size() > 0) {
                    iDataStructureMatchService.rawCreate(dataEntitiesInsert,false);
                }
                if (dataEntitiesUpdate.size() > 0) {
                    iDataStructureMatchService.rawUpdate(dataEntitiesUpdate,false);
                }
                this.addProcessInfo("COMMON.EIT.MESSAGE.SAVE_DATA_DONE", "行数据[%1$s]到[%2$s]保存成功",
                        nRowIndex2 - dataEntities.size(), nRowIndex2);
                successLines += dataEntities.size();
            } catch (Exception ex) {
                this.addProcessError("COMMON.EIT.MESSAGE.SAVE_DATA_FAILED", "行数据[%1$s]到[%2$s]保存失败",
                        nRowIndex2 - dataEntities.size(), nRowIndex2);
                log.error(ex.getMessage(), ex);
                return false;
            }

        } catch (Exception ex) {
            this.addProcessError("COMMON.EIT.MESSAGE.ERROR_IMPORT_DATA", "导入数据过程中发生错误，%1$s!", ex.getMessage());
            log.error(ex.getMessage(), ex);
            return false;
        }

        return true;
    }

    @SuppressWarnings("unused")
    private boolean onBeforeSaveDataStructureMatch(Vector<IEntity> dataEntities) throws Throwable {
        IDataStructurematchService matchService = ServiceFactory.getService(IDataStructurematchService.class);
        Map<Integer,String> errMsgs = matchService.processImportMatches(dataEntities, locale, index);
        if(errMsgs != null && !errMsgs.isEmpty()){
            this.processSucceed = false;
            for(Map.Entry<Integer,String> entry: errMsgs.entrySet()){
                EntityError entityError = new EntityError();
                entityError.setErrorInfo(entry.getValue());
                this.errorMap.put(entry.getKey(),entityError);
            }
        }
        index += dataEntities.size();
        return this.processSucceed;
    }



    /*** 添加ProcessInfo
 * @param msgCode 代码
 * @param defaultMsg 字符串参数
 * @param obj 参数
 */
    public void addProcessInfo(String msgCode, String defaultMsg, Object... obj) {
        if (((StringWriter) processInfo.getWriter()).getBuffer().length() < 10000) {
            this.processInfo.append("<SPAN class=\'sx-normaltext\'>%1$s</SPAN><BR>",
                    getLocaleMsg(msgCode, defaultMsg, obj));
        }
    }

    /*** 添加ProcessErrList
 * @param errMsgs 参数
 */
    public void addProcessErrList(List<String> errMsgs) {
        for (String msg : errMsgs) {
            this.processSucceed = false;
            if (((StringWriter) processInfo.getWriter()).getBuffer().length() < 10000) {
                this.processInfo.append("<SPAN class=\'sx-normaltext-red\'>%1$s</SPAN><BR>", msg);
            } else {
                break;
            }
        }
    }

    /**
     * 保存之前触发（新建）
     *
     * @param dataEntity
     * @return
     */
    protected void onSaveDataBeforeInsert(IEntityDTO dataEntity) throws Exception {

    }

    /**
     * 保存之前触发（更新）
     *
     * @param dataEntity
     * @return
     */
    protected void onSaveDataBeforeUpdate(IEntityDTO dataEntity) throws Exception {

    }

    /**
     * 填充实体的父信息
     *
     * @param dataEntity
     */
    protected void fillDataEntityParentInfo(IEntityDTO dataEntity) throws Exception {
        if (org.apache.commons.lang3.StringUtils.isEmpty(strPKeyName)) {
            return;
        }

        Object objValue = dataEntity.get(strPKeyName);
        if (objValue == null) {
            dataEntity.set(strPKeyName, objPKeyValue);
        }
    }

    /*** 添加ProcessError
 * @param msgCode 代码
 * @param defaultMsg 字符串参数
 * @param obj 参数
 */
    public void addProcessError(String msgCode, String defaultMsg, Object... obj) {
        this.processSucceed = false;
        if (((StringWriter) processInfo.getWriter()).getBuffer().length() < 10000) {
            this.processInfo.append("<SPAN class=\'sx-normaltext-red\'>%1$s</SPAN><BR>",
                    getLocaleMsg(msgCode, defaultMsg, obj));
        }
    }

    /*** 执行getLocaleMsg操作
 * @param msgCode 代码
 * @param defaultMsg 字符串参数
 * @param obj 参数
 * @return 返回字符串结果
 */
    public String getLocaleMsg(String msgCode, String defaultMsg, Object... obj) {
        return IbzSysUtils.getLocaleMsg(this.locale, msgCode, defaultMsg, obj);
    }
}
