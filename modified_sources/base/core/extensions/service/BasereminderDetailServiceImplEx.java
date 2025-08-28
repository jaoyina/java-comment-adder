package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.UuidUtils;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.base.service.impl.BasereminderDetailServiceImpl;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.enums.WhereExpressionTypeEnums;
import com.deloitte.tms.core.repository.mybatis.WhereExpression;
import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import net.ibizsys.central.util.IEntity;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import net.ibizsys.runtime.util.Errors;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

import javax.annotation.Priority;
import java.sql.Timestamp;
import java.util.*;

@Priority(100)
@Service
public class BasereminderDetailServiceImplEx extends BasereminderDetailServiceImpl {

    @Autowired
    IBaseTaxPayerService baseTaxPayerService;

    @Autowired
    IBasecalendarreminderRuleService basecalendarreminderRuleService;

    @Autowired
    IBasecollectionperiodRuleService basecollectionperiodRuleService;

    @Autowired
    IBaseTaxPayerCatService baseTaxPayerCatService;

    @Autowired
    IBaseOrgService baseOrgService;

    @Override
    protected void onInitializeRem(BasereminderDetailDTO dto) throws Throwable {

        String dbType = this.getDataEntityRuntime().getSysDBSchemeRuntime().getDBType();
        String postOrParamValue = dto.getYear();

        // 得到所有的纳税主体
        List<BaseTaxPayerDTO> baseTaxPayers = baseTaxPayerService.selectDefault(new SearchContextDTO());
        List<BaseTaxPayerCatDTO> baseTaxPayerCats = baseTaxPayerCatService.selectDefault(new SearchContextDTO());

        baseTaxPayerCats = distance(baseTaxPayerCats);
        // 得到纳税主体对应的行
        List<BasecalendarreminderRuleDTO> basecalendarreminderRules = basecalendarreminderRuleService
                .selectDefault(new SearchContextDTO());
        // 得到当前年份税局配置表所有数据
        String selectSql = "select * from T_BASE_COLLECT_PERIODRULE where substr(COLLECTION_PERIOD, 0, 4)=?";
        //LEFT

        if ("MYSQL5".equals(dbType)) {
            selectSql = "select * from T_BASE_COLLECT_PERIODRULE where LEFT(COLLECTION_PERIOD,4)=?";
        }
        if ("SQLSERVER".equals(dbType)) {
            selectSql = "select * from T_BASE_COLLECT_PERIODRULE where LEFT(COLLECTION_PERIOD,4)=? ";
        }
        if ("POSTGRESQL".equals(dbType)) {
            selectSql = "select * from T_BASE_COLLECT_PERIODRULE where substr(COLLECTION_PERIOD, 1, 4)=? ";
        }

        List<Object> sp = new ArrayList<>();
        sp.add(postOrParamValue);
        List<BasecollectionperiodRuleDTO> selectRaw = basecollectionperiodRuleService.executeSelectSQL(selectSql, sp);

        List<BasecollectionperiodRuleDTO> BasecollectionperiodRules = new ArrayList<>();
        for (IEntity ie : selectRaw) {
            BasecollectionperiodRuleDTO basecollectionperiodRule = new BasecollectionperiodRuleDTO();
            ie.copyTo(basecollectionperiodRule);
            BasecollectionperiodRules.add(basecollectionperiodRule);
        }
        // 得到规则配置表map key 税种 纳税主体名称 或者单一税种
        Map<String, List<BasecalendarreminderRuleDTO>> basecalendarreminderRuleMap = getBasecalendarreminderRuleMap(basecalendarreminderRules);
        // 得到对应map
        Map<String, List<BasecollectionperiodRuleDTO>> basecollectionperiodRuleMap = getBasecollectionperiodRuleMap(
                BasecollectionperiodRules);
        HashMap<String, List<BaseTaxPayerCatDTO>> getbaseTaxPayerCatsMap = getbaseTaxPayerCatsMap(baseTaxPayerCats);
        List<BasereminderDetailDTO> createEntityList = getCreateEntityList(basecalendarreminderRuleMap,
                basecollectionperiodRuleMap, getbaseTaxPayerCatsMap, baseTaxPayers);
        // createEntity();

        //        String deleteSQL = "DELETE  from T_BASE_REMINDER_DETAIL where year=?";
//        List<Object> rulesp = new ArrayList<>();
//
//        rulesp.add(postOrParamValue);
        WhereExpression yearWhere = new WhereExpression(IBasereminderDetailService.FIELD_YEAR, WhereExpressionTypeEnums.EQ, postOrParamValue);
        this.rawRemoveWhere(yearWhere);
//        this.executeSelectSQL(deleteSQL, rulesp);

        for (BasereminderDetailDTO detil : createEntityList) {
            detil.setYear(postOrParamValue);
            detil.setBasereminderDetailId(UuidUtils.generateUuid());

        }
        this.rawCreate(createEntityList, false);

    }


