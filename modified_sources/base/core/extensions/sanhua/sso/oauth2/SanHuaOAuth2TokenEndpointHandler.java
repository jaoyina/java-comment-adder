package com.deloitte.tms.base.core.extensions.sanhua.sso.oauth2;

import com.alibaba.fastjson.JSON;
import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeDto;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeHandler;
import com.deloitte.tms.base.core.extensions.sso.AuthTokenVo;
import com.deloitte.tms.base.core.extensions.sso.annotation.EmailDomainName;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2AuthorizationServer;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointHandler;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointResp;
import com.deloitte.tms.base.core.extensions.thd.sso.oauth2.THDOAuth2TokenEndpointHandler;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@EmailDomainName({SanHuaConstant.EMAIL_DOMAIN_NAME})
public class SanHuaOAuth2TokenEndpointHandler extends OAuth2TokenEndpointHandler implements AuthCodeHandler {

    private static final ILogger LOG = LoggerFactory.getLogger(SanHuaOAuth2TokenEndpointHandler.class.getName());

    @Autowired
    private RestTemplate restTemplate;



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

        OAuth2TokenEndpointResp resp = restTemplate.postForObject(authorizationServer.getTokenEndpoint(), req, OAuth2TokenEndpointResp.class);
        if (StringUtils.isNotEmpty(resp.getAccessToken())) {
            LOG.info(resp.toString());
            return resp;
        } else {
            LOG.error("error in token endpoint", resp.toString());
            String message = resp.getMessage();
            message = StringUtil.isNotEmpty(message)?message:"获取授权token失败";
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
    public AuthTokenVo getUserEmail(AbstractIdProvider idProvider, AuthCodeDto authCodeDto, HttpServletRequest httpRequest) {
        OAuth2AuthorizationServer authorizationServer = (OAuth2AuthorizationServer) idProvider;
        OAuth2TokenEndpointResp resp = this.handlerToken(authorizationServer, authCodeDto.getCode());
        String accessToken = resp.getAccessToken();
        String ssoAuthServerDomainName = CoreContextUtil.getContextProperty("sso.auth.service.domain.name","http://iamtest.sanhuagroup.com:7080/esc-sso/oauth2.0", "三花sso服务地址");
        String url = ssoAuthServerDomainName +"/profile?access_token="+accessToken;
        ResponseEntity<SanHuaSsoOauthUserResp> responseEntity = restTemplate.getForEntity(url, SanHuaSsoOauthUserResp.class);
        LOG.info(responseEntity);
		if (responseEntity.getStatusCodeValue() != 200 || StringUtils.isEmpty(responseEntity.getBody().getId())
				|| Objects.isNull(responseEntity.getBody().getAttributes())) {
            LOG.error("error in token to userInfo", responseEntity.toString());
            throw new RuntimeException(responseEntity.toString());
        }

        AuthTokenVo vo = new AuthTokenVo();
        SanHuaSsoOauthUserInfoResp attributes = responseEntity.getBody().getAttributes();
        if(!Objects.isNull(attributes)) {
        	vo.setUserEmail(attributes.getAccount_no());
        }
        vo.getAttributes().put(OAUTH2_ACCESS_TOKEN_DTO, resp);
        return vo;
    }
}
