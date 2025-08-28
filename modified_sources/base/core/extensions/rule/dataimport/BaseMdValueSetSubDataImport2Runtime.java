package com.deloitte.tms.base.core.extensions.rule.dataimport;

import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.extensions.rule.utils.StringBuilderEx;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMDValueSetSubDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetSubService;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tsuite.core.dataentity.dataimport.DttDEDataImportRuntime;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImport;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImportItem;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.IUserContext;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.MediaType;
import java.io.*;
import java.net.URLEncoder;
import java.util.*;

/**
 * Created by breeze on 2022/6/27.
 */
@Component("BASE_MD_VALUE_SET_SUB_DEDATAIMPORT_DATAIMPORT2")
@Slf4j
public class BaseMdValueSetSubDataImport2Runtime extends DttDEDataImportRuntime {
    protected StringBuilderEx processInfo = new StringBuilderEx();
    protected boolean processSucceed = true;
    int nRowIndex2 = 1;
    protected String strPKeyName = "";
    protected Object objPKeyValue = null;
    protected String strKeyName = "";
    protected String strPageDataEntityId = "";
    protected Locale locale;
    protected int successLines;
    protected int index = 1;

    @Autowired
    IBaseMDValueSetSubService iEitMDValueSetSubService;
    @Autowired
    HttpServletResponse response;


    /*** 获取PSDEDataImport的值
 * @return 返回IPSDEDataImport类型的对象
 */
    @Override
    public IPSDEDataImport getPSDEDataImport(){
        try {
            return iEitMDValueSetSubService.getDataEntityRuntime().getDefaultPSDEDataImport();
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


    @Override
    protected void onImportData(IEntity baseEntity, Map<Integer, IEntity> entityMap, boolean bTestPriv, boolean bIgnoreError, Map<Integer, EntityError> entityErrorMap, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) {
        Vector<IEntity> dataEntities = new Vector<>();
        for (IEntity ie : entityMap.values()) {
            ie.set(IBaseMDValueSetService.FIELD_EIT_MD_VALUE_SETID,strParentKey);
            dataEntities.add(ie);
        }
        try {
            if(!doSaveDatas(dataEntities)){
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(),"</br>"+this.processInfo.toString());
            }
        }catch (Throwable e){
            throw new DataEntityRuntimeException(null, String.format("导入失败:%s", e.getMessage()));
        }finally {
            processSucceed = true;
            processInfo.reset();
            index = 1;
            nRowIndex2 = 1;
        }
    }


    /**
     * 进行数据保存，可重写自行进行数据保存
     *
     * @param dataEntities
     * @return
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected boolean doSaveDatas(Vector<IEntity> dataEntities) throws Throwable {

        Vector<BaseMDValueSetSubDTO> dataEntitiesInsert = new Vector<>();
        Vector<BaseMDValueSetSubDTO> dataEntitiesUpdate = new Vector<>();
        try {
            for (int i = 0; i < dataEntities.size(); i++) {
                IEntity dataEntity = dataEntities.get(i);
                BaseMDValueSetSubDTO dto = (BaseMDValueSetSubDTO)dataEntity;
                int nCheckState = iEitMDValueSetSubService.checkKey(dto);
                if (nCheckState == 2) {
                    this.addProcessError("COMMON.EIT.MESSAGE.LINE_DATA_INVALID", "行数据[%1$s]无效，该数据已经被删除!数据无法保存!",
                            nRowIndex2 + 1);
                    continue;
                }

                boolean bInsert = (nCheckState == 0);
                if (bInsert) {
                    iEitMDValueSetSubService.getDraft(dto);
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
                    iEitMDValueSetSubService.rawCreate(dataEntitiesInsert,false);
                }
                if (dataEntitiesUpdate.size() > 0) {
                    iEitMDValueSetSubService.rawUpdate(dataEntitiesUpdate,false);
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

    /*** 执行getImportTemplate操作
 * @param baseEntity 实体对象
 * @param strImportTag 标签
 * @param bTestPriv 布尔值参数
 * @return 返回Object类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Object getImportTemplate(IEntity baseEntity, String strImportTag, boolean bTestPriv) throws Throwable {
        try {
            try (InputStream fileInputStream = this.getClass().getResourceAsStream("/template/EIT_MD_BETWEEN_DESC.xlsx");
                 BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream)
            ){
                byte[] bytes = new byte[fileInputStream.available()];
                String strTemplateName = "数据导入模板.xlsx";
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                String strFileName = new String(URLEncoder.encode(strTemplateName, "utf-8").getBytes("utf-8"), "iso8859-1");
                response.setHeader("Content-Disposition", String.format("attachment;filename=%s;filename*=utf-8''%s", strFileName
                        , URLEncoder.encode(strTemplateName, "utf-8")));
                response.setHeader("Access-Control-Expose-Headers","Content-Disposition");
                try (OutputStream outputStream = response.getOutputStream()) {
                    int length;
                    while ((length = bufferedInputStream.read(bytes)) != -1) {
                        outputStream.write(bytes, 0, length);
                    }
                    outputStream.flush();
                }
            } catch (Exception e) {
                log.error("文件下载失败", e);
            }
        } catch (Exception var11) {
            throw new DataEntityRuntimeException(null, String.format("生成导入模板发生异常：%s", new Object[]{var11.getMessage()}));
        }
        return "success";
    }

    @Override
    protected Map<String, IPSDEDataImportItem> getPSDEDataImportItems() throws Throwable {
        IUserContext iUserContext = this.getUserContext();
        Map<String, IPSDEDataImportItem> psDEDataImportItemMap = new HashMap<>();
        List<IPSDEDataImportItem> psDEDataImportItems = this.getDataEntityRuntime().getDEDataImportRuntime("DataImport2").getPSDEDataImport().getPSDEDataImportItems();
        if(psDEDataImportItems != null) {
            Iterator var4 = psDEDataImportItems.iterator();

            while(var4.hasNext()) {
                IPSDEDataImportItem iPSDEDataImportItem = (IPSDEDataImportItem)var4.next();
                String strImportTag = null;
                if(iPSDEDataImportItem.getCapPSLanguageRes() != null) {
                    strImportTag = iUserContext.getLocalization(iPSDEDataImportItem.getCapPSLanguageRes().getLanResTag(), iPSDEDataImportItem.getCaption());
                } else {
                    strImportTag = iPSDEDataImportItem.getCaption();
                }

                strImportTag = strImportTag.toUpperCase();
                if(psDEDataImportItemMap.containsKey(strImportTag)) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, String.format("出现重复的导入标识[%1$s]", new Object[]{strImportTag}));
                }

                if(iPSDEDataImportItem.getPSDEField() == null) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, String.format("导入项[%1$s]没有指定属性", new Object[]{strImportTag}));
                }

                if("*匹配关键字".equals(strImportTag)){
                    strImportTag = "*从";
                }
                psDEDataImportItemMap.put(strImportTag, iPSDEDataImportItem);
            }
        }

        return psDEDataImportItemMap;
    }
}
