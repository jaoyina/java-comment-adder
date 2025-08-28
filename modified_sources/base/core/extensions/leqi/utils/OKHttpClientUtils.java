package com.deloitte.tms.base.core.extensions.leqi.utils;

import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.util.web.SslUtil;
import okhttp3.Dispatcher;
import okhttp3.OkHttpClient;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.TimeUnit;

public class OKHttpClientUtils {
	private static ILogger logger = LoggerFactory.getLogger(OKHttpClientUtils.class);

	/**
	 * 获取OkHttpClient代理对象
	 * @return
	 */
	public static OkHttpClient getProxyOkHttpClient() {
		return getOkHttpClient(true);
	}

	/*** 获取OkHttpClient的值
 * @return 返回OkHttpClient类型的对象
 */
	public static OkHttpClient getOkHttpClient() {
		return getOkHttpClient(false);
	}

	/*** 执行getOkHttpClient操作
 * @param isProxy 代理
 * @return 返回OkHttpClient类型的对象
 */
	public static OkHttpClient getOkHttpClient(boolean isProxy) {
		return getOkHttpClient(DEFAULT_CONNECT_TIMEOUT(), DEFAULT_READ_TIMEOUT(),isProxy);
	}

	/**
	 * 获取OkHttpClient对象
	 * @param connectTimeout 连接超时时间，单位:默认秒，为null时默认3秒
	 * @param readTimeout 读取时间，单位:默认秒，为null时默认180秒
	 * @param isProxy true:设置代理，false:无代理
	 * @return
	 */
	public static OkHttpClient getOkHttpClient(Integer connectTimeout, Integer readTimeout, boolean isProxy) {
		OkHttpClient httpClient;
		OkHttpClient.Builder builder = new OkHttpClient.Builder();
		connectTimeout = connectTimeout != null ? connectTimeout : DEFAULT_CONNECT_TIMEOUT();
		builder.connectTimeout(connectTimeout, TimeUnit.SECONDS);

		readTimeout = readTimeout != null ? readTimeout : DEFAULT_READ_TIMEOUT();
		builder.readTimeout(readTimeout, TimeUnit.SECONDS);

		builder.sslSocketFactory(SslUtil.getSSLSocketFactory(false), SslUtil.getX509TrustManager());
		builder.hostnameVerifier(new HostnameVerifier() {
			@Override
			public boolean verify(String hostname, SSLSession session) {
				return true;
			}
		});
		if (isProxy) {//设置代理
			builder.proxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(getHttpProxyHost(), getHttpProxyPort())));
		}
		Dispatcher dispatcher = new Dispatcher();
		dispatcher.setMaxRequests(DEFAULT_MAX_REQUESTS());
		dispatcher.setMaxRequestsPerHost(DEFAULT_MAX_REQUESTS_PER_HOST());
		builder.dispatcher(dispatcher);
		httpClient = builder.build();
		return httpClient;
	}

	/*** 获取HttpProxyHost的值
 * @return 返回字符串结果
 */
	public static String getHttpProxyHost() {
		return CoreContextUtil.getContextProperty("proxy.server.host");
	}
	
	/*** 获取HttpProxyPort的值
 * @return 返回整数结果
 */
	public static int getHttpProxyPort() {
		return Integer.valueOf(CoreContextUtil.getContextProperty("proxy.server.port.http"));
	}

	/*** 执行httpProxyEnable操作
 * @return 返回布尔值结果
 */
	public static boolean httpProxyEnable() {
		return "1".equals(CoreContextUtil.getContextProperty("proxy.enable.flag"));
	}

	private static int DEFAULT_CONNECT_TIMEOUT() {
		return CoreContextUtil.getCommonIntContextProperty("okHttp.connectTimeout", 3, "OkHttp连接超时（秒）");
	}

	private static int DEFAULT_READ_TIMEOUT() {
		return CoreContextUtil.getCommonIntContextProperty("okHttp.readTimeout", 180, "OkHttp读取超时（秒）");
	}

	private static int DEFAULT_MAX_REQUESTS() {
		return CoreContextUtil.getCommonIntContextProperty("okHttp.maxRequests", 128, "OkHttp最大请求数");
	}

	private static int DEFAULT_MAX_REQUESTS_PER_HOST() {
		return CoreContextUtil.getCommonIntContextProperty("okHttp.maxRequestsPerHost", 16, "OkHttp每个服务端的最大请求数");
	}

}
