package com.deloitte.tms.base.core.extensions.service;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.Priority;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.base.dto.BaseBizRulePeriodDTO;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.dto.BasecollectionperiodRuleDTO;
import com.deloitte.tms.base.core.base.service.IBaseBizRulePeriodService;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.base.service.impl.BasecollectionperiodRuleServiceImpl;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.security.dto.BaseUserDeptOrgDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserDeptOrgService;
import com.deloitte.tms.base.srv.msgqueue.MsgQueueUtils;
import com.deloitte.tms.core.exception.TmsApplicationException;
import com.deloitte.tms.core.util.date.DateUtil;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.security.UserContext;

@Slf4j
@Priority(100)
@Service
public class BasecollectionperiodRuleServiceImplEx extends BasecollectionperiodRuleServiceImpl {

    @Autowired
    IBaseTaxPayerService baseTaxPayerService;

    @Autowired
    IBaseBizRulePeriodService baseBizRulePeriodService;

    @Override
    protected void onBeforeCreate(BasecollectionperiodRuleDTO et) {
        try {
            calPeriodVals(et);
            super.onBeforeCreate(et);
        } catch (Throwable e) {
            log.error("新增失败：" + e.getMessage());
            throw new RuntimeException("新增失败");
        }
    }

    @Override
    protected void onBeforeUpdate(BasecollectionperiodRuleDTO et) throws Exception {
        try {
            if (StringUtils.isBlank(et.getPeriodName()) || et.getStartDate() == null || et.getEndDate().toString() == null) {
                calPeriodVals(et);
                deleteBasecollectionperiodRule(et);
            }
            super.onBeforeUpdate(et);
        } catch (Throwable e) {
            log.error("修改失败：" + e.getMessage());
            throw new RuntimeException("修改失败");
        }

    }

    private BasecollectionperiodRuleDTO calPeriodVals(BasecollectionperiodRuleDTO et) throws Throwable {
        String taxRule = et.getTaxRule();
        String postfix = " 00:00:00";
        int year = Integer.parseInt(et.getCollectionPeriod().substring(0, 4));
        int month = Integer.parseInt(et.getCollectionPeriod().length() == 7 ? et.getCollectionPeriod().substring(5, 7) : "01");
        if (StaticDict.PERIOD_TYPE.MONTHLY_FILING.getValue().equals(taxRule)) {
            String monthStart = DateUtil.getLastMonthStartDate(year, month);
            String monthEnd = DateUtil.getLastMonthEndDate(year, month);
            et.setPeriodName(monthStart.substring(0, 7));
            et.setStartDate(Timestamp.valueOf(monthStart + postfix));
            et.setEndDate(Timestamp.valueOf(monthEnd + postfix));
        } else if ((StaticDict.PERIOD_TYPE.QUARTERLY_FILING.getValue().equals(taxRule))) {
            String quarterStart = DateUtil.getLastQuarterStartDate(year, month);
            String quarterEnd = DateUtil.getLastQuarterEndDate(year, month);
            if (month >= 1 && month <= 3) {
                et.setPeriodName(quarterStart.substring(0, 4) + "-Q4");
            } else if (month >= 4 && month <= 6) {
                et.setPeriodName(quarterStart.substring(0, 4) + "-Q1");
            } else if (month >= 7 && month <= 9) {
                et.setPeriodName(quarterStart.substring(0, 4) + "-Q2");
            } else if (month >= 10 && month <= 12) {
                et.setPeriodName(quarterStart.substring(0, 4) + "-Q3");
            }
            et.setStartDate(Timestamp.valueOf((quarterStart + postfix)));
            et.setEndDate(Timestamp.valueOf((quarterEnd + postfix)));
        } else if ((StaticDict.PERIOD_TYPE.HALFYEAR_FILING.getValue().equals(taxRule))) {
            String halfStart = DateUtil.getLastHalfStartDate(year, month);
            String halferEnd = DateUtil.getLastHalfEndDate(year, month);
            if (month >= 1 && month <= 6) {
                et.setPeriodName(year + "-H1");
            } else {
                et.setPeriodName(year + "-H2");
            }
            et.setStartDate(Timestamp.valueOf(halfStart + postfix));
            et.setEndDate(Timestamp.valueOf(halferEnd + postfix));
        } else if ((StaticDict.PERIOD_TYPE.ANNUALLY_FILING.getValue().equals(taxRule))) {
            String yearStart = DateUtil.getLastYearStartDate(year, month);
            String yearEnd = DateUtil.getLastYearEndDate(year, month);
            et.setPeriodName(yearStart.substring(0, 4));
            et.setStartDate(Timestamp.valueOf(yearStart + postfix));
            et.setEndDate(Timestamp.valueOf(yearEnd + postfix));
        }
        log.debug("Period Name is ", et.getPeriodName());
        log.debug("Start End is ", et.getStartDate() == null ? "null" : et.getStartDate().toString());
        log.debug("End Date is ", et.getEndDate() == null ? "null" : et.getEndDate().toString());
        if (StringUtils.isBlank(et.getBaseTaxPayerid())) {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(baseTaxPayerService.FIELD_BASE_TAX_PAYERNAME, et.getBaseTaxPayername());
            BaseTaxPayerDTO taxPayer = baseTaxPayerService.selectOne(searchContextDTO, true);
            et.setBaseTaxPayerid(taxPayer.getBase_tax_payerid());


            searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(baseBizRulePeriodService.FIELD_BASE_BIZ_RULE_PERIODNAME, et.getCollectionPeriod());
            BaseBizRulePeriodDTO period =  baseBizRulePeriodService.selectOne(searchContextDTO, true);

            if (period != null && period.getBaseBizRulePeriodid() != null) {
                et.setCollectionPeriodId(period.getBaseBizRulePeriodid());
            } else {
                throw new TmsApplicationException("Period is not found:  " + et.getCollectionPeriod());
            }
        }
        return et;
    }

