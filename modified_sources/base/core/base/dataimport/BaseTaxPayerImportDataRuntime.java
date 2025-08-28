package com.deloitte.tms.base.core.base.dataimport;

import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.extensions.custom.IBaseTaxPayerNotificationService;
import com.deloitte.tms.base.core.extensions.custom.enums.BaseNotificationTypeEnum;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.bean.BeanUtil;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tsuite.core.dataentity.dataimport.DttDEDataImportRuntime;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportDataMap;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportMsg;
import com.deloitte.tsuite.core.dataentity.dataimport.ImportSheetData;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.EntityDTO;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImport;
import net.ibizsys.model.dataentity.dataimport.IPSDEDataImportItem;
import net.ibizsys.model.dataentity.defield.IPSDEField;
import net.ibizsys.model.dataentity.defield.IPSLinkDEField;
import net.ibizsys.model.dataentity.der.IPSDER1N;
import net.ibizsys.model.dataentity.der.IPSDERBase;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.dataentity.defield.DEFDataTypes;
import net.ibizsys.runtime.util.Conditions;
import net.ibizsys.runtime.util.EntityError;
import net.ibizsys.runtime.util.IEntity;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.MediaType;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 纳税人主体导入
 */
@Component("BASE_TAX_PAYER_DEDATAIMPORT_DATAIMPORT")
@Slf4j
public class BaseTaxPayerImportDataRuntime extends DttDEDataImportRuntime {

    @Autowired
    IBaseTaxPayerService baseTaxPayerService;

    @Autowired
    IRegionCodeService regionCodeService;

    @Autowired
    IBaseTaxCatService baseTaxCatService;

    @Autowired
    IBaseTaxReliefService baseTaxReliefService;

    @Autowired
    IBaseTaxInfStaffService baseTaxInfStaffService;

    @Autowired
    IEnterpriseDepartmentInfService departmentInfService;

    @Autowired
    IEnterpriseSeniorManInfService seniorManInfService;

    @Autowired
    IBaseLegalSharehService baseLegalSharehService;

    @Autowired
    IBaseTaxPayerCatService baseTaxPayerCatService;

    @Autowired
    IBaseTaxPayerDetService baseTaxPayerDetService;

    @Autowired
    IBaseTaxPayerReliefService baseTaxPayerReliefService;

    @Autowired
    IBasePayerCreditService basePayerCreditService;

    @Autowired
    IBaseBankAccountService baseBankAccountService;

    @Autowired
    HttpServletResponse response;

    @Autowired
    IBaseTaxPayerUploadService baseTaxPayerUploadService;

    @Autowired
    IBaseOrgService baseOrgService;

    protected static final String[] BASE_TAX_PAYER_BASIC_Fields = new String[]{"base_tax_payername", "businessscopeid", "registrationtypeid", "stateagency", "taxpayercode",
            "regcapinvest", "regcurrency", "capcurrency", "registrationcapital", "startdate", "enddate", "isenable", "industry_level_top", "industry_level1", "industry_level2",
            "industry_level3", "registeredcountry", "basetaxpayernameen", "legalrepresentative", "registrationcontactprov", "registrationcontactcity", "registrationcontactdeta",
            "registrationcontactarea", "bizregauthority", "plate", "businesscountry", "businessprov", "businesscity", "businessarea", "businesscontactdeta", "isindependentaccount",
            "isqhenterprise", "qhenterprisename", "legalrepresentativetel", "stateagencyadminname", "stateagencyadmincontact", "groupsharetype", "istaxsourcecompany",
            "checkcurrency", "fincontact", "istripartysign", "tripartybankaccount", "attribute1", "attribute2", "attribute5", "attribute7", "attribute6", "attribute4",
            "attribute3", "attribute8", "attribute10", "attribute9", "cytusercode"};
    protected static final String[] BASE_TAX_PAYER_VAT_Fields = new String[]{"registrationcontactphone", "bankbranchname", "bankaccountnum", "taxpayertype", "customscode",
            "isagrideduc", "isextoffset", "extoffxsetrate", "confirmpwd", "iseducationtrial", "exporttype"};

    protected static final String[] BASE_TAX_PAYER_EIT_Fields = new String[]{"collectivetype", "restrictedandprohibited", "overseasaffiliated", "listedcompany", "accruletype",
            "iscollective", "nonprofitorg", "equityinvestment", "iscountryreport", "isincometaxcollective", "listedsharescode", "listedexchange", "isreportrelat",
            "isenterprisefinalhold", "enterprisefinalholdname", "enterprisefinalholdcountry", "thisyearperiodpreparation", "isexecutiveorderprice", "isexecutivecostshare",
            "appgeneralfinereport", "oversearevcredit", "legparlimparventurecom", "venturecapfirm", "icprotype", "softwareicfirmcategory", "techserviceentitytype", "istechentity",
            "scino1", "scidate1", "scino2", "scidate2", "hntechentity", "hntechno1", "hntechno2", "hntechdate1", "hntechdate2", "isseplegentity", "accountfuncurrency",
            "issmprofitcompany", "isgrouphead"};


    int nRowIndex2 = 1;

    @Value("${ibiz.filePath:/app/file/}")
    private String fileRoot;


    Map<String, IPSDEField> uniquePSDEFieldMap = new HashMap<>();

    private Map<String, Map<String, IPSDEField>> mapMust = new HashMap<>();

    private String lineFeed = "<br/>";

    private ImportDataMap result = new ImportDataMap();



    private final DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");


    /*** 获取PSDEDataImport的值
 * @return 返回IPSDEDataImport类型的对象
 */
    @Override
    public IPSDEDataImport getPSDEDataImport() {
        try {
            return baseTaxPayerUploadService.getDataEntityRuntime().getDefaultPSDEDataImport();
        } catch (Throwable e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    protected void onInit() throws Exception {

        String strPageDataEntityId = this.getDataEntityRuntime().getName();
        if ("BASE_TAX_PAYER".equals(strPageDataEntityId)) {
            strPageDataEntityId = "BASE_TAX_PAYER_UPLOAD";
        }
        if (StringUtils.isBlank(strPageDataEntityId)) {
            throw new Exception(StringUtil.format("没有指定实体编号"));
        }
        this.setDataEntityRuntimeBase(getSystemRuntime().getDataEntityRuntime(strPageDataEntityId));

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
        return result;
    }


    @Override
    protected List<Map<String, Object>> resolveData(IEntity baseEntity, InputStream inputStream) {

        //InputStream in = null;
       // try {
           /* String strFileLocalPath = fileRoot;
            String strErrorFileFolder = "";
            strErrorFileFolder += "TEMP";
            strErrorFileFolder += File.separator;
            strErrorFileFolder += StringUtil.format("%1$tY-%1$tm-%1$td", new java.util.Date());
            strErrorFileFolder += File.separator;

            File dir = new File(strFileLocalPath + strErrorFileFolder);
            dir.mkdirs();

            // 判断当前用户对指定数据是否有建立能力

            DiskFileItemFactory factory = new DiskFileItemFactory();
            // 2、创建一个文件上传解析器
            ServletFileUpload upload = new ServletFileUpload(factory);
            // 解决上传文件名的中文乱码
            upload.setHeaderEncoding("UTF-8");

//            if (objBody instanceof MultipartFile) {
//                file = (MultipartFile) objBody;
//            }
            String strTempId = UuidGenerator.getUUID();

            String fileName = baseEntity.get("srfimportfilename").toString();

            fileName = fileName.substring(fileName.lastIndexOf('\\') + 1);

            String fileNameExt = fileName.substring(fileName.lastIndexOf('.') + 1);

            String strTempFilePath = StringUtil.format("%1$s%2$s.%3$s", strFileLocalPath + strErrorFileFolder, strTempId, fileNameExt) +File.separator;

            EntityUtils.saveUrlAs(strTempFilePath, fileName, inputStream);

            TreeMap<String, IPSDEField> deFieldImpMap = new TreeMap<>();

            List<IPSDEField> ipsdeFieldList = this.getDataEntityRuntime().getPSDataEntity().getAllPSDEFields();
            for (IPSDEField iDEField : ipsdeFieldList) {
                if (iDEField.getImportOrder() == -1)
                    continue;

                if (org.apache.commons.lang3.ObjectUtils.isEmpty(iDEField.getImportTag())) {
                    continue;
                }
                deFieldImpMap.put(iDEField.getImportTag().toUpperCase(), iDEField);
            }*/

         /*   Workbook workbook = null;

            strTempFilePath += File.separator + fileName;

            File excleFile = new File(strTempFilePath);
            String strSuffix = EntityUtils.getFileSuffixName(excleFile.getName());
            try(InputStream in = new FileInputStream(strTempFilePath)) {
                FormulaEvaluator eva = null;
                // 加载Excel文件
                if (org.apache.commons.lang3.StringUtils.compare(strSuffix, "xls", true) == 0) {
                    HSSFWorkbook hssfWorkbook = new HSSFWorkbook(in);
                    workbook = hssfWorkbook;
                } else if (org.apache.commons.lang3.StringUtils.compare(strSuffix, "xlsx", true) == 0) {
                    XSSFWorkbook xssfWorkbook = new XSSFWorkbook(in);
                    workbook = xssfWorkbook;
                }else{
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(), String.format("解析导入Excel发生异常：%s", "文件不是excel格式"));
                }
            }*/
            try (Workbook workbook = WorkbookFactory.create(inputStream)){
            int numberOfSheets = workbook.getNumberOfSheets();
            List<List<Map<String, Object>>> sheetList = new ArrayList<>();
            Map<Integer, String> sheetMap = new HashMap<>();
            for (int i = 0; i < numberOfSheets; i++) {
                if (numberOfSheets == i + 1) {
                    continue;
                }
                String sheetName = workbook.getSheetName(i);
                sheetMap.put(i, sheetName);
                baseEntity.set("sheetName", sheetMap);

                List<Map<String, Object>> list = importExcel(sheetName, inputStream, workbook, i);
                sheetList.add(list);
            }
            importData(baseEntity, sheetList);
        } catch (Throwable e) {
            throw new BusinessException(String.format("解析导入Excel发生异常：%s", e.getMessage()),e);
        }
        return new ArrayList<>();
    }

    /*** 执行importData操作
 * @param baseEntity 实体对象
 * @param mapList 列表数据
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void importData(IEntity baseEntity, List<List<Map<String, Object>>> mapList) throws Throwable {
        if (CollectionUtils.isEmpty(mapList)) {
            throw new BusinessException("没有传入导入数据");
        }

        List<Vector<IEntity>> vectorList = new ArrayList<>();
        for (List<Map<String, Object>> list : mapList) {
            if (ObjectUtils.isEmpty(list)) {
                vectorList.add(new Vector<>());
                continue;
            }

            Map<Integer, EntityError> entityErrorMap = new TreeMap<>();
            boolean bIgnoreError = this.getPSDEDataImport().isIgnoreError();

            Map<String, IPSDEDataImportItem> psDEDataImportItemMap = getPSDEDataImportItems();
            if (psDEDataImportItemMap == null || psDEDataImportItemMap.isEmpty()) {
                throw new BusinessException("没有定义任何导入项");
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
                IPSDERBase iPSDERBase;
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
                IEntity iEntity = this.getDataEntityRuntime().createEntity();
                Map<String, Object> map = list.get(i);
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    String strTag = entry.getKey();
                    if (org.springframework.util.StringUtils.isEmpty(strTag)) {
                        if (bIgnoreError) {
                            bError = true;
                            EntityError entityError = new EntityError();
                            entityError.setErrorInfo("没有指定导入标记");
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
                                if (entityList == null || entityList.size() != 1) {
                                    if (bIgnoreError) {
                                        bError = true;
                                        EntityError entityError = new EntityError();
                                        entityError.setErrorInfo(String.format("导入数据[%1$s]项[%2$s]值[%3$s]无法被实体[%4$s]识别", i, strTag, strContent, majorDataEntityRuntime.getPSDataEntity().getLogicName()));
                                        entityErrorMap.put(i, entityError);
                                        break;
                                    } else {
                                        throw new BusinessException(String.format("导入数据[%1$s]项[%2$s]值[%3$s]无法被实体[%4$s]识别", i, strTag, strContent, majorDataEntityRuntime.getPSDataEntity().getLogicName()));
                                    }
                                }

                                Object objRealValue = majorDataEntityRuntime.getFieldValue(entityList.get(0), majorDataEntityRuntime.getKeyPSDEField());
                                this.getDataEntityRuntime().setFieldValue(iEntity, iPSDER1N.getPSPickupDEFieldMust(), objRealValue);
                                fieldValueCacheMap.put(strCacheTag, objRealValue);
                            }
                        }

                        continue;
                    }
                    try {
                        Object objRealValue = this.getDataEntityRuntime().convertValue(iPSDEField.getStdDataType(), strContent);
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
            Vector<IEntity> iEntityVector = new Vector<>();
            for (IEntity ie : entityMap.values()) {
                BaseTaxPayerUploadDTO baseTaxPayerUploadDTO = new BaseTaxPayerUploadDTO();
                ie.copyTo(baseTaxPayerUploadDTO);
                iEntityVector.add(baseTaxPayerUploadDTO);
            }
            vectorList.add(iEntityVector);
//        }
        }
        onImportData(baseEntity, vectorList);
    }


//    public void dataAssembleList(IEntity baseEntity, Map<Integer, IEntity> entityMap, String sheetName) {
//        if (!StringUtils.isBlank()(sheetName) && sheetName.equals("纳税主体基本信息")) {
//            vectorList = new ArrayList<>();
//        }
//        Vector<IEntity> iEntityVector = new Vector<>();
//        for (IEntity ie : entityMap.values()) {
//            BaseTaxPayerUploadDTO baseTaxPayerUploadDTO = new BaseTaxPayerUploadDTO();
//            ie.copyTo(baseTaxPayerUploadDTO);
//            iEntityVector.add(baseTaxPayerUploadDTO);
//        }
////        if (!StringUtils.isBlank()(sheetName) && sheetName.equals("纳税主体基本信息")) {
////            List<Vector<IEntity>> entityVector = new Vector<>();
////            entityVector.add(iEntityVector);
////            onImportData(baseEntity, entityVector);
////            vectorList = new ArrayList<>();
////        }
//        vectorList.add(iEntityVector);
//        if (!StringUtils.isBlank()(sheetName) && sheetName.equals("纳税信用等级")) {
//            onImportData(baseEntity, vectorList);
//        }
//    }


    /**
     * 解析
     *
     * @param sheetName 页名称
     * @param input     输入流程
     * @return 文件数据
     */
    public List<Map<String, Object>> importExcel(String sheetName, InputStream input, Workbook wb, int count) throws Throwable {
        List<Map<String, Object>> importDatas = new ArrayList();
        try {
            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
            Sheet sheet = wb.getSheet(sheetName);

            Map<Integer, String> captionMap = new HashMap();
            Row captionRow = sheet.getRow(0);
            if(captionRow==null) {
            	return importDatas;
            }

            int i;
            for (i = 0; i < captionRow.getPhysicalNumberOfCells(); ++i) {
                captionMap.put(i, captionRow.getCell(i).getStringCellValue());
            }
            for (i = 1; i < sheet.getPhysicalNumberOfRows(); ++i) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Map<String, Object> data = new HashMap();
                    boolean isNull = true;
                    for (int j = 0; j < captionMap.size(); ++j) {
                        if (StringUtils.isNotBlank(this.getCellValue(row.getCell(j), evaluator))) {
                            isNull = false;
                        }
                        data.put(captionMap.get(j), this.getCellValue(row.getCell(j), evaluator));
                        if (captionMap.get(j).contains("*")) {
                            List<IPSDEDataImportItem> importItemMap = baseTaxPayerUploadService.getDataEntityRuntime().getDEDataImportRuntime("DataImport").getPSDEDataImport().getPSDEDataImportItems();
                            Map<String, IPSDEDataImportItem> maps = importItemMap.stream().collect(Collectors.toMap(IPSDEDataImportItem::getCaption, Function.identity()));
                            IPSDEField ipsdeField = ObjectUtils.isEmpty(maps.get(captionMap.get(j)))
                                    ? maps.get(captionMap.get(j).replace("*", "")).getPSDEField()
                                    : maps.get(captionMap.get(j)).getPSDEField();
                            Map<String, IPSDEField> mapiDEField = new HashMap<>();
                            if (mapMust.get(count + "") == null) {
                                mapiDEField.put(captionMap.get(j), ipsdeField);
                                mapMust.put(count + "", mapiDEField);
                            } else {
                                mapiDEField = mapMust.get(count + "");
                                mapiDEField.put(captionMap.get(j), ipsdeField);
                                mapMust.put(count + "", mapiDEField);
                            }
                        }
                    }
                    if (!isNull) {
                        importDatas.add(data);
                    }
                }
            }

            return importDatas;
        } catch (Exception e) {
            throw new BusinessException(String.format("解析导入Excel发生异常：%s", e.getMessage()),e);
        }
    }

