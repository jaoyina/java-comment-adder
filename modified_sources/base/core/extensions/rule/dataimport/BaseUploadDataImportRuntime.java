package com.deloitte.tms.base.core.extensions.rule.dataimport;

import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.extensions.rule.utils.StringBuilderEx;
import com.deloitte.tms.base.core.extensions.service.BaseBizRuleDataStrServiceImplEx;
import com.deloitte.tms.base.srv.util.MathExtend;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tsuite.core.dataentity.dataimport.DttDEDataImportRuntime;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImportItem;
import net.ibizsys.model.dataentity.defield.IPSDEField;
import net.ibizsys.model.dataentity.defield.IPSLinkDEField;
import net.ibizsys.model.dataentity.der.IPSDER1N;
import net.ibizsys.model.dataentity.der.IPSDERBase;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.dataentity.defield.DEFDataTypes;
import net.ibizsys.runtime.util.Conditions;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.io.StringWriter;
import java.util.*;


/**
 * Created by breeze on 2022/5/30.
 */
@Slf4j
public class BaseUploadDataImportRuntime extends DttDEDataImportRuntime {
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

    protected Map<Integer, EntityError> errorMap = new LinkedHashMap<>();

    @Value("${ibiz.filePath:/app/file/}")
    private String fileRoot;


    /*** 判断IgnoreError是否为真
 * @return 返回布尔值结果
 */
    @Override
    public boolean isIgnoreError() {
        return SpringContextHolder.getApplicationContext().getEnvironment()
                .getProperty(String.format("ibiz.entities.%s.imports.%s.is-ignore-error", this.getDataEntityRuntime().getName().toLowerCase(), this.getPSDEDataImport().getCodeName().toLowerCase()), Boolean.class, super.isIgnoreError());
    }

