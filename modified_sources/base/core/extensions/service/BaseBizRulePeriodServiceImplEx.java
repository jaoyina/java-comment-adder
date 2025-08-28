package com.deloitte.tms.base.core.extensions.service;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Priority;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseBizRulePeriodDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseBizRulePeriodServiceImpl;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.enums.SubSystemEnums;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.service.ServiceInstanceGroup;
import com.deloitte.tms.core.service.ServiceInstanceManager;
import com.deloitte.tms.core.service.base.BaseBizRulePeriodService;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.date.DateUtils;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;

@Priority(100)
@Service
@Slf4j
public class BaseBizRulePeriodServiceImplEx extends BaseBizRulePeriodServiceImpl {

	private static final Pattern pattern = Pattern.compile("[0-9]*");

	private static final long TIMEOUT = 60000L;
	private long lastTime = System.currentTimeMillis();
	private Boolean isEitOn = null;

	@Autowired
	private BaseBizRulePeriodService coreBaseBizRulePeriodService;

	@Override
	protected void onAfterCreate(BaseBizRulePeriodDTO et) throws Throwable {
		super.onAfterCreate(et);
		syncData(et);
		syncEitPeriod(et);
		coreBaseBizRulePeriodService.clearCache();
	}

	@Override
	protected void onAfterUpdate(BaseBizRulePeriodDTO et) throws Throwable {
		super.onAfterUpdate(et);
		syncData(et);
		syncEitPeriod(et);
		coreBaseBizRulePeriodService.clearCache();
	}

	private void syncData(BaseBizRulePeriodDTO et) throws Exception {
		JSONObject obj = new JSONObject();
		setSyncValue(obj, et);
	}

	@Override
	protected void onAfterRemove(String key) throws Throwable {
		removeEitPeriod(key);
		coreBaseBizRulePeriodService.clearCache();
	}

	/*** 执行setSyncValue操作
 * @param obj 参数
 * @param et 参数
 */
	public void setSyncValue(JSONObject obj, BaseBizRulePeriodDTO et) {
		obj.put("base_biz_rule_periodid", et.getBaseBizRulePeriodid());
		obj.put("base_biz_rule_periodname", et.getBaseBizRuleperiodname());
		obj.put("eit_biz_sequence", et.getEIT_BIZ_SEQUENCE());
		obj.put("start_date", et.getSTART_DATE());
		obj.put("end_date", et.getEND_DATE());
		obj.put("month", et.getMONTH());
		obj.put("quarter", et.getQUARTER());
		obj.put("year", et.getYEAR());
		obj.put("period_desc", et.getPERIOD_DESC());
		obj.put("period_type", et.getPERIOD_TYPE());
		obj.put("rule_period_combine", et.getRULE_PERIOD_COMBINE());
		obj.put("updateman", et.getUpdateMan());
		obj.put("is_valid", et.getIS_VALID());
		obj.put("CreateMan", et.getCreateMan());
		obj.put("CreateDate", et.getCreateDate());
		obj.put("half_Year", et.getHalfYear());
		obj.put("org_id_data", et.getOrgId4Data());
		obj.put("org_code_data", et.getOrgCode4Data());
		obj.put("orgsector_id_data", et.getOrgSectorID4Data());
		obj.put("orgsector_code_data", et.getOrgSectorCode4Data());
		obj.put("base_company_id_data", et.getBaseCompanyId4Data());
	}

