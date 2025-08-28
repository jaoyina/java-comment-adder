package com.deloitte.tms.base.core.service;

import java.net.URLEncoder;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.h2.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.tms.base.core.base.dto.BaseBizRulePeriodDTO;
import com.deloitte.tms.base.core.base.dto.BaseFilingSumDTO;
import com.deloitte.tms.base.core.base.dto.BaseRptDefDTO;
import com.deloitte.tms.base.core.base.dto.BaseRptGroupDTO;
import com.deloitte.tms.base.core.base.dto.BaseRptGroupSetDTO;
import com.deloitte.tms.base.core.base.dto.BaseRptTmplDTO;
import com.deloitte.tms.base.core.base.dto.BaseSubSystemDTO;
import com.deloitte.tms.base.core.base.service.IBaseBizRulePeriodService;
import com.deloitte.tms.base.core.base.service.IBaseFilingSumService;
import com.deloitte.tms.base.core.base.service.IBaseRptDefService;
import com.deloitte.tms.base.core.base.service.IBaseRptGroupService;
import com.deloitte.tms.base.core.base.service.IBaseRptGroupSetService;
import com.deloitte.tms.base.core.base.service.IBaseRptTmplService;
import com.deloitte.tms.base.core.base.service.IBaseSubSystemService;
import com.deloitte.tms.base.core.common.dto.FileDTO;
import com.deloitte.tms.base.core.common.service.IFileService;
import com.deloitte.tms.base.core.service.dto.FileObjDTO;
import com.deloitte.tms.base.core.service.dto.ReportFileInfoDTO;
import com.deloitte.tms.base.core.service.dto.ReportInfoDTO;
import com.deloitte.tms.base.srv.rest.RestResult;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.orm.TBaseOrg;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.service.base.BaseOrgService;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.security.SecurityUtil;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@RestController
@Slf4j
public class ReportInfoResource {
    @Autowired
    IBaseRptDefService rptDefService;

    @Autowired
    IBaseRptTmplService rptTmplService;

    public final String securityKey = CoreContextUtil.getContextProperty("finereport.rsakey");

    public final String frName = CoreContextUtil.getContextProperty("finereport.default.name", "ibzadmin");

