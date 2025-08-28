package com.deloitte.tms.base.core.base.dataexport;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.deloitte.tms.base.core.common.dto.CodeItemDTO;
import com.deloitte.tms.base.core.common.service.ICodeItemService;
import com.deloitte.tms.base.core.common.service.ICodeListService;
import com.deloitte.tms.base.core.common.service.impl.CodeItemServiceImpl;
import com.deloitte.tms.base.core.common.service.impl.CodeListServiceImpl;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.util.excel.Excel2007Generator;
import com.deloitte.tms.core.util.excel.ExcelSheetData;
import com.deloitte.tms.core.util.file.ServiceFile;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tsuite.core.dataentity.dataexport.DttDEDataExportRuntime;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.util.EntityDTO;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;

@Component("CODELIST_DEDATAEXPORT_DATAEXPORT")
@Slf4j
public class CodeListExportDataRuntime extends DttDEDataExportRuntime {
    @Autowired
    private CodeItemServiceImpl codeItemService;
    @Autowired
    private CodeListServiceImpl codeListService;
    private static final String[] CODELIST_CODEITEM_FIELD_ARRAY = {ICodeItemService.FIELD_CODEITEMNAME,ICodeItemService.FIELD_CODEITEMVALUE,ICodeItemService.FIELD_ORDERVALUE,ICodeItemService.FIELD_RESERVER,ICodeItemService.FIELD_RESERVER2,ICodeItemService.FIELD_MEMO};
    /*** 执行exportFile操作
 * @param objData 数据内容
 * @param strMethodName 名称
 * @param objBody 参数
 * @param strKey 字符串参数
 * @param objTag 标签
 * @param bTestPriv 布尔值参数
 * @param parentDataEntityRuntime 数据内容
 * @param strParentKey 字符串参数
 * @return 返回File类型的对象
 */
    @Override
    public File exportFile(Object objData, String strMethodName, Object objBody, String strKey, Object objTag, boolean bTestPriv, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) {
        try {
            //数据信息
            HashMap<String,String> headInfoMap = new HashMap<>();
            if (objData instanceof Page) {
                List<IEntityDTO> data = ((Page<IEntityDTO>) objData).getContent();
                for (int i = 0; i < data.size(); i++) {
                    IEntityDTO entityDTO = data.get(i);
                    String codeListId = (String) entityDTO.get(ICodeListService.FIELD_CODELISTID);
                    String codelistName = (String) entityDTO.get(ICodeListService.FIELD_CODELISTNAME);
                    headInfoMap.put(codeListId,codelistName);
                }
            } else if (objData instanceof IEntityDTO) {
                IEntityDTO entityDTO = (IEntityDTO) objData;
                String codeListId = (String) entityDTO.get(ICodeListService.FIELD_CODELISTID);
                String codelistName = (String) entityDTO.get(ICodeListService.FIELD_CODELISTNAME);
                headInfoMap.put(codeListId,codelistName);
            }
            ServiceFile file = exportData(headInfoMap, strMethodName);
            return file.toFile();
        }catch (Throwable throwable){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("导出数据发生异常：%s", throwable.getMessage()));
        }
    }

    /**
     * 整合集合加入流
     * @param headInfoMap
     * @param strMethodName
     * @return
     */
    private ServiceFile exportData(HashMap<String, String> headInfoMap, String strMethodName) throws Throwable {
        if(headInfoMap.isEmpty()){
            throw new TmsRuntimeException("无数据处理");
        }
        Set<String> ids = headInfoMap.keySet();
        Map<String, List<CodeItemDTO>> codeItemListMap = new HashMap<>();
        try {
            List<CodeItemDTO> codeItemDTOList = codeItemService.selectDefault(new SearchContextDTO().in(ICodeItemService.FIELD_CODELISTID, ids.stream().collect(Collectors.joining(","))));
            if(CollectionUtil.isEmpty(codeItemDTOList)){
                throw new TmsRuntimeException("均无行表数据");
            }
            codeItemListMap = codeItemDTOList.stream().collect(Collectors.groupingBy(CodeItemDTO::getCodeListId));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
        return exportData(headInfoMap,codeItemListMap);
    }

    /**
     * sheet数据整合
     * @param headInfoMap
     * @param codeItemListMap
     * @return
     */
    private ServiceFile exportData(HashMap<String, String> headInfoMap, Map<String, List<CodeItemDTO>> codeItemListMap) throws Throwable {
        List<ExcelSheetData> sheetList = new ArrayList<>();
        sheetList.add(getnerateSheet(headInfoMap,codeItemListMap));
        return Excel2007Generator.generateExcelData(sheetList, false);
    }

    /**
     * sheet行上数据处理
     * @param headInfoMap
     * @param codeItemListMap
     * @return
     */
    private ExcelSheetData getnerateSheet(HashMap<String, String> headInfoMap, Map<String, List<CodeItemDTO>> codeItemListMap) throws Throwable {
        if(codeItemListMap.isEmpty()){
            new ExcelSheetData();
        }
        List<LinkedHashMap<String, Object>> rows = new ArrayList<>();
        String[] tags = CODELIST_CODEITEM_FIELD_ARRAY;
        IDataEntityRuntime codeItemDataEntityRuntime = codeItemService.getDataEntityRuntime();
        Map<String, String> codeItemModelFieldMap = getModelFieldMap(codeItemDataEntityRuntime, tags);
        for (Map.Entry<String, List<CodeItemDTO>> codeItemListEntry : codeItemListMap.entrySet()) {
            String codeListId = codeItemListEntry.getKey();
            String codeListName = headInfoMap.get(codeListId);
            List<CodeItemDTO> codeItemList = codeItemListEntry.getValue();
            for (CodeItemDTO codeItemDTO : codeItemList) {
                LinkedHashMap<String, Object> cell = new LinkedHashMap<>();
                Map<String, Object> exportMapping = getExportMapping(tags, codeItemDTO);
                //代码表名称
                String codeListNameHeader = codeListService.getDataEntityRuntime().getPSDEField(ICodeListService.FIELD_CODELISTNAME, false).getImportTag();
                cell.put(Objects.isNull(codeListNameHeader)?ICodeListService.FIELD_CODELISTNAME:codeListNameHeader,codeListName);
                //组合余下内容
                for (int i = 0; i < tags.length; i++) {
                    String headerName = StringUtil.isEmptyByTrim(codeItemModelFieldMap.get(tags[i])) ? tags[i]: codeItemModelFieldMap.get(tags[i]);
                    Object value = exportMapping.get(tags[i]);
                    Object strCellValue = null;
                    if (!Objects.isNull(value)) {
                        strCellValue = exportMapping.get(tags[i]);
                    }
                    cell.put(headerName, strCellValue);
                }
                rows.add(cell);
            }
        }
        ExcelSheetData excelSheetData = new ExcelSheetData(rows);
        excelSheetData.setExcelSheetName("代码表+代码项");
        return excelSheetData;
    }
    /**
     * 获取导出字段文本
     *
     * @param dataEntityRuntime
     * @param tagArray
     * @return
     */
    private Map<String, String> getModelFieldMap(IDataEntityRuntime dataEntityRuntime, String[] tagArray) {
        Map<String, String> result = new HashMap<>();
        for (int i = 0; i < tagArray.length; i++) {
            String field = tagArray[i];
            String fieldExportTag = dataEntityRuntime.getPSDEField(field, false).getImportTag();
            result.put(field, fieldExportTag);
        }
        return result;
    }
    /**
     * 字段值整合
     *
     * @param fieldArray
     * @param entityDTO
     * @return
     */
    private Map<String, Object> getExportMapping(String[] fieldArray, EntityDTO entityDTO) {
        Map<String, Object> result = new HashMap<>();
        for (String field : fieldArray) {
            result.put(field, entityDTO.get(field));
        }
        return result;
    }
}