	private void syncEitPeriod(BaseBizRulePeriodDTO et) throws Throwable {
		if (getIsEitOn()) {
			try {
				StringBuilder sql = new StringBuilder(
						" SELECT *  FROM T_EIT_BIZ_RULE_PERIOD WHERE EIT_BIZ_RULE_PERIODID = ?");
				List<Object> splist = new ArrayList<>();
				splist.add(et.getBaseBizRulePeriodid());
				List<BaseBizRulePeriodDTO> entities = this.executeSelectSQL(sql.toString(), splist);

				if (!entities.isEmpty()) {
					sql = new StringBuilder("UPDATE T_EIT_BIZ_RULE_PERIOD SET ").append("BASE_COMPANY_CODE_DATA=?")
							.append(",BASE_COMPANY_ID_DATA=?").append(",EIT_BIZ_RULE_PERIODNAME=?")
							.append(",END_DATE=?").append(",HALF_YEAR=?").append(",MONTH=?").append(",ORG_CODE_DATA=?")
							.append(",ORG_ID_DATA=?").append(",PERIOD_DESC=?").append(",PERIOD_NAME=?")
							.append(",PERIOD_TYPE=?").append(",QUARTER=?").append(",START_DATE=?").append(",YEAR=? ")
							.append(" WHERE EIT_BIZ_RULE_PERIODID=?");
					List<Object> sqlParam = new ArrayList<>();
					sqlParam.add(et.getBaseCompanyCode4Data());
					sqlParam.add(et.getBaseCompanyId4Data());
					sqlParam.add(et.getBaseBizRuleperiodname());
					sqlParam.add(DateUtils.toDate(et.getEND_DATE()));
					sqlParam.add(et.getHalfYear());
					sqlParam.add(parseToEitMonth(et.getMONTH()));
					sqlParam.add(et.getOrgCode4Data());
					sqlParam.add(et.getOrgId4Data());
					sqlParam.add(et.getPERIOD_DESC());
					sqlParam.add(et.getBaseBizRuleperiodname());
					sqlParam.add(et.getPERIOD_TYPE());
					sqlParam.add(parseToEitQuarter(et.getQUARTER()));
					sqlParam.add(DateUtils.toDate(et.getSTART_DATE()));
					sqlParam.add(et.getYEAR());
					sqlParam.add(et.getBaseBizRulePeriodid());
					this.executeSQL(sql.toString(), sqlParam);
				} else {
					sql = new StringBuilder("INSERT INTO T_EIT_BIZ_RULE_PERIOD(").append("BASE_COMPANY_CODE_DATA")
							.append(",BASE_COMPANY_ID_DATA").append(",EIT_BIZ_RULE_PERIODID")
							.append(",EIT_BIZ_RULE_PERIODNAME").append(",END_DATE").append(",HALF_YEAR")
							.append(",MONTH").append(",ORG_CODE_DATA").append(",ORG_ID_DATA").append(",PERIOD_DESC")
							.append(",PERIOD_NAME").append(",PERIOD_TYPE").append(",QUARTER").append(",START_DATE")
							.append(",YEAR, IS_VALID)  values ( ").append(" ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
					List<Object> sqlParam = new ArrayList<>();
					sqlParam.add(et.getBaseCompanyCode4Data());
					sqlParam.add(et.getBaseCompanyId4Data());
					sqlParam.add(et.getBaseBizRulePeriodid());
					sqlParam.add(et.getBaseBizRuleperiodname());
					sqlParam.add(DateUtils.toDate(et.getEND_DATE()));
					sqlParam.add(et.getHalfYear());
					sqlParam.add(parseToEitMonth(et.getMONTH()));
					sqlParam.add(et.getOrgCode4Data());
					sqlParam.add(et.getOrgId4Data());
					sqlParam.add(et.getPERIOD_DESC());
					sqlParam.add(et.getBaseBizRuleperiodname());
					sqlParam.add(et.getPERIOD_TYPE());
					sqlParam.add(parseToEitQuarter(et.getQUARTER()));
					sqlParam.add(DateUtils.toDate(et.getSTART_DATE()));
					sqlParam.add(et.getYEAR());
					sqlParam.add(1);
					this.executeSQL(sql.toString(), sqlParam);
				}
			} catch (Exception e) {
				log.error(ExceptionHandleHelper.stackTrace(e));
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
						"保存失败，企业所得税同步期间数据失败，请查明原因。错误明细为：" + e.getMessage());
			}
		}
	}

