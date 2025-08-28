package com.deloitte.tms.base.core.extensions.yinlun.util;

import java.io.File;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.constants.HttpHeaderConstants;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.context.LocalContext;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.RpcServiceFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.web.SslUtil;
import com.deloitte.tms.core.util.web.WebUtil;
import com.deloitte.tms.core.util.web.resttemplate.OkHttpRestTemplate;
import com.deloitte.tms.core.util.web.resttemplate.RestTemplateUtil;

import okhttp3.OkHttpClient;

/**
 * 基于Apache的HttpClient工具包进行http(s)访问
 * 
 * @author duyj
 *
 */
public class HttpClientUtil {
	private static final com.deloitte.tms.core.log.ILogger logger = com.deloitte.tms.core.log.LoggerFactory
			.getLogger(HttpClientUtil.class);

	private static int DEFAULT_CONNECT_TIMEOUT() {
		return CoreContextUtil.getCommonIntContextProperty("httpClient.connectTimeout", 3, "httpClient连接超时（秒）");
	}

	private static int DEFAULT_READ_TIMEOUT() {
		return CoreContextUtil.getCommonIntContextProperty("httpClient.readTimeout", 180, "httpClient读取超时（秒）");
	};

	protected HttpClientUtil() {
	}

	private static void autoInjectHttpHeader(HttpRequestBase httpRequest) {
		if (LocalContext.isAutoInjectHttpHeaderEnabled()) {
			RpcServiceFactory.addHeaderMap(httpRequest);
		}
	}