    private void deleteBasecollectionperiodRule(BasecollectionperiodRuleDTO et) throws Throwable {
        String sql = "select * from t_base_collect_periodrule "
                + "where base_tax_payername = ? and tax_type = ? "
                + " and collection_period !=?"
                + "and ((start_date <=to_timestamp(?, 'YYYY-MM-DD HH24:MI:SS') "
                + "and end_date >to_timestamp(?,'YYYY-MM-DD HH24:MI:SS')) "
                + " or (start_date >=to_timestamp(?, 'YYYY-MM-DD HH24:MI:SS')"
                + " and start_date <to_timestamp(?,'YYYY-MM-DD HH24:MI:SS')))";

        //因查询会报错，所以需要把时间改为date格式
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate  = new Timestamp(et.getStartDate().getTime());
        Date endDate  = new Timestamp(et.getEndDate().getTime());
        List<Object> param = new ArrayList<>();
        param.add(et.getBaseTaxPayername());
        param.add(et.getTaxType());
        param.add(et.getCollectionPeriod());
        param.add(simpleDateFormat.format(startDate));
        param.add(simpleDateFormat.format(startDate));
        param.add(simpleDateFormat.format(startDate));
        param.add(simpleDateFormat.format(endDate));
        List<BasecollectionperiodRuleDTO> basecollectionperiodRuleList = this.executeSelectSQL(sql, param);
        //抽离id
        List<String> periodRuleIdList = basecollectionperiodRuleList.stream().map(BasecollectionperiodRuleDTO::getBasecollectionperiodRuleId).collect(Collectors.toList());
        this.remove(periodRuleIdList);
    }

