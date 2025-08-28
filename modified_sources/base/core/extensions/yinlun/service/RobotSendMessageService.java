package com.deloitte.tms.base.core.extensions.yinlun.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.extensions.service.BaseUserServiceImplEx;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2AuthorizationServer;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.base.inner.webservie.HandleInnerRequestAbstractImpl;
import com.deloitte.tms.base.inner.webservie.InnerWebServiceRequest;
import com.deloitte.tms.base.srv.util.HttpClientUtil;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.context.LocalContext;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.util.SearchContextDTO;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Primary
@Service("RobotSendMessageService")
public class RobotSendMessageService extends HandleInnerRequestAbstractImpl<String> {
	private static final ILogger log = LoggerFactory.getLogger(RobotSendMessageService.class);
	@Autowired
	private BaseUserServiceImplEx userService;
	/*** 处理相关业务逻辑
 * @param request 请求对象
 * @return 返回ServiceResponse<String>类型的对象
 */
	@Override
	public ServiceResponse<String> handleRequestImpl(InnerWebServiceRequest request) {
		try {
			ServiceResponse<String> response = new ServiceResponse<String>();
			log.info("机器人接口接收到请求...");
			YinLunUserOpenIdInitService service = ServiceFactory.getService(YinLunUserOpenIdInitService.class);
			LocalContext.setAutoInjectHttpHeaderEnabled(false);
			String ssoUrl = CoreContextUtil.getContextProperty("sso.auth.service.domain.name",
					"https://open.feishu.cn/open-apis/", "银轮sso服务地址");
			String ssoIdpInfo = CoreContextUtil.getContextProperty("sso.idp.tenant.code.YINLUN", null);
			OAuth2AuthorizationServer authorizationServer = JSONObject.parseObject(ssoIdpInfo,
					OAuth2AuthorizationServer.class);
			Map<String, String> headerMap = new HashMap<>();
			headerMap.put("Content-Type", "application/json; charset=utf-8");
			String tenant_access_token = service.tenantAccessToken(authorizationServer,ssoUrl, headerMap);
			headerMap.put("Authorization", "Bearer " + tenant_access_token); // 使用 set 替换或设置 Authorization 头
			this.sendMessageToFeiShu(ssoUrl, headerMap, request);
			log.info("机器人接口请求处理完成...");
			return response;
		} catch (TmsRuntimeException e) {
			throw e;
		} catch (Exception ex) {
			log.error(ex);
			throw new TmsRuntimeException(ex);
		}
	}

	protected String sendMessageToFeiShu(String ssoUrl, Map<String, String> headerMap,
			InnerWebServiceRequest request) throws Exception {
		String body = request.getMsgBody();
		JSONObject json = JSONObject.parseObject(body);
		String userid = json.getString("userid");
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(IBaseUserService.FIELD_BASEUSERID, userid);
		BaseUserDTO baseUser = userService.selectOne(sc, true);
		String openid = baseUser.getReserver1();
		String contentHtml = json.getString("contentHtml");
		Document doc = Jsoup.parse(contentHtml);
		Element alink = doc.selectFirst("a");
		String href = alink.attr("href"); // 获取href属性
		String text = alink.text(); // 获取链接的文本内容
		JSONObject contentJson = new JSONObject();
		JSONObject zh_cn = new JSONObject();
		JSONArray contentAllArray = new JSONArray();
		JSONArray contentArray = new JSONArray();
		JSONObject contentInfo = new JSONObject();
		contentInfo.put("tag", "a");
		contentInfo.put("href", href);
		contentInfo.put("text", text);
		contentInfo.put("style", "[\"bold\", \"italic\"]");
		contentArray.add(contentInfo);
		contentAllArray.addAll(contentArray);
		zh_cn.put("content", contentAllArray);
		contentJson.put("zh_cn", zh_cn);
		String url = ssoUrl + "im/v1/messages?receive_id_type=open_id";
		JSONObject postParameter = new JSONObject();
		postParameter.put("receive_id", openid);
		postParameter.put("msg_type", "post");
		postParameter.put("content", contentJson.toJSONString());
		postParameter.put("uuid", UuidGenerator.getUUID());
		String resp = HttpClientUtil.postWithHeaderAndBody(url, headerMap, postParameter.toJSONString());
		if (StringUtil.isNotEmpty(resp)) {

		} else {
			log.error("error in token endpoint", resp.toString());
			throw new RuntimeException("获取应用token失败");
		}
		return resp;
	}
}
