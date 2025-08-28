package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.base.service.impl.BaseTaxPayerServiceImpl;
import com.deloitte.tms.base.core.extensions.custom.IBaseTaxPayerNotificationService;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseMobileService;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseOrgService;
import com.deloitte.tms.base.core.extensions.custom.enums.BaseNotificationTypeEnum;
import com.deloitte.tms.base.core.extensions.leqi.bean.QueryTaxpayerBaseInfoJcxxResponseModel;
import com.deloitte.tms.base.core.extensions.leqi.bean.QueryTaxpayerBaseInfoRequestModel;
import com.deloitte.tms.base.core.extensions.leqi.bean.QueryTaxpayerBaseInfoResponseModel;
import com.deloitte.tms.base.core.extensions.leqi.service.LeqiInterfaceService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.base.BaseOrgService;
import com.deloitte.tms.core.service.base.BaseTaxPayerService;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tms.core.vo.OrgVo;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseSms;
import com.deloitte.tms.dminterface.entity.TaxEnterpriseSmsResponseBean;
import com.deloitte.tms.dminterface.service.TaxEnterpriseService;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import net.ibizsys.runtime.util.EntityBase;
import net.ibizsys.runtime.util.IEntity;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.h2.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Priority;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Priority(100)
@Service
@Slf4j
public class BaseTaxPayerServiceImplEx extends BaseTaxPayerServiceImpl {

	private Map<String, String> codeItemMap;
	private LinkedHashMap<String, String> codeNameMap;

	@Value("${ibiz.filePath:/app/temppath/}")
	private String fileTemppathRoot;

	@Autowired
	IBaseOrgService baseOrgService;

	@Autowired
	IBaseTaxInfStaffService baseTaxInfStaffService;

	@Autowired
	IBaseTaxPayerService baseTaxPayerService;

	@Autowired
	IEnterpriseDepartmentInfService departmentInfService;

	@Autowired
	IEnterpriseSeniorManInfService seniorManInfService;

	@Autowired
	IBaseTaxPayerCatService catService;

	@Autowired
	IBaseTaxPayerRuleService ruleService;

	@Autowired
	IBaseTaxPayerDetService detService;

	@Autowired
	IBaseTaxPayerReliefService reliefService;

	@Autowired
	IBasePayerCreditService creditService;

	@Autowired
	IBaseLegalSharehService sharehService;

	@Autowired
	IBaseBankAccountService baseBankAccountService;

	@Autowired
	IRegionCodeService regionCodeService;

	@Autowired
	BaseOrgService coreBaseOrgService;
	@Autowired
	BaseTaxPayerService coreBaseTaxPayerService;

	@Autowired
	private LeqiInterfaceService leqiInterfaceService;

	private final ThreadLocal<BaseTaxPayerDTO> removedPayer = new ThreadLocal<>();

	IBaseTaxPayerNotificationService notificationService;

	private IBaseTaxPayerNotificationService getNotificationService() {
		if (notificationService == null) {
			notificationService = ServiceFactory.getService(IBaseTaxPayerNotificationService.class);
		}
		return notificationService;
	}

	@Override
	protected void onBeforeCreate(BaseTaxPayerDTO et) throws Throwable {
		checkRegionCode(et);
		et.setBase_tax_payername(et.getBase_tax_payername().trim());
		et.setRegistrationContactAddr(et.getRegistrationContactDeta());
		super.onBeforeCreate(et);
	}

	@Override
	protected void onBeforeUpdate(BaseTaxPayerDTO et) throws Throwable {
		// checkRegionCode(et);
		et.setBase_tax_payername(et.getBase_tax_payername().trim());
		et.setRegistrationContactAddr(et.getRegistrationContactDeta());
		super.onBeforeUpdate(et);
	}

	@Override
	protected void onAfterCreate(BaseTaxPayerDTO et) throws Throwable {
		super.onAfterCreate(et);
		getNotificationService().sendMsg(Collections.singletonList(et), BaseNotificationTypeEnum.CREATE);
		coreBaseTaxPayerService.clearCache();
	}

	@Override
	protected void onAfterUpdate(BaseTaxPayerDTO et) throws Throwable {
		super.onAfterUpdate(et);
		getNotificationService().sendMsg(Collections.singletonList(et), BaseNotificationTypeEnum.UPDATE);
		coreBaseTaxPayerService.clearCache();
	}

	@Override
	protected void onBeforeRemove(String key) throws Throwable {
		removedPayer.set(this.get(key));
		super.onBeforeRemove(key);
	}

	@Override
	protected void onAfterRemove(String key) throws Throwable {
		super.onAfterRemove(key);
		if (removedPayer.get() != null) {
			BaseTaxPayerDTO dto = removedPayer.get();
			getNotificationService().sendMsg(Collections.singletonList(dto), BaseNotificationTypeEnum.REMOVE);
            removedPayer.remove();
			coreBaseTaxPayerService.clearCache();
		}
	}