    /*** 发送数据或消息
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void sendMsg() throws Throwable {
        IBaseOrgService baseOrgService = SpringContextHolder.getBean(IBaseOrgService.class);

        SearchContextDTO selectCond = new SearchContextDTO();
        List<BasecollectionperiodRuleDTO> select = this.selectDefault(selectCond);
        for (BasecollectionperiodRuleDTO detail : select) {
            ArrayList<String> arrayList = new ArrayList<>();
            Timestamp reminderFrom = detail.getReminderFrom();
            Timestamp reminderTo = detail.getReminderTo();
            String baseTaxpayerID = detail.getBaseTaxPayerid();
            selectCond = new SearchContextDTO();
            selectCond.eq(IBaseOrgService.FIELD_TAX_PAYER_ID, baseTaxpayerID);

            List<BaseOrgDTO> baseOrgServices = baseOrgService.selectDefault(selectCond);
            String orgId =detail.getOrgId4Data();
            for (BaseOrgDTO baseOrg : baseOrgServices) {
                BaseUserDeptOrgServiceImplEx baseUserDeptOrgService = SpringContextHolder.getBean(BaseUserDeptOrgServiceImplEx.class);
                String baseorgid = baseOrg.getBaseorgid();
                orgId=baseorgid;
                selectCond = new SearchContextDTO();
                selectCond.eq(IBaseUserDeptOrgService.FIELD_BASEORGID, baseorgid);
                List<BaseUserDeptOrgDTO> select2 = baseUserDeptOrgService.selectDefault(selectCond);
                for (BaseUserDeptOrgDTO deptorg : select2) {
                    arrayList.add(deptorg.getUser_id());
                }
            }
            if (reminderFrom == null || reminderTo == null) {
                continue;
            }
            Integer isComplete = detail.getIsComplete();
            if(!(isComplete==null||0==isComplete)) {
                continue;
            }

            Date date = new Date();
            if (date.getTime() > reminderFrom.getTime() && date.getTime() < reminderTo.getTime()) {
                List<Integer> msgType = new ArrayList<Integer>();
                // 有问题
                msgType.add(1);
                msgType.add(2);
                detail.getBaseTaxPayerid();

                Timestamp ruleDeadline = detail.getRuleDeadline();
                //Date date2 = new Date(ruleDeadline.getTime());
                //String format = sf.format(date2);
                //String format = DateUtil.formatTime(date2, "yyyy-MM-dd");
                detail.setRuleDeadline(ruleDeadline);
                MsgQueueUtils.addToMsgSendQueueEntity(detail.getTaxType(),detail.getBaseTaxPayername(),detail.getPeriodName(),"10", StaticDict.MsgImportanceLevel.HIGH.getValue(), msgType, null,
                        arrayList, null, null, null, "RULE_CALENDAR_REMIND", orgId, 1, detail);
            }

        }

    }

    /**
     * 税务日历
     */
    @Override
    public Page<BasecollectionperiodRuleDTO> fetchFullCalendar(ISearchContextDTO dto) throws Throwable {
        BaseOrgServiceImplEx baseOrgService = SpringContextHolder.getBean(BaseOrgServiceImplEx.class);
        BaseOrgDTO baseOrg = (BaseOrgDTO)baseOrgService.getDataEntityRuntime().createEntity();
        String orgid = UserContext.getCurrent().getOrgid();
        if (!StringUtils.isEmpty(orgid)) {
            baseOrg.setBaseorgid(orgid);
            boolean b = baseOrgService.get(baseOrg, true);
            if (b) {
                SearchContextDTO selectCond = new SearchContextDTO();
                selectCond.eq(this.FIELD_BASE_TAX_PAYERID, baseOrg.getTax_payer_id());
                List<BasecollectionperiodRuleDTO> select = this.selectDefault(selectCond);
//                for (BasecollectionperiodRuleDTO detail : select) {
//                    detail.set("baseTaxPayername", detail.getBaseTaxPayername());
//                    detail.set("taxType", detail.getTaxType());
//                    //jo.put("city", detail.getRuleCity());
//                    //jo.put("region", detail.getRuleProvince());
//                    detail.set("ruleDeadline", detail.getRuleDeadline());
//                }
                return new PageImpl<>(select);
            }
        }
        return new PageImpl<>(new ArrayList<>());
    }

    /**
     * 税务日历
     */
    @Override
    public List<BasecollectionperiodRuleDTO> selectFullCalendar(ISearchContextDTO dto) throws Throwable {
        BaseOrgServiceImplEx baseOrgService = SpringContextHolder.getBean(BaseOrgServiceImplEx.class);
        BaseOrgDTO baseOrg = (BaseOrgDTO)baseOrgService.getDataEntityRuntime().createEntity();
        String orgId = UserContext.getCurrent().getOrgid();
        if (!StringUtils.isEmpty(orgId)) {
            baseOrg.setBaseorgid(orgId);
            boolean b = baseOrgService.get(baseOrg, true);
            if (b) {
                SearchContextDTO sc = new SearchContextDTO();
                sc.eq(this.FIELD_BASE_TAX_PAYERID, baseOrg.getTax_payer_id());
                return this.selectDefault(sc);
            }
        }
        return new ArrayList<>();
    }
}
