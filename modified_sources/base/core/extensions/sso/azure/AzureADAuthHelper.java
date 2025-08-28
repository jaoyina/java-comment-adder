package com.deloitte.tms.base.core.extensions.sso.azure;

import com.aliyuncs.utils.StringUtils;
import com.deloitte.tms.base.core.extensions.sso.*;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.microsoft.aad.msal4j.IAccount;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;

@Slf4j
@Component
public class AzureADAuthHelper implements AuthRedirectHelper, AuthCodeHandler {

    /*** 执行getUserEmail操作
 * @param idProvider 参数
 * @param authCodeDto 数据传输对象
 * @param httpRequest 请求对象
 * @return 返回AuthTokenVo类型的对象
 */
    @Override
    public AuthTokenVo getUserEmail(AbstractIdProvider idProvider, AuthCodeDto authCodeDto, HttpServletRequest httpRequest){
        AuthHelper authHelper = findHelper(idProvider);
        String currentUri = authHelper.getRedirectUriSignIn();
        String path = httpRequest.getServletPath();
        String queryStr = httpRequest.getQueryString();
        String fullUrl = currentUri + (queryStr != null ? "?" + queryStr : "");

        String strEmail = null;
        if (containsAuthenticationCode(httpRequest)) {
            // response should have authentication code, which will be used to acquire access token
            try {
                authHelper.processAuthenticationCodeRedirect(httpRequest, currentUri, fullUrl);
            } catch (Throwable e) {
                log.error(e.getMessage(), e);
                throw new TmsRuntimeException(e);
            }
            IAccount account = SessionManagementHelper.getAuthSessionObject(httpRequest).account();
            strEmail = account.username().toLowerCase();
        }
        AuthTokenVo vo =new AuthTokenVo();
        vo.setUserEmail(strEmail);
        return vo;
    }

    /*** 执行logoutUrl操作
 * @param idProvider 参数
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 */
    @Override
    public String logoutUrl(AbstractIdProvider idProvider, HttpServletRequest httpRequest){
        httpRequest.getSession().invalidate();

        String redirectUrl = ((AzureADIdProvider) idProvider).getPostLogoutRedirectUri();
        if(StringUtils.isEmpty(redirectUrl)){
            return endSessionEndpoint;
        }

        try {
            return endSessionEndpoint + "?post_logout_redirect_uri=" + URLEncoder.encode(redirectUrl, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException(e);
        }
    }

    /*** 执行authRedirectUrl操作
 * @param idProvider 参数
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 */
    @Override
    public String authRedirectUrl(AbstractIdProvider idProvider, HttpServletRequest httpRequest) {
//        HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder
//                .getRequestAttributes())
//                .getRequest();

        AuthHelper authHelper = findHelper(idProvider);

        String redirectUrl ;
        try{
            redirectUrl = authHelper.getAuthRedirectUrl(
                    httpRequest,
                    null,
                    authHelper.getRedirectUriSignIn());
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }
        return redirectUrl;
    }

    /*** 执行supports操作
 * @param idProvider 参数
 * @return 返回布尔值结果
 */
    @Override
    public boolean supports(AbstractIdProvider idProvider){
        return idProvider instanceof AzureADIdProvider;
    }

    private AuthHelper findHelper(AbstractIdProvider idProvider){
        AzureADIdProvider adIdProvider = (AzureADIdProvider) idProvider;

        AuthHelper authHelper = new AuthHelper();
        authHelper.init(adIdProvider);
        return authHelper;
    }

    private boolean containsAuthenticationCode(HttpServletRequest httpRequest) {
        Map<String, String[]> httpParameters = httpRequest.getParameterMap();

        boolean isPostRequest = httpRequest.getMethod().equalsIgnoreCase("POST");
        boolean containsErrorData = httpParameters.containsKey("error");
        boolean containIdToken = httpParameters.containsKey("id_token");
        boolean containsCode = httpParameters.containsKey("code");

        return isPostRequest && containsErrorData || containsCode || containIdToken;
    }

    private final static String endSessionEndpoint = "https://login.microsoftonline.com/common/oauth2/v2.0/logout";

}
