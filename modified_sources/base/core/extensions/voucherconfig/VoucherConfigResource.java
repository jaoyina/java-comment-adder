package com.deloitte.tms.base.core.extensions.voucherconfig;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.result.FileInfo;
import com.deloitte.tms.core.service.file.CoreFileService;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.file.FileUtil;
import com.deloitte.tms.core.util.generic.BooleanUtil;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.EntityError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.*;

/**
 * 凭证规则配置自定义接口
 */
@RestController
@RequestMapping("/voucherconfig")
public class VoucherConfigResource {
    private static final ILogger log=LoggerFactory.getLogger(VoucherConfigResource.class);

    @Autowired
    IBaseVoucherConfigHService baseVoucherConfigHService;
    @Autowired
    IBaseVoucherConfigLService baseVoucherConfigLService;
    @Autowired
    IBaseVoucherConfigDService baseVoucherConfigDService;
    @Autowired
    IBaseOrgService baseOrgService;
    @Autowired
    IBaseSetBooksService baseSetBooksService;

    /*** 执行downloadTemplateFile操作
 * @param response 响应对象
 * @throws IOException 当发生IO相关错误时抛出
 */
    @GetMapping("/downloadTemplateFile")
    public void downloadTemplateFile(HttpServletResponse response) throws IOException {
        writeExcelFileToResponse("凭证规则配置导入数据模板.xlsx", new ArrayList<>(), response);
    }

