package com.deloitte.tms.base.core.extensions.custom.impl;

import com.alibaba.fastjson.JSON;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseAccountService;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseOrgService;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.date.DateUtils;
import com.deloitte.tms.core.util.string.IdGenerator;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseOrg;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseSearch;
import com.deloitte.tms.dminterface.entity.TaxEnterpriseOrgTaxInfoResponseBean;
import com.deloitte.tms.dminterface.entity.TaxEnterpriseSearchResponseBean;
import com.deloitte.tms.dminterface.service.TaxEnterpriseService;

import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.util.ActionSessionManager;
import net.ibizsys.runtime.util.IAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service("TaxEnterpriseOrgServiceImpl")
public class TaxEnterpriseOrgServiceImpl extends AbstractCoreServiceImpl implements ITaxEnterpriseOrgService {
    @Autowired
    IBaseTaxPayerService baseTaxPayerService;
    @Autowired
    IBaseTaxInfStaffService baseTaxInfStaffService;
    @Autowired
    IBaseTaxCatService baseTaxCatService;
    @Autowired
    IBaseTaxPayerCatService baseTaxPayerCatService;
	@Autowired
	IBaseTaxAuthorityService baseTaxAuthorityService;
    
    private static final Timestamp DEFAULT_START = DateUtils.strToTimestamp("yyyy-MM-dd", "1990-01-01");

