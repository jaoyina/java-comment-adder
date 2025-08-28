package com.deloitte.tms.base.core.extensions.digitaltsuite.service.impl;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import com.deloitte.tms.base.core.base.dto.BaseIndustryLevelDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.dto.RegionCodeDTO;
import com.deloitte.tms.base.core.base.service.IBaseIndustryLevelService;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.base.service.IRegionCodeService;
import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncTaxPayerService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.event.CoreContextInitedEvent;
import com.deloitte.tms.core.event.IEventListener;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.messagebus.service.MsbManager;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.util.date.DateUtil;

import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.security.UserContext;

/**
 * @description: 同步外围全量纳税人主体信息
 * @author: rzw
 * @create: 2022-10-17 10:18
 **/

@Service("SyncTaxPayerServiceImpl")
public class SyncTaxPayerServiceImpl implements ISyncTaxPayerService {
	private static final ILogger logger = LoggerFactory.getLogger(SyncTaxPayerServiceImpl.class);

	private DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

	private DateFormat second = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	private String CHINA = "中国";

	private Map<String, String> mapAllPayer = new HashMap<>();
	private Map<String, String> mapPayerByCode = new HashMap<>();
	private Map<String, List<RegionCodeDTO>> mapCode = new HashMap<>();
	private Map<String, String> industryLevelMap = new HashMap<>();

	@Autowired
	IRegionCodeService regionCodeService;

	@Autowired
	IBaseTaxPayerService baseTaxPayerService;

	public SyncTaxPayerServiceImpl() {
		MsbManager.addEventListener(CoreContextInitedEvent.class, new IEventListener<CoreContextInitedEvent>() {

			@Override
			public ServiceResponse fired(CoreContextInitedEvent event) {
				try {

					List<BaseTaxPayerDTO> listAllPayer = SpringContextHolder.getBean(IBaseTaxPayerService.class)
							.selectDefault(new SearchContextDTO());
					for (BaseTaxPayerDTO baseTaxPayer : listAllPayer) {
						mapAllPayer.put(baseTaxPayer.getBase_tax_payername(), baseTaxPayer.getBase_tax_payerid());
						mapPayerByCode.put(baseTaxPayer.getTaxPayerCode(), baseTaxPayer.getBase_tax_payerid());
					}

					List<RegionCodeDTO> listCode = SpringContextHolder.getBean(IRegionCodeService.class)
							.selectDefault(new SearchContextDTO());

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
					List<BaseIndustryLevelDTO> industryLevelList = SpringContextHolder
							.getBean(IBaseIndustryLevelService.class).selectDefault(new SearchContextDTO());
					for (BaseIndustryLevelDTO industryLevel : industryLevelList) {
						industryLevelMap.put(industryLevel.getDisplayName(), industryLevel.getParentCode());
					}

				} catch (Throwable e) {
					logger.error("同步外围全量纳税人主体信息初始化异常！", e);
				}
				return new ServiceResponse<>();
			}
		});

	}