    /*** 执行exportAll操作
 * @param response 响应对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @GetMapping("/exportAll")
    public void exportAll(HttpServletResponse response) throws Throwable {
        List<VoucherConfigDto> dataList = new ArrayList<>();
        // 查询凭证规则配置头表数据
        List<BaseVoucherConfigHDTO> hDtos = baseVoucherConfigHService.selectDefault(new SearchContextDTO());
        if (CollectionUtil.isNotEmpty(hDtos)) {
            Map<String, BaseVoucherConfigHDTO> hidMap = new HashMap<>();
            for (BaseVoucherConfigHDTO hDto : hDtos) {
                hidMap.put(hDto.getBaseVoucherConfigHId(), hDto);
            }

            // 查询行表
            SearchContextDTO sc = new SearchContextDTO();
            sc.in(IBaseVoucherConfigLService.FIELD_BASE_VOUCHER_CONFIG_HID, String.join(",", hidMap.keySet()));
            List<BaseVoucherConfigLDTO> lDtos = baseVoucherConfigLService.selectDefault(sc);

            Map<String, BaseVoucherConfigLDTO> lidMap = new HashMap<>();
            for (BaseVoucherConfigLDTO lDto : lDtos) {
                lidMap.put(lDto.getBaseVoucherConfigLId(), lDto);
            }

            // 查询项表
            sc = new SearchContextDTO();
            sc.in(IBaseVoucherConfigDService.FIELD_BASE_VOUCHER_CONFIG_LID, String.join(",", lidMap.keySet()));
            List<BaseVoucherConfigDDTO> dDtos = baseVoucherConfigDService.selectDefault(sc);

            for (BaseVoucherConfigDDTO dDto : dDtos) {
                BaseVoucherConfigLDTO lDto = lidMap.get(dDto.getBaseVoucherConfigLId());
                BaseVoucherConfigHDTO hDto = hidMap.get(lDto.getBaseVoucherConfigHId());

                VoucherConfigDto data = new VoucherConfigDto();
                data.setOrgCode(hDto.getOrgCode());
                data.setOrgName(hDto.getOrgName());
                data.setAcctBookCode(hDto.getAcctBookCode());
                data.setAcctBookName(hDto.getAcctBookName());
                data.setTransCategory(hDto.getTransCategory());
                data.setAttribute1(hDto.getAttribute1());
                data.setAttribute2(hDto.getAttribute2());
                data.setAttribute3(hDto.getAttribute3());
                data.setAttribute4(hDto.getAttribute4());
                data.setValidFrom(hDto.getValidFrom());
                data.setValidTo(hDto.getValidTo());

                data.setLineNum(lDto.getLineNum());
                data.setTransTypeCode(lDto.getTransTypeCode());
                data.setTransType(lDto.getTransType());
                data.setAccountCode(lDto.getAccountCode());
                data.setAccountName(lDto.getAccountName());
                data.setOppositeAccountCode(lDto.getOppositeAccountCode());
                data.setOppositeAccountName(lDto.getOppositeAccountName());
                if (lDto.getIsTransfer() != null) {
                    data.setIsTransfer(BooleanUtil.parseBoolean(lDto.getIsTransfer()) ? "是" : "否");
                }
                data.setDirectionDirection(getDebitORCreditName(lDto.getDirectionDirection()));

                data.setItemKey(dDto.getItem_key());
                data.setItemValue(dDto.getItem_value());
                data.setOppositeItemValue(dDto.getOppositeItemValue());

                dataList.add(data);
            }

        }
        writeExcelFileToResponse("凭证规则配置导出.xlsx", dataList, response);
    }

    /*** 执行importAll操作
 * @param file 文件对象
 * @return 返回JSONObject类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Transactional
    @PostMapping("/importAll")
    public JSONObject importAll(@RequestPart("file") MultipartFile file) throws Throwable {
        List<VoucherConfigDto> dataList = EasyExcel.read(file.getInputStream()).head(VoucherConfigDto.class).headRowNumber(2)
                .sheet(0).doReadSync();
        Map<Integer, EntityError> errorMap = new HashMap<>();

        // 查询凭证规则配置头表数据用于校验，（目前业务上数据量不会大，一次查询全部数据，如果以后也有有大数据量需求，还需要优化）
        List<BaseVoucherConfigHDTO> hDtos = baseVoucherConfigHService.selectDefault(new SearchContextDTO());
        Set<String> existKeys = new HashSet<>();
        for (BaseVoucherConfigHDTO hDto : hDtos) {
            existKeys.add(makeConfigHKey(hDto));
        }

        // 查询缓存组织
        List<BaseOrgDTO> allOrgs = baseOrgService.selectDefault(new SearchContextDTO());
        Map<String, BaseOrgDTO> orgMap = new HashMap<>();
        for (BaseOrgDTO org : allOrgs) {
            orgMap.put(org.getOrgCode(), org);
        }

        // 查询缓存账套
        List<BaseSetBooksDTO> allSetBooks = baseSetBooksService.selectDefault(new SearchContextDTO());
        Map<String, BaseSetBooksDTO> setBooksDTOMap = new HashMap<>();
        for (BaseSetBooksDTO setBook : allSetBooks) {
            setBooksDTOMap.put(setBook.getSetBookCode(), setBook);
        }

        List<BaseVoucherConfigHDTO> configHDTOS = new ArrayList<>();
        // Map<头表组合key, Map<行表.明细业务编码, Map<项表.项名称, 数据列表>>>
        Map<String, Map<String, Map<String, VoucherConfigDto>>> dataMap = new HashMap<>();
        for (int i = 0; i < dataList.size(); i++) {
            int rowNum = i + 3;
            VoucherConfigDto data = dataList.get(i);
            String dataKey = makeConfigHKey(data);
            if (existKeys.contains(dataKey)) {
                appendErr(data, errorMap, rowNum, "凭证规则配置头表数据已经在数据库中存在。");
            }
            if (data.getTransCategory() == null) {
                appendErr(data, errorMap, rowNum, "【*业务类别】不能为空。");
            }
            if (data.getValidFrom() == null) {
                appendErr(data, errorMap, rowNum, "【*有效期起】不能为空。");
            }
            if (data.getLineNum() == null) {
                appendErr(data, errorMap, rowNum, "【*序号】不能为空。");
            }
            if (data.getTransTypeCode() == null) {
                appendErr(data, errorMap, rowNum, "【*明细业务编码】不能为空。");
            }
            if (data.getOppositeAccountCode() == null) {
                appendErr(data, errorMap, rowNum, "【*对方科目编码】不能为空。");
            }
            if (data.getDirectionDirection() == null) {
                appendErr(data, errorMap, rowNum, "【*入账方向】不能为空。");
            }
            if (StringUtil.isEmpty(data.getOrgCode()) && StringUtil.isEmpty(data.getAcctBookCode())) {
                appendErr(data, errorMap, rowNum, "【组织编码】、【账套编码】不能同时为空。");
            }
            if (StringUtil.isNotEmpty(data.getOrgCode())) {
                if (!orgMap.containsKey(data.getOrgCode())) {
                    appendErr(data, errorMap, rowNum, "组织编码"+ data.getOrgCode() + "不存在。");
                }
            }
            if (StringUtil.isNotEmpty(data.getAcctBookCode())) {
                if (!setBooksDTOMap.containsKey(data.getAcctBookCode())) {
                    appendErr(data, errorMap, rowNum, "账套编码"+ data.getAcctBookCode() + "不存在。");
                }
            }

            if (errorMap.size() > 0) {
                continue;
            }

            if (dataMap.containsKey(dataKey)) {
                Map<String, Map<String, VoucherConfigDto>> lineMap = dataMap.get(dataKey);
                Map<String, VoucherConfigDto> details;
                if (lineMap.containsKey(data.getTransTypeCode())) {
                    details = lineMap.get(data.getTransTypeCode());
                } else {
                    details = new HashMap<>();
                    lineMap.put(data.getTransTypeCode(), details);
                }
                if (details.containsKey(data.getItemKey())) {
                    // 项名称重复
                    appendErr(data, errorMap, rowNum, "行数据项名称重复。");
                } else {
                    details.put(data.getItemKey(), data);
                }

            } else {
                // 创建头表数据
                BaseVoucherConfigHDTO hdto = (BaseVoucherConfigHDTO)baseVoucherConfigHService.getDataEntityRuntime().createEntity();
                hdto.setOrgCode(data.getOrgCode());
                if (StringUtil.isNotEmpty(data.getOrgCode())) {
                    BaseOrgDTO org = orgMap.get(data.getOrgCode());
                    hdto.setOrgName(org.getBaseorgname());
                    hdto.setOrgId4Data(org.getOrgId4Data());
                }
                hdto.setAcctBookCode(data.getAcctBookCode());
                if (StringUtil.isNotEmpty(data.getAcctBookCode())) {
                    BaseSetBooksDTO setBook = setBooksDTOMap.get(data.getAcctBookCode());
                    hdto.setAcctBookName(setBook.getBaseSetBooksName());
                    hdto.setBase_set_booksid(setBook.getBase_set_booksid());
                }
                hdto.setTransCategory(data.getTransCategory());
                hdto.setAttribute1(data.getAttribute1());
                hdto.setAttribute2(data.getAttribute2());
                hdto.setAttribute3(data.getAttribute3());
                hdto.setAttribute4(data.getAttribute4());
                hdto.setValidFrom(new Timestamp(data.getValidFrom().getTime()));
                if (data.getValidTo() != null) {
                    hdto.setValidTo(new Timestamp(data.getValidTo().getTime()));
                }
                configHDTOS.add(hdto);

                Map<String, Map<String, VoucherConfigDto>> lineMap = new HashMap<>();
                Map<String, VoucherConfigDto> details = new HashMap<>();
                details.put(data.getItemKey(), data);
                lineMap.put(data.getTransTypeCode(), details);
                dataMap.put(dataKey, lineMap);
            }
        }

        if (errorMap.size() > 0) {
            log.debug("生成错误信息文件");

            String fileRoot = SpringContextHolder.getApplicationContext().getEnvironment()
                    .getProperty("ibiz.filePath", "/app/file/");
            String rootDir = fileRoot + DateUtil.getTodayDate() + File.separator + ServiceContext.getUserId()
                    + File.separator;
            File rootDirFile = new File(rootDir);
            if (!FileUtil.existsDir(rootDir)) {
                rootDirFile.mkdirs();
            }
            String fileName = "导入错误信息-" + file.getName();
            String fileFullPath = rootDir + fileName;
            log.debug("导入错误信息fileFullPath:" + fileFullPath);

            FileUtil.correctDir(fileFullPath);
            File errFile = new File(fileFullPath);
            try(InputStream fileInputStream = this.getClass().getResourceAsStream("/template/BASE_VOUCHER_CONFIG_ERR.xlsx")) {
                EasyExcel.write(errFile).withTemplate(fileInputStream)
                        .excelType(ExcelTypeEnum.XLSX).sheet(0).doWrite(dataList);
            }

            // 文件落库
            CoreFileService coreFileService = SpringContextHolder.getBean(CoreFileService.class);
            FileInfo fileInfo = coreFileService.uploadFile(errFile);
            JSONObject errorfile = new JSONObject();
            if (fileInfo != null && fileInfo.getId() != null) {
                errorfile.put("id", fileInfo.getId());
                errorfile.put("fileid", fileInfo.getId());
                errorfile.put("name", fileName);
                errorfile.put("filename", fileName);
                errorfile.put("size", errFile.length());
                errorfile.put("ext", "xlsx");
            }

            return makeResult("失败", dataList.size(), errorMap, errorfile);
        }

        // 保存头表数据
        baseVoucherConfigHService.rawCreate(configHDTOS);

        List<BaseVoucherConfigDDTO> configDDTOS = new ArrayList<>();
        for (BaseVoucherConfigHDTO configHDTO : configHDTOS) {
            String hid = configHDTO.getBaseVoucherConfigHId();
            Map<String, Map<String, VoucherConfigDto>> lineMap = dataMap.get(makeConfigHKey(configHDTO));

            for (Map<String, VoucherConfigDto> value : lineMap.values()) {
                Optional<VoucherConfigDto> lineDataOptional = value.values().stream().findFirst();
                if (!lineDataOptional.isPresent()) {
                    throw new BusinessException("数据异常。");
                }
                VoucherConfigDto lineData = lineDataOptional.get();
                // 创建行表数据
                BaseVoucherConfigLDTO ldto = (BaseVoucherConfigLDTO)baseVoucherConfigLService.getDataEntityRuntime().createEntity();
                ldto.setBaseVoucherConfigHId(hid);
                ldto.setLineNum(lineData.getLineNum());
                ldto.setTransTypeCode(lineData.getTransTypeCode());
                ldto.setTransType(lineData.getTransType());
                ldto.setAccountCode(lineData.getAccountCode());
                ldto.setAccountName(lineData.getAccountName());
                ldto.setOppositeAccountCode(lineData.getOppositeAccountCode());
                ldto.setOppositeAccountName(lineData.getOppositeAccountName());
                ldto.setIsTransfer(BooleanUtil.parseBoolean(lineData.getIsTransfer()) ? 1 : 0);
                ldto.setDirectionDirection(getDebitORCreditCode(lineData.getDirectionDirection()));
                baseVoucherConfigLService.create(ldto);

                for (VoucherConfigDto dData : value.values()) {
                    // 创建项表数据
                    if (StringUtil.isNotEmpty(dData.getItemKey())
                            || StringUtil.isNotEmpty(dData.getItemValue())
                            || StringUtil.isNotEmpty(dData.getOppositeItemValue())) {
                        BaseVoucherConfigDDTO ddto = (BaseVoucherConfigDDTO)baseVoucherConfigDService.getDataEntityRuntime().createEntity();
                        ddto.setBaseVoucherConfigLId(ldto.getBaseVoucherConfigLId());
                        ddto.setItem_key(dData.getItemKey());
                        ddto.setItem_value(dData.getItemValue());
                        ddto.setOppositeItemValue(dData.getOppositeItemValue());
                        configDDTOS.add(ddto);
                    }
                }
            }
        }

        // 保存项表数据
        baseVoucherConfigDService.rawCreate(configDDTOS);

        return makeResult("成功", dataList.size(), errorMap, null);
    }

    // 头表数据唯一性key
    // 组织编码+账套编码+业务类别+业务类型1+业务类型2+业务类型3+业务类型4
    private String makeConfigHKey(BaseVoucherConfigHDTO dto) {
        return makeKey(dto.getOrgCode(), dto.getAcctBookCode(), dto.getTransCategory(),
                dto.getAttribute1(), dto.getAttribute2(), dto.getAttribute3(), dto.getAttribute4());
    }
    private String makeConfigHKey(VoucherConfigDto data) {
        return makeKey(data.getOrgCode(), data.getAcctBookCode(), data.getTransCategory(),
                data.getAttribute1(), data.getAttribute2(), data.getAttribute3(), data.getAttribute4());
    }

    private String makeKey(String... strArr) {
        StringBuilder key = new StringBuilder();
        for (String s : strArr) {
            if (key.length() > 0) {
                key.append("#");
            }
            key.append(s);
        }
        return key.toString();
    }

    private void writeExcelFileToResponse(String fileName, List<VoucherConfigDto> dataList, HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream; charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + new String(URLEncoder.encode(fileName, "utf-8").getBytes(StandardCharsets.UTF_8), "iso8859-1"));
        try(InputStream fileInputStream = this.getClass().getResourceAsStream("/template/BASE_VOUCHER_CONFIG.xlsx")) {
            EasyExcel.write(response.getOutputStream()).withTemplate(fileInputStream)
                    .excelType(ExcelTypeEnum.XLSX).sheet(0).doWrite(dataList);
        }
    }

    private String getDebitORCreditCode(String debitORCreditName) {
        if (StaticDict.DebitORCredit.CREDIT.getText().equals(debitORCreditName)) {
            return StaticDict.DebitORCredit.CREDIT.getValue();
        } else if (StaticDict.DebitORCredit.DEBIT.getText().equals(debitORCreditName)) {
            return StaticDict.DebitORCredit.DEBIT.getValue();
        }
        return "";
    }

    private String getDebitORCreditName(String debitORCreditCode) {
        if (StaticDict.DebitORCredit.CREDIT.getValue().equals(debitORCreditCode)) {
            return StaticDict.DebitORCredit.CREDIT.getText();
        } else if (StaticDict.DebitORCredit.DEBIT.getValue().equals(debitORCreditCode)) {
            return StaticDict.DebitORCredit.DEBIT.getText();
        }
        return "";
    }

    private EntityError makeEntityError(String errorMsg) {
        EntityError entityError = new EntityError();
        entityError.setErrorInfo(errorMsg);
        return entityError;
    }

    private void appendErr(VoucherConfigDto data, Map<Integer, EntityError> errorMap, int rowNum, String msg) {
        if (errorMap.containsKey(rowNum)) {
            msg = errorMap.get(rowNum).getErrorInfo() + msg;
        }
        errorMap.put(rowNum, makeEntityError(msg));
        data.setErrMsg(msg);
    }

    private JSONObject makeResult(String processInfo, int successCnt, Map<Integer, EntityError> errorMap, JSONObject errorfile) {
        JSONObject result = new JSONObject();
        result.put("processInfo", processInfo);
        JSONObject importinfo = new JSONObject();
        importinfo.put("error", errorMap.size());
        if (errorMap.size() > 0) {
            importinfo.put("total", successCnt);
            importinfo.put("success", 0);
            result.put("errorinfo", errorMap);
            result.put("errorfile", errorfile);
        } else {
            importinfo.put("total", successCnt);
            importinfo.put("success", successCnt);
        }
        result.put("importinfo", importinfo);
        return result;
    }
}