    /*** 执行importData操作
 * @param baseEntity 实体对象
 * @param list 列表数据
 * @param bTestPriv 布尔值参数
 * @param parentDataEntityRuntime 数据内容
 * @param strParentKey 字符串参数
 * @return 返回Map<Integer,EntityError>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Map<Integer, EntityError> importData(IEntity baseEntity, List<Map<String, Object>> list, boolean bTestPriv, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) throws Throwable {
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("没有传入导入数据");
        }
        Map<String, IPSDEField> uniquePSDEFieldMap = new HashMap<>();
        Map<Integer, EntityError> entityErrorMap = new TreeMap<>();
        boolean bIgnoreError = this.getPSDEDataImport().isIgnoreError();

        Map<String, IPSDEDataImportItem> psDEDataImportItemMap = getPSDEDataImportItems();
        if (psDEDataImportItemMap == null || psDEDataImportItemMap.size() == 0) {
            throw new BusinessException(String.format("没有定义任何导入项"));
        }
        Map<String, ICodeListRuntime> codeListRuntimeMap = new HashMap<>();
        Map<String, IPSDERBase> psDERBaseMap = new HashMap<>();
        Map<String, IPSLinkDEField> relatedPSDEFieldMap = new HashMap<>();

        Map<String, IPSDEField> psDEFieldMap = new HashMap<>();


        for (java.util.Map.Entry<String, IPSDEDataImportItem> entry : psDEDataImportItemMap.entrySet()) {
            psDEFieldMap.put(entry.getValue().getPSDEFieldMust().getLowerCaseName(), entry.getValue().getPSDEFieldMust());
            if (entry.getValue().isUniqueItem()) {
                uniquePSDEFieldMap.put(entry.getValue().getPSDEFieldMust().getLowerCaseName(), entry.getValue().getPSDEFieldMust());
            }
        }

        // 准备导入项配置
        for (java.util.Map.Entry<String, IPSDEDataImportItem> entry : psDEDataImportItemMap.entrySet()) {
            if (entry.getValue().getPSCodeList() == null) {
                continue;
            }

            ICodeListRuntime iCodeListRuntime = this.getSystemRuntimeBase().getCodeListRuntime(entry.getValue().getPSCodeList());
            codeListRuntimeMap.put(entry.getKey(), iCodeListRuntime);
        }

        // 准备外键
        for (java.util.Map.Entry<String, IPSDEDataImportItem> entry : psDEDataImportItemMap.entrySet()) {
            IPSDEField iPSDEField = entry.getValue().getPSDEFieldMust();
            if (!(iPSDEField instanceof IPSLinkDEField)) {
                continue;
            }
            IPSLinkDEField iPSLinkDEField = (IPSLinkDEField) iPSDEField;
            IPSDERBase iPSDERBase = null;
            if (DEFDataTypes.INHERIT.equals(iPSLinkDEField.getDataType())) {
                IPSDEField relatedPSDEField = iPSLinkDEField.getRelatedPSDEFieldMust();
                while (relatedPSDEField != null) {
                    if (relatedPSDEField instanceof IPSLinkDEField) {
                        if (DEFDataTypes.INHERIT.endsWith(relatedPSDEField.getDataType())) {
                            // 继续递归
                            relatedPSDEField = ((IPSLinkDEField) relatedPSDEField).getRelatedPSDEFieldMust();
                        } else {
                            iPSDERBase = ((IPSLinkDEField) relatedPSDEField).getPSDERMust();
                            psDERBaseMap.put(entry.getKey(), iPSDERBase);
                            relatedPSDEFieldMap.put(entry.getKey(), (IPSLinkDEField) relatedPSDEField);
                            break;
                        }
                    } else {
                        break;
                    }
                }
            } else {
                iPSDERBase = iPSLinkDEField.getPSDERMust();
                psDERBaseMap.put(entry.getKey(), iPSDERBase);
                relatedPSDEFieldMap.put(entry.getKey(), iPSLinkDEField);
            }
        }

        Map<String, Object> fieldValueCacheMap = new HashMap<>();

        Map<Integer, IEntity> entityMap = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            boolean bError = false;
            IEntityDTO iEntity = this.getDataEntityRuntime().createEntity();
            Map<String, Object> map = list.get(i);
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String strTag = entry.getKey();
                if (org.springframework.util.StringUtils.isEmpty(strTag)) {
                    if (bIgnoreError) {
                        bError = true;
                        EntityError entityError = new EntityError();
                        entityError.setErrorInfo(String.format("没有指定导入标记"));
                        entityErrorMap.put(i, entityError);
                        break;
                    } else {
                        throw new BusinessException(String.format("导入数据[%1$s]没有导入标记", i));
                    }
                }

                strTag = strTag.toUpperCase();
                IPSDEDataImportItem iPSDEDataImportItem = psDEDataImportItemMap.get(strTag);
                if (iPSDEDataImportItem == null) {
                    if (bIgnoreError) {
                        bError = true;
                        EntityError entityError = new EntityError();
                        entityError.setErrorInfo(String.format("无法获取指定标记[%1$s]对应的导入项", strTag));
                        entityErrorMap.put(i, entityError);
                        break;
                    } else {
                        throw new BusinessException(String.format("导入数据[%1$s]指定标记[%2$s]无法识别", i, strTag));
                    }
                }

                IPSDEField iPSDEField = iPSDEDataImportItem.getPSDEFieldMust();
                if (ObjectUtils.isEmpty(entry.getValue())) {
                    this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, null);
                    continue;
                }
                String strContent = String.valueOf(entry.getValue());
                ICodeListRuntime iCodeListRuntime = codeListRuntimeMap.get(strTag);
                if (iCodeListRuntime != null) {

                    String strCacheTag = String.format("%1$s|%2$s", iPSDEField.getLowerCaseName(), strContent);
                    if (fieldValueCacheMap.containsKey(strCacheTag)) {
                        Object objRealValue = fieldValueCacheMap.get(strCacheTag);
                        this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, objRealValue);
                        continue;
                    }


                    // 进一步判断代码项的类型
                    String strDataType = iPSDEField.getDataType();
                    if (DEFDataTypes.NMCODELIST.equals(strDataType) || DEFDataTypes.SMCODELIST.equals(strDataType)) {
                        boolean bNumberMode = DEFDataTypes.NMCODELIST.equals(strDataType);
                        int nRealValue = 0;
                        String strRealValue = "";
                        // 数值多选，判断有没有分割符号
                        String strNewContent = strContent;
                        strNewContent = strNewContent.replace("|", ";");
                        strNewContent = strNewContent.replace(",", ";");
                        strNewContent = strNewContent.replace("，", ";");
                        strNewContent = strNewContent.replace("、", ";");

                        String[] items = strNewContent.split("[;]");
                        boolean bValueMode = false;
                        for (int l = 0; l < items.length; l++) {
                            String strText = items[l];
                            IPSCodeItem iPSCodeItem = iCodeListRuntime.getPSCodeItemByText(strText, this.getUserContext(), true);
                            if (iPSCodeItem == null) {
                                // 没有办法找到对应的文本
                                bValueMode = true;
                                break;
                            } else {
                                if (bNumberMode) {
                                    nRealValue |= Integer.parseInt(iPSCodeItem.getValue());
                                } else {
                                    if (!org.springframework.util.StringUtils.isEmpty(strRealValue)) {
                                        strRealValue += iCodeListRuntime.getValueSeparator();
                                    }
                                    strRealValue += iPSCodeItem.getValue();
                                }
                            }

                            if (bValueMode) {
                                if (bNumberMode) {
                                    nRealValue = Integer.parseInt(String.valueOf(entry.getValue()));
                                    this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, nRealValue);
                                    fieldValueCacheMap.put(strCacheTag, nRealValue);
                                } else {
                                    strRealValue = strNewContent.replace(";", iCodeListRuntime.getValueSeparator());
                                    this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, strRealValue);
                                    fieldValueCacheMap.put(strCacheTag, strRealValue);
                                }
                            } else {
                                if (bNumberMode) {
                                    this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, nRealValue);
                                    fieldValueCacheMap.put(strCacheTag, nRealValue);
                                } else {
                                    iEntity.set(iPSDEField.getLowerCaseName(), strRealValue);
                                    this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, strRealValue);
                                    fieldValueCacheMap.put(strCacheTag, strRealValue);
                                }
                            }

                        }
                    } else {
                        IPSCodeItem iPSCodeItem = iCodeListRuntime.getPSCodeItemByText(strContent, this.getUserContext(), true);
                        if (iPSCodeItem == null) {
                            iPSCodeItem = iCodeListRuntime.getPSCodeItem(strContent, true);
                            if (iPSCodeItem == null) {
                                // 判断是否为空值
                                if (!strContent.equalsIgnoreCase(iCodeListRuntime.getEmptyText())) {
                                    if (bIgnoreError) {
                                        bError = true;
                                        EntityError entityError = new EntityError();
                                        entityError.setErrorInfo(String.format("导入数据[%1$s]项[%2$s]值[%3$s]无法被代码表[%4$s]识别", i, strTag, strContent, iCodeListRuntime.getName()));
                                        entityErrorMap.put(i, entityError);
                                        break;
                                    } else {
                                        throw new BusinessException(String.format("导入数据[%1$s]项[%2$s]值[%3$s]无法被代码表[%4$s]识别", i, strTag, strContent, iCodeListRuntime.getName()));
                                    }
                                }
                            }
                        } else {
                            Object objRealValue = this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), iPSCodeItem.getValue());
                            this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, objRealValue);
                            fieldValueCacheMap.put(strCacheTag, objRealValue);

                        }
                    }
                    continue;
                }


                // 外键处理
                IPSDERBase iPSDERBase = psDERBaseMap.get(strTag);
                if (iPSDERBase != null) {

                    IPSLinkDEField iPSLinkPSDEField = relatedPSDEFieldMap.get(strTag);
                    if (DEFDataTypes.PICKUP.equals(iPSLinkPSDEField.getDataType())) {
                        this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), strContent));
                    } else if (DEFDataTypes.PICKUPTEXT.equals(iPSLinkPSDEField.getDataType())
                            || (isEnablePickupDataField() && DEFDataTypes.PICKUPDATA.equals(iPSLinkPSDEField.getDataType()))) {
                        if (iPSDERBase instanceof IPSDER1N) {
                            IPSDER1N iPSDER1N = (IPSDER1N) iPSDERBase;

                            if (isFillPickupTextField()) {
                                this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), strContent));
                            }

                            //判断导入数据是否包括外键
                            if (psDEFieldMap.containsKey(iPSDER1N.getPSPickupDEFieldMust().getLowerCaseName())) {
                                continue;
                            }

                            //枚举全部属性

                            IDataEntityRuntime majorDataEntityRuntime = this.getSystemRuntime().getDataEntityRuntime(iPSDER1N.getMajorPSDataEntityMust().getId());
                            ISearchContextDTO iSearchContextDTO = majorDataEntityRuntime.createSearchContext();
                            //增加过滤条件
                            SearchContextDTO.addSearchFieldCond(iSearchContextDTO, iPSLinkPSDEField.getRelatedPSDEFieldMust().getLowerCaseName(), Conditions.EQ, strContent, null);
                            //放入额外条件
                            for (java.util.Map.Entry<String, IPSDERBase> entry2 : psDERBaseMap.entrySet()) {
                                if (entry2.getKey().equals(strTag)) {
                                    continue;
                                }
                                if (entry2.getValue().getId().equals(iPSDERBase.getId())) {
                                    IPSLinkDEField iPSLinkPSDEField2 = relatedPSDEFieldMap.get(entry2.getKey());
                                    if (iPSLinkPSDEField2 != null) {
                                        Object conten2 = map.get(entry2.getKey());
                                        if (org.springframework.util.StringUtils.isEmpty(conten2)) {
                                            continue;
                                        }
                                        String strContent2 = String.valueOf(conten2);
                                        if (codeListRuntimeMap.containsKey(entry2.getKey())) {
                                            IPSCodeItem iPSCodeItem = codeListRuntimeMap.get(entry2.getKey()).getPSCodeItemByText(strContent2, true);
                                            if (iPSCodeItem != null) {
                                                Object objRealValue = this.getDataEntityRuntime().convertValue(iPSLinkPSDEField2.getStdDataType(), iPSCodeItem.getValue());
                                                strContent2 = String.valueOf(objRealValue);
                                            }
                                        }
                                        SearchContextDTO.addSearchFieldCond(iSearchContextDTO, iPSLinkPSDEField2.getRelatedPSDEFieldMust().getLowerCaseName(), Conditions.EQ, strContent2, null);
                                    }
                                }
                            }

                            //计算外键标记
                            String strCacheTag = iPSDER1N.getPSPickupDEFieldMust().getLowerCaseName() + ";";
                            Assert.notNull(iSearchContextDTO.any(), "搜索过滤器直接变量对象无效");
                            for (java.util.Map.Entry<String, Object> entry2 : iSearchContextDTO.any().entrySet()) {
                                strCacheTag += String.format("%1$s|%2$s;", entry2.getKey(), entry2.getValue());
                            }

                            if (fieldValueCacheMap.containsKey(strCacheTag)) {
                                Object objRealValue = fieldValueCacheMap.get(strCacheTag);
                                this.getDataEntityRuntime().setFieldValue(iEntity, iPSDER1N.getPSPickupDEFieldMust(), objRealValue);
                                continue;
                            }


                            //设置最大查询2条
                            majorDataEntityRuntime.setSearchPaging(iSearchContextDTO, ISearchContextDTO.STARTPAGE, 2);

                            List<IEntityDTO> entityList = majorDataEntityRuntime.select(iSearchContextDTO);
//                                if (entityList == null || entityList.size() != 1) {
//                                    if (bIgnoreError) {
//                                        bError = true;
//                                        EntityError entityError = new EntityError();
//                                        entityError.setErrorInfo(String.format("导入数据[%1$s]项[%2$s]值[%3$s]无法被实体[%4$s]识别", i, strTag, strContent, majorDataEntityRuntime.getPSDataEntity().getLogicName()));
//                                        entityErrorMap.put(i, entityError);
//                                        break;
//                                    } else {
//                                        throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, String.format("导入数据[%1$s]项[%2$s]值[%3$s]无法被实体[%4$s]识别", i, strTag, strContent, majorDataEntityRuntime.getPSDataEntity().getLogicName()));
//                                    }
//                                }
                            // TODO 还需要再观察这个判断是否会有问题
                            if (entityList.size() > 0) {
                                Object objRealValue = majorDataEntityRuntime.getFieldValue(entityList.get(0), majorDataEntityRuntime.getKeyPSDEField());
                                this.getDataEntityRuntime().setFieldValue(iEntity, iPSDER1N.getPSPickupDEFieldMust(), objRealValue);
                                fieldValueCacheMap.put(strCacheTag, objRealValue);
                            }
                        }
                    }

                    continue;
                }
                try {
                    Object objRealValue = this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), strContent);

                    // 根据配置调整精度
                    int precision = iPSDEDataImportItem.getPSDEField().getPrecision();
                    if (objRealValue instanceof Double && precision > 0) {
                        objRealValue = MathExtend.round((Double)objRealValue, precision);
                    }

                    this.getDataEntityRuntime().setFieldValue(iEntity, iPSDEField, objRealValue);
                } catch (Exception e) {
                    if (bIgnoreError) {
                        bError = true;
                        EntityError entityError = new EntityError();
                        entityError.setErrorInfo(String.format("导入数据[%1$s]项[%2$s]值[%3$s]数据转换异常", i, strTag, strContent));
                        entityErrorMap.put(i, entityError);
                        break;
                    } else {
                        throw new BusinessException(String.format("导入数据[%1$s]项[%2$s]值[%3$s]数据转换异常", i, strTag, strContent));
                    }
                }
            }
            if (bError) {
                continue;
            }

            entityMap.put(i, iEntity);

        }

        this.onImportData(baseEntity, entityMap, bTestPriv, bIgnoreError, entityErrorMap, parentDataEntityRuntime, strParentKey);

        return entityErrorMap;
    }

    protected void onImportData(IEntity baseEntity, Map<Integer, IEntity> entityMap, boolean bTestPriv, boolean bIgnoreError, Map<Integer, EntityError> entityErrorMap, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) {
        String valuesetsubid = (String)baseEntity.get("valuesetsubid");
        if(StringUtils.isNotEmpty(valuesetsubid)){
            BaseBizRuleDataStrServiceImplEx.setParam("parentSrfkey",valuesetsubid);
        }
        String valuesetid = (String)baseEntity.get("valuesetid");
        if(StringUtils.isNotEmpty(valuesetid)){
            BaseBizRuleDataStrServiceImplEx.setParam("parentSrfkey",valuesetid);
        }
        String id = (String)baseEntity.get("id");
        if(StringUtils.isNotEmpty(id)){
            BaseBizRuleDataStrServiceImplEx.setParam("parentSrfkey",id);
        }

        try{
            Vector<IEntity> dataEntities = new Vector<>();
            for (IEntity ie : entityMap.values()) {
                dataEntities.add(ie);
            }
            if(!doSaveDatas(dataEntities)){
                entityErrorMap.putAll(errorMap);
            }

        }catch (Throwable e){
            log.error("导入失败：" + e);
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(),this, e.getMessage());
        }finally {
            BaseBizRuleDataStrServiceImplEx.setParam("parentSrfkey","");
            processSucceed = true;
            processInfo.reset();
            index = 1;
            nRowIndex2 = 1;
            errorMap.clear();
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
        if (StringUtils.isEmpty(strPKeyName)) {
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