    List<BaseTaxPayerCatDTO> distance(List<BaseTaxPayerCatDTO> baseTaxPayerCats) {
        List<BaseTaxPayerCatDTO> arrayList = new ArrayList<>();
        for (int i = 0; i < baseTaxPayerCats.size() - 1; i++) {
            BaseTaxPayerCatDTO baseTaxPayerCat = baseTaxPayerCats.get(i);
            String taxType = baseTaxPayerCat.getTaxType();
            String payer_cat_payer = baseTaxPayerCat.getPayer_cat_payer();
            boolean flag = false;
            for (int j = i + 1; j < baseTaxPayerCats.size(); j++) {
                String taxType2 = baseTaxPayerCats.get(j).getTaxType();
                String payer_cat_payer2 = baseTaxPayerCats.get(j).getPayer_cat_payer();
                if ((taxType != null && taxType.equals(taxType2)) && payer_cat_payer != null && payer_cat_payer.equals(payer_cat_payer2)) {
                    flag = true;
                }

            }
            if (flag) {

                arrayList.add(baseTaxPayerCat);

            }
        }
        baseTaxPayerCats.removeAll(arrayList);
        return baseTaxPayerCats;

    }

    Map<String, List<BasecalendarreminderRuleDTO>> getBasecalendarreminderRuleMap(
            List<BasecalendarreminderRuleDTO> basecalendarreminderRules) {
        List<BasecalendarreminderRuleDTO> arraylist = new ArrayList<>();
        Map<String, List<BasecalendarreminderRuleDTO>> hashMap = new HashMap<>();
        for (BasecalendarreminderRuleDTO rule : basecalendarreminderRules) {
            if ("taxpayer".equals(rule.getRuleScope())) {


                List<BasecalendarreminderRuleDTO> rules = hashMap.get(rule.getTaxType() + "-" + rule.getBaseTaxPayername());
                if (rules == null) {
                    rules = new ArrayList<>();
                }
                rules.add(rule);
                hashMap.put(rule.getTaxType() + "-" + rule.getBaseTaxPayername(), rules);

            } else if ("city".equals(rule.getRuleScope())) {


                List<BasecalendarreminderRuleDTO> rules = hashMap.get(rule.getTaxType() + "-" + rule.getRuleCity());
                if (rules == null) {
                    rules = new ArrayList<>();
                }
                rules.add(rule);
                hashMap.put(rule.getTaxType() + "-" + rule.getRuleCity(), rules);


            } else if ("province".equals(rule.getRuleScope())) {

                List<BasecalendarreminderRuleDTO> rules = hashMap.get(rule.getTaxType() + "-" + rule.getRuleProvince());
                if (rules == null) {
                    rules = new ArrayList<>();
                }
                rules.add(rule);
                hashMap.put(rule.getTaxType() + "-" + rule.getRuleProvince(), rules);

            } else {

                List<BasecalendarreminderRuleDTO> rules = hashMap.get(rule.getTaxType());
                if (rules == null) {
                    rules = new ArrayList<>();
                }
                rules.add(rule);
                hashMap.put(rule.getTaxType(), rules);

            }


        }

        return hashMap;
    }


