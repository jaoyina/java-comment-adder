package com.deloitte.tms.base.core.extensions.sso.oauth2;

import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthRedirectHelper;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.xml.bind.Element;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

@Component
public class OAuth2AuthorizationEndpointHelper implements AuthRedirectHelper {


    /*** 执行authRedirectUrl操作
 * @param idProvider 参数
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 */
    @Override
    public String authRedirectUrl(AbstractIdProvider idProvider, HttpServletRequest httpRequest) {
        OAuth2AuthorizationServer authServer = (OAuth2AuthorizationServer) idProvider;
        String redirectUri;
        try {
            redirectUri = URLEncoder.encode(authServer.getRedirectUri(), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        Map<String, String> dynamicParamsMap = authServer.getAuthorizationEndpointDynamicParams();
        if (CollectionUtil.isNullOrEmpty(dynamicParamsMap)) {
            String redirectUrl = String.format(authServer.getAuthorizationEndpoint() +"?response_type=code&client_id=%s&redirect_uri=%s",
                    authServer.getClientId(), redirectUri);
            return redirectUrl;
        } else{
            Set<String> paramKeySet = dynamicParamsMap.keySet();
            StringJoiner urlParamJoiner=new StringJoiner("&");
            for (String paramKey : paramKeySet) {
                String paramValue = dynamicParamsMap.get(paramKey);
                if (StringUtil.isNotEmpty(paramValue)) {
                    String param = paramKey + "=" + paramValue;
                    urlParamJoiner.add(param);
                }
            }
            String urlParams = urlParamJoiner.toString();
            String redirectUrl = String.format(authServer.getAuthorizationEndpoint() +"?%s",urlParams);
            return redirectUrl;
        }
    }

    /*** 执行logoutUrl操作
 * @param idProvider 参数
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 */
    @Override
    public String logoutUrl(AbstractIdProvider idProvider, HttpServletRequest httpRequest) {
        return null;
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
