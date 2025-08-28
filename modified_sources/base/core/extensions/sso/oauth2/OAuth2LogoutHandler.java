package com.deloitte.tms.base.core.extensions.sso.oauth2;

import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.LogoutHandler;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.session.ServiceSessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

import static com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointHandler.OAUTH2_ACCESS_TOKEN_DTO;

@Component
public class OAuth2LogoutHandler implements LogoutHandler {

    private static final ILogger LOG = LoggerFactory.getLogger(OAuth2LogoutHandler.class);

    @Autowired
    private RestTemplate restTemplate;

    /*** 执行doBeforeLogout操作
 * @param idProvider 参数
 */
    @Override
    public void doBeforeLogout(AbstractIdProvider idProvider) {
        OAuth2AuthorizationServer as = (OAuth2AuthorizationServer) idProvider;
        if(!Objects.equals(as.getDoBeforeLogout(), true)){
            return;
        }
        OAuth2TokenEndpointResp accessTokenDto = (OAuth2TokenEndpointResp) ServiceSessionManager.getSession().getAttribute(OAUTH2_ACCESS_TOKEN_DTO);
        LOG.info("accessTokenDto=", accessTokenDto);
        String deleteTokenUrl = as.getTokenDeleteUrl()+accessTokenDto.getAccessToken();
        LOG.info("deleteTokenUrl=", deleteTokenUrl);
        HttpEntity resp = restTemplate.getForEntity(deleteTokenUrl,OAuth2TokenEndpointResp.class);
        LOG.info("resp=", resp);
    }

    /*** 执行supports操作
 * @param idProvider 参数
 * @return 返回布尔值结果
 */
    @Override
    public boolean supports(AbstractIdProvider idProvider) {
        return idProvider instanceof OAuth2AuthorizationServer;
    }

}