	/*** 获取HttpClient的值
 * @return 返回CloseableHttpClient类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	public static CloseableHttpClient getHttpClient() throws Exception {
		return getHttpClient(DEFAULT_CONNECT_TIMEOUT(), DEFAULT_READ_TIMEOUT());
	}

	/*** 执行getHttpClient操作
 * @param connectTimeoutSeconds 时间戳
 * @param readTimeoutSeconds 时间戳
 * @return 返回CloseableHttpClient类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	public static CloseableHttpClient getHttpClient(int connectTimeoutSeconds, int readTimeoutSeconds)
			throws Exception {
		SSLConnectionSocketFactory factory = new SSLConnectionSocketFactory(SslUtil.getSSLSocketFactory(),
				SSLConnectionSocketFactory.BROWSER_COMPATIBLE_HOSTNAME_VERIFIER);
		HttpClientBuilder httpClientBuilder = HttpClients.custom();
		httpClientBuilder.setSSLSocketFactory(factory);
		httpClientBuilder.setRetryHandler(new DefaultHttpRequestRetryHandler());

		// default request config
		RequestConfig defaultConfig = RequestConfig.custom().setConnectTimeout(connectTimeoutSeconds * 1000)
				.setSocketTimeout(readTimeoutSeconds * 1000).setConnectionRequestTimeout(readTimeoutSeconds * 1000)
				.build();
		httpClientBuilder.setDefaultRequestConfig(defaultConfig);

		CloseableHttpClient client = httpClientBuilder.build();
		return client;
	}

	/*** 执行httpGet操作
 * @param url URL地址
 * @param contentType 类型
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String httpGet(String url, String contentType) throws Exception {
		long startTime = System.currentTimeMillis();
		String result = "";
		url = WebUtil.fixUrl(url);
		HttpGet httpGet = new HttpGet(url);
		try (CloseableHttpClient httpClient = getHttpClient();) {
			autoInjectHttpHeader(httpGet);
			if (StringUtil.isNotEmpty(contentType)) {
				httpGet.setHeader("Content-Type", contentType);
			}
			HttpResponse response = httpClient.execute(httpGet);
			HttpEntity entity = response.getEntity();
			result = EntityUtils.toString(entity, "utf-8");
		} finally {
			httpGet.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpGet方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/*** 执行httpGetBytes操作
 * @param url URL地址
 * @param contentType 类型
 * @return 返回byte[]类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	public static byte[] httpGetBytes(String url, String contentType) throws Exception {
		long startTime = System.currentTimeMillis();
		byte[] result = null;
		url = WebUtil.fixUrl(url);
		HttpGet httpGet = new HttpGet(url);
		try (CloseableHttpClient httpClient = getHttpClient();) {
			autoInjectHttpHeader(httpGet);
			if (StringUtil.isNotEmpty(contentType)) {
				httpGet.setHeader("Content-Type", contentType);
			}
			HttpResponse response = httpClient.execute(httpGet);
			HttpEntity entity = response.getEntity();
			result = EntityUtils.toByteArray(entity);

			logger.debug("httpGetBytes success: " + url);
		} finally {
			httpGet.releaseConnection();
		}

		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpGetBytes方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/*** 执行httpPost操作
 * @param url URL地址
 * @param contentType 类型
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String httpPost(String url, String contentType) throws Exception {
		long startTime = System.currentTimeMillis();
		String result = "";
		url = WebUtil.fixUrl(url);
		HttpPost httpPost = new HttpPost(url);
		try (CloseableHttpClient httpClient = getHttpClient();) {
			autoInjectHttpHeader(httpPost);
			httpPost.setHeader("Content-Type", contentType);
			HttpResponse response = httpClient.execute(httpPost);
			HttpEntity entity = response.getEntity();
			result = EntityUtils.toString(entity, "utf-8");
		} finally {
			httpPost.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPost方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/*** 执行formUpload操作
 * @param url URL地址
 * @param textMap 映射数据
 * @param fileMap 映射数据
 * @param contentType 类型
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String formUpload(String url, Map<String, String> textMap, Map<String, String> fileMap,
			String contentType) throws Exception {
		if (contentType == null) {
			contentType = "multipart/form-data";
		}
		long startTime = System.currentTimeMillis();
		String result = "";
		url = WebUtil.fixUrl(url);
		HttpPost httpPost = new HttpPost(url);
		try (CloseableHttpClient httpClient = getHttpClient();) {
			autoInjectHttpHeader(httpPost);
			MultipartEntityBuilder builder = MultipartEntityBuilder.create();
			// Step2：初始化，设置各种属性
			builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);
			// Step3：添加part
			for (String key : textMap.keySet()) {
				builder.addTextBody(key, textMap.get(key));
			}
			for (String key : fileMap.keySet()) {
				File f = new File(fileMap.get(key));
				builder.addBinaryBody(key, f);
			}
			// Step4：转化为消息体
			HttpEntity entity = builder.build();
			httpPost.setEntity(entity);
			HttpResponse response = httpClient.execute(httpPost);
			int status = response.getStatusLine().getStatusCode();
			if (HttpStatus.SC_OK == status) {
				result = "{\"code\":\"" + status + "\"}";
			} else {
				HttpEntity entitys = response.getEntity();
				result = "{\"code\":\"" + status + "\",\"message\":\"" + EntityUtils.toString(entitys) + "\"}";
			}
		} finally {
			httpPost.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPostWithJSON方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/*** 执行getMethod操作
 * @param url URL地址
 * @return 返回整数结果
 */
	public static int getMethod(String url) {
		url = WebUtil.fixUrl(url);
		HttpGet httpGet = new HttpGet(url); // 创建httpget实例
		try (CloseableHttpClient httpClient = getHttpClient();) { // 创建httpClient实例
			autoInjectHttpHeader(httpGet);
			CloseableHttpResponse response = httpClient.execute(httpGet); // 执行http get请求
			logger.info("Status:" + response.getStatusLine().getStatusCode());
			HttpEntity entity = response.getEntity(); // 获取返回实体
			logger.info("Content-Type:" + entity.getContentType().getValue());
			response.close(); // response关闭
			return response.getStatusLine().getStatusCode();
		} catch (Exception e) {
			logger.error(e);
		} finally {
			httpGet.releaseConnection();
		}
		return 0;
	}

	/*** 执行postJson操作
 * @param url URL地址
 * @param json JSON数据
 * @return 返回字符串结果
 */
	@Deprecated
	public static String postJson(String url, JSONObject json) {
		return postJsonResult(url, json.toJSONString());
	}

