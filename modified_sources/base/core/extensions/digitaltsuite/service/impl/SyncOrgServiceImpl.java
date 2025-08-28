package com.deloitte.tms.base.core.extensions.digitaltsuite.service.impl;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.deloitte.tms.base.core.base.dataimport.BaseOrgImportDataRuntime;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.BaseOrgHisDTO;
import com.deloitte.tms.base.core.base.dto.BaseSetBooksDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgHisService;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.base.service.IBaseSetBooksService;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncOrgService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.event.CoreContextInitedEvent;
import com.deloitte.tms.core.event.IEventListener;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.messagebus.service.MsbManager;
import com.deloitte.tms.core.result.ServiceResponse;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.security.UserContext;

/**
 * @description: 同步外围全量组织信息
 * @author: rzw
 * @create: 2022-10-13 10:55
 **/
@Slf4j
@Service("SyncOrgServiceImpl")
public class SyncOrgServiceImpl extends BaseOrgImportDataRuntime implements ISyncOrgService {


    @Autowired
    IBaseOrgService orgService;

    protected Map<String, String> orghashMap;

    protected Map<String, BaseOrgDTO> hashMap;

    protected Map<String, BaseOrgDTO> orgCodeHashMap;

    private  Map taxHashMap = new HashMap<>();

    private  Map setBookHaseMap = new HashMap();

    @Autowired
    IBaseUserService userService;

    IBaseOrgHisService baseOrgHisService;


    public SyncOrgServiceImpl(){
    	MsbManager.addEventListener(CoreContextInitedEvent.class, new IEventListener<CoreContextInitedEvent>() {

			@Override
			public ServiceResponse fired(CoreContextInitedEvent event) {
				SearchContextDTO selectCond = new SearchContextDTO();
				try {
					List<BaseOrgDTO> select = SpringContextHolder.getBean(IBaseOrgService.class)
							.selectDefault(selectCond);
					hashMap = new HashMap<>();
					orghashMap = new HashMap<>();
					orgCodeHashMap = new HashMap<>();
					for (BaseOrgDTO baseOrg : select) {
						hashMap.put(baseOrg.getBaseorgname(), baseOrg);
						orghashMap.put(baseOrg.getOrgCode(), baseOrg.getBaseorgid());
						orgCodeHashMap.put(baseOrg.getOrgCode(), baseOrg);
					}

					List<BaseTaxPayerDTO> taxPayerDTOList = SpringContextHolder.getBean(IBaseTaxPayerService.class)
							.selectDefault(new SearchContextDTO());

					for (BaseTaxPayerDTO taxPayerDTO : taxPayerDTOList) {
						taxHashMap.put(taxPayerDTO.getBase_tax_payername(), taxPayerDTO);
					}

					List<BaseSetBooksDTO> setBooksDTOList = SpringContextHolder.getBean(IBaseSetBooksService.class)
							.selectDefault(new SearchContextDTO());
					for (BaseSetBooksDTO setBooksDTO : setBooksDTOList) {
						setBookHaseMap.put(setBooksDTO.getSetBookCode(), setBooksDTO);
					}

				} catch (Throwable e) {
					log.error(e.getMessage());
				}
				return new ServiceResponse<>();
			}
		});

    }