	/*** 执行fetchSelectCurTaxpayer操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseTaxPayerDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Page<BaseTaxPayerDTO> fetchSelectCurTaxpayer(ISearchContextDTO dto) throws Throwable {
		Page<BaseTaxPayerDTO> page = super.fetchSelectCurTaxpayer(dto);
		// 组织隔离
		AuthenticationUser authenticationUser = AuthenticationUser.getAuthenticationUser();
		if (authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()) != null && authenticationUser.getSessionParam(CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation()).equals(1)) {
			String isolationOrgs = "";
			// 根据统一资源分配的角色 过滤
			String isolationUnites;
			ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
			if (requestAttributes != null) {
				isolationUnites = requestAttributes.getRequest().getHeader("srfisolation");

			if (org.apache.commons.lang3.StringUtils.isNotEmpty(isolationUnites)) {
				IR8SystemGatewayUAAUtils systemGatewayUAAUtils = SpringContextHolder.getBean(IR8SystemGatewayUAAUtils.class);
				List<String> uniReses = systemGatewayUAAUtils.getSysUnireses();
				String finalIsolationUnites = isolationUnites;
				Optional<String> optional = uniReses.stream().filter(unires -> unires.contains(String.format("SRFISOLATION|%s", finalIsolationUnites))).findAny();
				if (optional.isPresent()) {
					isolationOrgs = optional.get().split("\\|")[3];
				}
			} else {
				Object isolationOrgObj = requestAttributes.getRequest().getHeader("srfisolationorg");
				if (isolationOrgObj != null) {
					isolationOrgs = String.valueOf(isolationOrgObj);
				}
			}
			}
			List<String> isolationOrgList = Arrays.asList(isolationOrgs.split(","));
			List<BaseTaxPayerDTO> results = page.getContent().stream().filter(taxPayerDTO -> {
				if (!isolationOrgList.contains(taxPayerDTO.getOrgId4Data())) return false;
				OrgVo orgVo = coreBaseOrgService.getOrgVoByOrgId(taxPayerDTO.getOrgId4Data());
                return orgVo != null && orgVo.isValidFlag() && !orgVo.isVirtualFlag();
            }).collect(Collectors.toList());
			return new PageImpl(results, dto.getPageable() != null ? dto.getPageable() : PageRequest.of(0, 10), results.size());
		}
		return page;
	}

	@Override
	protected void onSyncData(BaseTaxPayerDTO baseTaxPayer) throws Throwable {
		JSONObject obj = new JSONObject();
		setSyncValues(obj, baseTaxPayer);
	}

	@Override
	protected void onSyncTaxPayer(BaseTaxPayerDTO dto) throws Throwable {
		this.get(dto, false);
		// 更新纳税主体信息
		QueryTaxpayerBaseInfoRequestModel requestModel = new QueryTaxpayerBaseInfoRequestModel();
		requestModel.setNsrsbh(dto.getTaxPayerCode());
		QueryTaxpayerBaseInfoResponseModel responseModel = leqiInterfaceService.queryTaxpayerBaseInfo(requestModel);
		QueryTaxpayerBaseInfoJcxxResponseModel jcxx = responseModel.getJcxx();
		if (jcxx == null) {
			throw new BusinessException("纳税主体信息查询结果为空：" + dto.getTaxPayerCode());
		}
		// 登记序号
		dto.setRegNo(jcxx.getDjxh());
		// BASE_TAX_PAYER.BASE_TAX_PAYERNAME	nsrmc	纳税人名称
		dto.setBase_tax_payername(jcxx.getNsrmc());
		// BASE_TAX_PAYER.TAX_PAYER_CODE	nsrsbh	纳税人识别号/统一社会信用代码
		dto.setTaxPayerCode(jcxx.getNsrsbh());
		// BASE_TAX_PAYER.STATE_AGENCY	zgswskfjmc	税务机关名称
		dto.setStateAgency(jcxx.getZgswskfjmc());
		// BASE_TAX_PAYER.LEGAL_REPRESENTATIVE	fddbrxm	法人名称(法定代表人姓名)
		dto.setLegalRepresentative(jcxx.getFddbrxm());
		// BASE_TAX_PAYER.FIN_CONTACT	cwfzrxm	财务负责人姓名
		dto.setFinContact(jcxx.getCwfzrxm());
		// BASE_TAX_PAYER.BUSINESS_CONTACT_DETAILED	scjydz	生产经营地址
		dto.setBusinessContactDeta(jcxx.getScjydz());
		// BASE_TAX_PAYER.TAX_PAYER_TYPE	nsrlx	纳税人类型标签
		dto.setTaxPayerType(jcxx.getNsrlx());

		this.update(dto);
	}

	/*** 执行checkRegionCode操作
 * @param baseTaxPayer 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public void checkRegionCode(BaseTaxPayerDTO baseTaxPayer) throws Throwable {
		// 查询所有REGION_CODE数据
		List<RegionCodeDTO> list = regionCodeService.selectDefault(new SearchContextDTO());
		Map<String, List<RegionCodeDTO>> map = new HashMap<>();
		for (RegionCodeDTO regionCode : list) {
			List<RegionCodeDTO> listFor = new ArrayList<>();
            if (map.get(regionCode.getRegionCodeName()) != null) {
                listFor = map.get(regionCode.getRegionCodeName());
            }
            listFor.add(regionCode);
            map.put(regionCode.getRegionCodeName(), listFor);
        }
		String registrationCountry = baseTaxPayer.getRegisteredCountry();
		String registrationProvince = baseTaxPayer.getRegistrationContactProv();
		String registrationCity = baseTaxPayer.getRegistrationContactCity();
		String registrationArea = baseTaxPayer.getRegistrationContactArea();
		List<RegionCodeDTO> listReCountry = map.get(registrationCountry);
		List<RegionCodeDTO> listReProvince = map.get(registrationProvince);
		List<RegionCodeDTO> listReCity = map.get(registrationCity);
		List<RegionCodeDTO> listReArea = map.get(registrationArea);
		if (!StringUtils.isNullOrEmpty(registrationCountry) && (null == listReCountry || listReCountry.isEmpty())) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，未匹配到注册地国家!"));
		}
		if (!StringUtils.isNullOrEmpty(registrationProvince) && (null == listReProvince || listReProvince.isEmpty())) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，未匹配到注册省级行政区!"));
		}
		if (!StringUtils.isNullOrEmpty(registrationCity) && (null == listReCity || listReCity.isEmpty())) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，未匹配到注册地级行政区!"));
		}
		if (!StringUtils.isNullOrEmpty(registrationArea) && (null == listReArea || listReArea.isEmpty())) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，未匹配到注册县级行政区!"));
		}
		if (!StringUtils.isNullOrEmpty(registrationCountry) && !StringUtils.isNullOrEmpty(registrationProvince)) {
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
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，注册地国家和注册省级行政区未能关联成功!"));
			}
		}
		if (!StringUtils.isNullOrEmpty(registrationProvince) && !StringUtils.isNullOrEmpty(registrationCity)) {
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
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，注册省级行政区和注册地级行政区未能关联成功!"));
			}
		}
		if (!StringUtils.isNullOrEmpty(registrationProvince) && !StringUtils.isNullOrEmpty(registrationCity) && !StringUtils.isNullOrEmpty(registrationArea)) {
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
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，注册地级行政区和注册县级行政区未能关联成功!"));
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
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("", "保存失败，注册地级行政区和注册县级行政区未能关联成功!"));
			}
		}

		String businessCountry = baseTaxPayer.getBusinessCountry();
		String businessProvince = baseTaxPayer.getBusinessProv();
		String businessCity = baseTaxPayer.getBusinessCity();
		String businessArea = baseTaxPayer.getBusinessArea();
		List<RegionCodeDTO> listBuCountry = map.get(businessCountry);
		List<RegionCodeDTO> listBuProvince = map.get(businessProvince);
		List<RegionCodeDTO> listBuCity = map.get(businessCity);
		List<RegionCodeDTO> listBuArea = map.get(businessArea);
		if (!StringUtils.isNullOrEmpty(businessCountry) && (null == listBuCountry || listBuCountry.isEmpty())) {
			throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，未匹配到经营地国家!"));
		}
		if (!StringUtils.isNullOrEmpty(businessProvince) && (null == listBuProvince || listBuProvince.isEmpty())) {
			throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，未匹配到经营省级行政区!"));
		}
		if (!StringUtils.isNullOrEmpty(businessCity) && (null == listBuCity || listBuCity.isEmpty())) {
			throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，未匹配到经营地级行政区!"));
		}
		if (!StringUtils.isNullOrEmpty(businessArea) && (null == listBuArea || listBuArea.isEmpty())) {
			throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，未匹配到经营县级行政区!"));
		}
		if (!StringUtils.isNullOrEmpty(businessCountry) && !StringUtils.isNullOrEmpty(businessProvince)) {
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
				throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，经营地国家和经营省级行政区未能关联成功!"));
			}
		}
		if (!StringUtils.isNullOrEmpty(businessProvince) && !StringUtils.isNullOrEmpty(businessCity)) {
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
				throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，经营省级行政区和经营地级行政区未能关联成功!"));
			}
		}
		if (!StringUtils.isNullOrEmpty(businessProvince) && !StringUtils.isNullOrEmpty(businessCity) && !StringUtils.isNullOrEmpty(businessArea)) {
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
				throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，经营地级行政区和经营县级行政区未能关联成功!"));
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
				throw new Exception(UserContext.getCurrent().getLocalization("", "保存失败，经营地级行政区和经营县级行政区未能关联成功!"));
			}
		}
	}

	/*** 执行setSyncValues操作
 * @param obj 参数
 * @param baseTaxPayer 参数
 */
	public void setSyncValues(JSONObject obj, BaseTaxPayerDTO baseTaxPayer) {
		obj.put("base_tax_payerid", baseTaxPayer.getBase_tax_payerid());
		obj.put("base_tax_payername", baseTaxPayer.getBase_tax_payername());
		obj.put("biz_reg_code", baseTaxPayer.getBizRegCode());
		obj.put("tax_payer_code", baseTaxPayer.getTaxPayerCode());
		obj.put("industry_type", baseTaxPayer.getIndustryType());
		obj.put("business_scope_id", baseTaxPayer.getBusinessScopeId());
		obj.put("registration_type_id", baseTaxPayer.getRegistrationTypeId());
		obj.put("cap_currency", baseTaxPayer.getCapCurrency());
		obj.put("reg_currency", baseTaxPayer.getRegCurrency());
		obj.put("registration_capital", baseTaxPayer.getRegistrationCapital());
		obj.put("reg_cap_invest", baseTaxPayer.getRegCapInvest());
		obj.put("registration_contact_address", baseTaxPayer.getRegistrationContactAddr());
		obj.put("registration_contact_phone", baseTaxPayer.getRegistrationContactPhone());
		obj.put("bank_branch_name", baseTaxPayer.getBankBranchName());
		obj.put("start_date", baseTaxPayer.getStartDate());
		obj.put("end_date", baseTaxPayer.getEndDate());
		obj.put("local_agency", baseTaxPayer.getLocalAgency());
		obj.put("state_agency", baseTaxPayer.getStateAgency());
		obj.put("bank_account_num", baseTaxPayer.getBankAccountNum());
		obj.put("post_code", baseTaxPayer.getTaxPayerCode());
		obj.put("tax_payer_type", baseTaxPayer.getTaxPayerType());
		obj.put("IS_COLLECTIVE", baseTaxPayer.getIsCollective());
		obj.put("INDUSTRY_LEVEL3", baseTaxPayer.getIndustry_level3());
		obj.put("INDUSTRY_LEVEL2", baseTaxPayer.getIndustry_level2());
		obj.put("INDUSTRY_LEVEL1", baseTaxPayer.getIndustry_level1());
		obj.put("INDUSTRY_LEVEL_TOP", baseTaxPayer.getIndustry_level_top());
		obj.put("COLLECTIVE_TYPE", baseTaxPayer.getCollectiveType());
		obj.put("LISTED_COMPANY", baseTaxPayer.getListedCompany());
		obj.put("OVERSEAS_AFFILIATED", baseTaxPayer.getOverseasAffiliated());
		obj.put("RESTRICTED_AND_PROHIBITED", baseTaxPayer.getRestrictedAndProhibited());
		obj.put("TOTAL_ASSETS", baseTaxPayer.getTotalAssets());
		obj.put("STAFF_NO", baseTaxPayer.getStaffNo());
		obj.put("IS_ENABLE", baseTaxPayer.getIsEnable());
		obj.put("BASE_TAX_PAYERID", baseTaxPayer.getBase_tax_payerid());
		obj.put("BIZ_REG_CODE", baseTaxPayer.getBizRegCode());
		obj.put("ENABLE", baseTaxPayer.getIsEnable());
		obj.put("ORG_ID_DATA", baseTaxPayer.getOrgId4Data());
		obj.put("TAX_RATIO", baseTaxPayer.getTaxRatio());
		obj.put("NON_PROFIT_ORG", baseTaxPayer.getNonProfitOrg());
		obj.put("EQUITY_INVESTMENT", baseTaxPayer.getEquityInvestment());
		obj.put("ACC_RULE_TYPE", baseTaxPayer.getAccRuleType());
	}