    Map<String, List<BasecollectionperiodRuleDTO>> getBasecollectionperiodRuleMap(
            List<BasecollectionperiodRuleDTO> BasecollectionperiodRules) {
        Map<String, List<BasecollectionperiodRuleDTO>> hashMap = new HashMap<>();
        for (BasecollectionperiodRuleDTO rule : BasecollectionperiodRules) {
            String ruleScope = rule.getRuleScope();
            if (StaticDict.CollectRuleScope.TAXPAYER.getValue().equals(ruleScope)) {
                String taxType = rule.getTaxType();
                String baseTaxPayername = rule.getBaseTaxPayername();
                String key = taxType + "-" + baseTaxPayername;
                List<BasecollectionperiodRuleDTO> arrayList = hashMap.get(key);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);
                } else {
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);

                }
            }

            if (StaticDict.CollectRuleScope.CITY.getValue().equals(ruleScope)) {
                String taxType = rule.getTaxType();
                // String baseTaxPayername = rule.getBaseTaxPayername();
                String city = rule.getRuleCity();
                String key = taxType + "-" + city;
                List<BasecollectionperiodRuleDTO> arrayList = hashMap.get(key);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);
                } else {
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);

                }
            }

            if (StaticDict.CollectRuleScope.PROVINCE.getValue().equals(ruleScope)) {
                String taxType = rule.getTaxType();
                // String baseTaxPayername = rule.getBaseTaxPayername();
                String province = rule.getRuleProvince();
                String key = taxType + "-" + province;
                List<BasecollectionperiodRuleDTO> arrayList = hashMap.get(key);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);
                } else {
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);

                }
            }

            if (StaticDict.CollectRuleScope.NATIONAL.getValue().equals(ruleScope)) {
                String taxType = rule.getTaxType();
                // String baseTaxPayername = rule.getBaseTaxPayername();

                String key = taxType;
                List<BasecollectionperiodRuleDTO> arrayList = hashMap.get(key);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);
                } else {
                    arrayList.add(rule);
                    hashMap.put(key, arrayList);

                }
            }

        }

        return hashMap;
    }

    HashMap<String, List<BaseTaxPayerCatDTO>> getbaseTaxPayerCatsMap(List<BaseTaxPayerCatDTO> baseTaxPayerCats) {

        HashMap<String, List<BaseTaxPayerCatDTO>> hashMap = new HashMap<>();
        for (BaseTaxPayerCatDTO cat : baseTaxPayerCats) {
            String payer_cat_payer = cat.getPayer_cat_payer();
            List<BaseTaxPayerCatDTO> arrayList = hashMap.get(payer_cat_payer);
            if (arrayList == null) {
                arrayList = new ArrayList<>();
            }
            arrayList.add(cat);
            hashMap.put(payer_cat_payer, arrayList);

        }
        return hashMap;

    }


    List<BasereminderDetailDTO> getCreateEntityList(Map<String, List<BasecalendarreminderRuleDTO>> basecalendarreminderRuleMap,
                                                    Map<String, List<BasecollectionperiodRuleDTO>> basecollectionperiodRuleMap,
                                                    HashMap<String, List<BaseTaxPayerCatDTO>> getbaseTaxPayerCatsMap, List<BaseTaxPayerDTO> baseTaxPayers)
            throws Exception {
        // SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
        // 循环纳税主体
        List<BasereminderDetailDTO> basereminderDetails = new ArrayList<>();
        for (BaseTaxPayerDTO payer : baseTaxPayers) {
            String base_tax_payerid = payer.getBase_tax_payerid();
            List<BaseTaxPayerCatDTO> BaseTaxPayerCats = getbaseTaxPayerCatsMap.get(base_tax_payerid);
            String base_tax_payername = payer.getBase_tax_payername();
            if ("CIT总公司".equals(base_tax_payername)) {
                System.out.println(base_tax_payername);
            }
            if (BaseTaxPayerCats != null && !BaseTaxPayerCats.isEmpty()) {
                for (BaseTaxPayerCatDTO cat : BaseTaxPayerCats) {

                    BasereminderDetailDTO detail = new BasereminderDetailDTO();
                    detail.setBaseTaxpayerID(base_tax_payerid);
                    detail.setBaseTaxPayername(base_tax_payername);
                    detail.setRegion(payer.getRegistrationContactProv());
                    detail.setCity(payer.getRegistrationContactCity());
                    String taxType = cat.getTaxType();
                    boolean isEitOrPorerty = (StaticDict.TaxCategory.EIT.getValue().equals(taxType) || StaticDict.TaxCategory.PROPERTY.getValue().equals(taxType));
                    detail.setTaxType(taxType);
                    List<BasecalendarreminderRuleDTO> basecalendarreminderRules = basecalendarreminderRuleMap
                            .get(taxType + "-" + base_tax_payername);
                    if (basecalendarreminderRules == null) {
                        basecalendarreminderRules = basecalendarreminderRuleMap.get(taxType + "-" + payer.getRegistrationContactCity());

                    }
                    if (basecalendarreminderRules == null) {
                        basecalendarreminderRules = basecalendarreminderRuleMap.get(taxType + "-" + payer.getRegistrationContactProv());

                    }
                    if (basecalendarreminderRules == null) {
                        basecalendarreminderRules = basecalendarreminderRuleMap.get(taxType);

                    }
                    if (basecalendarreminderRules == null && isEitOrPorerty) {
                        continue;

                    }

					/*if (basecalendarreminderRules != null&&!isEitOrPorerty) {
						detail.setEarlyDays(basecalendarreminderRules.get(0).getEarlyDays());
					}*/
                    List<BasecollectionperiodRuleDTO> basecollectionperiodRules = basecollectionperiodRuleMap
                            .get(taxType + "-" + base_tax_payername);
                    if (basecollectionperiodRules == null) {
                        basecollectionperiodRules = basecollectionperiodRuleMap
                                .get(taxType + "-" + payer.getRegistrationContactCity());

                    }

                    if (basecollectionperiodRules == null) {
                        basecollectionperiodRules = basecollectionperiodRuleMap
                                .get(taxType + "-" + payer.getRegistrationContactProv());

                    }
                    if (basecollectionperiodRules == null) {
                        basecollectionperiodRules = basecollectionperiodRuleMap.get(taxType);

                    }


                    if (basecollectionperiodRules != null && !basecollectionperiodRules.isEmpty()) {
                        for (BasecollectionperiodRuleDTO rule : basecollectionperiodRules) {
                            BasereminderDetailDTO detail2 = new BasereminderDetailDTO();
                            detail.copyTo(detail2);
                            detail2.setRuleDeadline(rule.getRuleDeadline());
                            String periodName = rule.getPeriodName();
                            detail2.setPeriodName(periodName);
                            detail2.setBasereminderDetailId(null);

                            if (basecalendarreminderRules != null) {
                                for (BasecalendarreminderRuleDTO basecalendarreminderRule : basecalendarreminderRules) {

                                    if (isEitOrPorerty && (basecalendarreminderRule.getTaxRule() == null || (!basecalendarreminderRule.getTaxRule().equals(rule.getTaxRule())))) {
                                        continue;
                                    }
                                    Date date = new Date(rule.getRuleDeadline().getTime());
                                    Calendar c = Calendar.getInstance();

                                    c.setTime(date);

                                    c.add(Calendar.DAY_OF_MONTH, -basecalendarreminderRule.getEarlyDays());

                                    Date d = c.getTime();

                                    detail2.setReminderFrom(new Timestamp(d.getTime()));
                                    detail2.setEarlyDays(basecalendarreminderRule.getEarlyDays());
                                    detail2.setReminderTo(rule.getRuleDeadline());
                                    basereminderDetails.add(detail2);
                                }

                            }

                        }

                    } else {
                        if (isEitOrPorerty) {
                            continue;
                        }

                        // detail.setBasereminderDetailId(UuidGenerator.getUUID().toString());
                        basereminderDetails.add(detail);
                    }

                }
            }
        }
        return basereminderDetails;

    }

    /*** 执行fetchCalendar操作
 * @param dto 数据传输对象
 * @return 返回Page<BasereminderDetailDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BasereminderDetailDTO> fetchCalendar(ISearchContextDTO dto) throws Throwable {
//            String orgid = (String) this.getWebContext().getSession().getAttribute(IWebContext.ORGID);
        String orgid = UserContext.getCurrent().getOrgid();
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(baseOrgService.FIELD_BASEORGID, orgid);
        if (StringUtils.isNotBlank(orgid)) {
            BaseOrgDTO baseOrg = baseOrgService.selectOne(searchContextDTO, true);
            if (ObjectUtils.isNotEmpty(baseOrg)) {
                searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(this.FIELD_BASE_TAX_PAYERID, baseOrg.getTax_payer_id());
                List<BasereminderDetailDTO> select = this.selectDefault(searchContextDTO);
                return new PageImpl<>(select);
            }
        }
        return new PageImpl<>(new ArrayList<>());
    }
}