    /*** 执行syncOrg操作
 * @param orglist 列表数据
 * @return 返回ServiceResponse类型的对象
 */
    @Override
    public ServiceResponse syncOrg(List<BaseOrgDTO> orglist) {

        DateFormat formatter = new SimpleDateFormat("yyyyMMDD");
        List<StringBuilder> errorList = new ArrayList<>();
        ServiceResponse res = new ServiceResponse();
        try {
            //调用组织备份功能
            baseOrgHisService.orgHisSync(new BaseOrgHisDTO());


            List<BaseUserDTO> baseUserDTOList = userService.selectDefault(new SearchContextDTO());
            Map<String, String> userIdMap = baseUserDTOList.stream().collect(Collectors.toMap(BaseUserDTO::getCname, BaseUserDTO::getBaseuserid , (k1, k2) -> k1));



            int line = 0;
            List<String> pCodeListInSheet = new ArrayList<>();
            for (BaseOrgDTO baseOrgDTO : orglist) {
                line ++;

              StringBuilder stringBuilder = new StringBuilder();

              baseOrgDTO.setSetupDate(baseOrgDTO.getSetupDate());
              baseOrgDTO.setCancelDate(baseOrgDTO.getCancelDate());
              baseOrgDTO.setDeactivateDate(baseOrgDTO.getDeactivateDate());
              baseOrgDTO.setStartDate(baseOrgDTO.getStartDate());


              BaseOrgDTO headOrg =  hashMap.get(baseOrgDTO.getHeadOrg());
              if (!ObjectUtils.isEmpty(headOrg)) {
                  baseOrgDTO.setHeadOrgId(headOrg.getHeadOrgId());
              }

              BaseOrgDTO branchHead =  hashMap.get(baseOrgDTO.getBranchHeadName());
              if (!ObjectUtils.isEmpty(branchHead)) {
                  baseOrgDTO.setBranchHeadOrgId(branchHead.getBranchHeadOrgId());
              }


                // 根据纳税人主体名称获取
                if (!ObjectUtils.isEmpty(baseOrgDTO.get("TAX_PAYER_NAME")) && !ObjectUtils.isEmpty(taxHashMap.get(baseOrgDTO.getTaxPayerName()))) {
                    BaseTaxPayerDTO payerDTO = (BaseTaxPayerDTO) taxHashMap.get(baseOrgDTO.getTaxPayerName());
                    baseOrgDTO.setTaxPayerCode(payerDTO.getTaxPayerCode());
                    baseOrgDTO.setTax_payer_id(payerDTO.getBase_tax_payerid());
                }

                //组织校验 复用导入校验逻辑
                stringBuilder = syncOrgVerif(stringBuilder, baseOrgDTO , pCodeListInSheet, formatter);


                String setBookCode = baseOrgDTO.getSetBookCode();
                BaseSetBooksDTO setBooksDTO = new BaseSetBooksDTO();
                if (StringUtils.isNotBlank(setBookCode)) {
                     setBooksDTO = (BaseSetBooksDTO) setBookHaseMap.get(setBookCode);
                    if (!ObjectUtils.isEmpty(setBooksDTO)) {
                        baseOrgDTO.setSetBooksID(setBooksDTO.getBase_set_booksid());
                        baseOrgDTO.setSetBooksName(setBooksDTO.getBaseSetBooksName());
                    }
                } else if (StaticDict.OrgType.ITEM_20.getValue().equals(baseOrgDTO.getOrgType()) &&  StringUtils.isBlank(setBookCode)){
                    stringBuilder.append("账套编码不能为空！");
                }


                if (StringUtils.isNotBlank(baseOrgDTO.getParentCode())) {
                    BaseOrgDTO parenOrg = orgCodeHashMap.get(baseOrgDTO.getParentCode());
                    if (!ObjectUtils.isEmpty(parenOrg)) {
                        baseOrgDTO.setParentName(parenOrg.getBaseorgname());
                        baseOrgDTO.setParentId(parenOrg.getBaseorgid());
                    }
                }

                // 根据账套编码获取
                if (StaticDict.OrgType.ITEM_20.getValue().equals(baseOrgDTO.getOrgType())) {
                    verifSetbook(stringBuilder, baseOrgDTO, setBookCode);
                } else {
                    if (ObjectUtils.isEmpty(setBooksDTO)) {
                        stringBuilder.append("账套编码在系统中不存在！");
                    }
                }

                //校验组织类型
                if (StringUtils.isNotBlank(baseOrgDTO.getOrgType())) {
                    complianceVerif(stringBuilder, baseOrgDTO.getOrgType(), "组织类型，只能填写10或20！", "10", "20");
                }

                //合规校验，是否有效, 只能填写1或0
                if (null == baseOrgDTO.getIsEnable()) {
                    stringBuilder.append("是否有效不能为空！");
                } else {
                    complianceVerif(stringBuilder, DataObject.getStringValue(baseOrgDTO.getIsEnable(), ""), "是否有效, 只能填写1或0！", "1", "0");
                }

                //合规校验，逻辑有效标识, 只能填写1或0
                if (null == baseOrgDTO.getEnable()) {
                    stringBuilder.append("逻辑有效标识不能为空！");
                } else {
                    complianceVerif(stringBuilder, DataObject.getStringValue(baseOrgDTO.getEnable(), "1"), "逻辑有效标识, 只能填写1或0！", "1", "0");
                }

                String plate = baseOrgDTO.getPlate();

                if (StringUtils.isNotBlank(plate)) {

                    //所属板块
                    ICodeListRuntime thePlate = orgService.getSystemRuntime().getCodeListRuntime("ThePlate");

                    IPSCodeItem codelist = thePlate.getPSCodeItem(plate, true);
                    if (ObjectUtils.isEmpty(codelist)) {
                        stringBuilder.append("所属板块【"+plate+"】不存在！");
                    }
                }

                if (ObjectUtils.isEmpty(stringBuilder)) {

                    String userId =  UserContext.getCurrent().getUserid();
                    String createMan =  baseOrgDTO.getCreateMan();
                    if (StringUtils.isBlank(createMan)) {
                        baseOrgDTO.setCreateMan(userId);
                    } else {
                        baseOrgDTO.setCreateMan(userIdMap.get(createMan));
                    }
                    String updateMan = baseOrgDTO.getUpdateMan();
                    if (StringUtils.isBlank(updateMan)) {
                        baseOrgDTO.setUpdateMan(userId);
                    } else {
                        baseOrgDTO.setUpdateMan(userIdMap.get(updateMan));
                    }
                    baseOrgDTO.setOrgCode4Data(baseOrgDTO.getOrgCode());
                    baseOrgDTO.setOrgId4Data(baseOrgDTO.getBaseorgid());
                    orgService.create(baseOrgDTO);
                    hashMap.put(baseOrgDTO.getBaseorgname(), baseOrgDTO);
                    orghashMap.put(baseOrgDTO.getOrgCode(), baseOrgDTO.getBaseorgid());
                    orgCodeHashMap.put(baseOrgDTO.getOrgCode(), baseOrgDTO);
                } else {
                    stringBuilder.insert(0, "第" + line + "行：");
                    errorList.add(stringBuilder);
                }
            }
            if (CollectionUtils.isEmpty(errorList)) {
                res.setSuccess(true);
                res.setSuccessCount(orglist.size());
            } else {
                StringBuilder stringBuilder = new StringBuilder();
                for (StringBuilder error : errorList) {
                    stringBuilder.append(error);
                }
                throw new BusinessException(stringBuilder.toString());
            }

            //刷新组织层级
            orgService.updateOrgLevel(new BaseOrgDTO());

        } catch (Throwable e) {
            res.setSuccess(false);
            res.setMessageInfo(e.getMessage());
        }
        return res;
    }