	/*** 执行refreshOrgIdData操作
 * @param baseTaxpayerId 唯一标识符字符串
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public void refreshOrgIdData(String baseTaxpayerId) throws Throwable {
        log.info("开始更新当前纳税主体的org_id_data......{}", baseTaxpayerId);
		long startTime = System.currentTimeMillis();
		BaseTaxPayerDTO taxPayer = (BaseTaxPayerDTO) this.getDataEntityRuntime().createEntity();
		taxPayer.setBase_tax_payerid(baseTaxpayerId);
		this.get(taxPayer, true);
		Map<String, BaseOrgDTO> baseOrgMap = initBaseOrgMapByTaxpayerId(baseTaxpayerId);
		BaseOrgDTO baseOrg = baseOrgMap.get(baseTaxpayerId);
		String orgId = "*";
		String orgCode = "*";

		// 判断是否相同，相同则不处理
		if (baseOrg==null&&"*".equals(taxPayer.getOrgId4Data()) ||baseOrg!=null&&baseOrg.getBaseorgid().equals(taxPayer.getOrgId4Data())) {
			return;
		}

		if (baseOrg != null) {
			taxPayer.setOrgId4Data(baseOrg.getBaseorgid());
			taxPayer.setOrgCode4Data(baseOrg.getOrgCode());
			orgId = baseOrg.getBaseorgid();
			orgCode = baseOrg.getOrgCode();
			update(taxPayer);
		} else {
			taxPayer.setOrgId4Data(null);
			String sql = "update T_BASE_TAX_PAYER SET ORG_ID_DATA = '*' , ORG_CODE_DATA = '*' where BASE_TAX_PAYERID = '" + baseTaxpayerId + "'";
			this.executeSQL(sql, new ArrayList<>());
		}
		if (!StringUtils.isNullOrEmpty(taxPayer.getBase_tax_payerid())) {
			updateOrgId4Data(taxPayer.getBase_tax_payerid(), orgId, orgCode);
		}
		long endTime = System.currentTimeMillis();
        log.info("已经完成当前纳税主体的org_id_data...... {} ms {}", endTime - startTime, baseTaxpayerId);
	}

	private void updateOrgId4Data(String base_tax_payerid, String orgid4data, String orgCode) throws Throwable {
		String sqls = "update T_BASE_TAX_INF_STAFF SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where INF_STAFF = '" + base_tax_payerid + "'";
		baseTaxInfStaffService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_BANK_ACCOUNT SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where BANK_PAYER_ID = '" + base_tax_payerid + "'";
		baseBankAccountService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_ENTERPRISE_DEPARTMENT_INF SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where DEPARTMENT_INF = '" + base_tax_payerid + "'";
		departmentInfService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_ENTERPRISE_SENIOR_MAN_INF SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where SENIOR_MAN_INF = '" + base_tax_payerid + "'";
		seniorManInfService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_TAX_PAYER_CAT SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where PAYER_CAT_PAYER = '" + base_tax_payerid + "'";
		catService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_TAX_PAYER_RULE SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where BASE_TAX_PAYERID = '" + base_tax_payerid + "'";
		ruleService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_TAX_PAYER_DET SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where BASE_TAX_PAYERID = '" + base_tax_payerid + "'";
		detService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_TAX_PAYER_RELIEF SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where BASE_TAX_PAYERID = '" + base_tax_payerid + "'";
		reliefService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_PAYER_CREDIT SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where BASE_TAX_PAYERID = '" + base_tax_payerid + "'";
		creditService.executeSQL(sqls, new ArrayList<>());
		sqls = "update T_BASE_LEGAL_SHAREH SET ORG_ID_DATA = '" + orgid4data + "' , ORG_CODE_DATA = '"+orgCode+"' where BASE_TAX_PAYERID = '" + base_tax_payerid + "'";
		sharehService.executeSQL(sqls, new ArrayList<>());
	}

	/**
	 * 生成一个纳税主体id为key，组织为value的map，并且这个组织是该纳税主体下等级最高的。
	 *
	 * @return
	 * @throws Exception
	 */
	private Map<String, BaseOrgDTO> initBaseOrgMapByTaxpayerId(String taxPayerId) throws Throwable {
		Map<String, BaseOrgDTO> baseOrgMap = new HashMap<>();
		SearchContextDTO sxt = new SearchContextDTO();
		if (StringUtils.isNullOrEmpty(taxPayerId)) {
			sxt.nn(IBaseOrgService.FIELD_TAX_PAYER_ID);
		} else {
			sxt.eq(IBaseOrgService.FIELD_TAX_PAYER_ID, taxPayerId);
		}
		sxt.setPageable(PageRequest.of(0, 999999));
		sxt.setPageSort(Sort.by(Sort.Direction.ASC, IBaseOrgService.FIELD_UPDATEDATE));
		Page<BaseOrgDTO> orgs = baseOrgService.fetchDefault(sxt);
		for (BaseOrgDTO org : orgs.getContent()) {
			if("1".equals(org.getAttribute9())){
				baseOrgMap.put(org.getTax_payer_id(), org);
				continue;
			}
			if (baseOrgMap.get(org.getTax_payer_id()) != null) {
				if (!StringUtils.isNullOrEmpty(org.getLevelCode())) {
					int curLength = org.getLevelCode().length();
					if (!StringUtils.isNullOrEmpty(baseOrgMap.get(org.getTax_payer_id()).getLevelCode())) {
						int oldLength = baseOrgMap.get(org.getTax_payer_id()).getLevelCode().length();
						if (curLength < oldLength && !"1".equals(baseOrgMap.get(org.getTax_payer_id()).getAttribute9())) {
							baseOrgMap.put(org.getTax_payer_id(), org);
						}
					}
				}
			} else {
				baseOrgMap.put(org.getTax_payer_id(), org);
			}
		}
		return baseOrgMap;
	}

	/*** 执行onInitialize操作
 * @param baseTaxPayer 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public void onInitialize(BaseTaxPayerDTO baseTaxPayer) throws Throwable {
		log.info("开始更新纳税主体的org_id_data......");
		long startTime = System.currentTimeMillis();
		SearchContextDTO c = new SearchContextDTO();
		c.eq(BaseTaxPayerServiceImplEx.FIELD_ENABLE, EntityBase.BOOLEAN_TRUE);
		List<BaseTaxPayerDTO> taxPayerList = selectDefault(c);
		if (null == taxPayerList || taxPayerList.isEmpty()) {
			return;
		}

		Map<String, BaseOrgDTO> baseOrgMap = initBaseOrgMapByTaxpayerId("");
		List<BaseTaxInfStaffDTO> baseTaxInfStaffList = new ArrayList<>();
		List<BaseBankAccountDTO> baseBankAccountDTOList = new ArrayList<>();
		List<EnterpriseDepartmentInfDTO> enterpriseDepartmentInfDTOList = new ArrayList<>();
		List<EnterpriseSeniorManInfDTO> enterpriseSeniorManInfDTOList = new ArrayList<>();
		List<BaseTaxPayerRuleDTO> baseTaxPayerRuleDTOList = new ArrayList<>();
		List<BaseTaxPayerDetDTO> baseTaxPayerDetDTOList = new ArrayList<>();
		List<BaseTaxPayerReliefDTO> baseTaxPayerReliefDTOList = new ArrayList<>();
		List<BasePayerCreditDTO> basePayerCreditDTOList = new ArrayList<>();
		List<BaseLegalSharehDTO> baseLegalSharehDTOList = new ArrayList<>();
		List<BaseTaxPayerCatDTO> baseTaxPayerCatDTOList = new ArrayList<>();
		for (BaseTaxPayerDTO item : taxPayerList) {
			BaseOrgDTO baseOrg = baseOrgMap.get(item.getBase_tax_payerid());
			if (baseOrg != null) {
				SearchContextDTO dto = new SearchContextDTO();
				dto.eq(IBaseTaxInfStaffService.FIELD_INF_STAFF, item.getBase_tax_payerid());
				baseTaxInfStaffList = baseTaxInfStaffService.selectDefault(dto);
				for (BaseTaxInfStaffDTO baseTaxInfStaffDTO : baseTaxInfStaffList) {
					baseTaxInfStaffDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseTaxInfStaffDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				dto = new SearchContextDTO();
				dto.eq(IBaseBankAccountService.FIELD_BANK_PAYER_ID, item.getBase_tax_payerid());
				baseBankAccountDTOList = baseBankAccountService.selectDefault(dto);
				for (BaseBankAccountDTO baseBankAccountDTO : baseBankAccountDTOList) {
					baseBankAccountDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseBankAccountDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				dto = new SearchContextDTO();
				dto.eq(IEnterpriseDepartmentInfService.FIELD_DEPARTMENT_INF, item.getBase_tax_payerid());
				enterpriseDepartmentInfDTOList = departmentInfService.selectDefault(dto);
				for (EnterpriseDepartmentInfDTO enterpriseDepartmentInfDTO : enterpriseDepartmentInfDTOList) {
					enterpriseDepartmentInfDTO.setOrgId4Data(baseOrg.getBaseorgid());
					enterpriseDepartmentInfDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				dto = new SearchContextDTO();
				dto.eq(IEnterpriseSeniorManInfService.FIELD_SENIOR_MAN_INF, item.getBase_tax_payerid());
				enterpriseSeniorManInfDTOList = seniorManInfService.selectDefault(dto);
				for (EnterpriseSeniorManInfDTO enterpriseSeniorManInfDTO : enterpriseSeniorManInfDTOList) {
					enterpriseSeniorManInfDTO.setOrgId4Data(baseOrg.getBaseorgid());
					enterpriseSeniorManInfDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				dto = new SearchContextDTO();
				dto.eq(IBaseTaxPayerCatService.FIELD_PAYER_CAT_PAYER, item.getBase_tax_payerid());
				baseTaxPayerCatDTOList = catService.selectDefault(dto);
				for (BaseTaxPayerCatDTO baseTaxPayerCatDTO : baseTaxPayerCatDTOList) {
					baseTaxPayerCatDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseTaxPayerCatDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				dto = new SearchContextDTO();
				dto.eq(IBaseTaxPayerRuleService.FIELD_BASE_TAX_PAYERID, item.getBase_tax_payerid());
				baseTaxPayerRuleDTOList = ruleService.selectDefault(dto);
				for (BaseTaxPayerRuleDTO baseTaxPayerRuleDTO : baseTaxPayerRuleDTOList) {
					baseTaxPayerRuleDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseTaxPayerRuleDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				baseTaxPayerDetDTOList = detService.selectDefault(dto);
				for (BaseTaxPayerDetDTO baseTaxPayerDetDTO : baseTaxPayerDetDTOList) {
					baseTaxPayerDetDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseTaxPayerDetDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				baseTaxPayerReliefDTOList = reliefService.selectDefault(dto);
				for (BaseTaxPayerReliefDTO baseTaxPayerReliefDTO : baseTaxPayerReliefDTOList) {
					baseTaxPayerReliefDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseTaxPayerReliefDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				basePayerCreditDTOList = creditService.selectDefault(dto);
				for (BasePayerCreditDTO basePayerCreditDTO : basePayerCreditDTOList) {
					basePayerCreditDTO.setOrgId4Data(baseOrg.getBaseorgid());
					basePayerCreditDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}

				baseLegalSharehDTOList = sharehService.selectDefault(dto);
				for (BaseLegalSharehDTO baseLegalSharehDTO : baseLegalSharehDTOList) {
					baseLegalSharehDTO.setOrgId4Data(baseOrg.getBaseorgid());
					baseLegalSharehDTO.setOrgCode4Data(baseOrg.getOrgCode());
				}
			}
		}
		baseTaxInfStaffService.rawUpdateDirectly(baseTaxInfStaffList);
		baseBankAccountService.rawUpdateDirectly(baseBankAccountDTOList);
		departmentInfService.rawUpdateDirectly(enterpriseDepartmentInfDTOList);
		seniorManInfService.rawUpdateDirectly(enterpriseSeniorManInfDTOList);
		catService.rawUpdateDirectly(baseTaxPayerCatDTOList);
		ruleService.rawUpdateDirectly(baseTaxPayerRuleDTOList);
		detService.rawUpdateDirectly(baseTaxPayerDetDTOList);
		reliefService.rawUpdateDirectly(baseTaxPayerReliefDTOList);
		creditService.rawUpdateDirectly(basePayerCreditDTOList);
		sharehService.rawUpdateDirectly(baseLegalSharehDTOList);

		long rawUpdateDate = System.currentTimeMillis();
		this.rawUpdate(taxPayerList, false);
        log.info("更新纳税主体的org_id_data...... 数量: {} 批量修改消耗时间 {} ms", taxPayerList.size(), System.currentTimeMillis() - rawUpdateDate);
		long endTime = System.currentTimeMillis();
        log.info("已经完成更新纳税主体的org_id_data...... {} ms", endTime - startTime);
	}

	/**
	 * 自定义表格导出excel文件
	 *
	 * @param arrayList
	 * @return
	 * @throws Exception
	 */
	public String createExcel(ArrayList<String> arrayList) throws Throwable {
		// 初始化动态代码表
		getCodeItemMap();
		getChineseName();

		ArrayList<IEntity> baseTaxPayers = new ArrayList<>();
		// ArrayList<IEntity> vatBaseTaxPayers = new ArrayList<>();
		ArrayList<IEntity> bankAccounts = new ArrayList<>();
		ArrayList<IEntity> enterpriseDepartmentInfs = new ArrayList<>();
		ArrayList<IEntity> enterpriseSeniorManInfs = new ArrayList<>();
		ArrayList<IEntity> staffDatas = new ArrayList<>();
		ArrayList<IEntity> sharehDatas = new ArrayList<>();
		ArrayList<IEntity> catDatas = new ArrayList<>();
		ArrayList<IEntity> detDatas = new ArrayList<>();
		ArrayList<IEntity> reliefDatas = new ArrayList<>();
		ArrayList<IEntity> creditDatas = new ArrayList<>();

		int batch = 1000;
		int start = 0;
		int end = batch;
		int num = arrayList.size() % batch == 0 ? arrayList.size() / batch : arrayList.size() / batch + 1;
		for (int i = 1; i <= num; i++) {
			List<String> newlist;
			if (end <= arrayList.size()) {
				newlist = arrayList.subList(start, end);
				start = end;
				end = end + (arrayList.size() - newlist.size());
			} else {
				if (start == arrayList.size()) {
					continue;
				} else {
					newlist = arrayList.subList(start, arrayList.size());
				}
			}

			// 得到纳税主体信息
			log.info("====================================================得到纳税主体信息");
			baseTaxPayers.addAll(getBaseTaxPayers("base_tax_payerid", "t_base_tax_payer", newlist, false));
			// 增值税相关信息
			// log.info("====================================================增值税相关信息");
			// vatBaseTaxPayers.addAll(getBaseTaxPayers("base_tax_payerid",
			// "t_base_tax_payer", newlist,false));
			// 所得税相关信息
			log.info("====================================================银行账号相关信息");
			bankAccounts.addAll(getBaseTaxPayers("BANK_PAYER_ID", "T_BASE_BANK_ACCOUNT", newlist, true));
			// 企业部门内部信息
			log.info("====================================================企业部门内部信息");
			enterpriseDepartmentInfs.addAll(getBaseTaxPayers("DEPARTMENT_INF", "T_ENTERPRISE_DEPARTMENT_INF", newlist, true));
			// 企业高级管理人员信息
			log.info("====================================================企业高级管理人员信息");
			enterpriseSeniorManInfs.addAll(getBaseTaxPayers("SENIOR_MAN_INF", "T_ENTERPRISE_SENIOR_MAN_INF", newlist, true));
			// 税务人员信息
			log.info("====================================================税务人员信息");
			staffDatas.addAll(getBaseTaxPayers("INF_STAFF", "T_BASE_TAX_INF_STAFF", newlist, true));
			// 股东信息台账
			log.info("====================================================股东信息台账");
			sharehDatas.addAll(getBaseTaxPayers("BASE_TAX_PAYERID", "T_BASE_LEGAL_SHAREH", newlist, true));
			// 税（费）种台账
			log.info("====================================================税（费）种台账");
			catDatas.addAll(getBaseTaxPayers("PAYER_CAT_PAYER", "T_BASE_TAX_PAYER_CAT", newlist, true));

			// 研发加计信息维护
			log.info("====================================================研发加计信息维护");
			detDatas.addAll(getBaseTaxPayers("BASE_TAX_PAYERID", "T_BASE_TAX_PAYER_DET", newlist, true));
			// 减免税台账
			log.info("====================================================减免税台账");
			reliefDatas.addAll(getBaseTaxPayers("BASE_TAX_PAYERID", "T_BASE_TAX_PAYER_RELIEF", newlist, true));
			// 纳税信用等级
			log.info("====================================================纳税信用等级");
			creditDatas.addAll(getBaseTaxPayers("BASE_TAX_PAYERID", "T_BASE_PAYER_CREDIT", newlist, true));

		}

		String strTempFileName = StringUtil.format("%1$tY%1$tm%1$td%1$tH%1$tM%1$tS", new java.util.Date());
		String strTempFilePath = getTmpFileName(strTempFileName, ".xlsx");

		HashMap<String, ArrayList<IEntity>> hashMap = new LinkedHashMap<>();
		hashMap.put("纳税主体基本信息", baseTaxPayers);
		hashMap.put("税务人员信息", staffDatas);
		hashMap.put("增值税相关信息", baseTaxPayers);
		hashMap.put("银行账户基础信息", bankAccounts);
		hashMap.put("所得税相关信息", baseTaxPayers);
		hashMap.put("企业内部部门信息", enterpriseDepartmentInfs);
		hashMap.put("企业高级管理人员信息", enterpriseSeniorManInfs);
		hashMap.put("股东信息台账", sharehDatas);
		hashMap.put("税（费）种台账", catDatas);
		hashMap.put("研发加计信息维护", detDatas);
		hashMap.put("减免税台账", reliefDatas);
		hashMap.put("纳税信用等级", creditDatas);
		createWorkBook(strTempFilePath, hashMap);
//        String tempFileDir = getTempFileDir();
//        String strDownloadTmpFileUrl = "/ibizutil/exportfiledtt.jsp?";
//        strTempFileName = strTempFilePath.substring(tempFileDir.length());
//        String strDownloadUrl = StringUtil.format("%1$sFILEID=%2$s", tempFileDir,
//                WebUtil.decodeURL(strTempFileName));
		return strTempFilePath;
	}

