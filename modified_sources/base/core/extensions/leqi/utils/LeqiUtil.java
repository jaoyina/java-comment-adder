package com.deloitte.tms.base.core.extensions.leqi.utils;

import com.alibaba.fastjson.JSON;
import com.deloitte.tms.base.core.extensions.leqi.constants.LeqiConstants;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.orm.TInterfaceLog;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.esb.InterfaceLogService;
import com.deloitte.tms.core.util.string.IdGenerator;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.web.resttemplate.OkHttpRestTemplate;
import okhttp3.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class LeqiUtil {
	private static ILogger logger = LoggerFactory.getLogger(LeqiUtil.class);

	/**
	 * 调用leqi微应用接口
	 * @param interfaceCode 接口编码
	 * @param requestBody 请求报文
	 * @return
	 */
	public static String callLeqi(String interfaceCode, String requestBody) {
		logger.info("call Leqi begin. interfaceCode=" + interfaceCode);
		InterfaceLogService interfaceLogService = ServiceFactory.getService(InterfaceLogService.class);
		Date startTime = new Date();
		Map<String, String> interfaceNameMap = getInterfaceNameMap();
		String responseBody = "";
		try {
			logger.info(">>>LEQI_" + interfaceCode + "_RequestBody: " + requestBody);
			RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), requestBody);
			Request request = new Request.Builder().url(getLeqiUrl(interfaceCode)).addHeader(LeqiConstants.APP_SECR_KEY, getAppKey()).post(body).build();
			TInterfaceLog interfaceLog = new TInterfaceLog();
			interfaceLog.setInterfaceLogid(IdGenerator.getUUID());
			interfaceLog.setInterfaceLogname(interfaceNameMap.get(interfaceCode));
			interfaceLog.setInterfaceName(interfaceCode);
			interfaceLog.setRequestBody(JSON.toJSONString(requestBody));
			interfaceLog.setStartDate(new Date());
			interfaceLogService.log(interfaceLog);
			responseBody = doExecute(request);
			logger.info(">>>LEQI_" + interfaceCode + "_ResponseBody: " + responseBody);
			interfaceLog.setEndDate(new Date());
			interfaceLog.setStatus(StringUtil.isNotEmpty(responseBody) ? LeqiConstants.SUCCESS : LeqiConstants.FAILED);
			interfaceLog.setResponseBody(JSON.toJSONString(responseBody));
			interfaceLogService.log(interfaceLog);
		} catch (Exception e) {
			logger.error("callLeqi ERROR.", e);
			throw new TmsRuntimeException(e.getMessage());
		}
		logger.info("call Leqi end. interfaceCode=" + interfaceCode);
		return responseBody;
	}

	private static String doExecute(Request request) {
		OkHttpClient httpClient = getOkHttpClient();
		Response response = null;
		String responseString = null;
		try {
			response = httpClient.newCall(request).execute();
		} catch (Exception e) {
			logger.error(e, String.format("请求失败![request: %s]", request.toString()));
			throw new TmsRuntimeException("请求失败");
		}
		if (response.isSuccessful()) {
			ResponseBody responseBody = response.body();
			try {
				responseString = responseBody.string();
				return responseString;
			} catch (Exception e) {
				logger.error(e, String.format("请求失败![request: %s, responseString: %s]", request, responseString));
				throw new TmsRuntimeException("请求LEQI失败");
			}
		} else {
			logger.error(String.format("请求状态异常: [response: %s]", response));
			throw new TmsRuntimeException("请求LEQI异常");
		}
	}

	private static OkHttpClient getOkHttpClient() {
		OkHttpClient httpClient;
		if (isLeqiHttpProxyEnable()) {
			httpClient = OKHttpClientUtils.getProxyOkHttpClient();
		} else {
			httpClient = OkHttpRestTemplate.getOkHttpClient();
		}
		return httpClient;
	}

	/*** 判断LeqiHttpProxyEnable是否为真
 * @return 返回布尔值结果
 */
	public static boolean isLeqiHttpProxyEnable() {
		return CoreContextUtil.getBooleanContextProperty("leqi.proxy.enable.flag",false,"vat调用leqi是否开启代理");
	}

	private static String getLeqiUrl() {
		return CoreContextUtil.getContextProperty("leqi.url");
	}

	private static String getAppKey() {
		return CoreContextUtil.getContextProperty("leqi.rest.appsecrkey");
	}

	private static String getLeqiUrl(String interfaceCode) {
		String leqiUrl = getLeqiUrl();
		String url;
		if (StringUtil.isNotEmpty(leqiUrl)) {
			// 使用配置的leqi.url
			logger.info("使用leqi.url=" + leqiUrl);
		} else {
//			ServiceInstance leqiInstance = SpringContextHolder.getBean(LoadBalancerClient.class).choose("LEQI");
//			if (leqiInstance == null) {
//				throw new TmsRuntimeException("注册中心未找到LEQI服务");
//			}
//			leqiUrl = leqiInstance.getUri().toString();
			leqiUrl = CoreContextUtil.getServiceContextUrl("leqi");
			if (StringUtil.isEmpty(leqiUrl)) {
				throw new TmsRuntimeException("注册中心未找到LEQI服务，请配置【leqi.url】调用LEQI接口");
			}
			logger.info("使用leqi服务url=" + leqiUrl);
		}
		url = leqiUrl + "/rest/" + interfaceCode;
		logger.info("Request Url: " + url);
		return url;
	}

	private static Map<String, String> getInterfaceNameMap() {
		Map<String, String> resultMap = new HashMap<>();
		resultMap.put(LeqiConstants.QUERY_TAXPAYER_BASE_INFO,"查询纳税人基本信息");
		return resultMap;
	}
}