    /**
     * 合规校验
     * @param error
     * @param verifField
     * @param message
     * @param valueOne
     * @param valueTwo
     */
    public void complianceVerif(StringBuilder error, String verifField, String message, String valueOne, String valueTwo) {
        if (!valueOne.equals(verifField) && !valueTwo.equals(verifField)) {
            error.append(message);
        }
    }



    /**
     * 组织校验
     * @param stringBuilder
     * @param item
     * @param pCodeListInSheet
     * @param formatter
     * @return
     */
    public StringBuilder syncOrgVerif (StringBuilder stringBuilder , BaseOrgDTO item, List<String> pCodeListInSheet, DateFormat formatter) {
        // 校验组织代码必输和重复
        String orgCode = "";
        if (!ObjectUtils.isEmpty(item.get("ORG_CODE"))) {
            pCodeListInSheet.add((String) item.get("ORG_CODE"));
            orgCode = (String) item.get("ORG_CODE");
            String baseOrg = orghashMap.get(orgCode);
            if (StringUtils.isNotBlank(baseOrg)) {
                stringBuilder.append("组织编码已存在！");
            }
        } else {
            stringBuilder.append("组织编码不能为空！");
        }

        // 校验所属顶级组织是否存在
        if (StaticDict.OrgType.ITEM_20.getValue().equals(item.getOrgType())) {
            if (ObjectUtils.isEmpty(item.get("BASE_COMPANY_CODE_DATA"))) {
                stringBuilder.append("所属顶级组织名称不能为空！");
            } else if (!ObjectUtils.isEmpty(item.get("BASE_COMPANY_CODE_DATA"))) {
                if (hashMap.get(item.get("BASE_COMPANY_CODE_DATA")) == null) {
                    stringBuilder.append("所属顶级组织名称在系统中不存在！");
                } else if (!StaticDict.OrgType.TOPORG.getValue().equals(hashMap.get(item.get("BASE_COMPANY_CODE_DATA")).getOrgType())) {
                    stringBuilder.append("所属顶级组织名称在系统中不是顶级组织！");
                } else {
                    if (!ObjectUtils.isEmpty(item.get("BASE_COMPANY_ID_DATA"))) {
                        item.set("BASE_COMPANY_ID_DATA", hashMap.get(item.get("BASE_COMPANY_CODE_DATA")).getBaseorgid());
                    }
                }
            }
        }



        BaseOrgDTO topOrg = hashMap.get(item.get("BASE_COMPANY_CODE_DATA"));
        if (topOrg != null) {
            if (!StaticDict.OrgType.TOPORG.getValue().equals(topOrg.getOrgType())) {
                stringBuilder.append("所属顶级组织的类型不是顶级组织！");
            }
        }

        // 校验上级是否存在
        if (StaticDict.OrgType.ITEM_20.getValue().equals(item.getOrgType())&&ObjectUtils.isEmpty(item.get("PARENT_CODE"))) {
            stringBuilder.append("上级组织编码不能为空！");
        }


        if (!ObjectUtils.isEmpty(item.get("PARENT_CODE"))) {
            String pOrgCode = (String) item.get("PARENT_CODE");
            String pOrgId = orghashMap.get(pOrgCode);
            if (ObjectUtils.isEmpty(pOrgId) && !pCodeListInSheet.contains(pOrgCode)) {
                stringBuilder.append("上级组织编码在系统中不存在！");
            }
            item.set("PARENT_ID", pOrgId);
        }

        if (StaticDict.OrgType.ITEM_20.getValue().equals(item.getOrgType())&&StringUtils.isBlank(item.getParentName())) {
            stringBuilder.append("上级组织名称不能为空！");
        }



        // 校验组织名称必输
        if (item.get("BASEORGNAME") == null) {
            stringBuilder.append("组织名称不能为空！");
        } else {
            pCodeListInSheet.add((String) item.get("BASEORGNAME"));
        }
        // 校验纳税主体是否存在
        if (ObjectUtils.isEmpty(item.get("TAX_PAYER_ID")) && !ObjectUtils.isEmpty(item.get("TAX_PAYER_NAME"))) {
            stringBuilder.append("关联纳税主体名称在系统中不存在！");
        }

        // 校验启用日期
        if (!ObjectUtils.isEmpty(item.getStartDate())) {
            try {
                formatter.parse(formatter.format(item.getStartDate()));
            } catch (Exception e) {
                stringBuilder.append("启用日期不符合日期格式（YYYYMMDD），" + item.get("START_DATE") + "！");
            }
        } else {
            stringBuilder.append("启用日期不能为空！");
        }
        // 校验停用日期
        if (!ObjectUtils.isEmpty(item.getDeactivateDate())) {
            try {
                formatter.parse(formatter.format(item.getDeactivateDate()));
            } catch (Exception e) {
                stringBuilder.append("停用日期不符合日期格式（YYYYMMDD），" + item.get("DEACTIVATE_DATE") +"！");
            }
        }
        // 企业所得税相关校验
        if (item.get("IS_EIT_CONSOLIDATED") != null && ("1".equals(item.get("IS_EIT_CONSOLIDATED")))) {
            if (ObjectUtils.isEmpty(item.get("EIT_COMPANY_TYPE"))) {
                stringBuilder.append("是否企业所得税汇总缴纳企业为“是”时，企业所得税机构类型必填！");
            } else if (!ObjectUtils.isEmpty(item.get("EIT_COMPANY_TYPE"))) {
                String eitCompanyType = (String) item.get("EIT_COMPANY_TYPE");
                if (!eitCompanyType.equals("10")&&!eitCompanyType.equals("30")&&!eitCompanyType.equals("40")&&!eitCompanyType.equals("50")){
                    stringBuilder.append("企业所得税机构类型，只能填写10，30，40，50！");
                }
                if (eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_10.getValue()) || eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_50.getValue())) {
                    if (!ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("HEAD_ORG"))) {
                        stringBuilder.append("企业所得税机构类型为“总机构”或者“总机构具有主体生产经营职能的部门”，所属总机构无需填写！");
                    }
                    if (!ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))) {
                        stringBuilder.append("企业所得税机构类型为“总机构”或者“总机构具有主体生产经营职能的部门”，所属二级机构无需填写！");
                    }
                } else if (eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_30.getValue())) {
                    if (!ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))) {
                        stringBuilder.append("企业所得税机构类型为“二级分支机构”，所属二级机构无需填写！");
                    }
                    if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && ObjectUtils.isEmpty(item.get("HEAD_ORG"))) {
                        stringBuilder.append("企业所得税机构类型为“二级分支机构”，所属总机构未输入！");
                    } else if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("HEAD_ORG")) && !pCodeListInSheet.contains(item.get("HEAD_ORG"))) {
                        stringBuilder.append("企业所得税机构类型为“二级分支机构”，所属总机构在系统中不存在！");
                    }
                } else if (eitCompanyType.equals(StaticDict.EITCompanyType.ITEM_40.getValue())) {
                    if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && ObjectUtils.isEmpty(item.get("HEAD_ORG"))) {
                        stringBuilder.append("企业所得税机构类型为“三级及以下分支机构”，所属总机构未输入！");
                    } else if (ObjectUtils.isEmpty(item.get("HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("HEAD_ORG")) && !pCodeListInSheet.contains(item.get("HEAD_ORG"))) {
                        stringBuilder.append("企业所得税机构类型为“三级及以下分支机构”，所属总机构在系统中不存在！");
                    }
                    if (ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID")) && ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME"))) {
                        stringBuilder.append("企业所得税机构类型为“三级及以下分支机构”，所属二级机构未输入！");
                    } else if (ObjectUtils.isEmpty(item.get("BRANCH_HEAD_ORG_ID")) && !ObjectUtils.isEmpty(item.get("BRANCH_HEAD_NAME")) && !pCodeListInSheet.contains(item.get("BRANCH_HEAD_NAME"))) {
                        stringBuilder.append("企业所得税机构类型为“三级及以下分支机构”，所属二级机构在系统中不存在！");
                    }
                }
            }

            // 校验设立时间
            if (ObjectUtils.isEmpty(item.getSetupDate())) {
                stringBuilder.append("设立时间必填！");
            } else {
                try {
                    formatter.parse(formatter.format(item.getSetupDate()));
                } catch (Exception e) {
                    stringBuilder.append("设立时间不符合日期格式（YYYYMMDD），" + item.get("SETUP_DATE") + "！");
                }
            }
        }


        if (StringUtils.isBlank(item.getIsEITConsolidated())) {
            stringBuilder.append("是否企业所得税汇总缴纳企业不能为空！");
        }  else {
            complianceVerif(stringBuilder, item.getIsEITConsolidated(), "是否企业所得税汇总缴纳企业只能填写1或0！", "0", "1");
        }

        return stringBuilder;
    }

}