    /**
     * @param baseEntity 上下文参数
     */
    public void onImportData(IEntity baseEntity, List<Vector<IEntity>> dataEntitiesALL) {

        List<String> stringList = new ArrayList<>();
        result = new ImportDataMap();
        boolean errorFlag = false;

        try {
//            SessionFactoryManager.addRef();
            List<BaseTaxPayerDTO> listAllPayer = baseTaxPayerService.selectDefault(new SearchContextDTO());
            Map<String, String> mapAllPayer = new HashMap<>();
            Map<String, String> mapPayerByCode = new HashMap<>();
            Map<String, String> mapPayerInSheet = new HashMap<>();

            for (BaseTaxPayerDTO baseTaxPayer : listAllPayer) {
                mapAllPayer.put(baseTaxPayer.getBase_tax_payername(), baseTaxPayer.getBase_tax_payerid());
                mapPayerByCode.put(baseTaxPayer.getTaxPayerCode(), baseTaxPayer.getBase_tax_payerid());
            }

            // 查询所有REGION_CODE数据
            List<BaseOrgDTO> listAllBaseOrg = baseOrgService.selectDefault(new SearchContextDTO());
            Map<String, String> mapAllBaseOrgMap = new HashMap<>();
            for (BaseOrgDTO baseOrg : listAllBaseOrg) {
                mapAllBaseOrgMap.put(baseOrg.getBaseorgname(), baseOrg.getOrgCode());
            }

            List<RegionCodeDTO> listCode = regionCodeService.selectDefault(new SearchContextDTO());
            Map<String, List<RegionCodeDTO>> mapCode = new HashMap<>();

            for (RegionCodeDTO regionCode : listCode) {
                List<RegionCodeDTO> listFor = new ArrayList<>();
                if (mapCode.get(regionCode.getRegionCodeName()) == null) {
                    listFor.add(regionCode);
                    mapCode.put(regionCode.getRegionCodeName(), listFor);
                } else {
                    listFor = mapCode.get(regionCode.getRegionCodeName());
                    listFor.add(regionCode);
                    mapCode.put(regionCode.getRegionCodeName(), listFor);
                }
            }

            // 查出所有行业信息供后面校验用
            List<BaseIndustryLevelDTO> industryLevelList = SpringContextHolder.getBean(IBaseIndustryLevelService.class).selectDefault(new SearchContextDTO());
            Map<String, String> industryLevelMap = new HashMap<>();
            for (BaseIndustryLevelDTO industryLevel : industryLevelList) {
                industryLevelMap.put(industryLevel.getDisplayName(), industryLevel.getParentCode());
            }

            // 查出所有税目规则供后面校验用
            List<BaseTaxCatDTO> listAllBaseTaxCat = getAllValidTaxCat();
            Map<String, BaseTaxCatDTO> mapBaseTaxCat = new HashMap<>();
            for (BaseTaxCatDTO baseTaxCat : listAllBaseTaxCat) {
                mapBaseTaxCat.put(baseTaxCat.getTaxType() + "-" + baseTaxCat.getTaxCatName(), baseTaxCat);
            }

            // 查出所有减免税规则供后面校验用
            List<BaseTaxReliefDTO> listAllBaseTaxRelief = getAllValidTaxRelief();
            Map<String, BaseTaxReliefDTO> mapBaseTaxRelief = new HashMap<>();
            for (BaseTaxReliefDTO baseTaxRelief : listAllBaseTaxRelief) {
                mapBaseTaxRelief.put(baseTaxRelief.getReliefCode() + "-" + baseTaxRelief.getBaseTaxReliefName(), baseTaxRelief);
            }

            // 0-纳税主体基本信息(T_BASE_TAX_PAYER)，
            // 1-税务人员信息(T_BASE_TAX_INF_STAFF)，
            // 0-企业内部部分信息(EnterpriseDepartmentInf)，
            // 1-企业高级管理人员信息(EnterpriseSeniorManInf)，
            // 2-股东信息台账(T_BASE_LEGAL_SHAREH)，
            // 3-税（费）种台账(T_BASE_TAX_PAYER_CAT)，
            // 4-研发加计信息(T_BASE_TAX_PAYER_DET)，
            // 5-减免税台账(T_BASE_TAX_PAYER_RELIEF)，
            // 6-纳税信用等级(T_BASE_PAYER_CREDIT)
            ArrayList<BaseTaxPayerDTO> payers = new ArrayList<>();
            Map<String, List<BaseTaxPayerDTO>> payersMap = new HashMap<>();
            ArrayList<BaseTaxInfStaffDTO> staffs = new ArrayList<>();
            ArrayList<EnterpriseDepartmentInfDTO> departments = new ArrayList<>();
            ArrayList<EnterpriseSeniorManInfDTO> seniors = new ArrayList<>();
            ArrayList<BaseLegalSharehDTO> sharehs = new ArrayList<>();
            ArrayList<BaseTaxPayerCatDTO> cats = new ArrayList<>();
            ArrayList<BaseTaxPayerDetDTO> dets = new ArrayList<>();
            ArrayList<BaseTaxPayerReliefDTO> reliefs = new ArrayList<>();
            ArrayList<BasePayerCreditDTO> credits = new ArrayList<>();
            ArrayList<BaseBankAccountDTO> bankAccounts = new ArrayList<>();

            ArrayList<BaseTaxInfStaffDTO> staffs2 = new ArrayList<>();
            ArrayList<EnterpriseDepartmentInfDTO> departments2 = new ArrayList<>();
            ArrayList<EnterpriseSeniorManInfDTO> seniors2 = new ArrayList<>();
            ArrayList<BaseLegalSharehDTO> sharehs2 = new ArrayList<>();
            ArrayList<BaseTaxPayerCatDTO> cats2 = new ArrayList<>();
            ArrayList<BaseTaxPayerDetDTO> dets2 = new ArrayList<>();
            ArrayList<BaseTaxPayerReliefDTO> reliefs2 = new ArrayList<>();
            ArrayList<BasePayerCreditDTO> credits2 = new ArrayList<>();
            ArrayList<BaseBankAccountDTO> bankAccounts2 = new ArrayList<>();

            Map<String, List<BaseTaxPayerCatDTO>> catDateMap = new HashMap<>();
            Map<String, List<BasePayerCreditDTO>> creditDateMap = new HashMap<>();
            Map<String, List<BaseTaxPayerReliefDTO>> reliefDateMap = new HashMap<>();


            List<BaseTaxPayerCatDTO> payerCatlist = baseTaxPayerCatService.selectDefault(new SearchContextDTO());
            for (BaseTaxPayerCatDTO baseTaxPayerCat : payerCatlist) {
                String catKey = baseTaxPayerCat.getBaseTaxPayername() + "_" + baseTaxPayerCat.getTaxType() + "_" +baseTaxPayerCat.getTaxCatName();
                if(catDateMap.containsKey(catKey)) {
                    catDateMap.get(catKey).add(baseTaxPayerCat);
                }else {
                    List<BaseTaxPayerCatDTO> catList = new ArrayList<>();
                    catList.add(baseTaxPayerCat);
                    catDateMap.put(catKey, catList);
                }
            }

            List<BaseTaxPayerReliefDTO> payerRelieflist = baseTaxPayerReliefService.selectDefault(new SearchContextDTO());
            for (BaseTaxPayerReliefDTO baseTaxPayerRelief : payerRelieflist) {
                String taxPayerId = baseTaxPayerRelief.getBase_tax_payerid();
                if(reliefDateMap.containsKey(taxPayerId)) {
                    reliefDateMap.get(taxPayerId).add(baseTaxPayerRelief);
                }else {
                    List<BaseTaxPayerReliefDTO> catList = new ArrayList<>();
                    catList.add(baseTaxPayerRelief);
                    reliefDateMap.put(taxPayerId, catList);
                }
            }

            List<BasePayerCreditDTO> payerCreditlist = basePayerCreditService.selectDefault(new SearchContextDTO());
            for (BasePayerCreditDTO basePayerCredit : payerCreditlist) {
                String taxPayerId = basePayerCredit.getBaseTaxpayerID();
                if(creditDateMap.containsKey(taxPayerId)) {
                    creditDateMap.get(taxPayerId).add(basePayerCredit);
                }else {
                    List<BasePayerCreditDTO> catList = new ArrayList<>();
                    catList.add(basePayerCredit);
                    creditDateMap.put(taxPayerId, catList);
                }
            }
            Map<Integer, String> sheetNameMap = (Map<Integer, String>) baseEntity.get("sheetName");

            for (int a = 0; a < dataEntitiesALL.size(); a++) {

                ImportSheetData sheetDataMsg = new ImportSheetData();
                String sheetName = sheetNameMap.get(a) ;
                List<ImportMsg> importMsgList = new ArrayList<>();

                Vector<IEntity> dataEntities = dataEntitiesALL.get(a);
                Map<String, String> dupPayersMap = new HashMap<>();
                Map<String, String> dupStaffsMap = new HashMap<>();
                Map<String, String> dupBankAccountMap = new HashMap<>();
                Map<String, String> dupEnterpriseDeptMap = new HashMap<>();
                Map<String, String> dupEnterpriseSeniorMap = new HashMap<>();
                Map<String, String> dupLegalShareMap = new HashMap<>();
                Map<String, String> dupDetMap = new HashMap<>();
                Map<String, String> dupCatMap = new HashMap<>();
                Map<String, String> dupReliefMap = new HashMap<>();
                Map<String, String> dupCreditMap = new HashMap<>();

                Map<String, List<BaseTaxPayerUploadDTO>> taxPayerCatinSheetMap = new HashMap<>();
                Map<String, List<BaseTaxPayerUploadDTO>> taxPayerReliefinSheetMap = new HashMap<>();
                Map<String, List<BaseTaxPayerUploadDTO>> taxPayerCreditinSheetMap = new HashMap<>();

                List<String> catStartDateinSheetList;
                List<String> catEndDateinSheetList;
                List<String> reliefStartDateinSheetList = new ArrayList<>();
                List<String> reliefEndDateinSheetList = new ArrayList<>();
                List<String> creditStartDateinSheetList = new ArrayList<>();
                List<String> creditEndDateinSheetList = new ArrayList<>();

                sheetDataMsg.setSheetName(sheetName);
                sheetDataMsg.setImportMsgList(importMsgList);

                for (int b = 0; b < dataEntities.size(); b++) {
                    IEntity dataEntity = dataEntities.get(b);
                    BaseTaxPayerUploadDTO upload = (BaseTaxPayerUploadDTO) dataEntity;
                    Map<String, Object> paramMap = upload.any();
                    ImportMsg importMsg = new ImportMsg(b, upload, sheetName);
                    // 纳税主体基本信息
                    if (a == 0) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
//                                    stringList.add("纳税主体基本信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        if (upload.getTaxPayerCode() != null && upload.getTaxPayerCode().length() > 20) {
                            importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，统一社会信用代码长度不能超过20位");
//                            stringList.add("纳税主体基本信息页第" + (b + 2) + "行，统一社会信用代码长度不能超过20位");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getStartDate()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getStartDate())) == null) {
                            importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，经营期间始有效期起需为YYYY-MM-DD格式");
//                            stringList.add("纳税主体基本信息页第" + (b + 2) + "行，经营期间始有效期起需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getEndDate()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getEndDate())) == null) {
                            importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，经营期间止需为YYYY-MM-DD格式");
//                            stringList.add("纳税主体基本信息页第" + (b + 2) + "行，经营期间止需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getStartDate()) && !ObjectUtils.isEmpty(upload.getEndDate())) {
                            if (upload.getEndDate().before(upload.getStartDate())) {
                                importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，经营期间止不能早于经营期间始");
//                                stringList.add("纳税主体基本信息页第" + (b + 2) + "行，经营期间止不能早于经营期间始");
                                errorFlag = true;
                            }
                        }

                        errorFlag = checkRegionCode(upload, b + 2, mapCode, errorFlag, importMsg);

                        if (StaticDict.YesNo.ITEM_1.getValue().equals(upload.getIsTripartySign())) {
                            if (StringUtils.isBlank(upload.getTripartyBankAccount())) {
                                importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，当是否签订三方协议为是时，三方协议银行账号不能为空");
//                                stringList.add("纳税主体基本信息页第" + (b + 2) + "行，当是否签订三方协议为是时，三方协议银行账号不能为空");
                                errorFlag = true;
                            }
                        }
                        if (!StringUtils.isBlank(upload.getIndustryLevelTop())) {
                            if (!industryLevelMap.containsKey(upload.getIndustryLevelTop())) {
                                importMsg.appendErrorMsg(
                                        "纳税主体基本信息页第" + (b + 2) + "行，行业门类[" + upload.getIndustryLevelTop() + "]在系统中不存在");
//                                stringList.add(
//                                        "纳税主体基本信息页第" + (b + 2) + "行，行业门类[" + upload.getIndustryLevelTop() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                String topCode = upload.getIndustryLevelTop().substring(0, upload.getIndustryLevelTop().indexOf("丨"));
                                if (!topCode.equals(industryLevelMap.get(upload.getIndustryLevel1()))) {

                                    importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，行业种类[" + upload.getIndustryLevel1() + "]不属于行业门类["
                                            + upload.getIndustryLevelTop() + "]");
//                                    stringList.add("纳税主体基本信息页第" + (b + 2) + "行，行业种类[" + upload.getIndustryLevel1() + "]不属于行业门类["
//                                            + upload.getIndustryLevelTop() + "]");
                                    errorFlag = true;
                                }
                            }
                        }

                        if (!StringUtils.isBlank(upload.getIndustryLevel1())) {
                            if (!industryLevelMap.containsKey(upload.getIndustryLevel1())) {

                                importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，行业种类[" + upload.getIndustryLevel1() + "]在系统中不存在");
//                                stringList
//                                        .add("纳税主体基本信息页第" + (b + 2) + "行，行业种类[" + upload.getIndustryLevel1() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (!StringUtils.isBlank(upload.getIndustryLevel1())) {
                                    String level1Code = upload.getIndustryLevel1().substring(0, upload.getIndustryLevel1().indexOf("丨"));
                                    if (!level1Code.equals(industryLevelMap.get(upload.getIndustryLevel2()))) {

                                        importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，行业大类[" + upload.getIndustryLevel2() + "]不属于行业种类["
                                                + upload.getIndustryLevel1() + "]");
//                                        stringList.add("纳税主体基本信息页第" + (b + 2) + "行，行业大类[" + upload.getIndustryLevel2() + "]不属于行业种类["
//                                                + upload.getIndustryLevel1() + "]");
                                        errorFlag = true;
                                    }
                                }
                            }
                        }

                        if (!StringUtils.isBlank(upload.getIndustryLevel2())) {
                            if (!industryLevelMap.containsKey(upload.getIndustryLevel2())) {
                                importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，行业大类[" + upload.getIndustryLevel2() + "]在系统中不存在");
//                                stringList
//                                        .add("纳税主体基本信息页第" + (b + 2) + "行，行业大类[" + upload.getIndustryLevel2() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (!StringUtils.isBlank(upload.getIndustryLevel2())) {
                                    String level2Code = upload.getIndustryLevel2().substring(0, upload.getIndustryLevel2().indexOf("丨"));
                                    if (!level2Code.equals(industryLevelMap.get(upload.getIndustryLevel3()))) {

                                        importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，行业小类[" + upload.getIndustryLevel3() + "]不属于行业大类["
                                               + upload.getIndustryLevel2() + "]");
//                                        stringList.add("纳税主体基本信息页第" + (b + 2) + "行，行业小类[" + upload.getIndustryLevel3() + "]不属于行业大类["
//                                                + upload.getIndustryLevel2() + "]");
                                        errorFlag = true;
                                    }
                                }
                            }
                        }

                        if (!StringUtils.isBlank(upload.getIndustryLevel3())) {
                            if (!industryLevelMap.containsKey(upload.getIndustryLevel3())) {
                                importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，行业小类[" + upload.getIndustryLevel3() + "]在系统中不存在");
//                                stringList
//                                        .add("纳税主体基本信息页第" + (b + 2) + "行，行业小类[" + upload.getIndustryLevel3() + "]在系统中不存在");
                                errorFlag = true;
                            }
                        }

                        BaseTaxPayerDTO payer = new BaseTaxPayerDTO();
                        upload.copyTo(payer);
//                        payer.setEnable(1);
                        //查询注册县级code
                        if (!StringUtils.isBlank(payer.getRegistrationContactArea())) {
                            List<RegionCodeDTO> areaList = mapCode.get(payer.getRegistrationContactArea());
                            String areaCode = "";
                            for (RegionCodeDTO area : areaList) {
                                String parentCode = area.getParentCode();
                                List<RegionCodeDTO> cityList = mapCode.get(payer.getRegistrationContactCity());
                                for (RegionCodeDTO regionCodeDTO : cityList) {
                                    if (regionCodeDTO.getRegionCodeId().equals(parentCode)) {
                                        areaCode = area.getRegionCodeId();
                                        break;
                                    }
                                }
                                if (!StringUtils.isBlank(areaCode)) {
                                    break;
                                }
                            }
                            payer.setRegistrationContactAreaCode(areaCode);
                        }
                        List<BaseTaxPayerDTO> list = new ArrayList<>();
                        if (dupPayersMap.get(payer.getTaxPayerCode()) == null) {
                            list.add(payer);
                            dupPayersMap.put(payer.getTaxPayerCode(), payer.getBase_tax_payername());
                            payersMap.put(payer.getBase_tax_payername(), list);
                        } else {
                            importMsg.appendErrorMsg("纳税主体基本信息页第" + (b + 2) + "行，统一社会信用代码[" + upload.getTaxPayerCode() + "]重复");
//                            stringList.add("纳税主体基本信息页第" + (b + 2) + "行，统一社会信用代码[" + upload.getTaxPayerCode() + "]重复");
                            errorFlag = true;

                            // list = payersMap.get(payer.getBase_tax_payername());
                            // list.add(payer);
                            // payersMap.put(payer.getBase_tax_payername(), list);
                        }
                        // 税务人员信息
                    } else if (a == 1) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("税务人员信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
//                                    stringList.add("税务人员信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseTaxInfStaffDTO staff = new BaseTaxInfStaffDTO();
                        upload.copyTo(staff);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("STAFF_")) {
                                staff.set(mapKey.toUpperCase().replaceFirst("STAFF_", ""), entry.getValue());
                            }
                            if (mapKey.toUpperCase().startsWith("STAFF")) {
                                staff.set(mapKey.toUpperCase().replaceFirst("STAFF", ""), entry.getValue());
                            }
                        }
                        if (!StringUtils.isBlank(upload.getStaffBaseTaxPayerName())) {
                            if (payersMap.get(upload.getStaffBaseTaxPayerName()) == null && mapAllPayer.get(upload.getStaffBaseTaxPayerName()) == null) {
                                importMsg.appendErrorMsg(
                                       "税务人员信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getStaffBaseTaxPayerName() + "]在系统中不存在");
//                                stringList.add(
//                                        "税务人员信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getStaffBaseTaxPayerName() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupStaffsMap.get(upload.getStaffBaseTaxPayerName() + "_" + upload.getPostName() + "_" + upload.getName()) == null) {
                                    dupStaffsMap.put(upload.getStaffBaseTaxPayerName() + "_" + upload.getPostName() + "_" + upload.getName(), upload.getStaffBaseTaxPayerName());
                                    staff.set("TaxPayer", upload.getStaffBaseTaxPayerName());
                                    staffs.add(staff);
                                } else {
                                    importMsg.appendErrorMsg("税务人员信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getStaffBaseTaxPayerName() + "],职务名称["
                                            + upload.getPostName() + "],姓名[" + upload.getName() + "]记录重复");
//                                    stringList.add("税务人员信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getStaffBaseTaxPayerName() + "],职务名称["
//                                            + upload.getPostName() + "],姓名[" + upload.getName() + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }
                        // 增值税相关信息
                    } else if (a == 2) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("增值税相关信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseTaxPayerDTO payer = new BaseTaxPayerDTO();

//                        if (!StringUtils.isEmpty((upload.getExtOffsetRate())) {
//                            if (!org.apache.commons.lang.StringUtils.isNumeric(upload.getExtOffsetRate())) {
//                                stringList.add("增值税相关信息页第" + (b + 2) + "行，加计抵减税率[" + upload.getExtOffsetRate() + "]必须为整数");
//                                errorFlag = true;
//                            }
//                        }

                        upload.copyTo(payer);
                        payer.setBase_tax_payername(upload.getVatTaxPayername());
                        List<BaseTaxPayerDTO> list = new ArrayList<>();
                        if (!StringUtils.isBlank(payer.getBase_tax_payername())) {
                            if (dupPayersMap.get(payer.getBase_tax_payername()) == null) {
                                list.add(payer);
                                dupPayersMap.put(payer.getBase_tax_payername(), payer.getBase_tax_payername());
                                if (payersMap.get(payer.getBase_tax_payername()) == null && mapAllPayer.get(payer.getBase_tax_payername()) == null) {
                                    importMsg.appendErrorMsg(
                                            "增值税相关信息页第" + (b + 2) + "行，纳税主体名称[" + payer.getBase_tax_payername() + "]在系统中不存在");
                                    errorFlag = true;
                                    // payersMap.put(payer.getBase_tax_payername(), list);
                                } else {
                                    if (!payersMap.isEmpty()) {
                                        list = payersMap.get(payer.getBase_tax_payername());
                                    }
                                    list.add(payer);
                                    payersMap.put(payer.getBase_tax_payername(), list);
                                }
                            } else {
                                importMsg.appendErrorMsg("增值税相关信息页第" + (b + 2) + "行，纳税主体名称[" + payer.getBase_tax_payername() + "]重复");
                                errorFlag = true;
                            }
                        }
                        // 银行账户基础信息
                    } else if (a == 3) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName()))) {
                                    importMsg.appendErrorMsg("银行账户基础信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseBankAccountDTO bankaccount = new BaseBankAccountDTO();
                        upload.copyTo(bankaccount);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("ACCOUNT_")) {
                                bankaccount.set(mapKey.toUpperCase().replaceFirst("ACCOUNT_", ""), entry.getValue());
                            }

                            if (mapKey.toUpperCase().startsWith("ACCOUNT")) {
                                bankaccount.set(mapKey.toUpperCase().replaceFirst("ACCOUNT", ""), entry.getValue());
                            }
                        }

                        if (!StringUtils.isBlank(upload.getBank_payer_name())) {
                            if (payersMap.get(upload.getBank_payer_name()) == null && mapAllPayer.get(upload.getBank_payer_name()) == null) {
                                importMsg.appendErrorMsg(
                                        "银行账户基础信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getBank_payer_name() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupBankAccountMap.get(upload.getBank_payer_name() + "_" + upload.getBankAccountNum()) == null) {
                                    dupBankAccountMap.put(upload.getBank_payer_name() + "_" + upload.getBankAccountNum(), upload.getBank_payer_name());
                                    bankaccount.set("TaxPayer", upload.getBank_payer_name());
                                } else {
                                    importMsg.appendErrorMsg("银行账户基础信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getBank_payer_name() + "],开户银行账号["
                                            + upload.getBankAccountNum() + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }
                        if (!StringUtils.isBlank(upload.getOrgName()) && mapAllBaseOrgMap.get(upload.getOrgName()) == null) {
                            importMsg.appendErrorMsg("银行账户基础信息页第" + (b + 2) + "行，组织名称[" + upload.getOrgName() + "]在系统中不存在");
                            errorFlag = true;
                        } else {
                            bankaccount.setOrgCode(mapAllBaseOrgMap.get(upload.getOrgName()));
                        }
                        bankAccounts.add(bankaccount);
                        // 所得税相关信息
                    } else if (a == 4) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseTaxPayerDTO payer = new BaseTaxPayerDTO();
                        upload.copyTo(payer);
                        payer.setBase_tax_payername(upload.getEitTaxPayername());
                        List<BaseTaxPayerDTO> list = new ArrayList<>();

                        if (!ObjectUtils.isEmpty(payer.getIsIncomeTaxCollective()) && payer.getIsIncomeTaxCollective() == 1
                                && ObjectUtils.isEmpty(payer.getCollectiveType())) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当汇总缴纳企业为是时，汇总纳税机构类型必填");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(payer.getListedCompany()) && !StaticDict.ListedCompany.ITEM_30.getValue().equals(payer.getListedCompany())) {
                            if (StringUtils.isBlank(payer.getListedExchange()) || StringUtils.isBlank(payer.getListedSharesCode())) {
                                importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当上市公司不为否时，上市股票代码和上市交易所必填");
                                errorFlag = true;
                            }
                        }
                        if (!ObjectUtils.isEmpty(payer.getIsCollective()) && payer.getIsCollective() == 1 && StringUtils.isBlank(payer.getAccRuleType())) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当是否汇算清缴单位为是时，适用的会计准则或会计制度必填");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(payer.getAccRuleType()) && StaticDict.AcctgPolicy.ITEM_10.getValue().equals(payer.getAccRuleType())
                                && StringUtils.isBlank(payer.getAppGeneralFinereport())) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当适用会计准则为“企业会计准则（一般企业）时，采用财务报表格式必填");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(payer.getIsTechEntity()) && StaticDict.YesNo.ITEM_1.getValue().equals(payer.getIsTechEntity())) {
                            if (StringUtils.isBlank(payer.getSciNo1()) || ObjectUtils.isEmpty(payer.getSciDate1())) {
                                importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当科技型中小企业选择为是时, 入库编号1和入库时间1必填");
                                errorFlag = true;
                            }
                        }
                        if (!ObjectUtils.isEmpty(upload.getSciDate1()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getSciDate1())) == null) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，入库时间1需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }
                        if (!ObjectUtils.isEmpty(upload.getSciDate2()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getSciDate2())) == null) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，入库时间2需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(payer.getHnTechEntity()) && StaticDict.YesNo.ITEM_1.getValue().equals(payer.getHnTechEntity())) {
                            if (ObjectUtils.isEmpty(payer.getHntechDate1())) {
                                importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当高新技术企业选择为是时, 发证时间1必填");
                                errorFlag = true;
                            }
                            if (StringUtils.isBlank(payer.getHntechNo1())) {
                                importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，当高新技术企业选择为是时, 证书编号1必填");
                                errorFlag = true;
                            }
                        }
                        if (!ObjectUtils.isEmpty(upload.getHntechDate1()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getHntechDate1())) == null) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，发证时间1需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }
                        if (!ObjectUtils.isEmpty(upload.getHntechDate2()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getHntechDate2())) == null) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，发证时间2需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(payer.getBase_tax_payername())) {
                            if (dupPayersMap.get(payer.getBase_tax_payername()) == null) {
                                list.add(payer);
                                dupPayersMap.put(payer.getBase_tax_payername(), payer.getBase_tax_payername());
                                if (payersMap.get(payer.getBase_tax_payername()) == null && mapAllPayer.get(payer.getBase_tax_payername()) == null) {
                                    importMsg.appendErrorMsg(
                                            "所得税相关信息页第" + (b + 2) + "行，纳税主体名称[" + payer.getBase_tax_payername() + "]在系统中不存在");
                                    errorFlag = true;
                                    // payersMap.put(payer.getBase_tax_payername(), list);
                                } else {
                                    if (!payersMap.isEmpty()) {
                                        list = payersMap.get(payer.getBase_tax_payername());
                                    }
                                    list.add(payer);
                                    payersMap.put(payer.getBase_tax_payername(), list);
                                }
                            } else {
                                importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，纳税主体名称[" + payer.getBase_tax_payername() + "]重复");
                                errorFlag = true;
                            }
                        }

                        if (!StringUtils.isBlank(payer.getEnterpriseFinalHoldCountry()) && mapCode.get(payer.getEnterpriseFinalHoldCountry()) == null) {
                            importMsg.appendErrorMsg("所得税相关信息页第" + (b + 2) + "行，企业集团最终控股企业所在国家（地区）[" + payer.getEnterpriseFinalHoldCountry()
                                    + "]在系统中不存在");
                            errorFlag = true;
                        }
                        // 企业内部部门信息
                    } else if (a == 5) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("企业内部部门信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        EnterpriseDepartmentInfDTO department = new EnterpriseDepartmentInfDTO();
                        upload.copyTo(department);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("INF_")) {
                                department.set(mapKey.toUpperCase().replaceFirst("INF_", ""), entry.getValue());
                            }

                            if (mapKey.toUpperCase().startsWith("INF")) {
                                department.set(mapKey.toUpperCase().replaceFirst("INF", ""), entry.getValue());
                            }
                        }

                        if (!StringUtils.isBlank(upload.getInfBaseTaxPayerName())) {
                            if (payersMap.get(upload.getInfBaseTaxPayerName()) == null && mapAllPayer.get(upload.getInfBaseTaxPayerName()) == null) {
                                importMsg.appendErrorMsg(
                                        "企业内部部门信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getInfBaseTaxPayerName() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupEnterpriseDeptMap.get(upload.getInfBaseTaxPayerName() + "_" + upload.getDepartmentName()) == null) {
                                    dupEnterpriseDeptMap.put(upload.getInfBaseTaxPayerName() + "_" + upload.getDepartmentName(), upload.getInfBaseTaxPayerName());
                                    department.set("TaxPayer", upload.getInfBaseTaxPayerName());
                                    departments.add(department);
                                } else {
                                    importMsg.appendErrorMsg("企业内部部门信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getInfBaseTaxPayerName() + "],部门名称["
                                            + upload.getDepartmentName() + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }
                        // 企业高级管理人员信息
                    } else if (a == 6) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("企业高级管理人员信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        EnterpriseSeniorManInfDTO senior = new EnterpriseSeniorManInfDTO();
                        upload.copyTo(senior);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("MANINF_")) {
                                senior.set(mapKey.toUpperCase().replaceFirst("MANINF_", ""), entry.getValue());
                            }

                            if (mapKey.toUpperCase().startsWith("MANINF")) {
                                senior.set(mapKey.toUpperCase().replaceFirst("MANINF", ""), entry.getValue());
                            }
                        }
                        senior.setCountry(upload.getCountry());
                        if (!ObjectUtils.isEmpty(upload.getWorkStart()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getWorkStart())) == null) {
                            importMsg.appendErrorMsg("企业高级管理人员信息页第" + (b + 2) + "行，任职起始日期需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getWorkEnd()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getWorkEnd())) == null) {
                            importMsg.appendErrorMsg("企业高级管理人员信息页第" + (b + 2) + "行，任职截止日期需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getWorkStart()) && !ObjectUtils.isEmpty(upload.getWorkEnd())) {
                            if (upload.getWorkEnd().before(upload.getWorkStart())) {
                                importMsg.appendErrorMsg("企业高级管理人员信息页第" + (b + 2) + "行，任职截止日期不能早于任职起始日期");
                                errorFlag = true;
                            }
                        }

                        if (!StringUtils.isBlank(upload.getManinfBaseTaxPayerName())) {
                            if (payersMap.get(upload.getManinfBaseTaxPayerName()) == null && mapAllPayer.get(upload.getManinfBaseTaxPayerName()) == null) {
                                importMsg.appendErrorMsg("企业高级管理人员信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getManinfBaseTaxPayerName() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupEnterpriseSeniorMap.get(upload.getManinfBaseTaxPayerName() + "_" + upload.getManinfPostName() + "_" + upload.getManinfName()) == null) {
                                    dupEnterpriseSeniorMap.put(upload.getManinfBaseTaxPayerName() + "_" + upload.getManinfPostName() + "_" + upload.getManinfName(),
                                            upload.getManinfBaseTaxPayerName());
                                    senior.set("TaxPayer", upload.getManinfBaseTaxPayerName());
                                    seniors.add(senior);
                                } else {
                                    importMsg.appendErrorMsg("企业高级管理人员信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getManinfBaseTaxPayerName() + "],职务名称["
                                            + upload.getManinfPostName() + "],姓名[" + upload.getManinfName() + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }
                        // 股东信息台账
                    } else if (a == 7) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("股东信息台账页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseLegalSharehDTO shareh = new BaseLegalSharehDTO();
                        upload.copyTo(shareh);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("SHAREH_")) {
                                shareh.set(mapKey.toUpperCase().replaceFirst("SHAREH_", ""), entry.getValue());
                            }

                            if (mapKey.toUpperCase().startsWith("SHAREH")) {
                                shareh.set(mapKey.toUpperCase().replaceFirst("SHAREH", ""), entry.getValue());
                            }
                        }
                        shareh.setEnable_start_date(upload.getSharehEnableStartDate());
                        if (!ObjectUtils.isEmpty(upload.getSharehEnableStartDate())
                                && DateUtil.parseSimpleStringDate(formatter.format(upload.getSharehEnableStartDate())) == null) {
                            importMsg.appendErrorMsg("股东信息台账页第" + (b + 2) + "行，持股期始需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getSharehDeactivateDate())
                                && DateUtil.parseSimpleStringDate(formatter.format(upload.getSharehDeactivateDate())) == null) {
                            importMsg.appendErrorMsg("股东信息台账页第" + (b + 2) + "行，持股期止需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getSharehEnableStartDate()) && !ObjectUtils.isEmpty(upload.getSharehDeactivateDate())) {
                            if (upload.getSharehDeactivateDate().before(upload.getSharehEnableStartDate())) {
                                importMsg.appendErrorMsg("股东信息台账页第" + (b + 2) + "行，持股期止不能早于持股期始");
                                errorFlag = true;
                            }
                        }

                        if (!StringUtils.isBlank(upload.getSharehBaseTaxPayername())) {
                            if (payersMap.get(upload.getSharehBaseTaxPayername()) == null && mapAllPayer.get(upload.getSharehBaseTaxPayername()) == null) {
                                importMsg.appendErrorMsg(
                                        "股东信息台账页第" + (b + 2) + "行，纳税主体名称[" + upload.getSharehBaseTaxPayername() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupLegalShareMap.get(upload.getSharehBaseTaxPayername() + "_" + upload.getShareholderName() + "_" + upload.getLicenseNo()) == null) {
                                    dupLegalShareMap.put(upload.getSharehBaseTaxPayername() + "_" + upload.getShareholderName() + "_" + upload.getLicenseNo(),
                                            upload.getShareholderName());
                                    shareh.set("TaxPayer", upload.getSharehBaseTaxPayername());
                                    sharehs.add(shareh);
                                } else {
                                    importMsg.appendErrorMsg("股东信息台账页第" + (b + 2) + "行，纳税主体名称[" + upload.getSharehBaseTaxPayername() + "],股东名称["
                                            + upload.getShareholderName() + "],股东证件号码[" + upload.getLicenseNo() + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }
                        // 税（费）种台账
                    } else if (a == 8) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseTaxPayerCatDTO cat = new BaseTaxPayerCatDTO();
                        upload.copyTo(cat);
                        cat.setAttribute3(upload.getOffset());
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("CAT_")) {
                                cat.set(mapKey.toUpperCase().replaceFirst("CAT_", ""), entry.getValue());
                            }

                            if (mapKey.toUpperCase().startsWith("CAT")) {
                                cat.set(mapKey.toUpperCase().replaceFirst("CAT", ""), entry.getValue());
                            }
                        }

                        String typeAndName = DataObject.getStringValue(cat.getTaxType(), "") + "-" + DataObject.getStringValue(cat.getTaxCatName(), null);
                        Timestamp srcStartDate = new Timestamp(System.currentTimeMillis());
                        Timestamp srcEndDate = new Timestamp(System.currentTimeMillis());
                        if (!StringUtils.isBlank(typeAndName) && mapBaseTaxCat.get(typeAndName) == null) {
                            importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，税目名称[" + upload.getTaxCatName() + "]在税目规则中不存在");
                            errorFlag = true;
                        } else {
                            srcStartDate = mapBaseTaxCat.get(typeAndName).getStartDate();
                            srcEndDate = mapBaseTaxCat.get(typeAndName).getDeactivateDate();
                            if (upload.getCatStartDate() != null) {
                                if (upload.getCatStartDate().before(srcStartDate)) {
                                    importMsg.appendErrorMsg(
                                            "税（费）种台账页第" + (b + 2) + "行，税目名称[" + upload.getTaxCatName() + "]有效期内，在税目规则中不存在");
                                    errorFlag = true;
                                }
                            }

                            if (srcEndDate != null && !ObjectUtils.isEmpty(upload.getCatDeactivateDate())) {
                                if (upload.getCatDeactivateDate().after(srcEndDate)) {
                                    importMsg.appendErrorMsg(
                                            "税（费）种台账页第" + (b + 2) + "行，税目名称[" + upload.getTaxCatName() + "]有效期内，在税目规则中不存在");
                                    errorFlag = true;
                                }
                            }
                        }

                        if (!StringUtils.isBlank(upload.getCatBaseTaxPayername())) {
                            if (payersMap.get(upload.getCatBaseTaxPayername()) == null && mapAllPayer.get(upload.getCatBaseTaxPayername()) == null) {
                                importMsg.appendErrorMsg(
                                        "税（费）种台账页第" + (b + 2) + "行，纳税主体名称[" + upload.getCatBaseTaxPayername() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupCatMap.get(upload.getCatBaseTaxPayername() + "_" + upload.getTaxType() + "_" + upload.getTaxCatName() + "_" + upload.getCatStartDate() + "_"
                                        + upload.getCatDeactivateDate()) == null) {
                                    dupCatMap.put(upload.getCatBaseTaxPayername() + "_" + upload.getTaxType() + "_" + upload.getTaxCatName() + "_" + upload.getCatStartDate() + "_"
                                            + upload.getCatDeactivateDate(), upload.getTaxCatName());
                                    String taxSource = upload.getTaxSource();
                                    if (!StringUtils.isBlank(upload.getTaxType()) && !StringUtils.isBlank(upload.getTaxCatName())
                                            && mapBaseTaxCat.get(typeAndName) != null) {
                                        cat.setBaseTaxPayerCat(mapBaseTaxCat.get(typeAndName).getBaseTaxCatId());
                                        cat.setTaxRate(mapBaseTaxCat.get(typeAndName).getTaxRate());
                                    }
                                    try {
                                        taxSource = taxSource == null ? null : this.getSystemRuntime().getCodeListRuntime(StaticDict.TaxSource.class.getSimpleName()).getPSCodeItem(taxSource, true).getValue();
                                    } catch (Exception ex) {
                                        importMsg.appendErrorMsg("taxSource的值不符合代码表规则");
                                        errorFlag = true;
                                    }
                                    cat.setTaxSource(taxSource);
                                    cat.setAttribute(upload.getAveWage());
                                    cat.setAttribute2(upload.getCounts());
                                    cat.set("TaxPayer", upload.getCatBaseTaxPayername());
                                    cats.add(cat);
                                } else {
                                    importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，纳税主体名称[" + upload.getCatBaseTaxPayername() + "]，税种["
                                            + upload.getTaxType() + "]，税目名称[" + upload.getTaxCatName() + "]，有效期起[" + upload.getCatStartDate() + "]，有效期止[ "
                                            + upload.getCatDeactivateDate() + "]记录重复");
                                    errorFlag = true;
                                }
                                String catKey = upload.getCatBaseTaxPayername() + "_" + upload.getTaxType() + "_" + upload.getTaxCatName();
                                if (taxPayerCatinSheetMap.get(catKey) == null) {
                                    List<BaseTaxPayerUploadDTO> catList = new ArrayList<>();
                                    catList.add(upload);
                                    taxPayerCatinSheetMap.put(catKey, catList);
                                }else {
                                    taxPayerCatinSheetMap.get(catKey).add(upload);
                                }
                            }
                        }

                        if (!StringUtils.isBlank(upload.getTaxMethod()) && StaticDict.LevyMethod.DEEMED_BASIS.getValue().equals(upload.getTaxMethod())) {
                            if (upload.getProfitRate() ==null) {
                                importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，当征收方式选择为核定征收时，核定征收率必填，录入格式为1.2/0.8（120%比例或80%）");
                                errorFlag = true;
                            }
                        }
                        if ("水利建设基金".equals(upload.getTaxType())) {
                            if (!(StaticDict.TaxSource.VAT_SALES_REVENUE.getValue().equals(upload.getTaxSource()) || StaticDict.TaxSource.ACTUAL_VAT.getValue().equals(upload.getTaxSource()) || StaticDict.TaxSource.SALES_REVENUE.getValue().equals(upload.getTaxSource()) || StaticDict.TaxSource.LAST_INCOME.getValue().equals(upload.getTaxSource()))) {
                                importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，税种为水利建设基金时，计税依据选择销售收入（台账）、销售收入（增值税申报表）、增值税/消费税税额、上年营业收入");
                                errorFlag = true;
                            }
                        } else if ("工会经费".equals(upload.getTaxType())) {
                            if (!(StaticDict.TaxSource.TOTAL_WAGES.getValue().equals(upload.getTaxSource()) || StaticDict.TaxSource.AVERAGE_WAGES.getValue().equals(upload.getTaxSource()))) {
                                importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，税种为工会经费时，计税依据选择工资总额、月平均工资");
                                errorFlag = true;
                            }
                        } else if (!StringUtils.isBlank(upload.getTaxSource())) {
                            importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，计税依据[" + upload.getTaxSource() + "]无需填写");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(upload.getTaxMethod()) && StaticDict.TaxSource.AVERAGE_WAGES.getValue().equals(upload.getTaxSource())) {
                            if (StringUtils.isBlank(upload.getAttribute1())) {
                                importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，当计税依据选择为月平均工资时，月平均工资和人数需要维护");
                                errorFlag = true;
                            }
                        }

                        if (!ObjectUtils.isEmpty(upload.getCatStartDate()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getCatStartDate())) == null) {
                            importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，有效期起需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getCatDeactivateDate()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getCatDeactivateDate())) == null) {
                            importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，有效期止需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }


                        if (!ObjectUtils.isEmpty(upload.getCatDeactivateDate()) && !ObjectUtils.isEmpty(upload.getCatStartDate())) {
                            if (upload.getCatDeactivateDate().before(upload.getCatStartDate())) {
                                importMsg.appendErrorMsg("税（费）种台账页第" + (b + 2) + "行，有效期止不能早于有效期起");
                                errorFlag = true;
                            }
                        }

                        // 研发加计信息
                    } else if (a == 9) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("研发加计信息页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseTaxPayerDetDTO det = new BaseTaxPayerDetDTO();
                        upload.copyTo(det);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("DET_")) {
                                det.set(mapKey.toUpperCase().replaceFirst("DET_", ""), entry.getValue());
                            }

                            if (mapKey.toUpperCase().startsWith("DET")) {
                                det.set(mapKey.toUpperCase().replaceFirst("DET", ""), entry.getValue());
                            }
                        }
                        if (!ObjectUtils.isEmpty(upload.getYear()) && upload.getYear().toString().length() != 4) {
                            importMsg.appendErrorMsg("研发加计信息页第" + (b + 2) + "行，研发加计年度需为YYYY格式");
                            errorFlag = true;
                        }
                        if (!StringUtils.isBlank(upload.getDetBaseTaxPayername())) {
                            if (payersMap.get(upload.getDetBaseTaxPayername()) == null && mapAllPayer.get(upload.getDetBaseTaxPayername()) == null) {
                                importMsg.appendErrorMsg(
                                        "研发加计信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getDetBaseTaxPayername() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupDetMap.get(upload.getDetBaseTaxPayername() + "_" + upload.getYear()) == null) {
                                    dupDetMap.put(upload.getDetBaseTaxPayername() + "_" + upload.getYear(), upload.getDetBaseTaxPayername());
                                    det.set("TaxPayer", upload.getDetBaseTaxPayername());
                                    dets.add(det);
                                } else {
                                    importMsg.appendErrorMsg("研发加计信息页第" + (b + 2) + "行，纳税主体名称[" + upload.getDetBaseTaxPayername() + "],年度["
                                            + upload.getYear() + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }
                        // 减免税台账
                    } else if (a == 10) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BaseTaxPayerReliefDTO relief = new BaseTaxPayerReliefDTO();
                        upload.copyTo(relief);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("RELIEF_")) {
                                relief.set(mapKey.toUpperCase().replaceFirst("RELIEF_", ""), entry.getValue());
                            }
                            if (mapKey.toUpperCase().startsWith("RELIEF")) {
                                relief.set(mapKey.toUpperCase().replaceFirst("RELIEF", ""), entry.getValue());
                            }
                        }

                        String codeAndName = DataObject.getStringValue(relief.getReliefCode(), "") + "-" + DataObject.getStringValue(relief.getBaseTaxReliefName(), "");
                        Timestamp srcStartDate = new Timestamp(System.currentTimeMillis());
                        Timestamp srcEndDate = new Timestamp(System.currentTimeMillis());
                        if (!StringUtils.isBlank(codeAndName) && mapBaseTaxRelief.get(codeAndName) == null) {
                            importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，减免性质代码[" + upload.getReliefCode() + "]，减免税项目名称["
                                    + upload.getBaseTaxReliefname() + "]在减免税规则中不存在");
                            errorFlag = true;
                        } else {
                            srcStartDate = mapBaseTaxRelief.get(codeAndName).getValidDateSta();
                            srcEndDate = mapBaseTaxRelief.get(codeAndName).getValidDateEnd();
                            if (upload.getValidDateSta() != null) {
                                if (upload.getValidDateSta().before(srcStartDate)) {
                                    importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，减免性质代码[" + upload.getReliefCode() + "]，减免税项目名称["
                                            + upload.getBaseTaxReliefname() + "]有效期内，在减免税规则中不存在");
                                    errorFlag = true;
                                }
                            }
                            if (srcEndDate != null) {
                                if (upload.getValidDateEnd().after(srcEndDate)) {
                                    importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，减免性质代码[" + upload.getReliefCode() + "]，减免税项目名称["
                                            + upload.getBaseTaxReliefname() + "]有效期内，在减免税规则中不存在");
                                    errorFlag = true;
                                }
                            }
                        }

                        if (!StringUtils.isBlank(upload.getReliefBaseTaxPayername())) {
                            if (payersMap.get(upload.getReliefBaseTaxPayername()) == null && mapAllPayer.get(upload.getReliefBaseTaxPayername()) == null) {
                                importMsg.appendErrorMsg(
                                        "减免税台账页第" + (b + 2) + "行，纳税主体名称[" + upload.getReliefBaseTaxPayername() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupReliefMap.get(upload.getReliefBaseTaxPayername() + "_" + upload.getReliefCode() + "_" + upload.getBaseTaxReliefname() + "_"
                                        + upload.getValidDateSta() + "_" + upload.getValidDateEnd()) == null) {
                                    dupReliefMap.put(upload.getReliefBaseTaxPayername() + "_" + upload.getReliefCode() + "_" + upload.getBaseTaxReliefname() + "_"
                                            + upload.getValidDateSta() + "_" + upload.getValidDateEnd(), upload.getReliefBaseTaxPayername());
                                    if (!StringUtils.isBlank(upload.getReliefCode()) && !StringUtils.isBlank(upload.getBaseTaxReliefname())
                                            && mapBaseTaxRelief.get(codeAndName) != null) {
                                        relief.setBaseTaxPayerReliefId(mapBaseTaxRelief.get(codeAndName).getBaseTaxReliefId());
                                        relief.setIsFilingNeed(mapBaseTaxRelief.get(codeAndName).getIsFilingNeed());
                                        relief.setTaxType(mapBaseTaxRelief.get(codeAndName).getTaxType());
                                    }
                                    if (StaticDict.TaxReliefCharType.TAXFREE.getValue().equals(upload.getCharType())) {
                                        relief.setRelief_radio(BigDecimal.valueOf(100.00));
                                    }
                                    relief.set("TaxPayer", upload.getReliefBaseTaxPayername());
                                    reliefs.add(relief);

                                } else {
                                    importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，纳税主体名称[" + upload.getReliefBaseTaxPayername() + "]，减免性质代码["
                                            + upload.getReliefCode() + "]，减免税项目名称[" + upload.getBaseTaxReliefname() + "]，有效期起[" + formatter.format(upload.getValidDateSta())
                                            + "]，有效期止[" + formatter.format(upload.getValidDateEnd()) + "]记录重复");
                                    errorFlag = true;
                                }
                            }
                        }

                        if (!ObjectUtils.isEmpty(upload.getValidDateSta()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getValidDateSta())) == null) {
                            importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，有效期起需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getValidDateEnd()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getValidDateEnd())) == null) {
                            importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，有效期止需为YYYY-MM-DD格式");
                            errorFlag = true;
                        }

                        if (!ObjectUtils.isEmpty(upload.getValidDateSta()) && !ObjectUtils.isEmpty(upload.getValidDateEnd())) {
                            if (upload.getValidDateEnd().before(upload.getValidDateSta())) {
                                importMsg.appendErrorMsg("减免税台账页第" + (b + 2) + "行，有效期止不能早于有效期起");
                                errorFlag = true;
                            }
                        }

                        if (!ObjectUtils.isEmpty(upload.getValidDateSta()) && !ObjectUtils.isEmpty(upload.getValidDateEnd())) {
                            reliefStartDateinSheetList.add(formatter.format(upload.getValidDateSta()));
                            reliefEndDateinSheetList.add(formatter.format(upload.getValidDateEnd()));
                        }

                        // 纳税信用等级
                    } else if (a == 11) {
                        Map<String, IPSDEField> mapitem = mapMust.get(a + "");
                        if (mapitem != null) {
                            for (Map.Entry<String, IPSDEField> entry : mapitem.entrySet()) {
                                IPSDEField idef = entry.getValue();
                                if (ObjectUtils.isEmpty(upload.get(idef.getName().replace("_","")))) {
                                    importMsg.appendErrorMsg("纳税信用等级页第" + (b + 2) + "行，" + entry.getKey() + "不能为空");
                                    errorFlag = true;
                                    // break;
                                }
                            }
                        }
                        BasePayerCreditDTO credit = new BasePayerCreditDTO();
                        upload.copyTo(credit);
                        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                            String mapKey = entry.getKey();
                            if (mapKey.toUpperCase().startsWith("CREDIT_")) {
                                credit.set(mapKey.toUpperCase().replaceFirst("CREDIT_", ""), entry.getValue());
                            }
                            if (mapKey.toUpperCase().startsWith("CREDIT")) {
                                credit.set(mapKey.toUpperCase().replaceFirst("CREDIT", ""), entry.getValue());
                            }
                        }

                        if (!StringUtils.isBlank(upload.getCreditBaseTaxPayername())) {
                            if (payersMap.get(upload.getCreditBaseTaxPayername()) == null && mapAllPayer.get(upload.getCreditBaseTaxPayername()) == null) {
                                importMsg.appendErrorMsg(
                                        "纳税信用等级页第" + (b + 2) + "行，纳税主体名称[" + upload.getCreditBaseTaxPayername() + "]在系统中不存在");
                                errorFlag = true;
                            } else {
                                if (dupCreditMap.get(upload.getCreditBaseTaxPayername() + "_" + upload.getCreditType() + "_" + upload.getCreditStartDate() + "_"
                                        + upload.getCreditEndDate()) == null) {
                                    dupCreditMap.put(
                                            upload.getCreditBaseTaxPayername() + "_" + upload.getCreditType() + "_" + upload.getCreditStartDate() + "_" + upload.getCreditEndDate(),
                                            upload.getCreditBaseTaxPayername());
                                    credit.set("TaxPayer", upload.getCreditBaseTaxPayername());

                                    credits.add(credit);
                                } else {
                                    importMsg.appendErrorMsg("纳税信用等级页第" + (b + 2) + "行，纳税主体名称[" + upload.getCreditBaseTaxPayername() + "]，信用等级类型["
                                            + this.getSystemRuntime().getCodeListRuntime(StaticDict.CreditType.class.getSimpleName()).getPSCodeItemByText(upload.getCreditType(), false) + "]，有效期起["
                                            + formatter.format(upload.getCreditStartDate()) + "]，有效期止[" + formatter.format(upload.getCreditEndDate()) + "]记录重复");
                                    errorFlag = true;
                                }
                            }

                            if (!ObjectUtils.isEmpty(upload.getCreditStartDate()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getCreditStartDate())) == null) {
                                importMsg.appendErrorMsg("纳税信用等级页第" + (b + 2) + "行，有效期起需为YYYY-MM-DD格式");
                                errorFlag = true;
                            }

                            if (!ObjectUtils.isEmpty(upload.getCreditEndDate()) && DateUtil.parseSimpleStringDate(formatter.format(upload.getCreditEndDate())) == null) {
                                importMsg.appendErrorMsg("纳税信用等级页第" + (b + 2) + "行，有效期止需为YYYY-MM-DD格式");
                                errorFlag = true;
                            }

                            if (!ObjectUtils.isEmpty(upload.getCreditStartDate()) && !ObjectUtils.isEmpty(upload.getCreditEndDate())) {
                                if (upload.getCreditEndDate().before(upload.getCreditStartDate())) {
                                    importMsg.appendErrorMsg("纳税信用等级页第" + (b + 2) + "行，有效期止不能早于有效期起");
                                    errorFlag = true;
                                }
                            }

                            if (!ObjectUtils.isEmpty(upload.getCreditStartDate()) && !ObjectUtils.isEmpty(upload.getCreditEndDate())) {
                                creditStartDateinSheetList.add(formatter.format(upload.getCreditStartDate()));
                                creditEndDateinSheetList.add(formatter.format(upload.getCreditEndDate()));
                            }
                        }
                    }