	/*** 执行syncTaxPayer操作
 * @param baseTaxPayerDTOList 列表数据
 * @return 返回ServiceResponse类型的对象
 */
	@Override
	public ServiceResponse syncTaxPayer(List<BaseTaxPayerDTO> baseTaxPayerDTOList) {

		ServiceResponse res = new ServiceResponse();
		List<String> errorList = new ArrayList<>();

		boolean errorFlag = false;

		Map<String, List<BaseTaxPayerDTO>> payersMap = new HashMap<>();
		Map<String, String> dupPayersMap = new HashMap<>();

		try {

			// 所属板块
			ICodeListRuntime thePlate = baseTaxPayerService.getSystemRuntime().getCodeListRuntime("ThePlate");

			// 币种
			ICodeListRuntime Currency = baseTaxPayerService.getSystemRuntime().getCodeListRuntime("Currency");

			// 登记注册类型
			ICodeListRuntime registrationType = baseTaxPayerService.getSystemRuntime()
					.getCodeListRuntime("TheRegistrationTypeId");

			// 校验纳税人是否重复
			List<String> baseTaxPayerNameList = new ArrayList<>();

			List<String> taxPayerCodeList = new ArrayList<>();

			for (BaseTaxPayerDTO upload : baseTaxPayerDTOList) {
				baseTaxPayerNameList.add(upload.getBase_tax_payername());
				taxPayerCodeList.add(upload.getTaxPayerCode());
			}

			int line = 0;

			for (BaseTaxPayerDTO upload : baseTaxPayerDTOList) {

				String error = "";

				line++;

				upload.setStartDate(upload.getStartDate());
				upload.setEndDate(upload.getEndDate());

				String baseTaxPayerName = upload.getBase_tax_payername();
				if (StringUtils.isBlank(baseTaxPayerName)) {
					error += "纳税主体名称不能为空！";
				} else {

					String taxPayerName = mapAllPayer.get(baseTaxPayerName);
					if (StringUtils.isNotBlank(taxPayerName)) {
						error += "纳税主体名称(测试用纳税主体" + baseTaxPayerName + ")[值重复错误]! ";
					}
				}

				String taxPayerCode = upload.getTaxPayerCode();
				if (StringUtils.isBlank(taxPayerCode)) {
					error += "统一社会信用代码不能为空！";
				} else {
					String code = mapPayerByCode.get(taxPayerCode);
					if (StringUtils.isNotBlank(code)) {
						error += "统一社会信用代码(" + taxPayerCode + ")[值重复错误]! ";
					}
				}

				if (ObjectUtils.isEmpty(upload.getStartDate())) {
					error += "经营期间始不能为空！";
				}

				if (StringUtils.isNotBlank(upload.getPlate())) {
					IPSCodeItem codelist = thePlate.getPSCodeItem(upload.getPlate(), true);
					if (ObjectUtils.isEmpty(codelist)) {
						error += "所属板块字段在所属板块代码表中不存在！";
					}
				}

				if (StringUtils.isNotBlank(upload.getCheckCurrency())) {
					IPSCodeItem codelist = Currency.getPSCodeItem(upload.getCheckCurrency(), true);
					if (ObjectUtils.isEmpty(codelist)) {
						error += "核算币种[" + upload.getCheckCurrency() + "]在币种代码表中不存在！";
					}
				}

				if (StringUtils.isNotBlank(upload.getRegCurrency())) {
					IPSCodeItem codelist = Currency.getPSCodeItem(upload.getRegCurrency(), true);
					if (ObjectUtils.isEmpty(codelist)) {
						error += "注册资本币种[" + upload.getRegCurrency() + "]在币种代码表中不存在！";
					}
				}
				if (StringUtils.isNotBlank(upload.getCapCurrency())) {
					IPSCodeItem codelist = Currency.getPSCodeItem(upload.getCapCurrency(), true);
					if (ObjectUtils.isEmpty(codelist)) {
						error += "投资总额币种[" + upload.getCapCurrency() + "]在币种代码表中不存在！";
					}
				}

				if (StringUtils.isNotBlank(upload.getRegistrationTypeId())) {
					IPSCodeItem codelist = registrationType.getPSCodeItem(upload.getRegistrationTypeId(), true);
					if (ObjectUtils.isEmpty(codelist)) {
						error += "登记注册类型[" + upload.getRegistrationTypeId() + "]在登记注册类型动态代码表中不存在！";
					}
				}
				if (upload.getTaxPayerCode() != null && upload.getTaxPayerCode().length() > 20) {
					error += "统一社会信用代码长度不能超过20位！";
				}

				if (!ObjectUtils.isEmpty(upload.getStartDate())
						&& DateUtil.parseSimpleStringDate(formatter.format(upload.getStartDate())) == null) {
					error += "经营期间始有效期起需为YYYY-MM-DD格式！";
				}

				if (!ObjectUtils.isEmpty(upload.getEndDate())
						&& DateUtil.parseSimpleStringDate(formatter.format(upload.getEndDate())) == null) {
					error += "经营期间止需为YYYY-MM-DD格式！";
				}

				if (!ObjectUtils.isEmpty(upload.getStartDate()) && !ObjectUtils.isEmpty(upload.getEndDate())) {
					if (upload.getEndDate().before(upload.getStartDate())) {
						error += "经营期间止不能早于经营期间始！";
					}
				}

				// 是否有效合规校验
				if (null == upload.getIsEnable()) {
					error += "是否有效不能为空！";
				} else {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsEnable(), ""), "是否有效，只能填写1或0！",
							"1", "0");
				}

				// 集团持股类型
				String groupShareType = upload.getGroupShareType();

				// 重点税源企业类型
				String isTaxSourceCompany = upload.getIsTaxSourceCompany();

				// 集团持股类型合规校验
				if (StringUtils.isNotBlank(groupShareType)) {
					if (!"10".equals(groupShareType) && !"20".equals(groupShareType) && !"30".equals(groupShareType)
							&& !"40".equals(groupShareType)) {
						error += "集团持股类型，只能填写10/20/30/40！";
					}
				}

				// 重点税源企业类型合规校验
				if (StringUtils.isNotBlank(isTaxSourceCompany)) {
					if (!"10".equals(isTaxSourceCompany) && !"20".equals(isTaxSourceCompany)
							&& !"30".equals(isTaxSourceCompany) && !"40".equals(isTaxSourceCompany)
							&& !"50".equals(isTaxSourceCompany)) {
						error += "重点税源企业类型，只能填写10/20/30/40/50！";
					}
				}

				// 是否千户集团企业合规校验
				if (null != upload.getIsQhEnterprise()) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsQhEnterprise(), ""),
							"是否千户集团企业，只能填写1或0！", "1", "0");
				}
				// 是否独立核算合规校验
				if (null != upload.getIsIndependentAccount()) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsIndependentAccount(), ""),
							"是否独立核算，只能填写1或0！", "1", "0");
				}

				// 是否签订三方协议
				if (StringUtils.isNotBlank(upload.getIsTriPartySign())) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsTriPartySign(), ""),
							"是否签订三方协议，只能填写1或0！", "1", "0");
				}

				error = checkRegionCode(upload, mapCode, error);

				if (StaticDict.YesNo.ITEM_1.getValue().equals(upload.getIsTriPartySign())) {
					if (StringUtils.isBlank(upload.getTripartyBankAccount())) {
						error += "当是否签订三方协议为是时，三方协议银行账号不能为空！";
					}
				}
				if (!StringUtils.isBlank(upload.getIndustry_level_top())) {
					if (!industryLevelMap.containsKey(upload.getIndustry_level_top())) {
						error += "行业门类[" + upload.getIndustry_level_top() + "]在系统中不存在！";
					} else {
						String topCode = upload.getIndustry_level_top().substring(0,
								upload.getIndustry_level_top().indexOf("丨"));
						if (!topCode.equals(industryLevelMap.get(upload.getIndustry_level1()))
								&& StringUtils.isNotBlank(upload.getIndustry_level1())) {
							error += "行业种类[" + upload.getIndustry_level1() + "]不属于行业门类["
									+ upload.getIndustry_level_top() + "]！";
						}
					}
				}

				if (!StringUtils.isBlank(upload.getIndustry_level1())) {
					if (!industryLevelMap.containsKey(upload.getIndustry_level1())) {
						error += "行业种类[" + upload.getIndustry_level1() + "]在系统中不存在！";
					} else {
						if (!StringUtils.isBlank(upload.getIndustry_level1())) {
							String level1Code = upload.getIndustry_level1().substring(0,
									upload.getIndustry_level1().indexOf("丨"));
							if (!level1Code.equals(industryLevelMap.get(upload.getIndustry_level2()))
									&& StringUtils.isNotBlank(upload.getIndustry_level2())) {
								error += "行业大类[" + upload.getIndustry_level2() + "]不属于行业种类["
										+ upload.getIndustry_level1() + "]！";
							}
						}
					}
				}

				if (!StringUtils.isBlank(upload.getIndustry_level2())) {
					if (!industryLevelMap.containsKey(upload.getIndustry_level2())) {
						error += "行业大类[" + upload.getIndustry_level2() + "]在系统中不存在！";
					} else {
						if (!StringUtils.isBlank(upload.getIndustry_level2())) {
							String level2Code = upload.getIndustry_level2().substring(0,
									upload.getIndustry_level2().indexOf("丨"));
							if (!level2Code.equals(industryLevelMap.get(upload.getIndustry_level3()))
									&& StringUtils.isNotBlank(upload.getIndustry_level3())) {
								error += "行业小类[" + upload.getIndustry_level3() + "]不属于行业大类["
										+ upload.getIndustry_level2() + "]！";
							}
						}
					}
				}

				if (!StringUtils.isBlank(upload.getIndustry_level3())) {
					if (!industryLevelMap.containsKey(upload.getIndustry_level3())) {
						error += "行业小类[" + upload.getIndustry_level3() + "]在系统中不存在！";
					}
				}