	/*** 执行postJson操作
 * @param url URL地址
 * @param json JSON数据
 * @return 返回字符串结果
 */
	public static String postJson(String url, String json) {
		return postJsonResult(url, json);
	}

	private static String postJsonResult(String url, String jsonString) {
		long startTime = System.currentTimeMillis();
		url = WebUtil.fixUrl(url);
		HttpPost httpPost = new HttpPost(url);
		String result = "";
		try (CloseableHttpClient httpClient = getHttpClient()) { // 创建httpClient实例
			autoInjectHttpHeader(httpPost);
			httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
			// Create request data
			StringEntity jsonEntity = new StringEntity(jsonString, ContentType.APPLICATION_JSON);
			// Set request body
			httpPost.setEntity(jsonEntity);
			CloseableHttpResponse response = httpClient.execute(httpPost);
			HttpEntity entity = response.getEntity();
			result = EntityUtils.toString(entity, "utf-8");
		} catch (Exception e) {
			logger.error(e);
		} finally {
			httpPost.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPostWithJSON方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/*** 执行getJson操作
 * @param url URL地址
 * @param params 参数
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String getJson(String url, Map<String, Object> params) throws Exception {
		long startTime = System.currentTimeMillis();
		StringBuilder queryString = new StringBuilder();
		url = WebUtil.fixUrl(url);
		if (url.indexOf('?') < 0) {
			queryString.append("?");
		}
		for (String key : params.keySet()) {
			queryString.append(key + "=" + params.get(key) + "&");
		}
		HttpGet httpGet = new HttpGet(url + queryString);
		String result = "";
		try (CloseableHttpClient httpClient = getHttpClient();) { // 创建httpClient实例
			autoInjectHttpHeader(httpGet);
			httpGet.setHeader("Content-Type", "application/json;charset=UTF-8");

			HttpResponse response = httpClient.execute(httpGet);
			HttpEntity entity = response.getEntity();
			result = EntityUtils.toString(entity, "utf-8");
		} finally {
			httpGet.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPostWithJSON方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}
	
	/*** 执行getJson操作
 * @param url URL地址
 * @param params 参数
 * @param headerMap 映射数据
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String getJson(String url, Map<String, Object> params, Map<String, String> headerMap)
			throws Exception {
		long startTime = System.currentTimeMillis();
		StringBuilder queryString = new StringBuilder();
		url = WebUtil.fixUrl(url);
		if (url.indexOf('?') < 0) {
			queryString.append("?");
		}
		for (String key : params.keySet()) {
			queryString.append(key + "=" + params.get(key) + "&");
		}
		HttpGet httpGet = new HttpGet(url + queryString);
		String result = "";
		try (CloseableHttpClient httpClient = HttpClientUtil.getHttpClient();) { // 创建httpClient实例
			if (LocalContext.isAutoInjectHttpHeaderEnabled()) {
				RpcServiceFactory.addHeaderMap(httpGet);
			}
			for (Entry<String, String> header : headerMap.entrySet()) {
				httpGet.setHeader(header.getKey(), header.getValue());
			}
			HttpResponse response = httpClient.execute(httpGet);
			org.apache.http.HttpEntity entity = response.getEntity();
			result = EntityUtils.toString(entity, "utf-8");
		} finally {
			httpGet.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPostWithJSON方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/**
	 * 可以用来调用ibz发布的controller
	 * 
	 * @param url
	 * @param contentType
	 * @param cookie
	 * @param token
	 * @return
	 * @throws Exception
	 */
	public static String httpPostWithCookie(String url, String contentType, String cookie, String token)
			throws Exception {
		long startTime = System.currentTimeMillis();
		String result = "";
		url = WebUtil.fixUrl(url);
		HttpPost httpPost = new HttpPost(url);
		try (CloseableHttpClient httpClient = getHttpClient()) {
			autoInjectHttpHeader(httpPost);
			httpPost.setHeader("Content-Type", contentType);
			httpPost.setHeader("Cookie", cookie);
			HttpResponse response = httpClient.execute(httpPost);
			HttpEntity entity = response.getEntity();
			result = EntityUtils.toString(entity, "utf-8");
		} finally {
			httpPost.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPostWithCookie方法" + " [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/**
	 * 用来调用我们自己的的rest controller,只传token到header里, request body为json对象
	 * 
	 * @param url
	 * @param token
	 * @param obj
	 * @return String
	 */
	public static String postWithToken(String url, String token, JSONObject obj) {
		RestTemplate template = RestTemplateUtil.getRestTemplate();
		long startTime = System.currentTimeMillis();
		url = WebUtil.fixUrl(url);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
		org.springframework.http.HttpEntity<JSONObject> httpEntity = new org.springframework.http.HttpEntity<>(obj,
				headers);
		ResponseEntity<String> response = template.postForEntity(url, httpEntity, String.class);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的httpPostWithCookie方法" + " [" + Long.toString(endTime - startTime) + "]");
		return response.getBody();
	}

	/*** 执行postWithHeaderAndBody操作
 * @param url URL地址
 * @param headerMap 映射数据
 * @param body 字符串参数
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	public static String postWithHeaderAndBody(String url, Map<String, String> headerMap, String body)
			throws Exception {
		long startTime = System.currentTimeMillis();
		url = WebUtil.fixUrl(url);
		HttpPost httpPost = new HttpPost(url);
		String result = "";
		try {
			CloseableHttpClient httpClient = getHttpClient();
			Throwable localThrowable3 = null;
			try {
				String reqCharset = "";
				for (Map.Entry<String, String> entry : headerMap.entrySet()) {
					httpPost.setHeader(entry.getKey(), entry.getValue());
					if (HttpHeaderConstants.CONTENT_TYPE.equalsIgnoreCase(entry.getKey())
							&& entry.getValue().contains("charset=")) {
						reqCharset = StringUtil.toMap(entry.getValue(), ';').get("charset");
					}
				}
				if (StringUtil.isEmpty(reqCharset)) {
					reqCharset = CommonConstants.CHARSET_UTF8;
				}
				autoInjectHttpHeader(httpPost);
				StringEntity jsonEntity = new StringEntity(body, reqCharset);

				httpPost.setEntity(jsonEntity);

				String resCharset = "";
				HttpResponse response = httpClient.execute(httpPost);
				Header[] responseContentTypeHeaders = response.getHeaders(HttpHeaderConstants.CONTENT_TYPE);
				if (responseContentTypeHeaders != null && responseContentTypeHeaders.length > 0) {
					StringBuilder sb = new StringBuilder();
					for (Header header : responseContentTypeHeaders) {
						sb.append(header).append(";");
					}
					resCharset = StringUtil.toMap(sb.toString(), ';').get("charset");
				}
				if (StringUtil.isEmpty(resCharset)) {
					resCharset = CommonConstants.CHARSET_UTF8;
				}
				HttpEntity entity = response.getEntity();
				result = EntityUtils.toString(entity, resCharset);
			} catch (Throwable localThrowable1) {
				localThrowable3 = localThrowable1;
				throw localThrowable1;

			} finally {
				if (httpClient != null)
					if (localThrowable3 != null)
						try {
						} catch (Throwable localThrowable2) {
							localThrowable3.addSuppressed(localThrowable2);
						}
			}
		} catch (Exception e) {
			logger.error(ExceptionHandleHelper.stackTrace(e));
			throw new TmsRuntimeException(e.getMessage());
		} finally {
			httpPost.releaseConnection();
		}
		logger.debug("the result from HttpClientUtil:result=" + result);
		long endTime = System.currentTimeMillis();
		logger.debug("结束调用：HttpClientUtil的postWithHeaderAndBody方法 [" + Long.toString(endTime - startTime) + "]");
		return result;
	}

	/**
	 * Add by gaodi to support both http and https
	 * 
	 * @return RestTemplate
	 */
	public static RestTemplate getRestTemplate() {
		return RestTemplateUtil.getRestTemplate();
	}

	/**
	 * 
	 * @return
	 */
	public static OkHttpClient getOkHttpClient() {
		return OkHttpRestTemplate.getOkHttpClient();
	}
}