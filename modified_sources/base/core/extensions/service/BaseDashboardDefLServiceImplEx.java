package com.deloitte.tms.base.core.extensions.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Priority;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.rulesetting.dto.BaseDashboardDefHDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseDashboardDefLDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseDashboardDefHService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseDashboardDefLService;
import com.deloitte.tms.base.core.rulesetting.service.impl.BaseDashboardDefLServiceImpl;
import com.deloitte.tms.base.core.util.ServiceResponseUtil;
import com.deloitte.tms.core.enums.WhereExpressionTypeEnums;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.repository.mybatis.WhereExpression;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.IdGenerator;

@Priority(100)
@Service
public class BaseDashboardDefLServiceImplEx extends BaseDashboardDefLServiceImpl { 
    protected final ILogger logger =  LoggerFactory.getLogger(getClass());

    @Autowired
	IBaseDashboardDefHService dashBoardHDefService;
	
	@Autowired
	IBaseDashboardDefLService dashboardDefLService;
	
	@Override
	protected BaseDashboardDefLDTO onBatchSaveLineData(List<BaseDashboardDefLDTO> dtos) throws Throwable {
		if(CollectionUtils.isEmpty(dtos)) {
			return ServiceResponseUtil.setResponseSuccess(new BaseDashboardDefLDTO(), null);
		}
		
		dtos = dtos.stream().filter(s -> StringUtils.isNotBlank(s.getTdaDashboardDefHId())).collect(Collectors.toList());
		if(CollectionUtils.isEmpty(dtos)) {
			return ServiceResponseUtil.setResponseSuccess(new BaseDashboardDefLDTO(), null);
		}
		String hid = dtos.get(0).getTdaDashboardDefHId();
		if(StringUtils.isBlank(hid)) {
			return ServiceResponseUtil.setResponseSuccess(new BaseDashboardDefLDTO(), null);
		}
		
		Map<String, Object> anyMap = dtos.get(0).any();
		
		BaseDashboardDefHDTO dto = dashBoardHDefService.get(hid);
		dto.setIsAdaptive(MapUtils.getString(anyMap, "isadaptive"));
		dto.setTemplateName(MapUtils.getString(anyMap, "templatename"));
		dashBoardHDefService.update(dto);
		
		// super.executeSQL("DELETE FROM T_TDA_DASHBOARD_DEF_L WHERE TDA_DASHBOARD_DEF_HID = ?", Arrays.asList(hid));
		dashboardDefLService.rawRemoveWhere(new WhereExpression("TDA_DASHBOARD_DEF_HID", WhereExpressionTypeEnums.EQ, hid));
		dtos.forEach(s -> {
			s.setTdaDashboardDefLId(IdGenerator.getUUID());
		});
		super.rawCreate(dtos, false);
		return ServiceResponseUtil.setResponseSuccess(new BaseDashboardDefLDTO(), null);
	}

	/*** 查找或查询相关数据
 * @param dto 数据传输对象
 * @return 返回BaseDashboardDefLDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public BaseDashboardDefLDTO queryByHCode(BaseDashboardDefLDTO dto) throws Throwable {
		Map<String,Object> anyMap = dto.any();
		String code = MapUtils.getString(anyMap, "code");
		String hid = MapUtils.getString(anyMap, "hid");
		if(StringUtils.isAllBlank(hid,code)) {
			return ServiceResponseUtil.setResponseError(dto, "参数错误");
		}
		
		boolean codeIsBlank = StringUtils.isBlank(code);
		List<BaseDashboardDefHDTO> dashBoardHDefList = null;
		if(codeIsBlank) {
			dashBoardHDefList = dashBoardHDefService.executeSelectSQL("SELECT * FROM T_TDA_DASHBOARD_DEF_H A WHERE A.TDA_DASHBOARD_DEF_HID = ?", Collections.singletonList(hid));
		}else {
			dashBoardHDefList = dashBoardHDefService.executeSelectSQL("SELECT * FROM T_TDA_DASHBOARD_DEF_H A WHERE A.DASHBOARD_CODE = ?", Collections.singletonList(code));
		}
		if(CollectionUtils.isEmpty(dashBoardHDefList)) {
			return ServiceResponseUtil.setResponseError(dto, "找不到对应配置");
		}
		
		StringBuilder sql = new StringBuilder("SELECT L.*, R.DOWNLOAD_URL,R.PICTURE_URL" + 
				"  FROM T_TDA_DASHBOARD_DEF_L L" + 
				" INNER JOIN T_TDA_DASHBOARD_DEF_H H" + 
				"    ON L.TDA_DASHBOARD_DEF_HID = H.TDA_DASHBOARD_DEF_HID" + 
				" LEFT JOIN T_TDA_REPORT_CHART_REL R ON L.CHART_CODE = R.CHART_CODE ");
		List<Object> params = new ArrayList<>(2);
		boolean isSuperUser = ServiceContext.isSuperUser();
		
		if(codeIsBlank) {
			params.add(hid);
			sql.append(" WHERE H.TDA_DASHBOARD_DEF_HID = ? ");
		}else {
			if(!isSuperUser) {
				sql.append(" INNER JOIN T_SRFUSERROLEDETAIL C " + 
						"    ON H.ROLE_NAME LIKE CONCAT(CONCAT('%\"', C.USERROLEID), '\"%')");
			}
			params.add(code);
			sql.append(" WHERE H.DASHBOARD_CODE = ? ");
			
			if(!isSuperUser) {
				sql.append(" AND C.USEROBJECTID = ? ");
				params.add(ServiceContext.getUserId());
			}
		}
		
		sql.append(" ORDER BY L.SORT_NUM");
		List<BaseDashboardDefLDTO> list = this.executeSelectSQL(sql.toString(), params);
		Set<String> distinct = new HashSet<String>();
		list = list.stream().filter(s -> distinct.add(s.getChartCode())).collect(Collectors.toList());
		
		Map<String, Object> result = new HashMap<>();
		BaseDashboardDefHDTO dashBoardDefH = dashBoardHDefList.get(0);
		result.put("dashboard_name", dashBoardDefH.getDashBoardName());
		result.put("template_name", dashBoardDefH.getTemplateName());
		result.put("isadaptive", dashBoardDefH.getIsAdaptive());
		result.put("configs", list);
		
		return ServiceResponseUtil.setResponseSuccess(dto, result);
	}
}