	private void removeEitPeriod(String key) throws Throwable {
		if (getIsEitOn()) {
			try {
				StringBuilder sql = new StringBuilder("DELETE FROM T_EIT_BIZ_RULE_PERIOD ")
						.append(" WHERE EIT_BIZ_RULE_PERIODID=? ");
				List<Object> sqlParam = new ArrayList<>();
				sqlParam.add(key);
				this.executeSQL(sql.toString(), sqlParam);
			} catch (Exception e) {
				log.error("Failed to sync base period to eit period.", e);
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
						"期间已经被企业所得税项目所使用，无法删除。错误明细为：" + e.getMessage());
			}
		}
	}

	private String parseToEitMonth(String month) throws ParseException {
		if (StringUtils.isNotBlank(month)) {
			Matcher isNum = pattern.matcher(month);
			int month_number = 0;
			if (!isNum.matches()) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MMM-dd", Locale.ENGLISH);
				SimpleDateFormat sdf2 = new SimpleDateFormat("MM");
				month_number = Integer.valueOf(sdf2.format(sdf.parse("1990-" + month + "-01")));
				return month_number < 10 ? "0" + month_number : "" + month_number;
			}
		}
		return month;
	}

	private String parseToEitQuarter(String quarter) {
		if (StringUtils.isNotBlank(quarter)) {
			Matcher isNum = pattern.matcher(quarter);
			if (!isNum.matches()) {
				if (StaticDict.QUARTER.QUARTER_ONE.getValue().equals(quarter)) {
					return "1";
				} else if (StaticDict.QUARTER.QUARTER_TWO.getValue().equals(quarter)) {
					return "2";
				} else if (StaticDict.QUARTER.QUARTER_THREE.getValue().equals(quarter)) {
					return "3";
				} else if (StaticDict.QUARTER.QUARTER_FOUR.getValue().equals(quarter)) {
					return "4";
				}
			}
		}
		return quarter;
	}

	private boolean getIsEitOn() throws Throwable {
		try {
			if (isEitOn != null) {
				long now = System.currentTimeMillis();
				if (now - lastTime < TIMEOUT) {
					return isEitOn;
				}
			}
			// 判断服务是否注册
			ServiceInstanceGroup serviceInstanceGroup = ServiceInstanceManager.getCurrentServiceGroup();
			return serviceInstanceGroup.existsServiceInstance(SubSystemEnums.EIT.name());
		} catch (Throwable e) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "检查EIT是否启用报错。错误明细为：" + e.getMessage(), e);
		}
	}

	@Override
	protected void onInitialize(BaseBizRulePeriodDTO dto) throws Throwable {
		int startYear = Integer.parseInt(dto.get("yearfrom").toString());
		int endYear = Integer.parseInt(dto.get("yearto").toString());
		final String timeSuffix = " 00:00:00";
		for (int i = startYear; i <= endYear; i++) {
			String periodName = String.valueOf(i);
			BaseBizRulePeriodDTO yearPeriod = getExistBaseBizRulePeriodByName(periodName);
			yearPeriod.setBaseBizRuleperiodname(periodName);
			yearPeriod.setPERIOD_DESC(String.valueOf(i));
			yearPeriod.setPERIOD_TYPE(StaticDict.PERIOD_TYPE.ANNUALLY_FILING.getValue());
			yearPeriod.setIS_VALID(1);
			yearPeriod.setYEAR(periodName);
			yearPeriod.setSTART_DATE(Timestamp.valueOf(DateUtil.getLastYearStartDate(i + 1, 1) + timeSuffix));
			yearPeriod.setEND_DATE(Timestamp.valueOf(DateUtil.getLastYearEndDate(i + 1, 1) + timeSuffix));
			this.save(yearPeriod);
			for (int l = 1; l <= 2; l++) {
				BaseBizRulePeriodDTO halfYearPeriod = getExistBaseBizRulePeriodByName(i + "-H" + l);
				halfYearPeriod.setBaseBizRuleperiodname(i + "-H" + l);
				halfYearPeriod.setPERIOD_DESC(i + "-H" + l);
				halfYearPeriod.setPERIOD_TYPE(StaticDict.PERIOD_TYPE.HALFYEAR_FILING.getValue());
				halfYearPeriod.setIS_VALID(1);
				halfYearPeriod.setYEAR(String.valueOf(i));
				if (l == 1) {
					halfYearPeriod.setHalfYear(StaticDict.HalfYear.FIRST_HALF_YEAR.getValue());
					halfYearPeriod.setSTART_DATE(Timestamp.valueOf(DateUtil.getLastHalfStartDate(i, 1) + timeSuffix));
					halfYearPeriod.setEND_DATE(Timestamp.valueOf(DateUtil.getLastHalfEndDate(i, 1) + timeSuffix));
				} else if (l == 2) {
					halfYearPeriod.setHalfYear(StaticDict.HalfYear.SECOND_HALF_YEAR.getValue());
					halfYearPeriod.setSTART_DATE(Timestamp.valueOf(DateUtil.getLastHalfStartDate(i, 8) + timeSuffix));
					halfYearPeriod.setEND_DATE(Timestamp.valueOf(DateUtil.getLastHalfEndDate(i, 8) + timeSuffix));
				}
				this.save(halfYearPeriod);
			}

			for (int j = 1; j <= 4; j++) {
				BaseBizRulePeriodDTO quarterPeriod = getExistBaseBizRulePeriodByName(i + "-Q" + j);
				quarterPeriod.setBaseBizRuleperiodname(i + "-Q" + j);
				quarterPeriod.setPERIOD_DESC(i + "-Q" + j);
				quarterPeriod.setPERIOD_TYPE(StaticDict.PERIOD_TYPE.QUARTERLY_FILING.getValue());
				quarterPeriod.setIS_VALID(1);
				quarterPeriod.setYEAR(String.valueOf(i));
				if (j > 2) {
					quarterPeriod.setHalfYear(StaticDict.HalfYear.SECOND_HALF_YEAR.getValue());
				} else {
					quarterPeriod.setHalfYear(StaticDict.HalfYear.FIRST_HALF_YEAR.getValue());
				}
				if (j == 1) {
					quarterPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_ONE.getValue());
					quarterPeriod.setSTART_DATE(
							Timestamp.valueOf(DateUtil.getLastQuarterStartDate(i, j * 3 + 1) + timeSuffix));
					quarterPeriod
							.setEND_DATE(Timestamp.valueOf(DateUtil.getLastQuarterEndDate(i, j * 3 + 1) + timeSuffix));
				} else if (j == 2) {
					quarterPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_TWO.getValue());
					quarterPeriod.setSTART_DATE(
							Timestamp.valueOf(DateUtil.getLastQuarterStartDate(i, j * 3 + 1) + timeSuffix));
					quarterPeriod
							.setEND_DATE(Timestamp.valueOf(DateUtil.getLastQuarterEndDate(i, j * 3 + 1) + timeSuffix));
				} else if (j == 3) {
					quarterPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_THREE.getValue());
					quarterPeriod.setSTART_DATE(
							Timestamp.valueOf(DateUtil.getLastQuarterStartDate(i, j * 3 + 1) + timeSuffix));
					quarterPeriod
							.setEND_DATE(Timestamp.valueOf(DateUtil.getLastQuarterEndDate(i, j * 3 + 1) + timeSuffix));
				} else if (j == 4) {
					quarterPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_FOUR.getValue());
					quarterPeriod
							.setSTART_DATE(Timestamp.valueOf(DateUtil.getLastQuarterStartDate(i + 1, 1) + timeSuffix));
					quarterPeriod.setEND_DATE(Timestamp.valueOf(DateUtil.getLastQuarterEndDate(i + 1, 1) + timeSuffix));
				}
				this.save(quarterPeriod);
			}

			for (int k = 1; k <= 12; k++) {
				BaseBizRulePeriodDTO monthPeriod = getExistBaseBizRulePeriodByName(i + "-" + getMonthStr(k));
				monthPeriod.setBaseBizRuleperiodname(i + "-" + getMonthStr(k));
				monthPeriod.setPERIOD_DESC(i + "-" + getMonthStr(k));
				monthPeriod.setPERIOD_TYPE(StaticDict.PERIOD_TYPE.MONTHLY_FILING.getValue());
				monthPeriod.setIS_VALID(1);
				monthPeriod.setYEAR(String.valueOf(i));
				if (k > 6) {
					monthPeriod.setHalfYear(StaticDict.HalfYear.SECOND_HALF_YEAR.getValue());
				} else {
					monthPeriod.setHalfYear(StaticDict.HalfYear.FIRST_HALF_YEAR.getValue());
				}
				if (k <= 3) {
					monthPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_ONE.getValue());
				} else if (k <= 6) {
					monthPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_TWO.getValue());
				} else if (k <= 9) {
					monthPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_THREE.getValue());
				} else if (k <= 12) {
					monthPeriod.setQUARTER(StaticDict.QUARTER.QUARTER_FOUR.getValue());
				}
				monthPeriod.setSTART_DATE(Timestamp.valueOf(DateUtil.getLastMonthStartDate(i, k + 1) + timeSuffix));
				monthPeriod.setEND_DATE(Timestamp.valueOf(DateUtil.getLastMonthEndDate(i, k + 1) + timeSuffix));
				monthPeriod.setMONTH(getMonthStrByNumber(k, true));
				this.save(monthPeriod);
			}
		}
	}

	private String getMonthStr(int month) {
		String str = String.valueOf(month);
		if (str.length() == 1) {
			return "0" + str;
		} else {
			return str;
		}
	}

	private String getMonthStrByNumber(int month, boolean upperCase) {
		int a = (month - 1) * 3;
		String months = "JanFebMarAprMayJunJulAugSepOctNovDec";
		if (upperCase) {
			months = months.toUpperCase();
		}
		return months.substring(a, a + 3);
	}

	private BaseBizRulePeriodDTO getExistBaseBizRulePeriodByName(String periodName) throws Throwable {
		BaseBizRulePeriodDTO yearPeriod = new BaseBizRulePeriodDTO();

		SearchContextDTO searchContextDTO = new SearchContextDTO();
		searchContextDTO.eq(this.FIELD_BASE_BIZ_RULE_PERIODNAME, periodName);

//        SelectCond cond = new SelectCond();
//        cond.setConditon(BaseBizRulePeriod.FIELD_BASEBIZRULEPERIODNAME, periodName);
		List<BaseBizRulePeriodDTO> list = this.selectDefault(searchContextDTO);
		if (!list.isEmpty()) {
			yearPeriod = list.get(0);
		}
		return yearPeriod;
	}

}
