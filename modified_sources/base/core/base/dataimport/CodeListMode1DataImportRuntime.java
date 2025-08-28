package com.deloitte.tms.base.core.base.dataimport;

import com.deloitte.tms.base.core.common.dto.CodeItemDTO;
import com.deloitte.tms.base.core.common.dto.CodeListDTO;
import com.deloitte.tms.base.core.common.service.ICodeItemService;
import com.deloitte.tms.base.core.common.service.impl.CodeItemServiceImpl;
import com.deloitte.tms.base.core.extensions.service.CodeListServiceImplEx;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tsuite.core.dataentity.dataimport.DttDEDataImportRuntime;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.model.codelist.IPSCodeList;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImportItem;
import net.ibizsys.model.dataentity.der.IPSDER1N;
import net.ibizsys.model.dataentity.der.IPSDERBase;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.dataentity.dataimport.IDEDataImportRuntime;
import net.ibizsys.runtime.security.IUserContext;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component("CODELIST_DEDATAIMPORT_DATAIMPORTMODE1")
@Slf4j
public class CodeListMode1DataImportRuntime extends DttDEDataImportRuntime {
    @javax.annotation.Resource
    private CodeItemServiceImpl codeItemService;
    @javax.annotation.Resource
    private CodeListServiceImplEx codeListService;
    private static final String FIELD_ROW = "row";
    private static final String FIELD_DUPLICATE_CHECK_KEY = "duplicateKey";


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
            IUserContext iUserContext = this.getUserContext();
            //当前触发实体导入模板
            List<IPSDEDataImportItem> importItems = this.getPSDEDataImport().getPSDEDataImportItems();
            //合并结果
            List<IPSDEDataImportItem> resultList = new ArrayList<>();