	void createWorkBook(String strFile, HashMap<String, ArrayList<IEntity>> map) {
		XSSFWorkbook wb = new XSSFWorkbook();
		Set<String> keySet = map.keySet();
		for (String sheetName : keySet) {
			ArrayList<IEntity> dates = map.get(sheetName);
			// 创建HSSFSheet对象
			if ("纳税主体基本信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = getTaxpayerFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("税务人员信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = baseTaxInfStaffFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("增值税相关信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = vatBaseTaxPayerMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("银行账户基础信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = BaseBankAccountMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("所得税相关信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = eitBaseTaxPayerMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("企业内部部门信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = EnterpriseDepartmentInfMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("企业高级管理人员信息".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = EnterpriseSeniorManInfMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("股东信息台账".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = BaseLegalSharehFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("税（费）种台账".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = BaseTaxPayerCatFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("研发加计信息维护".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = BaseTaxPayerDetFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("减免税台账".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = BaseTaxPayerReliefFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
			if ("纳税信用等级".equals(sheetName)) {
				LinkedHashMap<String, String> hashMap = BasePayerCreditFilderMap();
				createSheet(wb, sheetName, dates, hashMap);
			}
		}

		try (FileOutputStream fout = new FileOutputStream(strFile)) {
			wb.write(fout);
		} catch (Exception e) {
			log.error("导出excel失败", e);
		}
	}

	void createSheet(XSSFWorkbook wb, String sheetName, ArrayList<IEntity> dates, LinkedHashMap<String, String> hashMap) {
		XSSFSheet sheet = wb.createSheet(sheetName);

		// key 是excel 头的汉字 values 是对应的数据库字段

		// 开始创建行(头)
		XSSFRow createRow = sheet.createRow(0);
		int cellIndex = 0;
		for (String title : hashMap.keySet()) {
			XSSFCell createCell = createRow.createCell(cellIndex);
			createCell.setCellValue(title);
			cellIndex++;
		}
		// 创建数据行
		int rowIndex = 1;
		for (IEntity en : dates) {

			createRow = sheet.createRow(rowIndex);
			cellIndex = 0;
			for (String title : hashMap.keySet()) {
				XSSFCell createCell = createRow.createCell(cellIndex);
				String value;
				if(en.get(hashMap.get(title)) instanceof Double){
					BigDecimal bd = BigDecimal.valueOf((Double) en.get(hashMap.get(title)));
					value = bd.toString();
				}else {
					value = en.get(hashMap.get(title)) != null ? en.get(hashMap.get(title)).toString() : "";
				}

				createCell.setCellValue(value);
				if (null != hashMap.get(title) && BaseCodeName().contains(hashMap.get(title))) {
					IPSCodeItem codeItem;
					if (StaticDict.YesNo.ITEM_0.getValue().equals(value) || StaticDict.YesNo.ITEM_1.getValue().equals(value)) {
						codeItem = this.getSystemRuntime().getCodeListRuntime(StaticDict.YesNo.class.getSimpleName()).getPSCodeItem(value, true);
					} else {
						codeItem = getSystemRuntime().getCodeListRuntime(StaticDict.YesNo.class.getSimpleName()).getPSCodeItem(StaticDict.YesNo.ITEM_0.getValue(), true);

					}
					createCell.setCellValue(codeItem.getText());
				}
				cellIndex++;

			}
			rowIndex++;
		}
	}

	List<BaseTaxPayerDTO> getBaseTaxPayers(String key, String tableName, List<String> arrayList, boolean flag) throws Throwable {
		StringBuilder sb = new StringBuilder("SELECT * FROM " + tableName + " where " + key + " in(");
		if (flag) {
			sb = new StringBuilder("SELECT t1.*,t2.BASE_TAX_PAYERNAME as BASETAXPAYERNAME  FROM " + tableName + " t1,T_BASE_TAX_PAYER t2 where t1." + key + " = t2.BASE_TAX_PAYERID and t1." + key + " in(");
		}
		int index = 0;
		for (String id : arrayList) {
			if (index != arrayList.size() - 1) {
				sb.append("'").append(id).append("',");
			} else {
				sb.append("'").append(id).append("')");
			}
			index++;
		}

		List<BaseTaxPayerDTO> selectRaw = baseTaxPayerService.executeSelectSQL(sb.toString(), new ArrayList<>());
		for (IEntity e : selectRaw) {
			log.debug("================================================当前纳税主体名称 " + ((BaseTaxPayerDTO)e).getBase_tax_payername());
			for (String columnName : BaseCodeName()) {
				log.debug("================================================列名称 " + columnName);
				String str = DataObject.getStringValue(e.get(columnName), null);
				IPSCodeItem codeItem;
				if (StaticDict.YesNo.ITEM_0.getValue().equals(str) || StaticDict.YesNo.ITEM_1.getValue().equals(str)) {
					codeItem = this.getSystemRuntime().getCodeListRuntime(StaticDict.YesNo.class.getSimpleName()).getPSCodeItem(str, true);
				} else {
					codeItem = getSystemRuntime().getCodeListRuntime(StaticDict.YesNo.class.getSimpleName()).getPSCodeItem(StaticDict.YesNo.ITEM_0.getValue(), true);

				}
				if (codeItem != null) {
					str = codeItem.getValue();
				}
				e.set(columnName, str);
			}
			String collectiveType = DataObject.getStringValue(e.get("COLLECTIVE_TYPE"), null);
			e.set("COLLECTIVE_TYPE", getCodeItemText(collectiveType, StaticDict.COLLECTIVE_TYPE.class.getSimpleName()));

			String listedCompany = DataObject.getStringValue(e.get("LISTED_COMPANY"), null);
			e.set("LISTED_COMPANY", getCodeItemText(listedCompany, StaticDict.ListedCompany.class.getSimpleName()));

			String accRuleType = DataObject.getStringValue(e.get("ACC_RULE_TYPE"), null);
			e.set("ACC_RULE_TYPE", getCodeItemText(accRuleType, StaticDict.AcctgPolicy.class.getSimpleName()));

			String plate = DataObject.getStringValue(e.get("PLATE"), null);
			plate = plate == null ? null : codeItemMap.get(plate + codeNameMap.get("PLATE"));
			e.set("PLATE", plate);

			String regCurrency = DataObject.getStringValue(e.get("REG_CURRENCY"), null);
			regCurrency = regCurrency == null ? null : codeItemMap.get(regCurrency + codeNameMap.get("REG_CURRENCY"));
			e.set("REG_CURRENCY", regCurrency);

			String capCurrency = DataObject.getStringValue(e.get("CAP_CURRENCY"), null);
			capCurrency = capCurrency == null ? null : codeItemMap.get(capCurrency + codeNameMap.get("CAP_CURRENCY"));
			e.set("CAP_CURRENCY", capCurrency);

			String checkurrency = DataObject.getStringValue(e.get("CHECK_CURRENCY"), null);
			checkurrency = checkurrency == null ? null : codeItemMap.get(checkurrency + codeNameMap.get("CHECK_CURRENCY"));
			e.set("CHECK_CURRENCY", checkurrency);

			String businessCategories = DataObject.getStringValue(e.get("BUSINESS_CATEGORIES"), null);
			businessCategories = businessCategories == null ? null : codeItemMap.get(businessCategories + codeNameMap.get("BUSINESS_CATEGORIES"));
			e.set("BUSINESS_CATEGORIES", businessCategories);

			String charType = DataObject.getStringValue(e.get("CHAR_TYPE"), null);
			charType = charType == null ? null : codeItemMap.get(charType + codeNameMap.get("CHAR_TYPE"));
			e.set("CHAR_TYPE", charType);

			String IS_MAIN_SHAREREL = DataObject.getStringValue(e.get("IS_MAIN_SHAREREL"), null);
			e.set("IS_MAIN_SHAREREL", getCodeItemText(IS_MAIN_SHAREREL, StaticDict.YesNo.class.getSimpleName()));

			String DOMESTIC_OVERSEAS = DataObject.getStringValue(e.get("DOMESTIC_OVERSEAS"), null);
			e.set("DOMESTIC_OVERSEAS", getCodeItemText(DOMESTIC_OVERSEAS, StaticDict.DomesticOrNot.class.getSimpleName()));

			String RELATED_OR_NOT = DataObject.getStringValue(e.get("RELATED_OR_NOT"), null);
			e.set("RELATED_OR_NOT", getCodeItemText(RELATED_OR_NOT, StaticDict.RelatedOrNot.class.getSimpleName()));

			String TAX_SOURCE = DataObject.getStringValue(e.get("TAX_SOURCE"), null);
			e.set("TAX_SOURCE", getCodeItemText(TAX_SOURCE, StaticDict.TaxSource.class.getSimpleName()));

			String TAX_RULE = DataObject.getStringValue(e.get("TAX_RULE"), null);
			e.set("TAX_RULE", getCodeItemText(TAX_RULE, StaticDict.TaxRule.class.getSimpleName()));

			String TAX_METHOD = DataObject.getStringValue(e.get("TAX_METHOD"), null);
			TAX_METHOD = TAX_METHOD == null ? null : codeItemMap.get(TAX_METHOD + codeNameMap.get("TAX_METHOD"));
			e.set("TAX_METHOD", TAX_METHOD);

			String SHAREH_TYPE = DataObject.getStringValue(e.get("SHAREH_TYPE"), null);
			e.set("SHAREH_TYPE", getCodeItemText(SHAREH_TYPE, StaticDict.ShareHType.class.getSimpleName()));

			String LICENSE_TYPE = DataObject.getStringValue(e.get("LICENSE_TYPE"), null);
			e.set("LICENSE_TYPE", getCodeItemText(LICENSE_TYPE, StaticDict.LICENSE_TYPE.class.getSimpleName()));

			String CARD_TYPE = DataObject.getStringValue(e.get("CARD_TYPE"), null);
			e.set("CARD_TYPE", getCodeItemText(CARD_TYPE, StaticDict.CardType.class.getSimpleName()));

			String CREDIT_TYPE = DataObject.getStringValue(e.get("CREDIT_TYPE"), null);
			e.set("CREDIT_TYPE", getCodeItemText(CREDIT_TYPE, StaticDict.CreditType.class.getSimpleName()));

			String PAYER_CREDIT_LEVEL = DataObject.getStringValue(e.get("PAYER_CREDIT_LEVEL"), null);
			e.set("PAYER_CREDIT_LEVEL", getCodeItemText(PAYER_CREDIT_LEVEL, StaticDict.PayerCreditLevel.class.getSimpleName()));

			String groupShareType = DataObject.getStringValue(e.get("GROUP_SHARE_TYPE"), null);
			e.set("GROUP_SHARE_TYPE", getCodeItemText(groupShareType, StaticDict.GroupShareType.class.getSimpleName()));

			String manageLevel = DataObject.getStringValue(e.get("MANAGE_LEVEL"), null);
			e.set("MANAGE_LEVEL", getCodeItemText(manageLevel, StaticDict.TheManageLevel.class.getSimpleName()));

			String isTaxSourceCompany = DataObject.getStringValue(e.get("IS_TAX_SOURCE_COMPANY"), null);
			e.set("IS_TAX_SOURCE_COMPANY", getCodeItemText(isTaxSourceCompany, StaticDict.IsTaxSourceCompany.class.getSimpleName()));

			String TAX_PAYER_TYPE = DataObject.getStringValue(e.get("TAX_PAYER_TYPE"), null);
			e.set("TAX_PAYER_TYPE", getCodeItemText(TAX_PAYER_TYPE, StaticDict.TaxPayerType.class.getSimpleName()));

			String OVERSEA_REV_CREDIT = DataObject.getStringValue(e.get("OVERSEA_REV_CREDIT"), null);
			e.set("OVERSEA_REV_CREDIT", getCodeItemText(OVERSEA_REV_CREDIT, StaticDict.OverseaRevCredit.class.getSimpleName()));

			String TECH_SERVICE_ENTITY_TYPE = DataObject.getStringValue(e.get("TECH_SERVICE_ENTITY_TYPE"), null);
			e.set("TECH_SERVICE_ENTITY_TYPE", getCodeItemText(TECH_SERVICE_ENTITY_TYPE, StaticDict.TechServiceEntityType.class.getSimpleName()));

			String EXPORT_TYPE = DataObject.getStringValue(e.get("EXPORT_TYPE"), null);
			e.set("EXPORT_TYPE", getCodeItemText(EXPORT_TYPE, StaticDict.ExportType.class.getSimpleName()));

			String SOFTWARE_IC_FIRM_CATEGORY = DataObject.getStringValue(e.get("SOFTWARE_IC_FIRM_CATEGORY"), null);
			e.set("SOFTWARE_IC_FIRM_CATEGORY", getCodeItemText(SOFTWARE_IC_FIRM_CATEGORY, StaticDict.SoftwareIcFirmCategory.class.getSimpleName()));

			String SD_RATE_TYPE = DataObject.getStringValue(e.get("SD_RATE_TYPE"), null);
			e.set("SD_RATE_TYPE", getCodeItemText(SD_RATE_TYPE, StaticDict.SDRateType.class.getSimpleName()));

			String IC_PRO_TYPE = DataObject.getStringValue(e.get("IC_PRO_TYPE"), null);
			IC_PRO_TYPE = IC_PRO_TYPE == null ? null : getCheckBoxCodeName(IC_PRO_TYPE);
			e.set("IC_PRO_TYPE", IC_PRO_TYPE);
			String THIS_YEAR_PERIOD_PREPARATION = DataObject.getStringValue(e.get("THIS_YEAR_PERIOD_PREPARATION"), null);
			THIS_YEAR_PERIOD_PREPARATION = THIS_YEAR_PERIOD_PREPARATION == null ? null : getCheckBoxCodeNameByMap(THIS_YEAR_PERIOD_PREPARATION, "本年度准备同期资料");
			e.set("THIS_YEAR_PERIOD_PREPARATION", THIS_YEAR_PERIOD_PREPARATION);

			String IS_FILING_NEED = DataObject.getStringValue(e.get("IS_FILING_NEED"), null);
			e.set("IS_FILING_NEED", getCodeItemText(IS_FILING_NEED, StaticDict.YesNo.class.getSimpleName()));

			String DEC_FREQ = DataObject.getStringValue(e.get("DEC_FREQ"), null);
			e.set("DEC_FREQ", getCodeItemText(DEC_FREQ, StaticDict.PERIOD_TYPE.class.getSimpleName()));

			String OIL_LTD_TYPE = DataObject.getStringValue(e.get("OIL_LTD_TYPE"), null);
			e.set("OIL_LTD_TYPE", getCodeItemText(OIL_LTD_TYPE, StaticDict.OilLtdType.class.getSimpleName()));

			Timestamp tt = getTimestamp(e.get("START_DATE"));
			if (null != tt) {
				e.set("START_DATE", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("END_DATE"));
			if (null != tt) {
				e.set("END_DATE", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("DEACTIVATE_DATE"));
			if (null != tt) {
				e.set("DEACTIVATE_DATE", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("SCI_DATE1"));
			if (null != tt) {
				e.set("SCI_DATE1", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("SCI_DATE2"));
			if (null != tt) {
				e.set("SCI_DATE2", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("HNTECH_DATE1"));
			if (null != tt) {
				e.set("HNTECH_DATE1", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("HNTECH_DATE2"));
			if (null != tt) {
				e.set("HNTECH_DATE2", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("WORK_START"));
			if (null != tt) {
				e.set("WORK_START", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("WORK_END"));
			if (null != tt) {
				e.set("WORK_END", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("SHAREH_ENABLE_START_DATE"));
			if (null != tt) {
				e.set("SHAREH_ENABLE_START_DATE", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("SHAREH_DEACTIVATE_DATE"));
			if (null != tt) {
				e.set("SHAREH_DEACTIVATE_DATE", DateUtil.formatTime(new Date(tt.getTime())));
			}

			tt = getTimestamp(e.get("VALID_DATE_STA"));
			if (null != tt) {
				e.set("VALID_DATE_STA", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("VALID_DATE_END"));
			if (null != tt) {
				e.set("VALID_DATE_END", DateUtil.formatTime(new Date(tt.getTime())));
			}
			tt = getTimestamp(e.get("ENABLE_START_DATE"));
			if (null != tt) {
				e.set("ENABLE_START_DATE", DateUtil.formatTime(new Date(tt.getTime())));
			}
		}
		return selectRaw;
	}

	private String getCodeItemText(String code, String codeListName) {
		try {
			IPSCodeItem codeItem = this.getSystemRuntime().getCodeListRuntime(codeListName).getPSCodeItem(code, true);
			return codeItem.getText();
		} catch (Exception ex) {
			log.error("表中代码项不符合代码表规则: code={}, codeListName={}", code, codeListName, ex);
			throw new BusinessException("代码项值:" + code + " 不符合代码表规则:" + codeListName);
		}
	}

	private Timestamp getTimestamp(Object o) throws Throwable {

		if (o == null) {
			return null;
		}
		if (o instanceof LocalDateTime) {
			return new Timestamp(((LocalDateTime) o).atZone(ZoneId.systemDefault()).toInstant().getEpochSecond());
		}

		if (o instanceof Timestamp) {
			return (Timestamp) o;
		}

		if (o instanceof Date) {
			return new Timestamp(((Date) o).getTime());
		}

		SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US);
		Date d = sdf.parse(String.valueOf(o));
		o = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S").format(d);
		o = Timestamp.valueOf(String.valueOf(o));
		return (Timestamp) o;
	}

	List<BaseTaxPayerDTO> getBaseTaxPayersWithName(String key, String tableName, List<String> arrayList) throws Throwable {
		StringBuilder sb = new StringBuilder("SELECT t1.*,t2.BASE_TAX_PAYERNAME FROM " + tableName + " t1,T_BASE_TAX_PAYER t2 where t1.BASE_TAX_PAYERID = t2.BASE_TAX_PAYERID and t1." + key + " in(");
		int index = 0;
		for (String id : arrayList) {
			if (index != arrayList.size() - 1) {
				sb.append("'").append(id).append("',");
			} else {
				sb.append("'").append(id).append("')");
			}
			index++;
		}
		return baseTaxPayerService.executeSelectSQL(sb.toString(), new ArrayList<>());
	}

	LinkedHashMap<String, String> BaseLegalSharehFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("股东-纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("股东名称", "SHAREHOLDER_NAME");
		hashMap.put("股东类型", "SHAREH_TYPE");
		hashMap.put("关联/非关联", "RELATED_OR_NOT");
		hashMap.put("股东-登记注册类型", "REGISTRATION_TYPE_ID");
		hashMap.put("股东证件种类", "LICENSE_TYPE");
		hashMap.put("股东证件号码", "LICENSE_NO");
		hashMap.put("股东投资比例（%）", "INVESTMENT_RATIO");
		hashMap.put("股东国籍（注册地址）", "NATIONALITY");
		hashMap.put("是否主要股权关系", "IS_MAIN_SHAREREL");
		hashMap.put("境内/境外", "DOMESTIC_OVERSEAS");
		hashMap.put("投资期始", "ENABLE_START_DATE");
		hashMap.put("投资期止", "DEACTIVATE_DATE");
		hashMap.put("财务系统供应商编码", "FIN_SYS_SUPP_CODE");
		return hashMap;
	}

	LinkedHashMap<String, String> BaseTaxPayerDetFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("研发加计-纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("年度", "YEAR");
		hashMap.put("企业所得税税率（%）", "EIT_RATE");
		hashMap.put("享受税率优惠类别名称", "EIT_RATE_INCNAME");
		hashMap.put("加计扣除类型", "SD_RATE_TYPE");
		hashMap.put("加计扣除率（%）", "RND_RATE");
		hashMap.put("享受加计扣除优惠类别名称", "RND_INCNAME");
		return hashMap;
	}

	LinkedHashMap<String, String> EnterpriseDepartmentInfMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("企业内部-纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("*部门名称", "DEPARTMENT_NAME");
		hashMap.put("部门履行的职责业务范围及履行职责业务流程", "DEPARTMENT_BUSINESS_SCOPE");
		hashMap.put("员工数量", "EMPLOYEE_NUM");
		hashMap.put("上一级部门名称", "UPPER_DEPARTMENT_NAME");
		return hashMap;
	}

	LinkedHashMap<String, String> EnterpriseSeniorManInfMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("管理人员-纳税主体", "BASETAXPAYERNAME");
		hashMap.put("管理人员-职务名称", "POST_NAME");
		hashMap.put("管理人员-姓名", "NAME");
		hashMap.put("国家（地区）", "COUNTRY");
		hashMap.put("身份证件名称", "IDCARD_NAME");
		hashMap.put("身份证件号码", "IDCARD_NUM");
		hashMap.put("任职起始日期", "WORK_START");
		hashMap.put("任职截止日期", "WORK_END");
		hashMap.put("委任方名称", "APPOINT_NAME");
		return hashMap;
	}

	LinkedHashMap<String, String> vatBaseTaxPayerMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("增值税纳税人名称", "BASE_TAX_PAYERNAME");
		hashMap.put("*增值税纳税人类型", "TAX_PAYER_TYPE");
		hashMap.put("联系电话", "REGISTRATION_CONTACT_PHONE");
		hashMap.put("开户银行", "BANK_BRANCH_NAME");
		hashMap.put("开户银行账号", "BANK_ACCOUNT_NUM");
		hashMap.put("业务密码", "CONFIRM_PWD");
		// hashMap.put("是否已提工单", "IS_SUBMIT_DOC");
		hashMap.put("是否适用农产品加计扣除", "IS_AGRI_DEDUC");
		hashMap.put("是否加计抵减", "IS_EXT_OFFSET");
		hashMap.put("加计抵减税率（%）", "EXT_OFFSET_RATE");
		hashMap.put("是否使用试点建设培育产教融合型企业", "IS_EDUCATION_TRIAL");
		hashMap.put("海关企业代码", "CUSTOMS_CODE");
		hashMap.put("出口退税类型", "EXPORT_TYPE");
		hashMap.put("是否有离线额度", "IS_DELAY");
		hashMap.put("成品油企业类型", "OIL_LTD_TYP");
		return hashMap;
	}

	LinkedHashMap<String, String> eitBaseTaxPayerMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("所得税纳税人名称", "BASE_TAX_PAYERNAME");
		hashMap.put("*是否汇算清缴单位", "IS_COLLECTIVE");
		hashMap.put("是否企业所得税汇总缴纳企业", "IS_INCOME_TAX_COLLECTIVE");
		hashMap.put("汇总纳税机构类型", "COLLECTIVE_TYPE");
		hashMap.put("国家限制或禁止行业", "RESTRICTED_AND_PROHIBITED");
		hashMap.put("非盈利组织", "NON_PROFIT_ORG");
		hashMap.put("存在境外关联交易", "OVERSEAS_AFFILIATED");
		hashMap.put("上市公司", "LISTED_COMPANY");
		hashMap.put("上市股票代码", "LISTED_SHARES_CODE");
		hashMap.put("上市交易所", "LISTED_EXCHANGE");
		hashMap.put("专门从事股权投资业务", "EQUITY_INVESTMENT");
		hashMap.put("适用的会计准则或会计制度", "ACC_RULE_TYPE");
		hashMap.put("采用财务报表格式", "APP_GENERAL_FINREPORT");
		hashMap.put("申报频率", "DEC_FREQ");
		hashMap.put("境外抵免方式", "OVERSEA_REV_CREDIT");
		hashMap.put("有限合伙制创业投资企业的法人合伙人", "LEG_PAR_LIMPAR_VENTURE_COM");
		hashMap.put("创业投资企业", "VENTURE_CAP_FIRM");
		hashMap.put("集团公司总部", "IS_GROUP_HEAD");
		hashMap.put("是否小型微利企业", "IS_SMPROFIT_COMPANY");
		hashMap.put("技术先进型服务企业类型", "TECH_SERVICE_ENTITY_TYPE");
		hashMap.put("软件集成电路企业类型", "SOFTWARE_IC_FIRM_CATEGORY");
		hashMap.put("集成电路生产项目类型（纳米）", "IC_PRO_TYPE");
		hashMap.put("是否科技型中小企业", "IS_TECH_ENTITY");
		hashMap.put("入库编号1", "SCI_NO1");
		hashMap.put("入库时间1", "SCI_DATE1");
		hashMap.put("入库编号2", "SCI_NO2");
		hashMap.put("入库时间2", "SCI_DATE2");
		hashMap.put("高新技术企业", "HN_TECH_ENTITY");
		hashMap.put("证书编号1", "HNTECH_NO1");
		hashMap.put("发证时间1", "HNTECH_DATE1");
		hashMap.put("证书编号2", "HNTECH_NO2");
		hashMap.put("发证时间2", "HNTECH_DATE2");
		hashMap.put("*是否填报关联报表", "IS_REPORT_RELAT");
		hashMap.put("是否独立法人", "IS_SEP_LEGENTITY");
		hashMap.put("记账本位币", "ACCOUNT_FUN_CURRENCY");
		hashMap.put("是否企业集团最终控股企业", "IS_ENTERPRISE_FINAL_HOLD");
		hashMap.put("企业集团最终控股企业名称", "ENTERPRISE_FINAL_HOLD_NAME");
		hashMap.put("企业集团最终控股企业所在国家（地区）", "ENTERPRISE_FINAL_HOLD_COUNTRY");
		hashMap.put("是否为国别报告的报送企业", "IS_COUNTRY_REPORT");
		hashMap.put("是否执行预约定价安排", "IS_EXECUTIVE_ORDER_PRICE");
		hashMap.put("是否签订或者执行成本分摊协议", "IS_EXECUTIVE_COST_SHARE");
		hashMap.put("本年度准备同期资料", "THIS_YEAR_PERIOD_PREPARATION");
		return hashMap;
	}

	LinkedHashMap<String, String> BaseTaxPayerReliefFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("减免-纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("减免税-税种", "TAX_TYPE");
		hashMap.put("减税/免税", "CHAR_TYPE");
		hashMap.put("减免性质代码", "RELIEF_CODE");
		hashMap.put("减免税项目名称", "BASE_TAX_RELIEFNAME");
		hashMap.put("减免税比例%", "RELIEF_RADIO");
		hashMap.put("减免税金额", "RELIEF_AMOUNT");
		hashMap.put("是否需要备案", "IS_FILING_NEED");
		hashMap.put("备注", "NOTE");
		hashMap.put("*减免-有效期起", "VALID_DATE_STA");
		hashMap.put("*减免-有效期止", "VALID_DATE_END");
		return hashMap;
	}

	LinkedHashMap<String, String> BasePayerCreditFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("信用-纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("信用等级类型", "CREDIT_TYPE");
		hashMap.put("纳税信用等级", "PAYER_CREDIT_LEVEL");
		hashMap.put("信用-有效期起", "START_DATE");
		hashMap.put("信用-有效期止", "END_DATE");
		return hashMap;
	}

	LinkedHashMap<String, String> BaseBankAccountMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("银行账户-纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("开户银行", "BANK_ACCOUNT_NUM");
		hashMap.put("开户银行账号", "BANK_BRANCH_NAME");
		hashMap.put("业务类型", "BUSINESS_CATEGORIES");
		hashMap.put("组织名称", "ORG_NAME");
		hashMap.put("组织编码", "ORG_CODE");
		hashMap.put("是否默认", "IS_DEFAULT");
		return hashMap;
	}

	LinkedHashMap<String, String> BaseTaxPayerCatFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("*纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("税种", "TAX_TYPE");
		hashMap.put("税目名称", "TAX_CAT_NAME");
		hashMap.put("税率", "TAX_RATE");
		hashMap.put("申报期限", "TAX_RULE");
		hashMap.put("征收方式", "TAX_METHOD");
		hashMap.put("核定征收率", "PROFIT_RATE");
		hashMap.put("计税依据", "TAX_SOURCE");
		hashMap.put("月平均工资", "ATTRIBUTE");
		hashMap.put("人数", "ATTRIBUTE2");
		hashMap.put("*税目-有效期起", "START_DATE");
		hashMap.put("*税目-有效期止", "DEACTIVATE_DATE");
		return hashMap;
	}

	LinkedHashMap<String, String> baseTaxInfStaffFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("*纳税主体名称", "BASETAXPAYERNAME");
		hashMap.put("职务名称", "POST_NAME");
		hashMap.put("姓名", "NAME");
		hashMap.put("部门", "DEPARTMENT");
		hashMap.put("邮箱", "EMAIL");
		hashMap.put("固定电话", "FIXED_PHONE");
		hashMap.put("移动电话", "MOBILE_PHONE");
		hashMap.put("税务人员-身份证件类型", "CARD_TYPE");
		hashMap.put("税务人员-身份证件号码", "CARD_NUM");
		hashMap.put("税务人员-地址", "ADDRESS");
		return hashMap;
	}

	LinkedHashMap<String, String> getTaxpayerFilderMap() {
		LinkedHashMap<String, String> hashMap = new LinkedHashMap<>();
		hashMap.put("*纳税主体名称", "BASE_TAX_PAYERNAME");
		hashMap.put("*统一社会信用代码", "TAX_PAYER_CODE");
		hashMap.put("英文名称", "BASE_TAX_PAYERNAME_EN");
		hashMap.put("所属板块", "PLATE");
		hashMap.put("*经营期间始", "START_DATE");
		hashMap.put("经营期间止", "END_DATE");
		hashMap.put("核算币种", "CHECK_CURRENCY");
		hashMap.put("企业划型", "MANAGE_LEVEL");
		hashMap.put("*是否有效", "IS_ENABLE");
		hashMap.put("工商登记机关", "BIZ_REG_AUTHORITY");
		hashMap.put("主管税务机关", "STATE_AGENCY");
		hashMap.put("主管税务机关管理员姓名", "STATE_AGENCY_ADMIN_NAME");
		hashMap.put("主管税务机关管理员联系方式", "STATE_AGENCY_ADMIN_CONTACT");
		hashMap.put("法定代表人或负责人", "LEGAL_REPRESENTATIVE");
		hashMap.put("法定代表人联系方式", "LEGAL_REPRESENTATIVE_TEL");
		hashMap.put("公司财务负责人", "FIN_CONTACT");
		hashMap.put("集团持股类型", "GROUP_SHARE_TYPE");
		hashMap.put("是否重点税源企业", "IS_TAX_SOURCE_COMPANY");
		hashMap.put("是否千户集团企业", "IS_QH_ENTERPRISE");
		hashMap.put("千户集团名称", "QH_ENTERPRISE_NAME");
		hashMap.put("注册资本币种", "REG_CURRENCY");

		// ----------------------------------------
		hashMap.put("注册金额", "REGISTRATION_CAPITAL");

		hashMap.put("投资总额币种", "CAP_CURRENCY");
		// ------------------------
		hashMap.put("投资金额", "REG_CAP_INVEST");
		hashMap.put("登记注册类型", "REGISTRATION_TYPE_ID");
		hashMap.put("是否独立核算", "IS_INDEPENDENT_ACCOUNT");
		hashMap.put("是否签订三方协议", "IS_TRIPARTY_SIGN");
		hashMap.put("三方协议银行账号", "TRIPARTY_BANK_ACCOUNT");
		// -----------------------------
		hashMap.put("经营范围", "BUSINESS_SCOPE_ID");

		hashMap.put("注册地址:国家(地区)", "BUSINESS_COUNTRY");
		// -------------------------------------
		hashMap.put("注册省级行政区", "REGISTRATION_CONTACT_PROVINCE");
		hashMap.put("注册地级行政区", "REGISTRATION_CONTACT_CITY");
		hashMap.put("注册区/县", "REGISTRATION_CONTACT_AREA");
		hashMap.put("详细注册地址", "REGISTRATION_CONTACT_DETAILED");
		hashMap.put("经营地址：国家（地区）", "BUSINESS_COUNTRY");

		// ------------------------------------------------
		hashMap.put("经营省级行政区", "BUSINESS_PROVINCE");
		hashMap.put("经营市/区", "BUSINESS_CITY");
		hashMap.put("经营区/县", "BUSINESS_AREA");

		hashMap.put("详细经营地址", "BUSINESS_CONTACT_DETAILED");
		// ------------------------------------
		hashMap.put("行业门类", "INDUSTRY_LEVEL_TOP");
		hashMap.put("行业种类", "INDUSTRY_LEVEL1");
		hashMap.put("行业大类", "INDUSTRY_LEVEL2");
		hashMap.put("行业小类", "INDUSTRY_LEVEL3");
		hashMap.put("财云通用户编码", "CYT_USERCODE");

		hashMap.put("预留字段1", "ATTRIBUTE1");
		hashMap.put("预留字段2", "ATTRIBUTE2");
		hashMap.put("预留字段3", "ATTRIBUTE3");
		hashMap.put("预留字段4", "ATTRIBUTE4");
		hashMap.put("预留字段5", "ATTRIBUTE5");
		hashMap.put("预留字段6", "ATTRIBUTE6");
		hashMap.put("预留字段7", "ATTRIBUTE7");
		hashMap.put("预留字段8", "ATTRIBUTE8");
		hashMap.put("预留字段9", "ATTRIBUTE9");
		hashMap.put("预留字段10", "ATTRIBUTE10");
		return hashMap;
	}

	/**
	 * 是否代码表用到的属性集合
	 *
	 * @return
	 */
	List<String> BaseCodeName() {
		ArrayList<String> list = new ArrayList<>();
		list.add("IS_ENABLE");
		list.add("IS_DEFAULT");
		list.add("IS_INDEPENDENT_ACCOUNT");
		list.add("IS_TRIPARTY_SIGN");
		list.add("IS_AGRI_DEDUC");
		list.add("IS_EXT_OFFSET");
		list.add("IS_DELAY");
		list.add("IS_COLLECTIVE");
		list.add("IS_INCOME_TAX_COLLECTIVE");
		list.add("IS_SMPROFIT_COMPANY");
		list.add("IS_TECH_ENTITY");
		list.add("IS_REPORT_RELAT");
		list.add("IS_SEP_LEGENTITY");
		list.add("IS_ENTERPRISE_FINAL_HOLD");
		list.add("IS_COUNTRY_REPORT");
		list.add("IS_EXECUTIVE_ORDER_PRICE");
		list.add("IS_EXECUTIVE_COST_SHARE");
		list.add("RESTRICTED_AND_PROHIBITED");
		list.add("NON_PROFIT_ORG");
		list.add("OVERSEAS_AFFILIATED");
		list.add("EQUITY_INVESTMENT");
		list.add("APP_GENERAL_FINREPORT");
		list.add("LEG_PAR_LIMPAR_VENTURE_COM");
		list.add("VENTURE_CAP_FIRM");
		list.add("IS_QH_ENTERPRISE");
		list.add("IS_EDUCATION_TRIAL");
		list.add("IS_GROUP_HEAD");
		list.add("HN_TECH_ENTITY");
		return list;
	}

	/**
	 * 动态代码表名称。
	 *
	 * @return
	 */
	List<String> BaseCodeItemName() {
		ArrayList<String> list = new ArrayList<>();
		list.add("征收方式");
		list.add("是否默认");
		list.add("所属板块");
		list.add("软件集成电路企业类型");
		list.add("减免税性质类别");
		list.add("本年度准备同期资料");
		list.add("币种");
		list.add("业务类型");
		list.add("税务人员身份证件类型");
		return list;
	}

	/*** 执行isRealEstatePayer操作
 * @param base_tax_payerid 唯一标识符字符串
 * @return 返回布尔值结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public boolean isRealEstatePayer(String base_tax_payerid) throws Throwable {
		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(BaseTaxPayerServiceImplEx.FIELD_BASE_TAX_PAYERID, base_tax_payerid);

		BaseTaxPayerDTO et = this.selectOne(searchContextDTO, true);
		if (ObjectUtils.isNotEmpty(et)) {
			String industry = et.getIndustry_level_top();
			log.info("base_tax_payerid: " + base_tax_payerid + "industry：" + industry);
            return StringUtil.isNotEmpty(industry) && industry.contains("房地产业");
        } else {
			throw new Exception("找不到纳税主体,id:" + base_tax_payerid);
		}
	}

	protected void getCodeItemMap() throws Throwable {
		List<String> baseCodeItemName = BaseCodeItemName();
		if (codeItemMap == null || codeItemMap.isEmpty()) {
			codeItemMap = new HashMap<>();
		} else {
			codeItemMap.clear();
		}
		try {
			StringBuilder codeListNames = null;
            for (String s : baseCodeItemName) {
                if (codeListNames == null) {
                    codeListNames = new StringBuilder("'" + s + "'");
                } else {
                    codeListNames.append(",'").append(s).append("'");
                }
            }
			String sql = " SELECT a.CODEITEMNAME,a.CODEITEMVALUE,b.CODELISTNAME," + "		a.CODEITEMID  FROM T_SRFCODEITEM a " + "LEFT JOIN T_SRFCODELIST b ON a.CODELISTID=b.CODELISTID " + "WHERE b.CODELISTNAME IN (" + codeListNames + ")";
			List<BaseTaxPayerDTO> list = baseTaxPayerService.executeSelectSQL(sql, null);
			for (IEntity iEntity : list) {
				String codeItemValue = DataObject.getStringValue(iEntity.get("CODEITEMVALUE"), "");
				String codeItemName = DataObject.getStringValue(iEntity.get("CODEITEMNAME"), "");
				String codeListName = DataObject.getStringValue(iEntity.get("CODELISTNAME"), "");
				String CODEITEMID = DataObject.getStringValue(iEntity.get("CODEITEMID"), "");
				if ("所属板块".equals(codeListName)) {
					codeItemMap.put(CODEITEMID + codeListName, codeItemName);
				} else {
					codeItemMap.put(codeItemValue + codeListName, codeItemName);
				}

			}
		} catch (Exception e) {
			throw new BusinessException(e.getMessage());
		}
	}

	LinkedHashMap<String, String> getChineseName() {
		if (codeNameMap == null || codeNameMap.isEmpty()) {
			codeNameMap = new LinkedHashMap<>();
		} else {
			codeNameMap.clear();
		}
		codeNameMap.put("TAX_METHOD", "征收方式");
		codeNameMap.put("TAX_SOURCE", "计税依据");
		codeNameMap.put("PLATE", "所属板块");
		codeNameMap.put("REG_CURRENCY", "币种");
		codeNameMap.put("CAP_CURRENCY", "币种");
		codeNameMap.put("CHECK_CURRENCY", "币种");
		codeNameMap.put("BUSINESS_CATEGORIES", "业务类型");
		codeNameMap.put("CHAR_TYPE", "减免税性质类别");
		codeNameMap.put("DEC_FREQ", "申报频率");
		codeNameMap.put("OIL_LTD_TYPE", "成品油企业类型");
		return codeNameMap;
	}

	protected String getCheckBoxCodeName(String code) throws Exception {
		String CodeName = null;
		String[] split = code.split(",");
		try {
            for (String s : split) {
                String text = this.getSystemRuntime().getCodeListRuntime(StaticDict.IcProType.class.getSimpleName())
                        .getPSCodeItem(s, true).getText();
                CodeName = CodeName == null ? text + "," : CodeName + text + ",";
            }
		} catch (Exception ex) {
			throw new Exception("IcProType的值不符合代码表规则");
		}
		if (StringUtil.isNotEmptyByTrim(CodeName)) {
			CodeName = CodeName.substring(0, CodeName.length() - 1);
		}
		return CodeName;
	}

	protected String getCheckBoxCodeNameByMap(String code, String key) {
		String CodeName = null;
		String[] split = code.split(",");
        for (String s : split) {
            String text = codeItemMap.get(s + key);
            CodeName = CodeName == null ? text + "," : CodeName + text + ",";
        }
		if (StringUtil.isNotEmptyByTrim(CodeName)) {
			CodeName = CodeName.substring(0, CodeName.length() - 1);
		}
		return CodeName;
	}

	/*** 执行getTmpFileName操作
 * @param strFileName 名称
 * @param strFileExt 文件对象
 * @return 返回字符串结果
 */
	public String getTmpFileName(String strFileName, String strFileExt) {
		if (StringUtils.isNullOrEmpty(strFileName)) {
			strFileName = UuidGenerator.getUUID();
		} else {
			strFileName = UuidGenerator.getUUID() + "_" + strFileName;
		}
		String strFolder = getTempFileDir();
		if (!strFileExt.startsWith(".")) {
			strFileExt = "." + strFileExt;
		}
		String filepath = strFolder + strFileName + strFileExt;
		return StringUtil.replaceAll(filepath, "..", ".");
	}

	/*** 获取TempFileDir的值
 * @return 返回字符串结果
 */
	public String getTempFileDir() {
		String strFolder = fileTemppathRoot;
		if (!strFolder.endsWith(java.io.File.separator)) {
			strFolder = strFolder + java.io.File.separator;
		}
		java.io.File file = new java.io.File(strFolder);
		file.mkdirs();
		return strFolder;
	}

	@Override
	protected BaseTaxPayerDTO onRevDeclareSms(BaseTaxPayerDTO dto) {
		TaxEnterpriseService taxEnterpriseService = ServiceFactory.getService(TaxEnterpriseService.class);
		if (taxEnterpriseService!=null) {
			ITaxEnterpriseSms sms = new ITaxEnterpriseSms();
			sms.setMobile(dto.getRegistrationContactPhone());
			TaxEnterpriseSmsResponseBean result = taxEnterpriseService.doTaxEnterpriseSms(sms);
			dto.set("result", result);
			return dto;
		}
		throw new BusinessException("未开启税企直连功能");
	}

	@Override
	protected BaseTaxPayerDTO onPushAggOrg(BaseTaxPayerDTO dto) throws Throwable {
		ITaxEnterpriseOrgService service = ServiceFactory.getService(ITaxEnterpriseOrgService.class);
		String id = service.saveOrg(this.get(dto.getBase_tax_payerid()));
		dto.setCytUsercode(id);
		return dto;
	}

	@Override
	protected BaseTaxPayerDTO onDelAggOrg(BaseTaxPayerDTO dto) throws Throwable {
		ITaxEnterpriseOrgService service = ServiceFactory.getService(ITaxEnterpriseOrgService.class);
		service.removeOrg(this.get(dto.getBase_tax_payerid()));
		return dto;
	}

	@Override
	protected BaseTaxPayerDTO onBindSubMobile(BaseTaxPayerDTO dto) {
		ITaxEnterpriseMobileService service = ServiceFactory.getService(ITaxEnterpriseMobileService.class);
		service.bindMobile(dto);
		return dto;
	}

	@Override
	protected BaseTaxPayerDTO onUnbindSubMobile(BaseTaxPayerDTO dto) {
		ITaxEnterpriseMobileService service = ServiceFactory.getService(ITaxEnterpriseMobileService.class);
		service.unbindMobile(dto);
		return dto;
	}

	@Override
	protected BaseTaxPayerDTO onGatheringOrgTax(BaseTaxPayerDTO dto) throws Throwable {
		ITaxEnterpriseOrgService service = ServiceFactory.getService(ITaxEnterpriseOrgService.class);
		service.getOrgTax(this.get(dto.getBase_tax_payerid()));
		return dto;
	}

	@Override
	protected BaseTaxPayerDTO onQueryOrgTax(BaseTaxPayerDTO dto) throws Throwable {
		ITaxEnterpriseOrgService service = ServiceFactory.getService(ITaxEnterpriseOrgService.class);
		service.refreshOrgTax(this.get(dto.getBase_tax_payerid()));
		return dto;
	}

	@Override
	protected BaseTaxPayerDTO onGainTaxCat(BaseTaxPayerDTO dto) throws Throwable {
		ITaxEnterpriseOrgService service = ServiceFactory.getService(ITaxEnterpriseOrgService.class);
		String result = service.gainOrgTaxCat(this.get(dto.getBase_tax_payerid()));
		dto.set("result", result);
		return dto;
	}
}