//                    if (!ObjectUtils.isEmpty(importMsg) && StringUtils.isNotBlank(importMsg.getErrorInfo())) {
                        importMsgList.add(importMsg);
//                    }
                }
//                if (!ObjectUtils.isEmpty(sheetDataMsg) && !CollectionUtils.isEmpty(sheetDataMsg.getImportMsgList())) {
//                    result.setError(true);
                    result.put(a, sheetDataMsg);
//                }

                if (errorFlag) {
                    result.setError(true);
                }

                ImportSheetData dataMap = (ImportSheetData) result.get(a);
                List<ImportMsg> errorImportList = new ArrayList<>();
                if (!ObjectUtils.isEmpty(dataMap)) {
                     errorImportList = dataMap.getImportMsgList();
                } else {
                    dataMap = new ImportSheetData();
                }
                String defaultDate = "2099-12-31";
                if (a == 8) {
                    int batch = 0;
                    for (Map.Entry<String, List<BaseTaxPayerUploadDTO>> entry : taxPayerCatinSheetMap.entrySet()) {
                        catStartDateinSheetList = new ArrayList<>();
                        catEndDateinSheetList = new ArrayList<>();
                        List<BaseTaxPayerCatDTO> catList = catDateMap.get(entry.getKey());
                        for(BaseTaxPayerUploadDTO upload : entry.getValue()) {
                            if (!ObjectUtils.isEmpty(upload.getCatDeactivateDate()) && !ObjectUtils.isEmpty(upload.getCatStartDate())) {
                                catStartDateinSheetList.add(formatter.format(upload.getCatStartDate()));
                                catEndDateinSheetList.add(formatter.format(upload.getCatDeactivateDate()));
                            }else {
                                if (!ObjectUtils.isEmpty(upload.getCatStartDate())) {
                                    catStartDateinSheetList.add(formatter.format(upload.getCatStartDate()));
                                }
                                catEndDateinSheetList.add(defaultDate);
                            }

                        }
                        if (catList == null) {
                            catList = new ArrayList<>();
                        }
                        for(BaseTaxPayerCatDTO payCat : catList) {
                            if (!ObjectUtils.isEmpty(payCat.getDeactivateDate()) && !ObjectUtils.isEmpty(payCat.getStartDate())) {
                                catStartDateinSheetList.add(formatter.format(payCat.getStartDate()));
                                catEndDateinSheetList.add(formatter.format(payCat.getDeactivateDate()));
                            }else {
                                catStartDateinSheetList.add(formatter.format(payCat.getStartDate()));
                                catEndDateinSheetList.add(defaultDate);
                            }
                        }
                        batch++;
                        ImportMsg importMsg = new ImportMsg();
                        if (!CollectionUtils.isEmpty(errorImportList)) {
                            for (ImportMsg error : errorImportList) {
                                if (error.getExcelIndex() == batch) {
                                    importMsg = error;
                                    break;
                                }
                            }
                        } else {
                            importMsg = new ImportMsg(batch-1, new EntityDTO(), sheetName);
                        }
                        errorFlag = hasCrossDate(a, batch, catStartDateinSheetList, catEndDateinSheetList, errorFlag, importMsg);
                        if (errorFlag) {
                            errorImportList.set(batch-1, importMsg);
                            dataMap.setImportMsgList(errorImportList);
                            dataMap.setSheetName(sheetName);
                            result.setError(errorFlag);
                            result.put(a,dataMap);
                        }
                    }

                }
                if (a == 10) {
                    int batch = 0;
                    for (Map.Entry<String, List<BaseTaxPayerUploadDTO>> entry : taxPayerReliefinSheetMap.entrySet()) {
                        reliefStartDateinSheetList = new ArrayList<>();
                        reliefEndDateinSheetList = new ArrayList<>();
                        List<BaseTaxPayerReliefDTO> reliefList = reliefDateMap.get(entry.getKey());
                        for(BaseTaxPayerUploadDTO upload : entry.getValue()) {
                            if (!ObjectUtils.isEmpty(upload.getCatDeactivateDate()) && !ObjectUtils.isEmpty(upload.getCatStartDate())) {
                                reliefStartDateinSheetList.add(formatter.format(upload.getCatStartDate()));
                                reliefEndDateinSheetList.add(formatter.format(upload.getCatDeactivateDate()));
                            }else {
                                reliefStartDateinSheetList.add(formatter.format(upload.getCatStartDate()));
                                reliefEndDateinSheetList.add(defaultDate);
                            }
                        }
                        for(BaseTaxPayerReliefDTO payRelief : reliefList) {
                            if (!ObjectUtils.isEmpty(payRelief.getValidDateEnd()) && !ObjectUtils.isEmpty(payRelief.getValidDateSta())) {
                                reliefStartDateinSheetList.add(formatter.format(payRelief.getValidDateSta()));
                                reliefEndDateinSheetList.add(formatter.format(payRelief.getValidDateEnd()));
                            }else {
                                reliefStartDateinSheetList.add(formatter.format(payRelief.getValidDateSta()));
                                reliefEndDateinSheetList.add(defaultDate);
                            }
                        }
                        batch++;
                        ImportMsg importMsg = new ImportMsg();
                        if (!CollectionUtils.isEmpty(errorImportList)) {
                            for (ImportMsg error : errorImportList) {
                                if (error.getExcelIndex() == batch) {
                                    importMsg = error;
                                    errorImportList.remove(error);
                                    break;
                                }
                            }
                        }else {
                            importMsg = new ImportMsg(batch-1, new EntityDTO(), sheetName);
                        }
                        errorFlag = hasCrossDate(a, batch, reliefStartDateinSheetList, reliefEndDateinSheetList, errorFlag, importMsg);
                        if (errorFlag) {
                            errorImportList.set(batch-1, importMsg);
                            dataMap.setImportMsgList(errorImportList);
                            dataMap.setSheetName(sheetName);
                            result.setError(errorFlag);
                            result.put(a,dataMap);
                        }
                    }
                }
                if (a == 11) {
                    int batch = 0;
                    for (Map.Entry<String, List<BaseTaxPayerUploadDTO>> entry : taxPayerCreditinSheetMap.entrySet()) {
                        creditStartDateinSheetList = new ArrayList<>();
                        creditEndDateinSheetList = new ArrayList<>();
                        List<BasePayerCreditDTO> creditList = creditDateMap.get(entry.getKey());
                        for(BaseTaxPayerUploadDTO upload : entry.getValue()) {
                            if (!ObjectUtils.isEmpty(upload.getCatDeactivateDate()) && !ObjectUtils.isEmpty(upload.getCatStartDate())) {
                                creditStartDateinSheetList.add(formatter.format(upload.getCatStartDate()));
                                creditEndDateinSheetList.add(formatter.format(upload.getCatDeactivateDate()));
                            }else {
                                creditStartDateinSheetList.add(formatter.format(upload.getCatStartDate()));
                                creditEndDateinSheetList.add(defaultDate);
                            }
                        }
                        for(BasePayerCreditDTO payCredit : creditList) {
                            if (!ObjectUtils.isEmpty(payCredit.getEndDate()) && !ObjectUtils.isEmpty(payCredit.getStartDate())) {
                                creditStartDateinSheetList.add(formatter.format(payCredit.getStartDate()));
                                creditEndDateinSheetList.add(formatter.format(payCredit.getEndDate()));
                            }else {
                                creditStartDateinSheetList.add(formatter.format(payCredit.getStartDate()));
                                creditEndDateinSheetList.add(defaultDate);
                            }
                        }
                        batch++;
                        ImportMsg importMsg = new ImportMsg();
                        if (!CollectionUtils.isEmpty(errorImportList)) {
                            for (ImportMsg error : errorImportList) {
                                if (error.getExcelIndex() == batch) {
                                    importMsg = error;
                                    errorImportList.remove(error);
                                    break;
                                }
                            }
                        } else {
                            importMsg = new ImportMsg(batch-1, new EntityDTO(), sheetName);
                        }
                        errorFlag = hasCrossDate(a, batch, creditStartDateinSheetList, creditEndDateinSheetList, errorFlag, importMsg);
                        if (errorFlag) {
                            errorImportList.set(batch-1, importMsg);
                            dataMap.setImportMsgList(errorImportList);
                            dataMap.setSheetName(sheetName);
                            result.setError(errorFlag);
                            result.put(a,dataMap);
                        }
                    }
                }
            }

            for (Map.Entry<String, List<BaseTaxPayerDTO>> entry : payersMap.entrySet()) {
                String key = entry.getKey();
                List<BaseTaxPayerDTO> list = entry.getValue();
                BaseTaxPayerDTO payer = new BaseTaxPayerDTO();
                for (BaseTaxPayerDTO e : list) {
                    e.copyTo(payer);
                    payer.setBase_tax_payername(payer.getBase_tax_payername().trim());
                }
                // List<Field> fieldList = BeanUtil.getAllFields(payer);

                if (mapPayerByCode.get(payer.getTaxPayerCode()) != null) {
//					for(Field field : fieldList) {
//						if(!field.getName().contains("VAT_")) {
//							BeanUtil.setField(payer, field.getName() + "DirtyFlag", true);
//						}
//					}
                    //判断是否纳税主体基本信息
                    if (!StringUtils.isBlank(payer.getTaxPayerCode())) {
                        for (String fieldName : BASE_TAX_PAYER_BASIC_Fields) {
                            BeanUtil.setField(payer, fieldName + "DirtyFlag", true);
                        }
                    }
                    //判断是否纳税主体增值税信息
                    if (!StringUtils.isBlank(payer.getTaxPayerType())) {
                        for (String fieldName : BASE_TAX_PAYER_VAT_Fields) {
                            BeanUtil.setField(payer, fieldName + "DirtyFlag", true);
                        }
                    }
                    //判断是否纳税主体企业所得税信息
                    if (!ObjectUtils.isEmpty(payer.getIsCollective())) {
                        for (String fieldName : BASE_TAX_PAYER_EIT_Fields) {
                            BeanUtil.setField(payer, fieldName + "DirtyFlag", true);
                        }
                    }
                    //如果sheet里没有纳税主体基本信息，taxpayercode就是为空
                    if (payer.getTaxPayerCode() != null) {
                        payer.setBase_tax_payerid(mapPayerByCode.get(payer.getTaxPayerCode()));
                    } else {
                        payer.setBase_tax_payerid(mapAllPayer.get(payer.getBase_tax_payername()));
                    }
                    if (!errorFlag) {
                        baseTaxPayerService.save(payer);
                    }
                } else {
                    mapAllPayer.put(key, payer.getTaxPayerCode());
                    mapPayerByCode.put(payer.getTaxPayerCode(), payer.getTaxPayerCode());
                    payer.setBase_tax_payerid(payer.getTaxPayerCode());
                    payers.add(payer);
                }
                // errorFlag = checkRegionCode(payer, mapCode, errorFlag);
            }
            if (!errorFlag && ObjectUtils.isEmpty(stringList)) {
                for (BaseTaxInfStaffDTO e : staffs) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBaseTaxInfStaffService.FIELD_INF_STAFF, taxPayerId);
                        baseTaxInfStaffService.remove(baseTaxInfStaffService.selectDefault(scDe).stream()
                                .map(BaseTaxInfStaffDTO::getBaseTaxInfStaffId).collect(Collectors.toList()));
                        e.setInf_staff(taxPayerId);

                        e.setInf_staff(mapAllPayer.get(e.get("TaxPayer")));
                        e.setBaseTaxPayername(e.get("TaxPayer").toString());
                        e.setBaseTaxInfStaffId(UuidGenerator.getUUID().toUpperCase());