            if (ObjectUtils.isEmpty(importItems)) {
                throw new RuntimeException("未配置导入列信息");
            }
            Workbook workbook = new XSSFWorkbook();
            // 创建数据sheet
            Sheet sheet = workbook.createSheet(this.getDataEntityRuntime().getPSDataEntity().getLogicName());
            // 创建单元格样式 文本
            CellStyle style = workbook.createCellStyle();
            DataFormat format = workbook.createDataFormat();
            style.setDataFormat(format.getFormat("@"));
            // 准备代码表sheet 隐藏
            for (IPSDEDataImportItem importItem : importItems) {
                IPSCodeList iPSCodeList = importItem.getPSCodeList();
                if (iPSCodeList == null) {
                    continue;
                }
                if (workbook.getSheet(iPSCodeList.getCodeName()) != null) {
                    continue;
                }
                // 创建 隐藏 下拉数据的sheet页
                Sheet codelistSheet = workbook.createSheet(iPSCodeList.getCodeName());
                workbook.setSheetHidden(workbook.getSheetIndex(codelistSheet), true);
                sheet.setDefaultColumnStyle(0, style);
                ICodeListRuntime codeListRuntime = this.getSystemRuntime().getCodeListRuntime(iPSCodeList);
                List<IPSCodeItem> iPSCodeItems = codeListRuntime.getPSCodeItems();
                for (int i = 0; i < iPSCodeItems.size(); i++) {
                    IPSCodeItem iPSCodeItem = iPSCodeItems.get(i);
                    Row row = codelistSheet.createRow(i);
                    Cell cell = row.createCell(0);
                    cell.setCellValue(iPSCodeItem.getText());
                }
            }
            resultList.addAll(importItems);
            /**
             * 关联导入模式
             * 1.首先判断当前实体是否存在主从实体，若非，忽略跳过
             * 2.判断ibiz实体配置中 “自定义导出关系”，若级别小于0 忽略跳过
             * 满足上述两个条件，用关联实体名称的名称找到实体对象
             * 实体对象中获取预先设定好的导入模板item
             * 将item拼接到头导入模板的Workbook中
             */
            if (this.getDataEntityRuntime().getPSDataEntity().getMajorPSDERs() != null) {
                for (IPSDERBase iPSDERBase : this.getDataEntityRuntime().getPSDataEntity().getMajorPSDERs()) {
                    //非1N关系  忽略
                    if (!(iPSDERBase instanceof IPSDER1N)) {
                        continue;
                    }
                    IPSDER1N iPSDER1N = (IPSDER1N) iPSDERBase;
                    //关系未指定 忽略
                    if (iPSDER1N.getCustomExportOrder() < 0) {
                        continue;
                    }
                    //尝试获取从实体对应的导入模式
                    IDataEntityRuntime minorDataEntityRuntime = this.getSystemRuntime().getDataEntityRuntime(iPSDER1N.getMinorPSDataEntity().getName());
                    IDEDataImportRuntime minorDataImportRuntime = null;
                    try {
                        minorDataImportRuntime = minorDataEntityRuntime.getDEDataImportRuntime(this.getPSDEDataImport().getCodeName());
                    } catch (Exception e) {
                        log.warn(String.format("尝试获取从实体[%s]对应的导入模式：%s失败", minorDataEntityRuntime.getName(), this.getPSDEDataImport().getCodeName()));
                        continue;
                    }
                    List<IPSDEDataImportItem> psdeDataImportItems = minorDataImportRuntime.getPSDEDataImport().getPSDEDataImportItems();
                    //根据从实体导入模式 出导出模板 excel
                    resultList.addAll(psdeDataImportItems);
                }
            }
            Row row = sheet.createRow(0);
            for (int i = 0; i < resultList.size(); i++) {
                IPSDEDataImportItem iPSDEDataImportItem = resultList.get(i);
                Cell cell0 = row.createCell(i);
                String strCaption = iPSDEDataImportItem.getCaption();
                if (iPSDEDataImportItem.getCapPSLanguageRes() != null) {
                    strCaption = iUserContext.getLocalization(iPSDEDataImportItem.getCapPSLanguageRes().getLanResTag(),
                            iPSDEDataImportItem.getCaption());
                }
                cell0.setCellValue(strCaption);
                // 标题长度
                sheet.setColumnWidth(cell0.getColumnIndex(), strCaption.getBytes().length * 256);
                sheet.setDefaultColumnStyle(i, getCellStyle(workbook, iPSDEDataImportItem));
                // 设置代码表源
                if (iPSDEDataImportItem.getPSCodeList() != null) {
                    DataValidationHelper dataValidationHelper = sheet.getDataValidationHelper();
                    String strFormula = iPSDEDataImportItem.getPSCodeList().getCodeName() + "!$A$1:$A$65535";
                    DataValidationConstraint dataValidationConstraint = dataValidationHelper
                            .createFormulaListConstraint(strFormula);
                    CellRangeAddressList regions = new CellRangeAddressList(1, 65535, i, i);
                    DataValidation dataValidation = dataValidationHelper.createValidation(dataValidationConstraint,
                            regions);
                    sheet.addValidationData(dataValidation);
                }
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            workbook.close();
            Resource resource = new InputStreamResource(new ByteArrayInputStream(bos.toByteArray()));
            return resource;
        } catch (Exception e) {
            log.error(String.valueOf(e));
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
                    String.format("生成导入模板发生异常：%s", e.getMessage()));
        }
    }

    @Override
    protected Map<String, IPSDEDataImportItem> getPSDEDataImportItems() throws Throwable {
        IUserContext iUserContext = this.getUserContext();
        Map<String, IPSDEDataImportItem> psDEDataImportItemMap = new HashMap<String, IPSDEDataImportItem>();
        List<IPSDEDataImportItem> psDEDataImportItems = this.getPSDEDataImport().getPSDEDataImportItems();
        List<IPSDEDataImportItem> resultList = new ArrayList<>();
        if(CollectionUtil.isNotEmpty(psDEDataImportItems)){
            resultList.addAll(psDEDataImportItems);
        }
        if (this.getDataEntityRuntime().getPSDataEntity().getMajorPSDERs() != null) {
            for (IPSDERBase iPSDERBase : this.getDataEntityRuntime().getPSDataEntity().getMajorPSDERs()) {
                //非1N关系  忽略
                if (!(iPSDERBase instanceof IPSDER1N)) {
                    continue;
                }
                IPSDER1N iPSDER1N = (IPSDER1N) iPSDERBase;
                //关系未指定 忽略
                if (iPSDER1N.getCustomExportOrder() < 0) {
                    continue;
                }
                //尝试获取从实体对应的导入模式
                IDataEntityRuntime minorDataEntityRuntime = this.getSystemRuntime().getDataEntityRuntime(iPSDER1N.getMinorPSDataEntity().getName());
                IDEDataImportRuntime minorDataImportRuntime = null;
                try {
                    minorDataImportRuntime = minorDataEntityRuntime.getDEDataImportRuntime(this.getPSDEDataImport().getCodeName());
                } catch (Exception e) {
                    log.warn(String.format("尝试获取从实体[%s]对应的导入模式：%s失败", minorDataEntityRuntime.getName(), this.getPSDEDataImport().getCodeName()));
                    continue;
                }
                //根据从实体导入模式 出导出模板 excel
                List<IPSDEDataImportItem> psdeDataImportItems = minorDataImportRuntime.getPSDEDataImport().getPSDEDataImportItems();
                resultList.addAll(psdeDataImportItems);
            }
        }


        if (resultList != null) {
            for (IPSDEDataImportItem iPSDEDataImportItem : resultList) {
                String strImportTag = null;
                if (iPSDEDataImportItem.getCapPSLanguageRes() != null) {
                    strImportTag = iUserContext.getLocalization(iPSDEDataImportItem.getCapPSLanguageRes().getLanResTag(), iPSDEDataImportItem.getCaption());
                } else {
                    strImportTag = iPSDEDataImportItem.getCaption();
                }

                strImportTag = strImportTag.toUpperCase();
                if (psDEDataImportItemMap.containsKey(strImportTag)) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, String.format("出现重复的导入标识[%1$s]", strImportTag));
                }
                if (iPSDEDataImportItem.getPSDEField() == null) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntimeBase(), this, String.format("导入项[%1$s]没有指定属性", strImportTag));
                }
                psDEDataImportItemMap.put(strImportTag, iPSDEDataImportItem);
            }
        }

        return psDEDataImportItemMap;
    }

    @Override
    protected void onImportData(IEntity baseEntity, Map<Integer, IEntity> entityMap, boolean bTestPriv, boolean bIgnoreError, Map<Integer, EntityError> entityErrorMap, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) {
        if(entityErrorMap.size()>1||entityMap.isEmpty()){
            return;
        }
        try {
            Set<CodeListDTO> codeListDTOSet = new HashSet<>();
            Map<Integer, EntityError> errorMap = new HashMap<>();
//        确认头表两个字段的内容，在头表上是否存在 不存在就报错返回
            for (Map.Entry<Integer, IEntity> entityEntry : entityMap.entrySet()) {
                Integer key = entityEntry.getKey();
                IEntity value = entityEntry.getValue();
                String codeListName=(String) value.any().get(CodeListDTO.FIELD_CODELISTNAME);
                CodeListDTO codeListDTO = codeListService.checkCodeListNameExisted(codeListName);
                if(Objects.isNull(codeListDTO)){
                    doErrorMapInsert(key,new StringBuilder(String.format("代码名称[%s]不存在，请重新确认",codeListName)),null,errorMap);
                }else {
                    codeListDTOSet.add(codeListDTO);
                }
            }
            if(!errorMap.isEmpty()){
                entityErrorMap.putAll(errorMap);
                return;
            }
            List<CodeItemDTO> datas = convert2Entity(entityMap);
            doValidation(datas,errorMap,codeListDTOSet);
            if(!errorMap.isEmpty()){
                entityErrorMap.putAll(errorMap);
                return;
            }
            doCreate(datas);
            Set<String> codeListIdSet = datas.stream().map(CodeItemDTO::getCodeListId).collect(Collectors.toSet());
            for (String codelistId : codeListIdSet) {
                CodeListDTO codeListDTO = codeListService.get(codelistId);
                codeListService.refreshModel(codeListDTO);
            }
        }catch (Throwable throwable){
            doErrorMapInsert(1,new StringBuilder(throwable.getMessage()),null,entityErrorMap);
        }
    }

    /**
     * 创建
     */
    private void doCreate(List<CodeItemDTO> datas) throws Throwable {
        if(CollectionUtil.isEmpty(datas)){
            throw new TmsRuntimeException("无数据可操作");
        }
        //List<List<CodeItemDTO>> createGroupLists = CollectionUtil.splitList(datas, 500);
        //for (List<CodeItemDTO> createGroupList : createGroupLists) {
            codeItemService.rawCreate(datas);
        //}
    }

    /**
     * 导入数据校验
     * @param datas
     * @param errorMap
     * @param codeListDTOSet
     */
    private void doValidation(List<CodeItemDTO> datas, Map<Integer, EntityError> errorMap, Set<CodeListDTO> codeListDTOSet) throws Throwable {
        //doDuplicateCheck(datas,errorMap);
        Map<String,List<CodeItemDTO>> codeListItemMap = new HashMap<>();
        Map<String, CodeListDTO> codeListDtoMap = codeListDTOSet.stream().collect(Collectors.toMap(CodeListDTO::getCodeListName, data -> data, (a, b) -> a));
        for (Map.Entry<String, CodeListDTO> codeListMapEntry : codeListDtoMap.entrySet()) {
            String clPath = codeListMapEntry.getKey();
            CodeListDTO codeListDTO = codeListMapEntry.getValue();
            String codeListId = codeListDTO.getCodeListId();
            List<CodeItemDTO> codeItemDTOList = codeItemService.selectDefault(new SearchContextDTO().eq(ICodeItemService.FIELD_CODELISTID, codeListId));
            codeListItemMap.put(codeListId,codeItemDTOList);
        }
        for (CodeItemDTO data : datas) {
            Integer row = DataObject.getIntegerValue(data.get(FIELD_ROW), 0);
            CodeListDTO codeList = codeListDtoMap.get(data.any().get("codelistname"));
            String codeItemName = data.getCodeItemName();
            String codeItemValue = data.getCodeItemValue();
            String codeListId = codeList.getCodeListId();
            List<CodeItemDTO> codeItemDTOList = codeListItemMap.get(codeListId);
            if(CollectionUtil.isEmpty(codeItemDTOList)){
                data.setCodeListId(codeListId);
            }else {
                Set<String> codeItemValueExistedSet = codeItemDTOList.stream().map(CodeItemDTO::getCodeItemValue).collect(Collectors.toSet());
                if (codeItemValueExistedSet.contains(codeItemValue)) {
                    doErrorMapInsert(row,new StringBuilder(String.format("代码项值[%s]已存在 请重新确认",codeItemValue)),data,errorMap);
                }else {
                    data.setCodeListId(codeListId);
                }
            }
        }
    }

    /**
     * 重复值校验
     *
     * @param datas
     * @param errorMap
     */
    private void doDuplicateCheck(List<CodeItemDTO> datas, Map<Integer, EntityError> errorMap) {
        Map<Object, List<CodeItemDTO>> groupData = datas.stream().collect(Collectors.groupingBy(data -> data.get("codelistname")));
        for (Map.Entry<Object, List<CodeItemDTO>> groupDataEntry : groupData.entrySet()) {
            List<CodeItemDTO> valueList = groupDataEntry.getValue();
            if(valueList.size()>1){
                for (CodeItemDTO value : valueList) {
                    Integer row = DataObject.getIntegerValue(value.get(FIELD_ROW), 0);
                    doErrorMapInsert(row,new StringBuilder("导入文件中代码项值重复，请重新确认"),value,errorMap);
                }
            }
        }
    }

    /**
     * 错误信息归集
     * @param row
     * @param msgAge
     * @param data
     * @param entityErrorMap
     */
    private void doErrorMapInsert(Integer row, StringBuilder msgAge, Object data, Map<Integer, EntityError> entityErrorMap) {
        EntityError error = entityErrorMap.get(row);
        if(Objects.isNull(error)){
            error = new EntityError();
            error.setErrorInfo(msgAge.toString());
        }else {
            StringBuilder errorSb = new StringBuilder(error.getErrorInfo());
            errorSb.append(msgAge.toString());
        }
        error.setEntity(data);
        entityErrorMap.put(row,error);
    }
    /**
     * 校验必输性
     * @param supplier
     * @param filderName
     * @return
     */
    Optional<? extends Object> checkIsNoNull(Supplier<? extends Object> supplier, String filderName) {
        Object values = supplier.get();
        if (Objects.isNull(values)) {
            return Optional.of(filderName + "不可为空！");
        }
        return Optional.empty();
    }

    /**
     * 数据转换
     * @param entityMap
     * @return
     */
    private List<CodeItemDTO> convert2Entity(Map<Integer, IEntity> entityMap) {
        List<CodeItemDTO> datas = new ArrayList<>();
        List<IEntity> rawDatas = entityMap.values().stream().collect(Collectors.toList());
        AtomicInteger row = new AtomicInteger(2);
        rawDatas.stream().forEach(rawData->{
            try {
                CodeItemDTO data = (CodeItemDTO) codeItemService.getDataEntityRuntime().createEntity();
                rawData.copyTo(data);
                //rawData.copyTo(data);
                data.set(FIELD_ROW,row.get());
                data.set(FIELD_DUPLICATE_CHECK_KEY,data.getCodeItemName());
                data.setCodeItemId(UuidGenerator.getUUID());
                datas.add(data);
                row.getAndIncrement();
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
        });
        return datas;
    }
}
