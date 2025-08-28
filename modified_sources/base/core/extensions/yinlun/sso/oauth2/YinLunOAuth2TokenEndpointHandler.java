package com.deloitte.tms.base.core.extensions.yinlun.sso.oauth2;

import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.extensions.service.BaseUserServiceImplEx;
import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeDto;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeHandler;
import com.deloitte.tms.base.core.extensions.sso.AuthTokenVo;
import com.deloitte.tms.base.core.extensions.sso.annotation.EmailDomainName;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2AuthorizationServer;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointHandler;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointResp;
import com.deloitte.tms.base.core.extensions.yinlun.util.HttpClientUtil;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.repository.nosql.IRedisDao;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.util.SearchContextDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
@EmailDomainName({ YinLunConstant.EMAIL_DOMAIN_NAME })
public class YinLunOAuth2TokenEndpointHandler extends OAuth2TokenEndpointHandler implements AuthCodeHandler {

	private static final ILogger LOG = LoggerFactory.getLogger(YinLunOAuth2TokenEndpointHandler.class.getName());
	@Autowired
	private RestTemplate restTemplate;
	@Autowired
	private BaseUserServiceImplEx userService;
	@Autowired
	IRedisDao redisDao;

	protected OAuth2TokenEndpointResp handlerToken(OAuth2AuthorizationServer authorizationServer, String code) {

		MultiValueMap<String, Object> postParameters = new LinkedMultiValueMap<>();
		postParameters.add("grant_type", authorizationServer.getGrantType());
		postParameters.add("code", code);
		postParameters.add("client_id", authorizationServer.getClientId());
		postParameters.add("client_secret", authorizationServer.getClientSecret());
		postParameters.add("redirect_uri", authorizationServer.getRedirectUri());
		HttpHeaders headers = new HttpHeaders();
//        headers.add("Content-Type", "application/x-www-form-urlencoded");
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		HttpEntity<MultiValueMap<String, Object>> req = new HttpEntity<>(postParameters, headers);
		LOG.info(req.toString());

		OAuth2TokenEndpointResp resp = restTemplate.postForObject(authorizationServer.getTokenEndpoint(), req,
				OAuth2TokenEndpointResp.class);
		if (StringUtils.isNotEmpty(resp.getAccessToken())) {
			LOG.info(resp.toString());
			return resp;
		} else {
			LOG.error("error in token endpoint", resp.toString());
			String message = resp.getMessage();
			message = StringUtil.isNotEmpty(message) ? message : "获取授权token失败";
			throw new RuntimeException(message);
		}
	}

	/*** 执行getUserEmail操作
 * @param idProvider 参数
 * @param authCodeDto 数据传输对象
 * @param httpRequest 请求对象
 * @return 返回AuthTokenVo类型的对象
 */
	@Override
	public AuthTokenVo getUserEmail(AbstractIdProvider idProvider, AuthCodeDto authCodeDto,
			HttpServletRequest httpRequest) {
		AuthTokenVo vo = new AuthTokenVo();
		try {
			String ssoUrl = CoreContextUtil.getContextProperty("sso.auth.service.domain.name",
					"https://open.feishu.cn/open-apis/", "银轮sso服务地址");
			OAuth2AuthorizationServer authorizationServer = (OAuth2AuthorizationServer) idProvider;
			Map<String, String> headerMap = new HashMap<>();
			headerMap.put("Content-Type", "application/json; charset=utf-8");
			OAuth2TokenEndpointResp resp = this.handlerToken(authorizationServer, authCodeDto.getCode());
			String userId = this.getUserId(resp, ssoUrl);
			SearchContextDTO sc = new SearchContextDTO();
			sc.eq(IBaseUserService.FIELD_RESERVER1, userId);
			BaseUserDTO user = userService.selectOne(sc, true);
			if (Objects.isNull(user)) {
				throw new RuntimeException("未查询到用户相关信息!");
			}
			vo.setUserEmail(user.getBaseUserName());
			vo.getAttributes().put(OAUTH2_ACCESS_TOKEN_DTO, resp);
		} catch (Exception e) {
			LOG.info("单点登录失败" + e.getMessage());
		}
		return vo;
	}

	protected String getUserId(OAuth2TokenEndpointResp resp, String ssoAuthServerDomainName) throws Exception {
		String accessToken = resp.getAccessToken();
		String url = ssoAuthServerDomainName + "authen/v1/user_info";
		Map<String, String> headerMap = new HashMap<String, String>();
		headerMap.put("Authorization", "Bearer " + accessToken); // 使用 set 替换或设置 Authorization 头
		String responseEntity = HttpClientUtil.getJson(url, new HashMap<String, Object>(), headerMap);
		LOG.info(responseEntity);
		if (StringUtil.isEmptyByTrim(responseEntity)) {
			LOG.error("error in token to userInfo", responseEntity.toString());
			throw new RuntimeException(responseEntity.toString());
		}
		JSONObject object = JSONObject.parseObject(responseEntity);
		String code = object.getString("code");
		if ("0".equals(code)) {
			JSONObject dataJson = object.getJSONObject("data");
			if (StringUtil.isNotEmptyByTrim(dataJson.getString("open_id"))) {
				return dataJson.getString("open_id");
			}
		} else {
			throw new RuntimeException(object.getString("msg"));
		}
		return null;
	}
}