//                        e.setEnable(1);
                        staffs2.add(e);
                    }
                }
                for (EnterpriseDepartmentInfDTO e : departments) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IEnterpriseDepartmentInfService.FIELD_DEPARTMENT_INF, taxPayerId);
                        departmentInfService.remove(departmentInfService.selectDefault(scDe).stream()
                                .map(EnterpriseDepartmentInfDTO::getEnterpriseDepartmentInfId).collect(Collectors.toList()));
                        e.setDepartment_inf(taxPayerId);

                        e.setDepartment_inf(mapAllPayer.get(e.get("TaxPayer")));
                        e.setEnterpriseDepartmentInfId(UuidGenerator.getUUID().toUpperCase());
//                        e.setEnable(1);
                        departments2.add(e);
                    }
                }
                for (BaseBankAccountDTO e : bankAccounts) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBaseBankAccountService.FIELD_BANK_PAYER_ID, taxPayerId);
                        baseBankAccountService.remove(baseBankAccountService.selectDefault(scDe).stream()
                                .map(BaseBankAccountDTO::getBaseBankAccountId).collect(Collectors.toList()));
                        e.setBank_payer_id(taxPayerId);

                        e.setBank_payer_id(mapAllPayer.get(e.get("TaxPayer")));
                        e.setBase_tax_payername(e.get("TaxPayer").toString());
                        e.setBaseBankAccountId(UuidGenerator.getUUID().toUpperCase());
                        bankAccounts2.add(e);
                    }
                }
                for (EnterpriseSeniorManInfDTO e : seniors) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IEnterpriseSeniorManInfService.FIELD_SENIOR_MAN_INF, taxPayerId);
                        seniorManInfService.remove(seniorManInfService.selectDefault(scDe).stream()
                                .map(EnterpriseSeniorManInfDTO::getEnterpriseSeniorManInfId).collect(Collectors.toList()));
                        e.setSenior_man_inf(taxPayerId);

                        e.setSenior_man_inf(mapAllPayer.get(e.get("TaxPayer")));
                        e.setEnterpriseSeniorManInfId(UuidGenerator.getUUID().toUpperCase());
                        seniors2.add(e);
                    }
                }
                for (BaseLegalSharehDTO e : sharehs) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {

                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBaseLegalSharehService.FIELD_BASE_TAX_PAYERID, taxPayerId);
                        baseLegalSharehService.remove(baseLegalSharehService.selectDefault(scDe).stream()
                                .map(BaseLegalSharehDTO::getBaseLegalSharehId).collect(Collectors.toList()));
                        e.setBase_tax_payerid(taxPayerId);

                        e.setBase_tax_payerid(mapAllPayer.get(e.get("TaxPayer")));
                        e.setBaseTaxPayername(e.get("TaxPayer").toString());
                        e.setBaseLegalSharehId(UuidGenerator.getUUID().toUpperCase());
                        sharehs2.add(e);
                    }
                }

                List<BaseTaxPayerCatDTO> updateCatsList = new ArrayList<>();
                for (BaseTaxPayerCatDTO e : cats) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBaseTaxPayerCatService.FIELD_PAYER_CAT_PAYER, taxPayerId);
                        scDe.eq(IBaseTaxPayerCatService.FIELD_TAX_TYPE, e.getTaxType());
                        scDe.eq(IBaseTaxPayerCatService.FIELD_TAX_CAT_NAME, e.getTaxCatName());
                        scDe.eq(IBaseTaxPayerCatService.FIELD_START_DATE, e.getStartDate());
                        if (e.getDeactivateDate() != null) {
                            scDe.eq(IBaseTaxPayerCatService.FIELD_DEACTIVATE_DATE, e.getDeactivateDate());
                        } else {
                            scDe.nvl(IBaseTaxPayerCatService.FIELD_DEACTIVATE_DATE);
                        }
                        // BaseTaxPayerCatService.getInstance().remove(BaseTaxPayerCatService.getInstance().select(scDe));
                        List<BaseTaxPayerCatDTO> list = baseTaxPayerCatService.selectDefault(scDe);
                        if (!list.isEmpty()) {
                            e.setBaseTaxPayerCatId(list.get(0).getBaseTaxPayerCatId());
                            updateCatsList.add(e);
                        } else {
                            e.setPayer_cat_payer(taxPayerId);
                            e.setBaseTaxPayername(e.get("TaxPayer").toString());
                            e.setBaseTaxPayerCatId(UuidGenerator.getUUID().toUpperCase());
                            cats2.add(e);
                        }
                    }
                }

                List<BaseTaxPayerDetDTO> updateDetsList = new ArrayList<>();
                for (BaseTaxPayerDetDTO e : dets) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBaseTaxPayerDetService.FIELD_BASE_TAX_PAYERID, taxPayerId);
                        scDe.eq(IBaseTaxPayerDetService.FIELD_YEAR, e.getYEAR());
                        // BaseTaxPayerDetService.getInstance().remove(BaseTaxPayerDetService.getInstance().select(scDe));
                        List<BaseTaxPayerDetDTO> list = baseTaxPayerDetService.selectDefault(scDe);
                        if (!list.isEmpty()) {
                            e.setBaseTaxPayerDetId(list.get(0).getBaseTaxPayerDetId());
                            updateDetsList.add(e);
                        } else {
                            e.setBase_tax_payerid(taxPayerId);
                            e.setBase_tax_payername(e.get("TaxPayer").toString());
                            e.setBaseTaxPayerDetId(UuidGenerator.getUUID().toUpperCase());
                            dets2.add(e);
                        }
                    }
                }
                List<BaseTaxPayerReliefDTO> updateReliefsList = new ArrayList<>();
                for (BaseTaxPayerReliefDTO e : reliefs) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBaseTaxPayerReliefService.FIELD_BASE_TAX_PAYERID, taxPayerId);
                        scDe.eq(IBaseTaxPayerReliefService.FIELD_RELIEF_CODE, e.getReliefCode());
                        scDe.eq(IBaseTaxPayerReliefService.FIELD_BASE_TAX_RELIEFNAME, e.getBaseTaxReliefName());
                        scDe.eq(IBaseTaxPayerReliefService.FIELD_VALID_DATE_STA, e.getValidDateSta());
                        if (e.getValidDateEnd() != null) {
                            scDe.eq(IBaseTaxPayerReliefService.FIELD_VALID_DATE_END, e.getValidDateEnd());
                        } else {
                            scDe.nvl(IBaseTaxPayerReliefService.FIELD_VALID_DATE_END);
                        }
                        // BaseTaxPayerReliefService.getInstance().remove(BaseTaxPayerReliefService.getInstance().select(scDe));
                        List<BaseTaxPayerReliefDTO> list = baseTaxPayerReliefService.selectDefault(scDe);
                        if (!list.isEmpty()) {
                            e.setBaseTaxPayerReliefId(list.get(0).getBaseTaxPayerReliefId());
                            updateReliefsList.add(e);
                        } else {
                            e.setBase_tax_payerid(taxPayerId);
                            e.setBaseTaxPayername(e.get("TaxPayer").toString());
                            e.setBaseTaxPayerReliefId(UuidGenerator.getUUID().toUpperCase());
                            reliefs2.add(e);
                        }
                    }
                }
                ArrayList<BasePayerCreditDTO> updateCreditsList = new ArrayList<>();
                for (BasePayerCreditDTO e : credits) {
                    String taxPayerId = "";
                    if (mapAllPayer.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapAllPayer.get(e.get("TaxPayer"));
                    }
                    if (StringUtils.isBlank(taxPayerId) && mapPayerInSheet.get(e.get("TaxPayer")) != null) {
                        taxPayerId = mapPayerByCode.get(mapPayerInSheet.get(e.get("TaxPayer")));
                    }
                    if (!StringUtils.isBlank(taxPayerId)) {
                        SearchContextDTO scDe = new SearchContextDTO();
                        scDe.eq(IBasePayerCreditService.FIELD_BASE_TAX_PAYERID, taxPayerId);
                        scDe.eq(IBasePayerCreditService.FIELD_PAYER_CREDIT_LEVEL, e.getPayerCreditLevel());
                        scDe.eq(IBasePayerCreditService.FIELD_START_DATE, e.getStartDate());
                        if (e.getEndDate() != null) {
                            scDe.eq(IBasePayerCreditService.FIELD_END_DATE, e.getEndDate());
                        } else {
                            scDe.nvl(IBasePayerCreditService.FIELD_END_DATE);
                        }
                        // BasePayerCreditService.getInstance().remove(BasePayerCreditService.getInstance().select(scDe));
                        List<BasePayerCreditDTO> list = basePayerCreditService.selectDefault(scDe);
                        if (!list.isEmpty()) {
                            e.setBasePayerCreditId(list.get(0).getBasePayerCreditId());
                            updateCreditsList.add(e);
                        } else {
                            e.setBaseTaxpayerID(taxPayerId);
                            e.setBaseTaxPayername(e.get("TaxPayer").toString());
                            e.setBasePayerCreditId(UuidGenerator.getUUID().toUpperCase());
                            credits2.add(e);
                        }
                    }
                }

                if (!CollectionUtils.isEmpty(payers)) baseTaxPayerService.rawSave(payers, false);
                //发送消息
                IBaseTaxPayerNotificationService  notificationService = ServiceFactory.getService(IBaseTaxPayerNotificationService.class);
                notificationService.sendMsg(payers, BaseNotificationTypeEnum.CREATE);

                if (!CollectionUtils.isEmpty(staffs2)) baseTaxInfStaffService.rawSave(staffs2, false);
                if (!CollectionUtils.isEmpty(departments2))departmentInfService.rawSave(departments2, false);
                if (!CollectionUtils.isEmpty(bankAccounts2)) baseBankAccountService.rawSave(bankAccounts2, false);
                if (!CollectionUtils.isEmpty(seniors2))seniorManInfService.rawSave(seniors2, false);
                if (!CollectionUtils.isEmpty(sharehs2))baseLegalSharehService.rawSave(sharehs2, false);
                if (!CollectionUtils.isEmpty(cats2))baseTaxPayerCatService.rawSave(cats2, false);
                if (!CollectionUtils.isEmpty(updateCatsList))baseTaxPayerCatService.rawUpdate(updateCatsList, false);
                if (!CollectionUtils.isEmpty(dets2))baseTaxPayerDetService.rawSave(dets2, false);
                if (!CollectionUtils.isEmpty(updateDetsList))baseTaxPayerDetService.rawUpdate(updateDetsList, false);
                if (!CollectionUtils.isEmpty(reliefs2)) baseTaxPayerReliefService.rawSave(reliefs2, false);
                if (!CollectionUtils.isEmpty(updateReliefsList))baseTaxPayerReliefService.rawUpdate(updateReliefsList, false);
                if (!CollectionUtils.isEmpty(credits2))basePayerCreditService.rawSave(credits2, false);
                if (!CollectionUtils.isEmpty(updateCreditsList))basePayerCreditService.rawUpdate(updateCreditsList, false);
            }
        } catch (Throwable ex) {
//            SessionFactoryManager.releaseRef(false);
//            stringList.add("导入数据过程中发生错误:" + ex.getMessage());
            log.error(ex.getMessage());
            throw new BusinessException(ex.getMessage());
        }
    }

    /**
     * 省市区校验。
     *
     * @param baseTaxPayer
     * @param map
     * @param errorFlag
     * @return
     */
    private boolean checkRegionCode(BaseTaxPayerUploadDTO baseTaxPayer, int lineNo, Map<String, List<RegionCodeDTO>> map, boolean errorFlag, ImportMsg importMsg) {
        StringBuilder sbInfo1 = new StringBuilder();
        String registrationCountry = baseTaxPayer.getRegisteredCountry();
        String registrationProvince = baseTaxPayer.getRegistrationContactProvince();
        String registrationCity = baseTaxPayer.getRegistrationContactCity();
        String registrationArea = baseTaxPayer.getRegistrationContactArea();
        List<RegionCodeDTO> listReCountry = map.get(registrationCountry);
        List<RegionCodeDTO> listReProvince = map.get(registrationProvince);
        List<RegionCodeDTO> listReCity = map.get(registrationCity);
        List<RegionCodeDTO> listReArea = map.get(registrationArea);
        if (!StringUtils.isBlank(registrationCountry) && (null == listReCountry || listReCountry.isEmpty())) {
            sbInfo1.append("注册地址:国家(地区)[").append(registrationCountry).append("]在系统中不存在");
            importMsg.appendErrorMsg("注册地址:国家(地区)[" + registrationCountry + "]在系统中不存在");
        }
        if (!StringUtils.isBlank(registrationProvince) && (null == listReProvince || listReProvince.isEmpty())) {
            sbInfo1.append("注册省级行政区[").append(registrationProvince).append("]在系统中不存在");
            importMsg.appendErrorMsg("注册省级行政区[" + registrationProvince + "]在系统中不存在");
        }
        if (!StringUtils.isBlank(registrationCity) && (null == listReCity || listReCity.isEmpty())) {
            sbInfo1.append("注册地级行政区[").append(registrationCity).append("]在系统中不存在");
            importMsg.appendErrorMsg("注册地级行政区[" + registrationCity + "]在系统中不存在");
        }
        if (!StringUtils.isBlank(registrationArea) && (null == listReArea || listReArea.isEmpty())) {
            sbInfo1.append("注册县级行政区[").append(registrationArea).append("]在系统中不存在");
            importMsg.appendErrorMsg("注册县级行政区[" + registrationArea + "]在系统中不存在");
        }
        if (!CollectionUtils.isEmpty(listReCountry) && !CollectionUtils.isEmpty(listReProvince)) {
            StringBuilder sb = new StringBuilder();
            for (RegionCodeDTO e : listReProvince) {
                sb.append(",");
                sb.append(e.getParentCode());
                sb.append(",");
            }
            String allPaprent = sb.toString();
            boolean sfpp = false;
            for (RegionCodeDTO e : listReCountry) {
                if (allPaprent.contains("," + e.getRegionCodeId() + ",")) {
                    sfpp = true;
                    break;
                }
            }
            if (!sfpp) {
                sbInfo1.append("注册省级行政区不隶属于注册地址:国家(地区)");
                importMsg.appendErrorMsg("注册省级行政区不隶属于注册地址:国家(地区)");
            }
        }
        if (!CollectionUtils.isEmpty(listReProvince) && !CollectionUtils.isEmpty(listReCity)) {
            StringBuilder sb = new StringBuilder();
            for (RegionCodeDTO e : listReCity) {
                sb.append(",");
                sb.append(e.getParentCode());
                sb.append(",");
            }
            String allPaprent = sb.toString();
            boolean sfpp = false;
            for (RegionCodeDTO e : listReProvince) {
                if (allPaprent.contains("," + e.getRegionCodeId() + ",")) {
                    sfpp = true;
                    break;
                }
            }
            if (!sfpp) {
                sbInfo1.append("注册地级行政区不隶属于注册省级行政区");
                importMsg.appendErrorMsg("注册地级行政区不隶属于注册省级行政区");
            }
        }
        if (!CollectionUtils.isEmpty(listReProvince) && !CollectionUtils.isEmpty(listReCity) && !CollectionUtils.isEmpty(listReArea)) {
            StringBuilder sb = new StringBuilder();
            for (RegionCodeDTO e : listReArea) {
                sb.append(",");
                sb.append(e.getParentCode());
                sb.append(",");
            }
            String allPaprent = sb.toString();
            boolean sfpp = false;
            String cityParent = "";
            for (RegionCodeDTO e : listReCity) {
                if (allPaprent.contains("," + e.getRegionCodeId() + ",")) {
                    sfpp = true;
                    cityParent = e.getParentCode();
                    break;
                }
            }
            if (!sfpp) {
                sbInfo1.append("注册县级行政区不隶属于注册地级行政区");
                importMsg.appendErrorMsg("注册县级行政区不隶属于注册地级行政区");
            } else {
                for (RegionCodeDTO e : listReProvince) {
                    if (cityParent.equals(e.getRegionCodeId())) {
                        sfpp = true;
                        break;
                    } else {
                        sfpp = false;
                    }
                }
            }
            if (!sfpp) {
                sbInfo1.append("注册县级行政区不隶属于注册地级行政区");
                importMsg.appendErrorMsg("注册县级行政区不隶属于注册地级行政区");
            }
        }
        if (!StringUtils.isBlank(sbInfo1.toString())) {
            baseTaxPayer.resetRegisteredCountry();
            baseTaxPayer.resetRegistrationContactArea();
            baseTaxPayer.resetRegistrationContactProvince();
            baseTaxPayer.resetRegistrationContactCity();
        }

        StringBuilder sbInfo2 = new StringBuilder();
        String businessCountry = baseTaxPayer.getBusinessCountry();
        String businessProvince = baseTaxPayer.getBusinessProvince();
        String businessCity = baseTaxPayer.getBusinessCity();
        String businessArea = baseTaxPayer.getBusinessArea();
        List<RegionCodeDTO> listBuCountry = map.get(businessCountry);
        List<RegionCodeDTO> listBuProvince = map.get(businessProvince);
        List<RegionCodeDTO> listBuCity = map.get(businessCity);
        List<RegionCodeDTO> listBuArea = map.get(businessArea);
        if (!StringUtils.isBlank(businessCountry) && (null == listBuCountry || listBuCountry.isEmpty())) {
            sbInfo2.append("经营地址:国家(地区)[").append(businessCountry).append("]在系统中不存在");
            importMsg.appendErrorMsg("经营地址:国家(地区)[" + businessCountry + "]在系统中不存在");
        }
        if (!StringUtils.isBlank(businessProvince) && (null == listBuProvince || listBuProvince.isEmpty())) {
            sbInfo2.append("经营省级行政区[").append(businessProvince).append("]在系统中不存在");
            importMsg.appendErrorMsg("经营省级行政区[" + businessProvince + "]在系统中不存在");
        }
        if (!StringUtils.isBlank(businessCity) && (null == listBuCity || listBuCity.isEmpty())) {
            sbInfo2.append("经营地级行政区[").append(businessCity).append("]在系统中不存在");
            importMsg.appendErrorMsg("经营地级行政区[" + businessCity + "]在系统中不存在");
        }
        if (!StringUtils.isBlank(businessArea) && (null == listBuArea || listBuArea.isEmpty())) {
            sbInfo2.append("经营县级行政区[").append(businessArea).append("]在系统中不存在");
            importMsg.appendErrorMsg("经营县级行政区[" + businessArea + "]在系统中不存在");
        }
        if (!CollectionUtils.isEmpty(listBuCountry) && !CollectionUtils.isEmpty(listBuProvince)) {
            StringBuilder sb = new StringBuilder();
            for (RegionCodeDTO e : listBuProvince) {
                sb.append(",");
                sb.append(e.getParentCode());
                sb.append(",");
            }
            String allPaprent = sb.toString();
            boolean sfpp = false;
            for (RegionCodeDTO e : listBuCountry) {
                if (allPaprent.contains("," + e.getRegionCodeId() + ",")) {
                    sfpp = true;
                    break;
                }
            }
            if (!sfpp) {
                sbInfo2.append("经营省级行政区不隶属于经营地址:国家(地区)");
                importMsg.appendErrorMsg("经营省级行政区不隶属于经营地址:国家(地区)");
            }
        }
        if (!CollectionUtils.isEmpty(listBuProvince) && !CollectionUtils.isEmpty(listBuCity)) {
            StringBuilder sb = new StringBuilder();
            for (RegionCodeDTO e : listBuCity) {
                sb.append(",");
                sb.append(e.getParentCode());
                sb.append(",");
            }
            String allPaprent = sb.toString();
            boolean sfpp = false;
            for (RegionCodeDTO e : listBuProvince) {
                if (allPaprent.contains("," + e.getRegionCodeId() + ",")) {
                    sfpp = true;
                    break;
                }
            }
            if (!sfpp) {
                sbInfo2.append("经营地级行政区不隶属于经营省级行政区");
                importMsg.appendErrorMsg("经营地级行政区不隶属于经营省级行政区");
            }
        }
        if (!CollectionUtils.isEmpty(listBuProvince) && !CollectionUtils.isEmpty(listBuCity) && !CollectionUtils.isEmpty(listBuArea)) {
            StringBuilder sb = new StringBuilder();
            for (RegionCodeDTO e : listBuArea) {
                sb.append(",");
                sb.append(e.getParentCode());
                sb.append(",");
            }
            String allPaprent = sb.toString();
            boolean sfpp = false;
            String cityParent = "";
            for (RegionCodeDTO e : listBuCity) {
                if (allPaprent.contains("," + e.getRegionCodeId() + ",")) {
                    sfpp = true;
                    cityParent = e.getParentCode();
                    break;
                }
            }
            if (!sfpp) {
                sbInfo2.append("经营县级行政区不隶属于经营地级行政区");
                importMsg.appendErrorMsg("经营县级行政区不隶属于经营地级行政区");
            } else {
                for (RegionCodeDTO e : listBuProvince) {
                    if (cityParent.equals(e.getRegionCodeId())) {
                        sfpp = true;
                        break;
                    } else {
                        sfpp = false;
                    }
                }
            }
            if (!sfpp) {
                sbInfo2.append("经营县级行政区不隶属于经营地级行政区");
                importMsg.appendErrorMsg("经营县级行政区不隶属于经营地级行政区");
            }
        }
        if (!StringUtils.isBlank(sbInfo2.toString())) {
            baseTaxPayer.resetBusinessCountry();
            baseTaxPayer.resetBusinessArea();
            baseTaxPayer.resetBusinessProvince();
            baseTaxPayer.resetBusinessCity();
        }
        if (!StringUtils.isBlank(sbInfo2.toString()) || !StringUtils.isBlank(sbInfo1.toString())) {
            // 有校验错误返回true
//            stringList.add(String.format("纳税主体基本信息页第" + lineNo + "行， %2$s  %3$s!", baseTaxPayer.getBaseTaxPayername(), sbInfo1,
//                    sbInfo2));
            return true;
        } else {
            return errorFlag;
        }
    }

    /*** 执行getImportTemplate操作
 * @param baseEntity 实体对象
 * @param strImportTag 标签
 * @param bTestPriv 布尔值参数
 * @return 返回Object类型的对象
 */
    @Override
    public Object getImportTemplate(IEntity baseEntity, String strImportTag, boolean bTestPriv) {
        try {
            try (InputStream fileInputStream = this.getClass().getResourceAsStream("/template/BASE_TAX_PAYER_UPLOAD.xlsx");
                 BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream)){
                //fileInputStream = this.getClass().getResourceAsStream("/template/BASE_TAX_PAYER_UPLOAD.xlsx");
                byte[] bytes = new byte[fileInputStream.available()];
//                fileInputStream = new FileInputStream(excelFile);
                //bufferedInputStream = new BufferedInputStream(fileInputStream);
                String strTemplateName = "数据导入模板.xlsx";
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                String strFileName = new String(URLEncoder.encode(strTemplateName, "utf-8").getBytes(StandardCharsets.UTF_8), "iso8859-1");
                response.setHeader("Content-Disposition", String.format("attachment;filename=%s;filename*=utf-8''%s", strFileName
                        , URLEncoder.encode(strTemplateName, "utf-8")));
                response.setHeader("Access-Control-Expose-Headers","Content-Disposition");
                try(OutputStream outputStream = response.getOutputStream()) {
                    int length;
                    while ((length = bufferedInputStream.read(bytes)) != -1) {
                        outputStream.write(bytes, 0, length);
                    }
                    outputStream.flush();
                }
            } catch (Exception e) {
                log.error("文件下载失败", e);
            }
            return "success";

        } catch (Exception var11) {
            throw new BusinessException(String.format("生成导入模板发生异常：%s", new Object[]{var11.getMessage()}));
        }
    }


    private List<BaseTaxCatDTO> getAllValidTaxCat() throws Throwable {
        // String dbType = catService.getDAO().getRealDBDialect().getDBType();
        String sql = "SELECT * FROM t_base_tax_cat WHERE ENABLE = 1 ";
        // String sql = "SELECT * FROM t_base_tax_cat WHERE start_date <= ";
        // if ("ORACLE".equals(dbType)) {
        // sql = sql + "to_date(?,'YYYY-MM-DD') AND (deactivate_date >=
        // to_date(?,'YYYY-MM-DD') or deactivate_date is null)";
        // } else if ("MYSQL5".equals(dbType)) {
        // sql = sql + "? (AND deactivate_date >= ? or deactivate_date is null)";
        // }
        List<Object> sqlParamList = new ArrayList<>();
        // sqlParamList.addString(DateUtil.getTodayDate());
        // sqlParamList.addString(DateUtil.getTodayDate());
        return baseTaxCatService.executeSelectSQL(sql, sqlParamList);
    }

    private List<BaseTaxReliefDTO> getAllValidTaxRelief() throws Throwable {
        // String dbType = reliefService.getDAO().getRealDBDialect().getDBType();
        String sql = "SELECT * FROM t_base_tax_relief WHERE IS_ENABLE = 1 ";
        // String sql = "SELECT * FROM t_base_tax_relief WHERE valid_date_sta <= ";
        // if ("ORACLE".equals(dbType)) {
        // sql = sql + "to_date(?,'YYYY-MM-DD') AND (valid_date_end >=
        // to_date(?,'YYYY-MM-DD') or valid_date_end is null)";
        // } else if ("MYSQL5`".equals(dbType)) {
        // sql = sql + "? AND (valid_date_end >= ? or valid_date_end is null)";
        // }
        List<Object> sqlParamList = new ArrayList<>();
        // sqlParamList.addString(DateUtil.getTodayDate());
        // sqlParamList.addString(DateUtil.getTodayDate());
        return baseTaxReliefService.executeSelectSQL(sql, sqlParamList);
    }

    private boolean hasCrossDate(int a, int batch, List<String> startDateList, List<String> endDateList, boolean errorFlag, ImportMsg stringList) throws ParseException {
        for (int i = 0; i < startDateList.size(); i++) {
            Date startdate1 = formatter.parse(startDateList.get(i));
            Date enddate1 = formatter.parse(endDateList.get(i));
            for (int j = i + 1; j < startDateList.size(); j++) {
                Date startdate2 = formatter.parse(startDateList.get(j));
                Date enddate2 = formatter.parse(endDateList.get(j));

//                if (startdate1.before(startdate2) && enddate1.after(startdate2)) {
                if (!(startdate1.after(enddate2) || enddate1.before(startdate2))) {
                    if (a == 8) {
                        stringList.appendErrorMsg("税（费）种台账页第" + (batch + 1) + "行，起止日期有交叉");
                    }
                    if (a == 10) {
                        stringList.appendErrorMsg("减免税台账页第" + (batch + 1) + "行，起止日期有交叉");
                    }
                    if (a == 11) {
                        stringList.appendErrorMsg("纳税信用等级页第" + (batch + 1) + "行，起止日期有交叉");
                    }
                    return true;
                }
            }
        }
        return errorFlag;
    }

    /*** 执行isRowEmpty操作
 * @param row 参数
 * @return 返回布尔值结果
 */
    public static boolean isRowEmpty(Row row) {
        if (null == row) {
            return true;
        }
        int firstCellNum = row.getFirstCellNum(); // 第一个列位置
        int lastCellNum = row.getLastCellNum(); // 最后一列位置
        int nullCellNum = 0; // 空列数量
        for (int c = firstCellNum; c < lastCellNum; c++) {
            Cell cell = row.getCell(c);
            if (null == cell || cell.getCellType().equals(CellType.BLANK)) {
                nullCellNum++;
                continue;
            }
            cell.setCellType(CellType.STRING);
            String cellValue = cell.getStringCellValue().trim();
            if (StringUtils.isBlank(cellValue)) {
                nullCellNum++;
            }
        }
        // 所有列都为空
        return nullCellNum == (lastCellNum - firstCellNum);
    }
}
