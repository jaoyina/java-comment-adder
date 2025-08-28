package com.deloitte.tms.base.core.base.dataexport;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.extensions.service.BaseTaxPayerServiceImplEx;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tsuite.core.dataentity.dataexport.DttDEDataExportRuntime;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.model.dataentity.dataexport.IPSDEDataExportItem;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Component("BASE_TAX_PAYER_DEDATAEXPORT_DATAEXPORT")
@Slf4j
public class BaseTaxPayerExportDataRuntime extends DttDEDataExportRuntime {

    @Autowired
    BaseTaxPayerServiceImplEx baseTaxPayerServiceImplEx;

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
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet();
            Row row = sheet.createRow(0);
            List<IPSDEDataExportItem> exportItems = this.getPSDEDataExport().getPSDEDataExportItems();
            if (ObjectUtils.isEmpty(exportItems)) {
                throw new RuntimeException("未指定导出列");
            }
            //列信息
            for (int i = 0; i < exportItems.size(); i++) {
                IPSDEDataExportItem iPSDEDataExportItem = exportItems.get(i);
                Cell cell0 = row.createCell(i);
                cell0.setCellValue(iPSDEDataExportItem.getCaption());
            }
            ArrayList<String> baseTaxPayerIdList = new ArrayList<>();
            //数据信息
            if (objData instanceof Page) {
                List<IEntityDTO> data = ((Page<IEntityDTO>) objData).getContent();
                for (int i = 0; i < data.size(); i++) {
                    IEntityDTO entityDTO = data.get(i);
                    baseTaxPayerIdList.add(entityDTO.get(BaseTaxPayerDTO.FIELD_BASE_TAX_PAYERID).toString());
//                    Row dataRow = sheet.createRow(i + 1);
//                    for (int k = 0; k < exportItems.size(); k++) {
//                        IPSDEDataExportItem iPSDEDataExportItem = exportItems.get(k);
//                        Object objValue = entityDTO.get(iPSDEDataExportItem.getName());
//                        Cell cell0 = dataRow.createCell(k);
//
//                        if (objValue != null) {
//                            if (iPSDEDataExportItem.getPSCodeList() != null) {
//                                ICodeListRuntime iCodeListRuntime = this.getSystemRuntime().getCodeListRuntime(iPSDEDataExportItem.getPSCodeList());
//                                String strText = null;
//
//                                try {
//                                    strText = iCodeListRuntime.getText(objValue);
//                                } catch (Exception e) {
//                                    log.warn("导出项[{}]无法获取对应代码表[{}]对应文本", iPSDEDataExportItem.getName(), objValue);
//                                }
//                                cell0.setCellValue(strText);
//                            } else {
//                                cell0.setCellValue(String.valueOf(objValue));
//                            }
//                        }
//                    }
                }
            } else if (objData instanceof IEntityDTO) {
                IEntityDTO entityDTO = (IEntityDTO) objData;
                baseTaxPayerIdList.add(entityDTO.get(BaseTaxPayerDTO.FIELD_BASE_TAX_PAYERID).toString());
//                Row dataRow = sheet.createRow(1);
//                for (int k = 0; k < exportItems.size(); k++) {
//                    IPSDEDataExportItem iPSDEDataExportItem = exportItems.get(k);
//                    Object objValue = entityDTO.get(iPSDEDataExportItem.getName());
//                    Cell cell0 = dataRow.createCell(k);
//
//                    if (objValue != null) {
//                        if (iPSDEDataExportItem.getPSCodeList() != null) {
//                            ICodeListRuntime iCodeListRuntime = this.getSystemRuntime().getCodeListRuntime(iPSDEDataExportItem.getPSCodeList());
//                            String strText = null;
//
//                            try {
//                                strText = iCodeListRuntime.getText(objValue);
//                            } catch (Exception e) {
//                                log.warn("导出项[{}]无法获取对应代码表[{}]对应文本", iPSDEDataExportItem.getName(), objValue);
//                            }
//                            cell0.setCellValue(strText);
//                        } else {
//                            cell0.setCellValue(String.valueOf(objValue));
//                        }
//                    }
//                }
            }
//            File file = File.createTempFile("EXPORTDATA", ".xlsx");
//            FileOutputStream fos = new FileOutputStream(file);
//            workbook.write(fos);
//            workbook.close();
            String strDownloadUrl = baseTaxPayerServiceImplEx.createExcel(baseTaxPayerIdList);
            return new File(strDownloadUrl);
        } catch (Throwable e) {
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("导出数据发生异常：%s", e.getMessage()));
        }
    }

    ArrayList<String> getBaseTaxpayerids(List<IEntityDTO> rows) {
        ArrayList<String> arrayList = new ArrayList<>();

        for (IEntityDTO jo : rows) {
            String base_tax_payerid = ObjectUtils.isEmpty(jo.get(BaseTaxPayerDTO.FIELD_BASE_TAX_PAYERID))?"":jo.get(BaseTaxPayerDTO.FIELD_BASE_TAX_PAYERID).toString();
            if (StringUtil.isNotEmpty(base_tax_payerid)) {
                arrayList.add(base_tax_payerid);
            }

        }
        return arrayList;

    }

}
