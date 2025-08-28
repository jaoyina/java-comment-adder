package com.deloitte.tms.base.core.extensions.rule.dataimport;

import com.deloitte.tms.base.core.extensions.rule.usrservice.USREITMdInDescService;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMdInDescDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMdInDescService;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImport;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.MediaType;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Vector;

/**
 * Created by breeze on 2022/6/22.
 */
@Component("BASE_MD_VALUE_SET_SUB_DEDATAIMPORT_DATAIMPORT")
@Slf4j
public class BaseMdValueSetSubDataImportRuntime extends BaseUploadDataImportRuntime {

    @Autowired
    IBaseMdInDescService ieitMdInDescService;
    @Autowired
    HttpServletResponse response;


    /*** 获取PSDEDataImport的值
 * @return 返回IPSDEDataImport类型的对象
 */
    @Override
    public IPSDEDataImport getPSDEDataImport(){
        try {
            return ieitMdInDescService.getDataEntityRuntime().getDefaultPSDEDataImport();
        } catch (Throwable e) {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    @Override
    protected void onInit() throws Exception {
        this.strPageDataEntityId = this.getDataEntityRuntime().getName();
        if ("BASE_MD_VALUE_SET_SUB".equals(strPageDataEntityId)) {
            strPageDataEntityId = "BASE_MD_IN_DESC";
        }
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
        if (!onBeforeSaveEITMdInDesc(dataEntities)) {
            return false;
        }

        Vector<BaseMdInDescDTO> dataEntitiesInsert = new Vector<>();
        Vector<BaseMdInDescDTO> dataEntitiesUpdate = new Vector<>();
        try {
            for (int i = 0; i < dataEntities.size(); i++) {
                IEntity dataEntity = dataEntities.get(i);
                BaseMdInDescDTO dto = (BaseMdInDescDTO)dataEntity;
                int nCheckState = ieitMdInDescService.checkKey(dto);
                if (nCheckState == 2) {
                    this.addProcessError("COMMON.EIT.MESSAGE.LINE_DATA_INVALID", "行数据[%1$s]无效，该数据已经被删除!数据无法保存!",
                            nRowIndex2 + 1);
                    continue;
                }

                boolean bInsert = (nCheckState == 0);
                if (bInsert) {
                    ieitMdInDescService.getDraft(dto);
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
                    ieitMdInDescService.rawCreate(dataEntitiesInsert,false);
                }
                if (dataEntitiesUpdate.size() > 0) {
                    ieitMdInDescService.rawUpdate(dataEntitiesUpdate,false);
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
    private boolean onBeforeSaveEITMdInDesc(Vector<IEntity> dataEntities) throws Throwable {
        USREITMdInDescService inDescService = SpringContextHolder.getBean(USREITMdInDescService.class);
        Map<Integer,String> errMsgs = inDescService.processImportInDesc(dataEntities, locale, index);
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
            try (InputStream fileInputStream = this.getClass().getResourceAsStream("/template/EIT_MD_IN_DESC.xlsx");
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
}