package com.deloitte.tms.base.core.extensions.sso.oauth2;

import com.alibaba.fastjson.JSON;
import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeDto;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeHandler;
import com.deloitte.tms.base.core.extensions.sso.AuthTokenVo;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class OAuth2TokenEndpointHandler implements AuthCodeHandler {

    private static final ILogger LOG = LoggerFactory.getLogger(OAuth2TokenEndpointHandler.class.getName());

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RestTemplateBuilder restTemplateBuilder;
    
    public static final String OAUTH2_ACCESS_TOKEN_DTO = "OAUTH2_ACCESS_TOKEN_DTO";

    protected OAuth2TokenEndpointResp handlerToken(OAuth2AuthorizationServer authorizationServer, String code) {

        MultiValueMap<String, Object> postParameters = new LinkedMultiValueMap<>();
        postParameters.add("grant_type", authorizationServer.getGrantType());
        postParameters.add("code", code);
        postParameters.add("client_id", authorizationServer.getClientId());
        postParameters.add("client_secret", authorizationServer.getClientSecret());
        postParameters.add("redirect_uri", authorizationServer.getRedirectUri());
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/x-www-form-urlencoded");
        HttpEntity<MultiValueMap<String, Object>> req = new HttpEntity<>(postParameters, headers);
        LOG.info(req.toString());

        OAuth2TokenEndpointResp resp = restTemplate.postForObject(authorizationServer.getTokenEndpoint(), req, OAuth2TokenEndpointResp.class);
        if (Objects.equals(true, Objects.requireNonNull(resp).getSuccess())) {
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
        OAuth2TokenEndpointResp resp = handlerToken(authorizationServer, authCodeDto.getCode());
        String userId = resp.getUserId();
        String email = resp.getEmail();
        String userEmail = null;
        if (StringUtil.isNotEmpty(userId) && StringUtil.isNotEmpty(email)) {
            userEmail = userId + email;
        } else {
            Map<String, Object> infoMap = this.parseLoginInfoFromToken(resp.getAccessToken());
            String loginInfo = JSON.toJSONString(infoMap);
            LOG.info(">>> accessToken get login info:"+loginInfo+" >>>");
            Object sub = infoMap.get("sub");
            if (sub!=null) {
                userEmail = String.valueOf(sub);
            }
        }
        AuthTokenVo vo = new AuthTokenVo();
        vo.setUserEmail(userEmail);
        vo.getAttributes().put(OAUTH2_ACCESS_TOKEN_DTO, resp);
        return vo;
    }

    /*** 执行supports操作
 * @param idProvider 参数
 * @return 返回布尔值结果
 */
    @Override
    public boolean supports(AbstractIdProvider idProvider) {
        return idProvider instanceof OAuth2AuthorizationServer;
    }

    /*** 执行parseLoginInfoFromToken操作
 * @param token 令牌
 * @return 返回Map<String,Object>类型的映射
 */
    public Map<String,Object> parseLoginInfoFromToken(String token){
        Map<String, Object> loginMap=new HashMap<>();
        if (StringUtils.isBlank(token)) {
            return loginMap;
        }
        try {
            final SignedJWT idTokenJWT = SignedJWT.parse(token);
            final JWTClaimsSet jcs = idTokenJWT.getJWTClaimsSet();
            loginMap = jcs.getClaims();
        } catch (ParseException e) {
            LOG.error(e.getMessage(),e);
        }
        return loginMap;
    }
}