//                        payer.setEnable(1);
				// 查询注册县级code
				if (!StringUtils.isBlank(upload.getRegistrationContactArea())) {
					List<RegionCodeDTO> areaList = mapCode.get(upload.getRegistrationContactArea());
					String areaCode = "";
					if (!CollectionUtils.isEmpty(areaList)) {
						for (RegionCodeDTO area : areaList) {
							String parentCode = area.getParentCode();
							List<RegionCodeDTO> cityList = mapCode.get(upload.getRegistrationContactCity());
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
						upload.setRegistrationContactAreaCode(areaCode);
					}
				}
				List<BaseTaxPayerDTO> list = new ArrayList<>();
				if (dupPayersMap.get(upload.getTaxPayerCode()) == null) {
					list.add(upload);
					dupPayersMap.put(upload.getTaxPayerCode(), upload.getBase_tax_payername());
					payersMap.put(upload.getBase_tax_payername(), list);
				} else {
					error += "统一社会信用代码[" + upload.getTaxPayerCode() + "]重复！";

					// list = payersMap.get(payer.getBase_tax_payername());
					// list.add(payer);
					// payersMap.put(payer.getBase_tax_payername(), list);
				}

				// 增值税纳税人类型合规校验
				if (StringUtils.isBlank(upload.getTaxPayerType())) {
					error += "增值税纳税人类型不能为空！";
				} else {
					error = complianceVerif(error, DataObject.getStringValue(upload.getTaxPayerType(), ""),
							"增值税纳税人类型，只能填写normal或small！", "normal", "small");
				}

				// 是否适用农产品加计扣除合规校验
				if (StringUtils.isNotBlank(upload.getIsAgriDeduc())) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsAgriDeduc(), ""),
							"是否适用农产品加计扣除，只能填写1或0！", "1", "0");
				}

				// 是否加计抵减合规校验
				if (StringUtils.isNotBlank(upload.getIsExtOffset())) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsExtOffset(), ""),
							"是否加计抵减，只能填写1或0！", "1", "0");
				}

				// 是否使用试点建设培育产教融合型企业合规校验
				if (StringUtils.isNotBlank(upload.getIsEducationTrial())) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getIsEducationTrial(), ""),
							"是否使用试点建设培育产教融合型企业，只能填写1或0！", "1", "0");
				}

				// 出口退税类型合规校验
				if (StringUtils.isNotBlank(upload.getExportType())) {
					error = complianceVerif(error, DataObject.getStringValue(upload.getExportType(), ""),
							"出口退税类型，只能填写10或20！", "10", "20");
				}
				if (StringUtils.isBlank(error)) {
					String userId = UserContext.getCurrent().getUserid();

					if (StringUtils.isBlank(upload.getCreateMan())) {
						upload.setCreateMan(userId);
					}

					if (StringUtils.isBlank(upload.getUpdateMan())) {
						upload.setUpdateMan(userId);
					}
					baseTaxPayerService.create(upload);
					mapAllPayer.put(upload.getBase_tax_payername(), upload.getBase_tax_payerid());
					mapPayerByCode.put(upload.getTaxPayerCode(), upload.getBase_tax_payerid());
				} else {
					error = "第" + line + "行：" + error;
					errorList.add(error);
				}
			}
			if (CollectionUtils.isEmpty(errorList)) {
				res.setSuccess(true);
				res.setSuccessCount(baseTaxPayerDTOList.size());
			} else {
				StringBuilder stringBuilder = new StringBuilder();
				for (String error : errorList) {
					stringBuilder.append(error);
				}
				throw new BusinessException(stringBuilder.toString());
			}
		} catch (Throwable e) {
			res.setSuccess(false);
			res.setMessageInfo(e.getMessage());
		}
		return res;
	}

	/**
	 * 省市区校验。
	 *
	 * @param baseTaxPayer
	 * @param map
	 * @return
	 * @throws Exception
	 */
	private String checkRegionCode(BaseTaxPayerDTO baseTaxPayer, Map<String, List<RegionCodeDTO>> map, String error)
			throws Exception {
		StringBuilder sbInfo1 = new StringBuilder();
		String registrationCountry = baseTaxPayer.getRegisteredCountry();
		String registrationProvince = baseTaxPayer.getRegistrationContactProv();
		String registrationCity = baseTaxPayer.getRegistrationContactCity();
		String registrationArea = baseTaxPayer.getRegistrationContactArea();
		List<RegionCodeDTO> listReCountry = map.get(registrationCountry);
		List<RegionCodeDTO> listReProvince = map.get(registrationProvince);
		List<RegionCodeDTO> listReCity = map.get(registrationCity);
		List<RegionCodeDTO> listReArea = map.get(registrationArea);

		if (StringUtils.isBlank(registrationCountry)) {
			error += "注册地址:国家(地区)不能为空！";
		} else if (!StringUtils.isBlank(registrationCountry) && (null == listReCountry || listReCountry.size() == 0)) {
			error += "注册地址:国家(地区)[" + registrationCountry + "]在系统中不存在！";
		}

		if (CHINA.equals(registrationCountry) && StringUtils.isBlank(registrationProvince)) {
			error += "注册地址:国家(地区)=中国时，注册省级行政必填！";
		} else if (!StringUtils.isBlank(registrationProvince)
				&& (null == listReProvince || listReProvince.size() == 0)) {
			error += "注册省级行政区[" + registrationProvince + "]在系统中不存在！";
		}
		if (CHINA.equals(registrationCountry) && StringUtils.isBlank(registrationCity)) {
			error += "注册地址:国家(地区)=中国时，注册地级行政区必填！";
		} else if (!StringUtils.isBlank(registrationCity) && (null == listReCity || listReCity.size() == 0)) {
			error += "注册地级行政区[" + registrationCity + "]在系统中不存在！";
		}
		if (CHINA.equals(registrationCountry) && StringUtils.isBlank(registrationArea)) {
			error += "注册地址:国家(地区)=中国时，注册县级行政区必填！";
		} else if (!StringUtils.isBlank(registrationArea) && (null == listReArea || listReArea.size() == 0)) {
			error += "注册县级行政区[" + registrationArea + "]在系统中不存在！";
		}
		if (CHINA.equals(registrationCountry) && StringUtils.isBlank(baseTaxPayer.getRegistrationContactDeta())) {
			error += "注册地址:国家(地区)=中国时，详细注册地址必填！";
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
				error += "注册省级行政区不隶属于注册地址:国家(地区)！";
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
				error += "注册地级行政区不隶属于注册省级行政区！";
			}
		}
		if (!CollectionUtils.isEmpty(listReProvince) && !CollectionUtils.isEmpty(listReCity)
				&& !CollectionUtils.isEmpty(listReArea)) {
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
				error += "注册县级行政区不隶属于注册地级行政区！";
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
				error += "注册县级行政区不隶属于注册地级行政区！";
			}
		}
		if (!StringUtils.isBlank(sbInfo1.toString())) {
			baseTaxPayer.resetRegisteredCountry();
			baseTaxPayer.resetRegistrationContactArea();
			baseTaxPayer.resetRegistrationContactProv();
			baseTaxPayer.resetRegistrationContactCity();
		}

		StringBuilder sbInfo2 = new StringBuilder();
		String businessCountry = baseTaxPayer.getBusinessCountry();
		String businessProvince = baseTaxPayer.getBusinessProv();
		String businessCity = baseTaxPayer.getBusinessCity();
		String businessArea = baseTaxPayer.getBusinessArea();
		List<RegionCodeDTO> listBuCountry = map.get(businessCountry);
		List<RegionCodeDTO> listBuProvince = map.get(businessProvince);
		List<RegionCodeDTO> listBuCity = map.get(businessCity);
		List<RegionCodeDTO> listBuArea = map.get(businessArea);
		if (!StringUtils.isBlank(businessCountry) && (null == listBuCountry || listBuCountry.size() == 0)) {
			error += "经营地址:国家(地区)[" + businessCountry + "]在系统中不存在！";
		}
		if (!StringUtils.isBlank(businessProvince) && (null == listBuProvince || listBuProvince.size() == 0)) {
			error += "经营省级行政区[" + businessProvince + "]在系统中不存在！";
		}
		if (!StringUtils.isBlank(businessCity) && (null == listBuCity || listBuCity.size() == 0)) {
			error += "经营地级行政区[" + businessCity + "]在系统中不存在！";
		}
		if (!StringUtils.isBlank(businessArea) && (null == listBuArea || listBuArea.size() == 0)) {
			error += "经营县级行政区[" + businessArea + "]在系统中不存在！";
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
				error += "经营省级行政区不隶属于经营地址:国家(地区)！";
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
				error += "经营地级行政区不隶属于经营省级行政区！";
			}
		}
		if (!CollectionUtils.isEmpty(listBuProvince) && !CollectionUtils.isEmpty(listBuCity)
				&& !CollectionUtils.isEmpty(listBuArea)) {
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
				error += "经营县级行政区不隶属于经营地级行政区！";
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
				error += "经营县级行政区不隶属于经营地级行政区！";
			}
		}
		if (!StringUtils.isBlank(sbInfo2.toString())) {
			baseTaxPayer.resetBusinessCountry();
			baseTaxPayer.resetBusinessArea();
			baseTaxPayer.resetBusinessProv();
			baseTaxPayer.resetBusinessCity();
		}
		if (!StringUtils.isBlank(sbInfo2.toString()) || !StringUtils.isBlank(sbInfo1.toString())) {
			// 有校验错误返回true

			error += String.format(baseTaxPayer.getTaxPayerCode() + "， %2$s  %3$s!",
					baseTaxPayer.getBase_tax_payername(), sbInfo1, sbInfo2);
		}
		return error;
	}

	/**
	 * 合规校验
	 * 
	 * @param
	 * @param verifField
	 * @param message
	 * @param valueOne
	 * @param valueTwo
	 */
	public String complianceVerif(String error, String verifField, String message, String valueOne, String valueTwo) {
		if (!valueOne.equals(verifField) && !valueTwo.equals(verifField)) {
			error += message;
		}
		return error;
	}

}