    /*** 执行getRptNameAndRptUrl操作
 * @param rptCode 代码
 * @return 返回Map<String,String>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @PostMapping(value = "/getRptInfo.do")
    public Map<String, String> getRptNameAndRptUrl(@RequestParam String rptCode) throws Throwable {
        String rptName = getRptName(rptCode);
        String rptUrl = getRptUrl();
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put("rptName", rptName);
        hashMap.put("rptUrl", rptUrl);
        return hashMap;
    }

    /*** 执行getReportTemplate操作
 * @param requestJson 请求对象
 * @return 返回RestResult类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @PostMapping(value = "/rpttmpl.do", produces = {"application/json;charset=UTF-8"})
    public RestResult getReportTemplate(@RequestBody ReportInfoDTO requestJson) throws Throwable {
        log.debug("收到rpttmpl.do请求参数rptCode: " + requestJson.getRptCode());
        log.debug("收到rpttmpl.do请求参数orgId: " + requestJson.getOrgId());
        RestResult result = new RestResult();
        String rptId = "";
        boolean errorCheck = false;
        Map<String, BaseRptDefDTO> baseRptDefOrgSetBookMap = new HashMap<>();
        Map<String, BaseRptDefDTO> baseRptDefOrgMap = new HashMap<>();
        Map<String, BaseRptDefDTO> baseRptDefSetBookMap = new HashMap<>();
        Map<String, BaseRptDefDTO> baseRptDefMap = new HashMap<>();
        if (StringUtils.isNullOrEmpty(requestJson.getRptDate())) {
            result.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
            result.setMessage("report date is missing!");
            errorCheck = true;
        }

        if (StringUtils.isNullOrEmpty(requestJson.getRptCode())) {
            result.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
            result.setMessage("report code is missing!");
            errorCheck = true;
        } else {
            List<BaseRptDefDTO> rptlist = new ArrayList<>();
            String orgId = requestJson.getOrgId();
            String rptCode = requestJson.getRptCode();
            final String[] setbookId = {""};
            if(!StringUtils.isNullOrEmpty(orgId)) {
                ServiceHelper.runAsSystemSession(() -> {
                    BaseOrgService baseOrgService = ServiceFactory.getService(BaseOrgService.class);
                    TBaseOrg base0rgDto = baseOrgService.getBaseOrgByOrgId(orgId);
                    if(base0rgDto == null) {
                        log.debug("传入组织不存在!");
                    }else{
                        setbookId[0] = base0rgDto.getSetbooksid();
                        log.debug("传入组织对应的账套id: " + setbookId[0]);
                    }
                });
            }
            SearchContextDTO cond = new SearchContextDTO();
            cond.eq(rptDefService.FIELD_RPT_CODE, rptCode);
            for(BaseRptDefDTO rptDef : rptDefService.selectDefault(cond)) {
                if(rptDef.getOrgId() == null && rptDef.getSetBooksID() == null) {
                    baseRptDefMap.put(rptCode,rptDef);
                }
                else if(rptDef.getOrgId() == null && rptDef.getSetBooksID() != null) {
                    if(setbookId[0].equals(rptDef.getSetBooksID())) {
                        baseRptDefSetBookMap.put(rptCode, rptDef);
                    }
                }
                else if(rptDef.getOrgId() != null && rptDef.getSetBooksID() == null) {
                    if(orgId.equals(rptDef.getOrgId())) {
                        baseRptDefOrgMap.put(rptCode, rptDef);
                    }
                }
                else if(rptDef.getOrgId() != null && rptDef.getSetBooksID() != null) {
                    if(orgId.equals(rptDef.getOrgId()) && setbookId[0].equals(rptDef.getSetBooksID())) {
                        baseRptDefOrgSetBookMap.put(rptCode, rptDef);
                    }
                }
            }

            if(baseRptDefOrgSetBookMap.containsKey(rptCode)){
                log.debug("根据组织和账套匹配到模板" + rptCode);
                rptlist.add(baseRptDefOrgSetBookMap.get(rptCode));
            }
            else if(baseRptDefOrgMap.containsKey(rptCode)){
                log.debug("根据组织匹配到模板" + rptCode);
                rptlist.add(baseRptDefOrgMap.get(rptCode));
            }
            else if(baseRptDefSetBookMap.containsKey(rptCode)){
                log.debug("根据账套匹配到模板" + rptCode);
                rptlist.add(baseRptDefSetBookMap.get(rptCode));
            }else{
                log.debug("根据报表代码匹配到模板" + rptCode);
                rptlist.add(baseRptDefMap.get(rptCode));
            }

            if (rptlist.isEmpty()) {
                result.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                result.setMessage("no matching report");
                return result;
            } else {
                BaseRptDefDTO rpt = rptlist.get(0);
                rptId = rpt.getBaseRptDefId();
            }
        }

        if (!errorCheck) {
            Date paramDate = DateUtil.parseSimpleStringDate(requestJson.getRptDate());
            SearchContextDTO sCond = new SearchContextDTO();
            sCond.eq(rptTmplService.FIELD_RPT_ID, rptId);
            List<BaseRptTmplDTO> tmpls = rptTmplService.selectDefault(sCond);
            ArrayList<FileObjDTO> fileList = new ArrayList<>();
            ArrayList<ReportInfoDTO> rptinfoList = new ArrayList<>();
            if (!tmpls.isEmpty()) {
                for (BaseRptTmplDTO tmpl_ : tmpls) {
                    Date startDate = tmpl_.getStartdate();
                    Date endDate = tmpl_.getEnddate();
                    // startDate和endDate实际是Timestamp，不能直接用.equals(Date)
                    if (startDate.before(paramDate) || startDate.getTime() == paramDate.getTime()) {
                        if (endDate == null || endDate.after(paramDate)|| endDate.getTime() == paramDate.getTime()) {
                            ReportInfoDTO rptinfo = new ReportInfoDTO();
                            JSONArray jsonArray = JSONArray.fromString(String.valueOf(tmpl_.getFileID()));
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonobj = jsonArray.getJSONObject(i);
                                FileObjDTO obj = new FileObjDTO();
                                obj.setFileId(jsonobj.getString("id"));
                                obj.setFileName(jsonobj.getString("name"));
                                fileList.add(obj);
                            }
                            rptinfo.setDescription(tmpl_.getTmplDes());
                            rptinfo.setFiles(fileList);
                            rptinfo.setRptId(tmpl_.getRpt_id());
                            rptinfo.setTemplateCode(tmpl_.getTmplCode());
                            rptinfo.setTemplateId(tmpl_.getBaseRptTmplId());
                            rptinfo.setTemplateName(tmpl_.getBaseRptTmplName());
                            rptinfo.setTemplateType(tmpl_.getTmplType());
                            rptinfo.setVersion(tmpl_.getVersion());
                            rptinfo.setRptCode(requestJson.getRptCode());
                            rptinfo.setRptDate(requestJson.getRptDate());
                            rptinfoList.add(rptinfo);
                        }
                    }
                }
                result.setCode(String.valueOf(HttpStatus.SC_OK));
                result.setMessage("Get report templates successfully.");
                result.setResultList(rptinfoList);
            } else {
                result.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                result.setMessage("report not find.");
                result.setResultList(rptinfoList);
            }
        }
        return result;
    }

    /*** 执行getRptName操作
 * @param rptCode 代码
 * @return 返回字符串结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public static String getRptName(String rptCode) throws Throwable {
        IBaseRptDefService rptSrv =  SpringContextHolder.getBean(IBaseRptDefService.class);
        IBaseRptTmplService tmplSrv =  SpringContextHolder.getBean(IBaseRptTmplService.class);
        SearchContextDTO cond = new SearchContextDTO();
        cond.eq(rptSrv.FIELD_RPT_CODE, rptCode);
        List<BaseRptDefDTO> rpts = rptSrv.selectDefault(cond);
        if (!rpts.isEmpty()) {

            String templateId = rpts.get(0).getBaseRptDefId();

            BaseRptTmplDTO templ = new BaseRptTmplDTO();

            List<Object> sp = new ArrayList<>();
            sp.add(templateId);
            DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
            sp.add(format.parseObject(format.format(new Date())));
            sp.add(format.parseObject(format.format(new Date())));

            List<BaseRptTmplDTO> list = tmplSrv.executeSelectSQL(
                    "SELECT * FROM T_BASE_RPT_TMPL t1 WHERE t1.IS_VALID = 1 and t1.RPT_ID = ?  and t1.STARTDATE <= ? and (t1.ENDDATE IS NULL OR t1.ENDDATE>?)",
                    sp);
            if (!list.isEmpty()) {
                templ = list.get(0);
            }
            if (templ.getFileID() == null) {
                throw new DataEntityRuntimeException(null, "模板没有找到或模板定义中没有上传模板文件");
            }

            IFileService fileService =  SpringContextHolder.getBean(IFileService.class);
            JSONArray data = JSONArray.fromString(templ.getFileID());
            JSONObject fileJson = JSONObject.fromString(data.getString(0));
            String fileId = fileJson.getString("id");
            if (fileId == null) {
                throw new DataEntityRuntimeException(null, "模板文件id为空");
            }

            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(fileService.FIELD_FILE_ID, fileId);
            FileDTO file =  fileService.selectOne(searchContextDTO, true);

            if (file.getFileName() == null) {
                throw new DataEntityRuntimeException(null, "模板没有找到或模板定义中没有上传模板文件");
            }
            if (file.getReserver3() == null) {
                throw new DataEntityRuntimeException(null, "模板文件还没有生效");
            }
            return file.getReserver3();
        }
        return null;
    }

    /*** 执行getFineReportToken操作
 * @param username 名称
 * @return 返回RestResult类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    @GetMapping(value = "/finereporttoken.do", produces = { "application/json;charset=UTF-8" })
    public RestResult getFineReportToken(@RequestParam String username) throws Exception {
        RestResult result = new RestResult();
        if(!StringUtils.isNullOrEmpty(frName)) {
            username = frName;
        }
        try {
            HashMap<String, String> hashMap = new HashMap<>();
            if(StringUtils.isNullOrEmpty(securityKey)) {
                result.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                result.setMessage("Finereport RSA Key is not found!");
            }else {
                boolean isNationalSecretAlgorithmEnabled=ServiceContext.isNationalSecretAlgorithmEnabled();;
				ServiceContext.setNationalSecretAlgorithmEnabled(false);
				String token = SecurityUtil.encryptRSA2048(username.toLowerCase(), securityKey);
				ServiceContext.setNationalSecretAlgorithmEnabled(isNationalSecretAlgorithmEnabled);
                log.debug("FineReport token before URLEncoder: " + token);
                String encodedToken = URLEncoder.encode(token, "UTF-8");
                log.debug("FineReport token after URLEncoder: " + encodedToken);
                hashMap.put("token", encodedToken);
                result.setCode(String.valueOf(HttpStatus.SC_OK));
                result.setMessage("Get Finereport sso token successfully.");
                result.setResultList(hashMap);
            }
        } catch (IllegalArgumentException | SecurityException e) {
            // 捕获特定异常并记录详细信息
            log.error("Error occurred while generating FineReport token: ", e);
            result.setCode(String.valueOf(HttpStatus.SC_INTERNAL_SERVER_ERROR));
            result.setMessage("Get Finereport SSO token failed! Details: " + e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常并记录详细信息
            log.error("Unexpected error occurred: ", e);
            result.setCode(String.valueOf(HttpStatus.SC_INTERNAL_SERVER_ERROR));
            result.setMessage("Get Finereport SSO token failed!");
        }
        return result;
    }

    /*** 执行getRptTmplDetail操作
 * @param templateId 唯一标识符字符串
 * @return 返回RestResult类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @GetMapping(value = "/rpttmpldetail.do", produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public RestResult getRptTmplDetail(@RequestParam String templateId) throws Throwable {
        RestResult result = new RestResult();
        try {
            if (templateId == null) {
                throw new DataEntityRuntimeException(null, "模板id不能为空");
            }

            BaseRptTmplDTO templ = rptTmplService.get(templateId);
            if (templ.getFileID() == null) {
                throw new DataEntityRuntimeException(null, "模板没有找到或模板定义中没有上传模板文件");
            }

            IFileService fileService =  SpringContextHolder.getBean(IFileService.class);
            JSONArray data = JSONArray.fromString(templ.getFileID());
            JSONObject fileJson = JSONObject.fromString(data.getString(0));
            String fileId = fileJson.getString("id");
            if (fileId == null) {
                throw new DataEntityRuntimeException(null, "模板文件id为空");
            }
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(fileService.FIELD_FILE_ID, fileId);
            FileDTO file = fileService.selectOne(searchContextDTO, true);

            if (file.getFileName() == null) {
                throw new DataEntityRuntimeException(null, "模板没有找到或模板定义中没有上传模板文件");
            }
            if (file.getReserver3()== null) {
                throw new DataEntityRuntimeException(null, "模板文件还没有生效");
            }
            List<ReportFileInfoDTO> filesList = new ArrayList<>();
            ReportFileInfoDTO fileInfo = new ReportFileInfoDTO();
            fileInfo.setRptPath(file.getReserver3());
            result.setCode(String.valueOf(HttpStatus.SC_OK));
            filesList.add(fileInfo);
            result.setResultList(filesList);
            return result;
        } catch (Exception e) {
            return returnErro(e);
        }
    }

    /*** 获取RptUrl的值
 * @return 返回字符串结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public static String getRptUrl() throws Throwable {
        IBaseSubSystemService baseSubSystem = SpringContextHolder.getBean(IBaseSubSystemService.class);
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(baseSubSystem.FIELD_ENABLE, "1");
        sc.eq(baseSubSystem.FIELD_IS_VALID, "1");
        List<BaseSubSystemDTO> baseSubSystems = baseSubSystem.selectDefault(sc);
        for (BaseSubSystemDTO system : baseSubSystems) {
            String subSysCode = system.getSub_sys_code();
            if ("RPT".equals(subSysCode)) {
                return system.getFullUrl();
            }
        }
        return null;
    }

    /*** 执行getRptFilingSum操作
 * @param sumid 唯一标识符字符串
 * @return 返回Map<String,String>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @PostMapping(value = "/getRptFilingSum.do")
    public Map<String, String> getRptFilingSum(@RequestParam String sumid) throws Throwable {
        IBaseFilingSumService sumService = SpringContextHolder.getBean(IBaseFilingSumService.class);
        IBaseBizRulePeriodService rulePeriodService = SpringContextHolder.getBean(IBaseBizRulePeriodService.class);
        BaseFilingSumDTO fsum = sumService.get(sumid);

        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put("presumid", "");
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(rulePeriodService.FIELD_BASE_BIZ_RULE_PERIODID, fsum.getBaseBizRulePeriod());
        BaseBizRulePeriodDTO rulePeriod = rulePeriodService.selectOne(searchContextDTO, true);
        if (!ObjectUtils.isEmpty(rulePeriod)){
            Calendar rightNow = Calendar.getInstance();
            rightNow.setTime(rulePeriod.getSTART_DATE());
            rightNow.add(Calendar.DATE, -1);
            Timestamp ts = new Timestamp(rightNow.getTimeInMillis());
            searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(rulePeriodService.FIELD_END_DATE, ts);
            searchContextDTO.eq(rulePeriodService.FIELD_PERIOD_TYPE, rulePeriod.getPERIOD_TYPE());
            BaseBizRulePeriodDTO rulePeriod2 = rulePeriodService.selectOne(searchContextDTO, true);
            if (!ObjectUtils.isEmpty(rulePeriod2)) {
                searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(sumService.FIELD_ORG_ID_DATA, fsum.getOrgId4Data());
                searchContextDTO.eq(sumService.FIELD_BASE_BIZ_RULE_PERIOD, rulePeriod2.getBaseBizRulePeriodid());
                BaseFilingSumDTO prefsum = sumService.selectOne(searchContextDTO, true);
                if (!ObjectUtils.isEmpty(prefsum)) {
                    hashMap.put("presumid", prefsum.getBaseFilingSumId());
                }

            }

        }
        return hashMap;
    }

    /*** 执行getReportPathFR操作
 * @param requestJson 请求对象
 * @return 返回RestResult类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @PostMapping(value = "/getReportPathFR.do", produces = {"application/json;charset=UTF-8"})
    public RestResult getReportPathFR(@RequestBody ReportInfoDTO requestJson)
            throws Throwable {
        RestResult restResult = new RestResult();
        if ("NORM".equals(requestJson.getFuncType())) {
            if (StringUtils.isNullOrEmpty(requestJson.getRptCode())) {
                restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                restResult.setMessage("report code is missing!");
                return restResult;
            }
            IBaseRptDefService defService = SpringContextHolder.getBean(IBaseRptDefService.class);
            SearchContextDTO sCond = new SearchContextDTO();
            sCond.eq(defService.FIELD_RPT_CODE, requestJson.getRptCode());
            sCond.nvl(defService.FIELD_DEF_CONID);
            List<BaseRptDefDTO> rptDefs = defService.selectDefault(sCond);
            if (rptDefs.size() == 1) {
                if (StringUtils.isNullOrEmpty(requestJson.getRptDate())) {
                    restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                    restResult.setMessage("request param rptDate missing!");
                    return restResult;
                }
                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(rptTmplService.FIELD_RPT_ID, rptDefs.get(0).getBaseRptDefId());
                List<BaseRptTmplDTO> rptTmpls = rptTmplService.selectDefault(searchContextDTO);
                List<ReportInfoDTO> rptinfoList = new ArrayList<>();
                for (BaseRptTmplDTO baseRptTmpl : rptTmpls) {
                    Date paramDate = DateUtil.parse(requestJson.getRptDate());
                    Date startDate = baseRptTmpl.getStartdate();
                    Date endDate = baseRptTmpl.getEnddate();
                    if (baseRptTmpl.getStartdate() != null) {
                        if (startDate.before(paramDate) || startDate == paramDate) {
                            if (endDate == null || endDate.after(paramDate)) {
                                rptinfoList = setRptInfo(baseRptTmpl, requestJson.getRptCode(),
                                        requestJson.getRptDate());
                            }
                            restResult.setCode(String.valueOf(HttpStatus.SC_OK));
                            restResult.setMessage("Get report templates successfully.");
                            restResult.setResultList(rptinfoList);
                            return restResult;
                        } else {
                            restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                            restResult.setMessage("no valid date report not find.");
                            restResult.setResultList(rptinfoList);
                            return restResult;
                        }
                    } else {
                        restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                        restResult.setMessage("template record startdate missing! msg:"
                                + baseRptTmpl.getBaseRptTmplName() + "/" + baseRptTmpl.getBaseRptTmplId());
                        return restResult;
                    }
                }

            } else if (rptDefs.size() > 1) {
                restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                restResult.setMessage("multiple def records in same name!");
                return restResult;
            } else {
                restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                restResult.setMessage("no def record!");
                return restResult;
            }
        } else if ("PAYER".equals(requestJson.getFuncType())) {
            if (StringUtils.isNullOrEmpty(requestJson.getFilingType())
                    || StringUtils.isNullOrEmpty(requestJson.getTaxType())
                    || StringUtils.isNullOrEmpty(requestJson.getRptType())
                    || StringUtils.isNullOrEmpty(requestJson.getTaxPayerId())) {
                restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                restResult.setMessage("No Valid Param Set!");
                return restResult;
            }

            IBaseRptGroupService groupService = SpringContextHolder.getBean(IBaseRptGroupService.class);
            SearchContextDTO sCond = new SearchContextDTO();
            sCond.eq(groupService.FIELD_TAX_TYPE, requestJson.getTaxType());
            BaseRptGroupDTO rptGroup = null;
            if (groupService.selectDefault(sCond).size() == 1) {
                rptGroup = groupService.selectDefault(sCond).get(0);
            }
            String validConId = getValidConId(rptGroup, requestJson.getTaxPayerId());
            if ("FALSE".equals(validConId)) {
                restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                restResult.setMessage(
                        "CURR TAX_PAYER_ID:\"" + requestJson.getTaxPayerId() + "\" HAS NO LINK TO ANY LEAF POINT");
                return restResult;
            } else {
                SearchContextDTO sCond2 = new SearchContextDTO();
                sCond2.eq(rptDefService.FIELD_RPT_CODE, requestJson.getRptCode());
                sCond2.eq(rptDefService.FIELD_FILING_TYPE, requestJson.getFilingType());
                sCond2.eq(rptDefService.FIELD_TAX_TYPE, requestJson.getTaxType());
                sCond2.eq(rptDefService.FIELD_RPT_TYPE, requestJson.getRptType());
                sCond2.eq(rptDefService.FIELD_DEF_CONID, validConId);
                List<BaseRptDefDTO> rptDefs = rptDefService.selectDefault(sCond);
                if (rptDefs.size() == 1) {
                    if (StringUtils.isNullOrEmpty(requestJson.getRptDate())) {
                        restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                        restResult.setMessage("request param rptDate missing!");
                        return restResult;
                    }
                    SearchContextDTO sCond3 = new SearchContextDTO();
                    sCond3.eq(rptTmplService.FIELD_RPT_ID, rptDefs.get(0).getBaseRptDefId());
                    List<BaseRptTmplDTO> rptTmpls = rptTmplService.selectDefault(sCond3);
                    ArrayList<ReportInfoDTO> rptinfoList = new ArrayList<>();
                    for (BaseRptTmplDTO baseRptTmpl : rptTmpls) {
                        Date paramDate = DateUtil.parse(requestJson.getRptDate());
                        Date startDate = baseRptTmpl.getStartdate();
                        Date endDate = baseRptTmpl.getEnddate();
                        if (baseRptTmpl.getStartdate() != null) {
                            if (startDate.before(paramDate) || startDate == paramDate) {
                                if (endDate == null || endDate.after(paramDate)) {
                                    rptinfoList = setRptInfo(baseRptTmpl, requestJson.getRptCode(),
                                            requestJson.getRptDate());
                                }
                                restResult.setCode(String.valueOf(HttpStatus.SC_OK));
                                restResult.setMessage("Get report templates successfully.");
                                restResult.setResultList(rptinfoList);
                                return restResult;
                            } else {
                                restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                                restResult.setMessage("no valid date report not find.");
                                restResult.setResultList(rptinfoList);
                                return restResult;
                            }
                        } else {
                            restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                            restResult.setMessage("template record startdate missing! msg:"
                                    + baseRptTmpl.getBaseRptTmplName() + "/" + baseRptTmpl.getBaseRptTmplId());
                            return restResult;
                        }
                    }
                } else if (rptDefs.size() > 1) {
                    restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                    restResult.setMessage("multiple def records in same name!");
                    return restResult;
                } else {
                    restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
                    restResult.setMessage("no def record!");
                    return restResult;
                }
            }
        } else {
            restResult.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
            restResult.setMessage("funcType is null!");
            return restResult;
        }
        return restResult;
    }

    private RestResult returnErro(Exception e) {
        RestResult result = new RestResult();
        result.setCode(String.valueOf(HttpStatus.SC_BAD_REQUEST));
        result.setMessage(e.getMessage() == null ? "ibz没有查询到数据,错误的主键" : e.getMessage());
        return result;
    }

    private static ArrayList<ReportInfoDTO> setRptInfo(BaseRptTmplDTO baseRptTmpl, String rptCode, String rptDate) {
        ReportInfoDTO rptinfo = new ReportInfoDTO();
        ArrayList<ReportInfoDTO> rptinfoList = new ArrayList<>();
        rptinfo.setDescription(baseRptTmpl.getTmplDes());
        rptinfo.setFiles(getFileJson(baseRptTmpl.getFileID()));
        rptinfo.setRptId(baseRptTmpl.getRpt_id());
        rptinfo.setTemplateCode(baseRptTmpl.getTmplCode());
        rptinfo.setTemplateId(baseRptTmpl.getBaseRptTmplId());
        rptinfo.setTemplateName(baseRptTmpl.getBaseRptTmplName());
        rptinfo.setTemplateType(baseRptTmpl.getTmplType());
        rptinfo.setVersion(baseRptTmpl.getVersion());
        rptinfo.setRptCode(rptCode);
        rptinfo.setRptDate(rptDate);
        rptinfoList.add(rptinfo);
        return rptinfoList;
    }

    private static List<FileObjDTO> getFileJson(String fileId) {
        List<FileObjDTO> fileList = new ArrayList<>();
        JSONArray jsonArray = JSONArray.fromString(String.valueOf(fileId));
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonobj = jsonArray.getJSONObject(i);
            FileObjDTO obj = new FileObjDTO();
            obj.setFileId(jsonobj.getString("id"));
            obj.setFileName(jsonobj.getString("name"));
            fileList.add(obj);
        }
        return fileList;
    }

    private static String getValidConId(BaseRptGroupDTO rptGroup, String taxPayerId) throws Throwable {
        String validConId = "";
        if(rptGroup == null) {
            return "FALSE";
        }
        IBaseRptGroupSetService groupSetService = SpringContextHolder.getBean(IBaseRptGroupSetService.class);
        SearchContextDTO sCond2 = new SearchContextDTO();
        sCond2.eq(groupSetService.FIELD_GROUP_HEADID, rptGroup.getBaseRptGroupId());
        List<BaseRptGroupSetDTO> payerList = groupSetService.selectDefault(sCond2);
        boolean stopLoop = false;
        for (BaseRptGroupSetDTO payerJ_ : payerList) {
            JSONArray payerTrans = JSONArray.fromObject(payerJ_.getTax_payer_json());
            Object[] payerObjArray = payerTrans.toArray();
            for (int count = 0; count < payerObjArray.length; count++) {
                JSONObject payerId = JSONObject.fromObject(payerObjArray[count]);
                if (payerId == null || "null".equals(payerId.toString())) {
                    continue;
                }
                Object taxPayerId_ = payerId.get("tax_payer_id");
                if (taxPayerId_.toString().equals(taxPayerId)) {
                    validConId = payerJ_.getBaseRptGroupSetId();
                    stopLoop = true;
                    break;
                }
            }
            // if success and get id
            if (stopLoop)
                break;
        }
        // if failure and throw exception
        if (!stopLoop) {
            validConId = "FALSE";
        }
        return validConId;
    }
}