    /**
     * 查询办税员信息
     * @param payer
     * @return
     * @throws Throwable
     */
    protected BaseTaxInfStaffDTO findStaff(BaseTaxPayerDTO payer) throws Throwable {
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseTaxInfStaffService.FIELD_INF_STAFF, payer.getBase_tax_payerid());
        sc.eq(IBaseTaxInfStaffService.FIELD_IS_DEC, 1);
		sc.eq(IBaseTaxInfStaffService.FIELD_IS_SUB_DEC, 0);
        List<BaseTaxInfStaffDTO> list = baseTaxInfStaffService.selectDefault(sc);
        if (list.isEmpty()) {
            throw new BusinessException("缺少主办税员信息，请维护");
        } else {
            return list.get(0);
        }
    }

    /**
     * 填充信息
     * @param payer
     * @return
     * @throws Throwable
     */
    protected ITaxEnterpriseOrg getOrgInfo(BaseTaxPayerDTO payer) throws Throwable {
        BaseTaxInfStaffDTO staff = findStaff(payer);
        ITaxEnterpriseOrg org = new ITaxEnterpriseOrg();
        org.setTax_payer_id(payer.getBase_tax_payerid());
        org.setOrgId(payer.getCytUsercode());
        org.setProvince(payer.getRegistrationContactProv());
        org.setCity(payer.getRegistrationContactCity());
        org.setLoginMethod(staff.getLoginMethod());
        org.setLoginAccount(staff.getLoginId());
        org.setLoginPassword(staff.getLoginPassword());
        org.setUserLoginMethod(staff.getPersonalLoginMethod());
        org.setUserType(staff.getTaxStaffType());
        org.setUserIdentification(staff.getCardNum());
        org.setUserLoginAccount(staff.getName());
        org.setUserLoginPassword(staff.getPersonalPassword());
        org.setTaxSubMobile(staff.getFixedPhone());
        org.setTaxMobile(staff.getMobilePhone());
        return org;
    }

    /*** 保存或存储数据
 * @param payer 参数
 * @return 返回字符串结果
 */
    @Override
    public String saveOrg(BaseTaxPayerDTO payer) {
        try {
            TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
            ITaxEnterpriseOrg org = getOrgInfo(payer);
            // 处理企业变更
            String id = service.doTaxEnterpriseOrg(org, false);
            payer.setCytUsercode(id);
            org.setOrgId(id);

            // 先落库
            ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                baseTaxPayerService.update(payer);
                return null;
            }, null);

            // 采集税源信息
            try {
                BaseTaxPayerDTO newPayer = baseTaxPayerService.get(payer.getBase_tax_payerid());
                getOrgTax(newPayer);
            } catch (Throwable ex) {
                // 出错则调用删除企业
                BaseTaxPayerDTO newPayer = baseTaxPayerService.get(payer.getBase_tax_payerid());
                removeOrg(newPayer);
                throw ex;
            }

			// 执行后续托管账号
			try {
				ITaxEnterpriseAccountService accountService = ServiceFactory.getService(ITaxEnterpriseAccountService.class);
				accountService.createAccount(payer);
			} catch (Throwable ex) {
				log.error(ex);
			}
            return id;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 移除Org
 * @param payer 参数
 */
    @Override
    public void removeOrg(BaseTaxPayerDTO payer) {
        try {
            if (StringUtil.isEmpty(payer.getCytUsercode())) {
                throw new BusinessException("未创建企业信息");
            } else {
                TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
                ITaxEnterpriseOrg org = new ITaxEnterpriseOrg();
                org.setOrgId(payer.getCytUsercode());
                org.setTax_payer_id(payer.getBase_tax_payerid());
                service.doTaxEnterpriseOrg(org, true);
                payer.setCytUsercode(null);
                payer.setTax_task_finish(0);
                payer.setTax_task_msg(null);
                payer.setTax_task_id(null);

                ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                    baseTaxPayerService.update(payer);
                    return null;
                }, null);
            }
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 执行refreshOrgTax操作
 * @param tax 参数
 */
    @Override
    public void refreshOrgTax(BaseTaxPayerDTO tax) {
        try {
            if (StringUtil.isEmpty(tax.getTax_task_id())) {
                throw new BusinessException("未发起企业税务采集任务");
            }

            if (tax.getTax_task_finish()!=null&&tax.getTax_task_finish()==1) {
                // 已经完成
                return;
            }

            TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
            ITaxEnterpriseSearch search = new ITaxEnterpriseSearch();
            search.setTax_payer_id(tax.getBase_tax_payerid());
            search.setId(tax.getTax_task_id());
            TaxEnterpriseSearchResponseBean result = service.doTaxEnterpriseSearch(search);
            if ("0".equals(result.getProcess_code()) || "-1".equals(result.getProcess_code())) {
                // 执行结束
                tax.setTax_task_finish(1);
            }
            tax.setTax_task_msg(result.getProcess_msg());

            ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                baseTaxPayerService.update(tax);
                return null;
            }, null);
            
            
            // 如成功则执行同步税费种
            if ("0".equals(result.getProcess_code())) {
        		logger.debug(">>>>企业税务数据采集成功，开始同步执行获取税费种信息");
            	boolean getTaxCat = CoreContextUtil.getBooleanContextProperty("taxEnterprise.taxCat.auto", false, "企享云采集税源后自动同步税费种");
        		logger.debug(">>>>自动执行="+getTaxCat);
            	if (getTaxCat) {
	            	ActionSessionManager.getTransactionalUtil().required_new(objects -> {
	            		BaseTaxPayerDTO tmp = baseTaxPayerService.get(tax.getBase_tax_payerid());
	                	gainOrgTaxCat(tmp);
	                    return null;
	                }, null);
            	}
        		logger.debug(">>>>企业税务数据采集成功，执行获取税费种信息结束");
            }
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 执行getOrgTax操作
 * @param payer 参数
 */
    @Override
    public void getOrgTax(BaseTaxPayerDTO payer) {
        try {
//            if (payer.getTax_task_finish()!=null&&payer.getTax_task_finish()==1) {
//                throw new BusinessException("已采集企业税务信息，请勿重复采集");
//            }

            // 执行采集
            TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
            ITaxEnterpriseOrg org = new ITaxEnterpriseOrg();
            org.setOrgId(payer.getCytUsercode());
            org.setTax_payer_id(payer.getBase_tax_payerid());

            String taskId = service.doTaxEnterpriseOrgTax(org);
            payer.setTax_task_id(taskId);
            payer.setTax_task_finish(0);
            payer.setTax_task_msg(null);

            ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                baseTaxPayerService.update(payer);
                return null;
            }, null);

            // 刷新一次状态
            BaseTaxPayerDTO newPayer = baseTaxPayerService.get(payer.getBase_tax_payerid());
            refreshOrgTax(newPayer);
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

	/*** 执行gainOrgTaxCat操作
 * @param payer 参数
 * @return 返回字符串结果
 */
	@Override
	public String gainOrgTaxCat(BaseTaxPayerDTO payer) {
		try {
			logger.debug(">>>>开始获取"+payer.getBase_tax_payername()+"企业信息");
			// 执行获取
            TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
            ITaxEnterpriseOrg org = new ITaxEnterpriseOrg();
            org.setOrgId(payer.getCytUsercode());
            org.setTax_payer_id(payer.getBase_tax_payerid());
            
			logger.debug(">>>>开始调用DM获取企业信息");
			logger.debug(">>>>参数="+JSON.toJSONString(org));
            List<TaxEnterpriseOrgTaxInfoResponseBean> data = service.doTaxEnterpriseOrgTaxInfo(org);
            if (data==null) {
            	data = new ArrayList<>();
            }
			logger.debug(">>>>调用DM获取企业信息成功，数量="+data.size());

			logger.debug(">>>>开始获取"+payer.getBase_tax_payername()+"税费种台账");
			String catMsg = (String) ActionSessionManager.getTransactionalUtil().required_new(new IAction() {
				@Override
				public Object execute(Object[] objects) throws Throwable {
					List<TaxEnterpriseOrgTaxInfoResponseBean> allData = (List<TaxEnterpriseOrgTaxInfoResponseBean>) objects[0];
					logger.debug(">>>>过滤代扣代缴，原数据="+allData.size());
					List<TaxEnterpriseOrgTaxInfoResponseBean> data = allData.stream().filter(e->
									(e.getType()==null||"0".equals(e.getType()))&&!"代扣代缴".equals(e.getTaxMethod()))
							.collect(Collectors.toList());
					logger.debug(">>>>过滤代扣代缴结束，数据="+data.size());

					List<BaseTaxCatDTO> insertCatList = new ArrayList<>();
					List<BaseTaxPayerCatDTO> insertPayerCatList = new ArrayList<>();
					if (!data.isEmpty()) {
						// 获取现有税目
						Set<String> allName = new HashSet<>();
						for (TaxEnterpriseOrgTaxInfoResponseBean bean: data) {
							String name = findTaxCatName(bean);
							if (StringUtil.isNotEmpty(name)) {
								allName.add(name);
							}
						}
						logger.debug(">>>>涉及税目="+allName);

						Map<String, BaseTaxCatDTO> catIdMap = findTaxCatMap(allName);
						Map<String, List<BaseTaxCatDTO>> catNameMap = catIdMap.values().stream().filter(e->e.getTaxCatName()!=null)
								.collect(Collectors.groupingBy(BaseTaxCatDTO::getTaxCatName));
						logger.debug(">>>>获取系统税目数据，数量="+catIdMap.size());

						Map<String, List<BaseTaxPayerCatDTO>> payerCatMap = findTaxPayerCatMap(payer, catIdMap);
						logger.debug(">>>>获取"+payer.getBase_tax_payername()+"税费种数据，数量="+payerCatMap.size());

						ICodeListRuntime taxRule = baseTaxCatService.getSystemRuntime().getCodeListRuntime("TaxRule");

						// 逐条处理
						for (TaxEnterpriseOrgTaxInfoResponseBean bean: data) {
							logger.debug(">>>>开始处理税费种数据: "+JSON.toJSONString(bean));
							try {
								// 税目名称
								String name = findTaxCatName(bean);
								logger.debug(">>>>税目名称: "+name);
								if (StringUtil.isNotEmpty(name)) {
									// 判断是否存在
									if (!catNameMap.containsKey(name)) {
										logger.debug(">>>>税目名称"+name+"未找到，尝试创建税目");
										BaseTaxCatDTO tmpCat = newTaxCat(payer, bean);
										catNameMap.put(name, new ArrayList<>());
										catNameMap.get(name).add(tmpCat);
										insertCatList.add(tmpCat);
									}

									// 申报期限
									IPSCodeItem item = taxRule.getPSCodeItemByText(bean.getPeriodType(), true);
									String periodName = item==null?bean.getPeriodType():item.getValue();

									List<BaseTaxCatDTO> cat = catNameMap.get(name);
									List<BaseTaxPayerCatDTO> payerCat = payerCatMap.get(name+periodName);
									// 暂时只处理创建
									if (cat!=null&&!cat.isEmpty()&&payerCat==null) {
										logger.debug(">>>>税目"+name+periodName+"已找到，税费种未录入，尝试创建税费种");
										BaseTaxPayerCatDTO tmpPayerCat = newTaxPayerCat(payer, cat.get(0), bean);
										payerCatMap.put(name, new ArrayList<>());
										payerCatMap.get(name).add(tmpPayerCat);
										insertPayerCatList.add(tmpPayerCat);
									}
								}
							} catch(Throwable e) {
								logger.error(">>>>处理税费种数据出错，"+e.getMessage());
								logger.error(e);
							}
						}
					}

					// 处理创建
					if (!insertCatList.isEmpty()) {
						baseTaxCatService.rawCreate(insertCatList, false);
					}
					if (!insertPayerCatList.isEmpty()) {
						baseTaxPayerCatService.rawCreate(insertPayerCatList, false);
					}

					return "共创建"+insertCatList.size()+"条税目规则，"+insertPayerCatList.size()+"条税费种台账";
				}
			}, new Object[]{data});
			logger.error(">>>>获取"+payer.getBase_tax_payername()+"税费种台账结束，"+catMsg);


			logger.debug(">>>>开始获取"+payer.getBase_tax_payername()+"跨区域信息");
			String regionMsg = (String) ActionSessionManager.getTransactionalUtil().required_new(new IAction() {
				@Override
				public Object execute(Object[] objects) throws Throwable {
					List<TaxEnterpriseOrgTaxInfoResponseBean> allData = (List<TaxEnterpriseOrgTaxInfoResponseBean>) objects[0];
					logger.debug(">>>>跨区域，原数据="+allData.size());
					List<TaxEnterpriseOrgTaxInfoResponseBean> data = allData.stream().filter(e->"1".equals(e.getType()))
							.collect(Collectors.toList());
					logger.debug(">>>>过滤跨区域结束，数据="+data.size());

					List<BaseTaxAuthorityDTO> authorityCreateList = new ArrayList<>();
					List<BaseTaxAuthorityDTO> authorityUpdateList = new ArrayList<>();
					if (!data.isEmpty()) {
						// 获取现有跨区域信息
						Map<String, BaseTaxAuthorityDTO> nameMap = findReginNameSet(payer);

						for (TaxEnterpriseOrgTaxInfoResponseBean bean: data) {
							logger.debug(">>>>开始处理跨区域数据: "+JSON.toJSONString(bean));
							try {
								String name = bean.getRegionOfficeName();
								if (!nameMap.containsKey(name)) {
									logger.debug(">>>>主管税务机关名称" + name + "未找到，尝试创建");

									BaseTaxAuthorityDTO dto = baseTaxAuthorityService.createEntity();
									dto.setLegalRepresentative(bean.getRegionUser());
									dto.setBase_tax_payerid(payer.getBase_tax_payerid());
									dto.setBaseTaxAuthorityId(IdGenerator.getUUID());
									dto.setTaxPayerStatus(bean.getRegionPayerStatus());
									dto.setBusinessAddress(bean.getRegionAddress());
									dto.setAuthorityName(name);
									dto.setOrgId4Data(payer.getOrgId4Data());
									dto.setOrgCode4Data(payer.getOrgCode4Data());
									authorityCreateList.add(dto);

									// 记录数据
									nameMap.put(name, dto);
								} else {
									logger.debug(">>>>已找到主管税务机关名称" + name + "，进行更新");
									BaseTaxAuthorityDTO dto = nameMap.get(name);
									dto.setLegalRepresentative(bean.getRegionUser());
									dto.setTaxPayerStatus(bean.getRegionPayerStatus());
									dto.setBusinessAddress(bean.getRegionAddress());

									if (!authorityCreateList.contains(dto) && !authorityUpdateList.contains(dto)) {
										// 添加到更新
										authorityUpdateList.add(dto);
									}
								}
							} catch (Throwable e) {
								logger.error(">>>>处理跨区域数据出错，"+e.getMessage());
								log.error(e);
							}
						}
					}

					// 处理创建
					if (!authorityCreateList.isEmpty()) {
						baseTaxAuthorityService.rawCreate(authorityCreateList, false);
					}
					if (!authorityUpdateList.isEmpty()) {
						baseTaxAuthorityService.rawUpdate(authorityUpdateList, false);
					}
					return "共创建"+authorityCreateList.size()+"条，更新"+authorityUpdateList.size()+"条跨区域信息";
				}
			}, new Object[]{data});
			logger.error(">>>>获取"+payer.getBase_tax_payername()+"跨区域信息结束，"+regionMsg);

			return catMsg+"<br>"+regionMsg;
		} catch (Throwable e) {
			logger.error(">>>>获取"+payer.getBase_tax_payername()+"企业信息出错，"+e.getMessage());
			throw new TmsRuntimeException(e);
		} 
	}
	
	/**
	 * 获取税目编码
	 * @param bean
	 * @return
	 */
	protected String findTaxCatCode(TaxEnterpriseOrgTaxInfoResponseBean bean) {
		return  bean.getTaxCatSubNo()==null?bean.getTaxCatNo():bean.getTaxCatSubNo();
	}
	
	/**
	 * 获取税目名称
	 * @param bean
	 * @return
	 */
	protected String findTaxCatName(TaxEnterpriseOrgTaxInfoResponseBean bean) {
		String name = bean.getTaxCatName();
		if (StringUtil.isNotEmpty(bean.getTaxCatSubName())) {
			name += "-"+bean.getTaxCatSubName();
		}
		return name;
	}
	
	/**
	 * 获取现有税费种台账
	 * @param payer
	 * @param catIdMap 
	 * @return
	 * @throws Throwable 
	 */
	protected Map<String, List<BaseTaxPayerCatDTO>> findTaxPayerCatMap(BaseTaxPayerDTO payer, Map<String, BaseTaxCatDTO> catIdMap) throws Throwable {
		Map<String, List<BaseTaxPayerCatDTO>> map = new HashMap<>();
		
		SearchContextDTO sc = new SearchContextDTO();
		sc.in(IBaseTaxPayerCatService.FIELD_PAYER_CAT_PAYER, payer.getBase_tax_payerid());
		for (BaseTaxPayerCatDTO cat : baseTaxPayerCatService.selectDefault(sc)) {
			BaseTaxCatDTO sysCat = catIdMap.get(cat.getBaseTaxPayerCat());
			if (sysCat!=null) {
				String code = sysCat.getTaxCatName()+sysCat.getTaxRule();
				if (!map.containsKey(code)) {
					map.put(code, new ArrayList<>());
				}
				map.get(code).add(cat);
			}
		}
		return map;
	}

	/**
	 * 创建税费种台账
	 * @param payer
	 * @param cat
	 * @param bean
	 * @return
	 * @throws Throwable 
	 */
	protected BaseTaxPayerCatDTO newTaxPayerCat(BaseTaxPayerDTO payer, BaseTaxCatDTO cat,
			TaxEnterpriseOrgTaxInfoResponseBean bean) throws Throwable {
		BaseTaxPayerCatDTO payerCat = baseTaxPayerCatService.createEntity();
		payerCat = baseTaxPayerCatService.getDraft(payerCat);
		
		ICodeListRuntime taxRule = baseTaxCatService.getSystemRuntime().getCodeListRuntime("TaxRule");
		ICodeListRuntime taxMethod = baseTaxCatService.getSystemRuntime().getCodeListRuntime("LevyMethod");

		payerCat.setBaseTaxPayerCatId(IdGenerator.getUUID());
		
		// 纳税主体信息
		payerCat.setPayer_cat_payer(payer.getBase_tax_payerid());
		payerCat.setBaseTaxPayername(payer.getBase_tax_payername());
		
		// 税目信息
		payerCat.setBaseTaxPayerCat(cat.getBaseTaxCatId());
		payerCat.setTaxType(cat.getTaxType());
		payerCat.setTaxRate(cat.getTaxRate());
		payerCat.setTaxCatName(cat.getTaxCatName());
		payerCat.setUnitTaxAmount(cat.getUnitTaxAmount());
		
		// 申报期限
		IPSCodeItem item = null;
		if (StringUtil.isNotEmpty(bean.getPeriodType())) {
			item = taxRule.getPSCodeItemByText(bean.getPeriodType(), true);
			if (item==null) {
				payerCat.setTaxRule(bean.getPeriodType());
			} else {
				payerCat.setTaxRule(item.getValue());
			}
		}
		
		// 征收方式
		if (StringUtil.isNotEmpty(bean.getTaxMethod())) {
			item = taxMethod.getPSCodeItemByText(bean.getTaxMethod(), true);
			if (item==null) {
				payerCat.setTaxMethod(bean.getTaxMethod());
			} else {
				payerCat.setTaxMethod(item.getValue());
			}
		}

		// 起止日期
		payerCat.setStartDate(bean.getStartDate()==null?null:DateUtils.strToTimestamp("yyyy-MM-dd", bean.getStartDate()));
		payerCat.setDeactivateDate(bean.getEndDate()==null?null:DateUtils.strToTimestamp("yyyy-MM-dd", bean.getEndDate()));
		
		doValidation(payerCat);
		return payerCat;
	}
	
	/**
	 * 税费种校验
	 * @param payerCat
	 */
	protected void doValidation(BaseTaxPayerCatDTO payerCat) {
		if (StringUtil.isEmpty(payerCat.getTaxCatName())) {
			throw new BusinessException("税目名称未填写");
		}
		if (payerCat.getStartDate()==null) {
			throw new BusinessException("启用日期未填写");
		}
	}

	/**
	 * 创建税目规则
	 * @param payer 
	 * @param bean
	 * @return
	 * @throws Throwable 
	 */
	protected BaseTaxCatDTO newTaxCat(BaseTaxPayerDTO payer, TaxEnterpriseOrgTaxInfoResponseBean bean) throws Throwable {
		BaseTaxCatDTO cat = baseTaxCatService.createEntity();
		cat = baseTaxCatService.getDraft(cat);
		
		ICodeListRuntime taxType = baseTaxCatService.getSystemRuntime().getCodeListRuntime("TaxCategory");

		cat.setBaseTaxCatId(IdGenerator.getUUID());
		// 税种
		if (StringUtil.isNotEmpty(bean.getTaxType())) {
			IPSCodeItem item = taxType.getPSCodeItemByText(bean.getTaxType(), true);
			if (item!=null) {
				cat.setTaxType(item.getValue());
			} else {
				throw new BusinessException("不支持的税种"+bean.getTaxType());
			}
		} else {
			throw new BusinessException("税种为空");
		}

		
		// 税目编码
		cat.setTaxCatCode(findTaxCatCode(bean));
		// 税目名称
		cat.setTaxCatName(findTaxCatName(bean));
		// 税率
		cat.setTaxRate(bean.getTaxRate()==null?null:bean.getTaxRate());
		// 启用日期
		cat.setStartDate(DEFAULT_START);
		// 是否启用
		cat.setIsWork(1);
		
		doValidation(cat);
		return cat;
	}

	/**
	 * 必填校验
	 */
	protected void doValidation(BaseTaxCatDTO cat) {
		if (StringUtil.isEmpty(cat.getTaxType())) {
			throw new BusinessException("税种未填写");
		}
		if (StringUtil.isEmpty(cat.getTaxCatCode())) {
			throw new BusinessException("税目编号未填写");
		}
		if (StringUtil.isEmpty(cat.getTaxCatName())) {
			throw new BusinessException("税目名称未填写");
		}
		if (cat.getStartDate()==null) {
			throw new BusinessException("启用日期未填写");
		}
		if (cat.getIsWork()==null) {
			throw new BusinessException("是否启用未填写");
		}
	}

	/**
	 * 获取税目记录
	 * @param names
	 * @return idMap
	 * @throws Throwable 
	 */
	protected Map<String, BaseTaxCatDTO> findTaxCatMap(Set<String> names) throws Throwable {
		Map<String, BaseTaxCatDTO> map = new HashMap<>();
		if (names==null||names.isEmpty()) {
			return map;
		}
		
		SearchContextDTO sc = new SearchContextDTO();
		sc.in(IBaseTaxCatService.FIELD_TAX_CAT_NAME, String.join(",", names));
		sc.eq(IBaseTaxCatService.FIELD_IS_WORK, 1);
		for (BaseTaxCatDTO cat : baseTaxCatService.selectDefault(sc)) {
			map.put(cat.getBaseTaxCatId(), cat);
		}
		return map;
	}

	/**
	 * 获取跨区域记录
	 * @param payer
	 * @return set
	 * @throws Throwable
	 */
	protected Map<String, BaseTaxAuthorityDTO> findReginNameSet(BaseTaxPayerDTO payer) throws Throwable {
		Map<String, BaseTaxAuthorityDTO> map = new HashMap<>();

		SearchContextDTO sc = new SearchContextDTO();
		sc.in(IBaseTaxAuthorityService.FIELD_BASE_TAX_PAYERID, payer.getBase_tax_payerid());
		sc.nvl(IBaseTaxAuthorityService.FIELD_ACCOUNT_ID);
		for (BaseTaxAuthorityDTO cat : baseTaxAuthorityService.selectDefault(sc)) {
			map.put(cat.getAuthorityName(), cat);
		}
		return map;
	}
}
