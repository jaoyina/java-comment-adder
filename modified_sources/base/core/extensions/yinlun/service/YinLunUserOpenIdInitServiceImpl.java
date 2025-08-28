package com.deloitte.tms.base.core.extensions.yinlun.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.extensions.service.BaseUserServiceImplEx;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2AuthorizationServer;
import com.deloitte.tms.base.core.extensions.yinlun.util.HttpClientUtil;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.context.LocalContext;
import com.deloitte.tms.core.enums.InterfaceDirectionEnums;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.orm.TInterfaceLog;
import com.deloitte.tms.core.repository.nosql.IRedisDao;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.esb.InterfaceLogService;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.util.SearchContextDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @description: 初始化更新用户openid接口 from 飞书
 * @author: GMM
 * @create: 2025-08-15 13:57
 **/
@Component("YinLunUserOpenIdInitServiceImpl")
public class YinLunUserOpenIdInitServiceImpl extends AbstractCoreServiceImpl  implements YinLunUserOpenIdInitService{

	private static ILogger log = LoggerFactory.getLogger(YinLunUserOpenIdInitServiceImpl.class);
	@Autowired
	IRedisDao redisDao;
	@Autowired
	private BaseUserServiceImplEx userService;
	/*** 初始化相关资源
 * @return 返回ServiceResponse<String>类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	public ServiceResponse<String> initFeiShuUserInfo()
			throws Exception {
		
		log.info("初始化更新用户openid接口-----");
		ServiceResponse<String> rsp = new ServiceResponse<>();
		TInterfaceLog iEntity = new TInterfaceLog();
		// 设置默认成功数量
		iEntity.setLogDetail("");
		iEntity.setStartDate(new Date());
		iEntity.setSuccessNumber(Long.valueOf(0));
		iEntity.setInterfaceDirection(InterfaceDirectionEnums.OUTBOUND.name());
		iEntity.setInterfaceLogid(UuidGenerator.getUUID());
		iEntity.setRequestId(ServiceContext.getRequestUuid());
		try {
			StringBuffer error = new StringBuffer();
			LocalContext.setAutoInjectHttpHeaderEnabled(false);
			String ssoUrl = CoreContextUtil.getContextProperty("sso.auth.service.domain.name",
					"https://open.feishu.cn/open-apis/", "银轮sso服务地址");
			String ssoIdpInfo = CoreContextUtil.getContextProperty("sso.idp.tenant.code.YINLUN", null);
			OAuth2AuthorizationServer authorizationServer = JSONObject.parseObject(ssoIdpInfo,
					OAuth2AuthorizationServer.class);
			Map<String, String> headerMap = new HashMap<>();
			headerMap.put("Content-Type", "application/json; charset=utf-8");
			String tenant_access_token = this.tenantAccessToken(authorizationServer,ssoUrl, headerMap);
			headerMap.put("Authorization", "Bearer " + tenant_access_token); // 使用 set 替换或设置 Authorization 头
			Set<String> visibility = this.getVisibility(ssoUrl, headerMap,authorizationServer.getClientId());
			Set<String> jobNumberSet = new HashSet<String>();
			Map<String,String> userInfoMap = new HashMap<String,String>();
			this.getUserInfos(ssoUrl,headerMap,visibility,jobNumberSet,userInfoMap);
			int totalNum = userInfoMap.size();
			log.info("初始化更新用户openid接口获得-----" + totalNum + "条");
			if (totalNum > 0) {
				iEntity.setRequestBody(iEntity.getRequestBody() + userInfoMap.toString() + "，");
				SearchContextDTO sc = new SearchContextDTO();
				sc.in(IBaseUserService.FIELD_USER_CODE, String.join(",", jobNumberSet));
				List<BaseUserDTO> userList = userService.selectDefault(sc);
				List<BaseUserDTO> userUpdateList = new ArrayList<>();
				for (BaseUserDTO baseUserDTO : userList) {
					String userCode = baseUserDTO.getUserCode();
					if(userInfoMap!=null && userInfoMap.containsKey(userCode)) {
						String openId = userInfoMap.get(userCode);
						baseUserDTO.setReserver1(openId);
						userUpdateList.add(baseUserDTO);
					}
				}
				userService.rawUpdatePro(userUpdateList);
				iEntity.setSuccessNumber(Long.valueOf(userUpdateList.size()));
				
			}
			iEntity.setRecordNumber(totalNum + "");
			if (iEntity.getRecordNumber().equals("" + iEntity.getSuccessNumber())) {
				iEntity.setStatus("SUCCESS");
			} else {
				iEntity.setStatus("FAILED");
			}
			if (error.length() != 0) {
				iEntity.setErrorDetail(error.substring(1));
				iEntity.setResponseBody(error.substring(1));
			}
		} catch (Throwable e) {
			log.info("初始化更新用户openid接口异常", e);
			iEntity.setStatus("FAILED");
			iEntity.setSuccessNumber(Long.valueOf(0));
			iEntity.setErrorDetail(ExceptionHandleHelper.convertThrowable(e, "初始化更新用户openid接口异常"));
		}
		saveLog(iEntity);
		if("SUCCESS".equals(iEntity.getStatus())) {
			rsp.setStatusCode(200);
		}else {
			rsp.setStatusCode(500);
		}
		log.info("初始化更新用户openid接口结束-----");
		return rsp;
	}
	
	/*** 执行tenantAccessToken操作
 * @param authorizationServer 参数
 * @param url URL地址
 * @param headerMap 映射数据
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public String tenantAccessToken(OAuth2AuthorizationServer authorizationServer, String url,
			Map<String, String> headerMap) throws Exception {
		String tenant_access_token = redisDao.getValue("feishuTenantAccessToken", String.class);
		if(StringUtil.isNotEmptyByTrim(tenant_access_token)) {
			return tenant_access_token;
		}
		url = url + "auth/v3/tenant_access_token/internal";
		JSONObject postParameter = new JSONObject();
		postParameter.put("app_id", authorizationServer.getClientId());
		postParameter.put("app_secret", authorizationServer.getClientSecret());
		String resp = HttpClientUtil.postWithHeaderAndBody(url, headerMap, postParameter.toJSONString());
		if (StringUtils.isNotEmpty(resp)) {
			log.info(resp.toString());
			JSONObject object = JSONObject.parseObject(resp);
			tenant_access_token = object.getString("tenant_access_token");
			redisDao.setValue("feishuTenantAccessToken", tenant_access_token,1800);
			return tenant_access_token;
		} else {
			log.error("error in token endpoint", resp.toString());
			throw new RuntimeException("获取应用token失败");
		}
	}
	protected Set<String> getVisibility(String ssoUrl, Map<String, String> headerMap, String appid) throws Exception {
		Set<String> userIdList = new HashSet<String>();
		String url = ssoUrl + "application/v2/app/visibility";
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("app_id", appid);
		String responseEntity = HttpClientUtil.getJson(url, paramMap, headerMap);
		log.info(responseEntity);
		if (StringUtil.isEmptyByTrim(responseEntity)) {
			log.error("error in visibility", responseEntity.toString());
			throw new RuntimeException(responseEntity.toString());
		}
		JSONObject object = JSONObject.parseObject(responseEntity);
		String code = object.getString("code");
		if("0".equals(code)) {
			JSONObject data = object.getJSONObject("data");
			JSONArray collaborators = data.getJSONArray("users");
			for (int i = 0; i < collaborators.size(); i++) {
				JSONObject jsonObject = collaborators.getJSONObject(i);
				String open_id = jsonObject.getString("open_id");
				userIdList.add(open_id);
			}
		}else {
			throw new RuntimeException(object.getString("msg"));
		}
		return userIdList;
	}
	
	protected void getUserInfos(String url, Map<String, String> headerMap,
			Set<String> openIds, Set<String> jobNumberSet, Map<String, String> userInfoMap) throws Exception {
		url = url + "directory/v1/employees/mget?employee_id_type=open_id";
		JSONObject postParameter = new JSONObject();
		Set<String> fields = new HashSet<String>();
		fields.add("work_info.job_number");
		fields.add("base_info.employee_id");
		postParameter.put("employee_ids", openIds);
		postParameter.put("required_fields",fields);
		log.info(postParameter.toJSONString());
		LocalContext.setAutoInjectHttpHeaderEnabled(false);
		String responseEntity = HttpClientUtil.postWithHeaderAndBody(url, headerMap, postParameter.toJSONString());
		log.info(responseEntity);
		if (StringUtil.isEmpty(responseEntity)) {
			log.error("error in token to userInfo", responseEntity.toString());
			throw new RuntimeException(responseEntity.toString());
		}
		if (StringUtil.isNotEmptyByTrim(responseEntity)) {
			JSONObject object = JSONObject.parseObject(responseEntity);
			String code = object.getString("code");
			if("0".equals(code)) {
				JSONObject dataJson = object.getJSONObject("data");
				JSONArray employees = dataJson.getJSONArray("employees");
				for (int i = 0; i < employees.size(); i++) {
					JSONObject employee = employees.getJSONObject(i);
					JSONObject base_info = employee.getJSONObject("base_info");
					String employee_id = base_info.getString("employee_id");
					JSONObject work_info = employee.getJSONObject("work_info");
					String job_number = work_info.getString("job_number");
					userInfoMap.put(job_number, employee_id);
					jobNumberSet.add(job_number);
				}
			}else {
				throw new RuntimeException(object.getString("msg"));
			}
		}
	}
	
	private void saveLog(TInterfaceLog interfaceLog) {
		try {
			Date now = new Date();
			interfaceLog.setInterfaceLogname("初始化用户openid接口");
			interfaceLog.setCreateman("BASE");
			interfaceLog.setEndDate(now);
			interfaceLog.setUpdatedate(now);
			ServiceFactory.getService(InterfaceLogService.class).log(interfaceLog);
		} catch (Exception e) {
			interfaceLog.setStatus("500");
			interfaceLog.setErrorDetail("保存日志信息发生错误，错误信息：" + e.getMessage());
		}
	}
}
