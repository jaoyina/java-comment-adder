package com.deloitte.tms.base.core.extensions.rule.dataexport;

import cn.hutool.core.collection.CollectionUtil;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMdInDescDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetSubService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMdInDescService;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tsuite.core.dataentity.dataexport.DttDEDataExportRuntime;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.dataentity.dataexport.IPSDEDataExport;
import net.ibizsys.model.dataentity.dataexport.IPSDEDataExportItem;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.util.*;
import java.util.stream.Collectors;

@Component("BASE_MD_VALUE_SET_SUB_DEDATAEXPORT_DATAEXPORT1")
@Slf4j
public class BaseMdValueSetSubExport1DataRuntime extends DttDEDataExportRuntime {
    @Value("${ibiz.filePath:/app/temppath/}")
    private String fileTemppathRoot;

    private IPSDEDataExport inExport;
    @Autowired
    IBaseMdInDescService baseMdInDescService;

    /*** 获取PSDEDataExport的值
 * @return 返回IPSDEDataExport类型的对象
 */
    @Override
    public IPSDEDataExport getPSDEDataExport() {
        try {
            if (inExport == null) {
                List<IPSDEDataExport> list = baseMdInDescService.getDataEntityRuntime().getPSDataEntity().getAllPSDEDataExports();
                for (IPSDEDataExport export: list) {
                    if ("DataExport1".equalsIgnoreCase(export.getCodeName())) {
                        inExport = export;
                        break;
                    }
                }
            }
            return inExport;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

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
    public File exportFile(Object objData, String strMethodName, Object objBody, String strKey, Object objTag, boolean bTestPriv, IDataEntityRuntime parentDataEntityRuntime, String strParentKey) {
        try ( Workbook workbook = new XSSFWorkbook()){
            Sheet sheet = workbook.createSheet();
            Row row = sheet.createRow(0);
            List<IPSDEDataExportItem> exportItems = this.getPSDEDataExport().getPSDEDataExportItems();
            if (ObjectUtils.isEmpty(exportItems)) {
                throw new RuntimeException("未指定导出列");
            } else {
                for(int i = 0; i < exportItems.size(); ++i) {
                    IPSDEDataExportItem iPSDEDataExportItem = (IPSDEDataExportItem)exportItems.get(i);
                    Cell cell0 = row.createCell(i);
                    cell0.setCellValue(iPSDEDataExportItem.getCaption());
                }

                if (objData instanceof Page) {
                    List<IEntityDTO> data = ((Page)objData).getContent();

                    // 填充数据
                    data = fillInDescData(data);

                    for(int i = 0; i < data.size(); ++i) {
                        IEntityDTO entityDTO = (IEntityDTO)data.get(i);
                        Row dataRow = sheet.createRow(i + 1);

                        for(int k = 0; k < exportItems.size(); ++k) {
                            IPSDEDataExportItem iPSDEDataExportItem = (IPSDEDataExportItem)exportItems.get(k);
                            Object objValue = entityDTO.get(iPSDEDataExportItem.getName());
                            Cell cell0 = dataRow.createCell(k);
                            if (objValue != null) {
                                cell0.setCellValue(this.convertValue(iPSDEDataExportItem, objValue));
                            }
                        }
                    }
                } else if (objData instanceof IEntityDTO) {
                    // 处理为列表
                    List<IEntityDTO> data = fillInDescData(Arrays.asList((IEntityDTO)objData));

                    for(int i = 0; i < data.size(); ++i) {
                        IEntityDTO entityDTO = (IEntityDTO)data.get(i);
                        Row dataRow = sheet.createRow(i + 1);

                        for(int k = 0; k < exportItems.size(); ++k) {
                            IPSDEDataExportItem iPSDEDataExportItem = (IPSDEDataExportItem)exportItems.get(k);
                            Object objValue = entityDTO.get(iPSDEDataExportItem.getName());
                            Cell cell0 = dataRow.createCell(k);
                            if (objValue != null) {
                                cell0.setCellValue(this.convertValue(iPSDEDataExportItem, objValue));
                            }
                        }
                    }
                }

                String filepath = getTempFileDir() + "枚举匹配" + ".xlsx";
                File file = new File(filepath);
                try(FileOutputStream fos = new FileOutputStream(file)) {
                    workbook.write(fos);
                    workbook.close();
                }
                return file;
            }
        } catch (Exception var21) {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("导出数据发生异常：%s", var21.getMessage()));
        }
    }

    /**
     * 根据SetSub获取INDesc数据
     * @param datas
     */
    protected List<IEntityDTO> fillInDescData(List<IEntityDTO> datas) {
        try {
            List<IEntityDTO> result = new ArrayList<>();

            // 转换为map
            LinkedHashMap<String, IEntityDTO> map = new LinkedHashMap();
            for (IEntityDTO dto : datas) {
                String id = DataObject.getStringValue(dto.get(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SET_SUBID), null);
                map.put(id, dto);
            }

            // 拆分数据量
            List<List<String>> list = CollectionUtil.split(map.keySet(), 1000);

            //循环获取
            for (List<String> tmp : list) {
                // 获取数据
                SearchContextDTO sc = new SearchContextDTO();
                sc.in(IBaseMdInDescService.FIELD_VALUE_SET_SUB_ID, String.join(";", tmp));
                List<BaseMdInDescDTO> ins = baseMdInDescService.selectDefault(sc);
                Map<String, List<BaseMdInDescDTO>> descMap = ins.stream().collect(Collectors.groupingBy(BaseMdInDescDTO::getValue_set_sub_id));

                // 填充数据
                for (String id : tmp) {
                    IEntityDTO data = map.get(id);
                    data.set(IBaseMdInDescService.FIELD_IS_VALUE_SET_SUB_ENABLE, data.get("IS_ENABLE"));

                    if (descMap.containsKey(id)) {
                        // 按行填充
                        for (BaseMdInDescDTO in : descMap.get(id)) {
                            IEntityDTO dto = baseMdInDescService.getDataEntityRuntime().createEntity();
                            data.copyTo(dto);
                            dto.set(IBaseMdInDescService.FIELD_IN_CODE, in.getInCode());
                            dto.set(IBaseMdInDescService.FIELD_EIT_MD_IN_DESCNAME, in.getEITMdInDescName());
                            result.add(dto);
                        }
                    } else {
                        result.add(data);
                    }
                }
            }

            return result;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    protected String getTempFileDir() {
        String strFolder = fileTemppathRoot;
        if (!strFolder.endsWith(java.io.File.separator)) {
            strFolder = strFolder + java.io.File.separator;
        }
        java.io.File file = new java.io.File(strFolder);
        file.mkdirs();
        return strFolder;
    }
}
