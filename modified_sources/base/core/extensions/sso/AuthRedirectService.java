package com.deloitte.tms.base.core.extensions.sso;

import com.aliyuncs.utils.StringUtils;
import com.deloitte.tms.base.core.extensions.sso.annotation.EmailDomainName;
import com.deloitte.tms.base.core.util.sso.SsoUtil;
import com.deloitte.tms.core.constants.CoreBaseConstants;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.session.ServiceSession;
import com.deloitte.tms.core.session.ServiceSessionManager;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.security.AuthenticationInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

import static com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointHandler.OAUTH2_ACCESS_TOKEN_DTO;

@Slf4j
@Service
public class AuthRedirectService implements SsoAuthServcie {

    @Autowired
    ObjectMapper mapper;

    @Autowired
    SsoUtil ssoUtil;

    @Autowired
    List<AuthRedirectHelper> redirectHelpers;

    @Autowired
    List<AuthCodeHandler> authCodeHandlers;

    @Autowired
    List<LogoutHandler> logoutHandlers;

    /*** 执行samlRedirect操作
 * @param tenantInfo 信息
 * @param authCodeDto 数据传输对象
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
    public String samlRedirect(String tenantInfo, AuthCodeDto authCodeDto, HttpServletRequest httpRequest) throws Exception {
        String redirectUrl = CoreContextUtil.getContextProperty("SAML2SSOURL");
        if(!redirectUrl.endsWith("/")){
            redirectUrl+="/";
        }
        StringBuffer queryStr = new StringBuffer();
        httpRequest.getParameterMap().forEach((k, values)->{
            if(queryStr.length()>0){
                queryStr.append("&");
            }
            String valueString = Arrays.stream(values).collect(Collectors.joining(","));
            try {
                valueString = URLEncoder.encode(valueString, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
            queryStr.append(k).append("=").append(valueString);
        });
        redirectUrl = redirectUrl +tenantInfo+"?"+queryStr;
        return redirectUrl;
    }

    /*** 执行loginSaml操作
 * @param tenantInfo 信息
 * @param authCodeDto 数据传输对象
 * @param httpRequest 请求对象
 * @return 返回AuthenticationInfo类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    public AuthenticationInfo loginSaml(String tenantInfo, AuthCodeDto authCodeDto, HttpServletRequest httpRequest) throws Exception {
        List<String> tenantInfoList = StringUtil.toListBySplit(tenantInfo, ",");
        AbstractIdProvider idProvider = findIdProvider(tenantInfoList.get(0));
        AuthTokenVo vo = chooseHandler(idProvider, authCodeHandlers).getUserEmail(idProvider, authCodeDto, httpRequest);
        String userEmail = vo.getUserEmail();
        AuthenticationInfo authenticationInfo = ssoUtil.getAuthInfoDoLogin(userEmail);
        return authenticationInfo;
    }

    /*** 执行loginByCode操作
 * @param tenantInfo 信息
 * @param authCodeDto 数据传输对象
 * @param httpRequest 请求对象
 * @return 返回AuthenticationInfo类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    public AuthenticationInfo loginByCode(String tenantInfo, AuthCodeDto authCodeDto, HttpServletRequest httpRequest) throws Exception {
        AbstractIdProvider idProvider = findIdProvider(tenantInfo);
        AuthTokenVo vo = chooseHandler(idProvider, authCodeHandlers).getUserEmail(idProvider, authCodeDto, httpRequest);
        String userEmail = vo.getUserEmail();
        AuthenticationInfo authenticationInfo = ssoUtil.getAuthInfoDoLogin(userEmail);
        ServiceSession session = ServiceSessionManager.getSession();
        log.info("session.serviceToken={}", session.getServiceToken());
        session.setAttribute(LOGIN_BY_SSO_ID_PROVIDER, idProvider);
        session.setAttribute(OAUTH2_ACCESS_TOKEN_DTO, vo.getAttributes().get(OAUTH2_ACCESS_TOKEN_DTO));
        log.info("session.getmap={}", session.getSessionAttributeMap());
        return authenticationInfo;
    }

    /*** 执行doBeforeLogout操作
 * @param idProvider 参数
 */
    @Override
    public void doBeforeLogout(AbstractIdProvider idProvider) {
        LogoutHandler logoutHandler = chooseHandler(idProvider, logoutHandlers);
        log.info("logoutHandler chosen is ", logoutHandler);
        if (logoutHandler == null) {
            return;
        }
        logoutHandler.doBeforeLogout(idProvider);
    }

    /*** 执行logoutRedirect操作
 * @param tenantInfo 信息
 * @param httpRequest 请求对象
 * @return 返回RedirectDto类型的对象
 */
    public RedirectDto logoutRedirect(String tenantInfo, HttpServletRequest httpRequest) {
        if (StringUtils.isEmpty(tenantInfo)) {
            tenantInfo = ServiceContext.getTenantCode();
            log.info("tenantCode={}", tenantInfo);
        }
        AbstractIdProvider idProvider = findIdProvider(tenantInfo);
        String logoutUrl = chooseHandler(idProvider, redirectHelpers).logoutUrl(idProvider, httpRequest);
        RedirectDto redirectDto = new RedirectDto();
        redirectDto.setRedirectUrl(logoutUrl);
        return redirectDto;
    }

    /*** 执行getAuthRedirect操作
 * @param emailDomainName 名称
 * @param httpRequest 请求对象
 * @return 返回RedirectDto类型的对象
 */
    public RedirectDto getAuthRedirect(String emailDomainName, HttpServletRequest httpRequest) {
        String key = SSO_IDP_EMAIL_DOMAIN_NAME + emailDomainName;
        String idpStr = CoreContextUtil.getCommonContextProperty(key);
        if (idpStr == null) {
            throw new BusinessException(emailDomainName + "该邮箱域名暂不支持单点登录");
        }
        AbstractIdProvider idProvider;
        try {
            idProvider = mapper.readValue(idpStr, AbstractIdProvider.class);
        } catch (JsonProcessingException e) {
            throw new BusinessException(e);
        }

        String redirectUrl = chooseHandler(idProvider, redirectHelpers).authRedirectUrl(idProvider, httpRequest);
        RedirectDto redirectDto = new RedirectDto();
        redirectDto.setRedirectUrl(redirectUrl);
        return redirectDto;
    }

    AbstractIdProvider findIdProvider(String tenantInfo) {
        String key = SSO_IDP_TENANT_CODE + tenantInfo;
        String idpStr = CoreContextUtil.getCommonContextProperty(key);
        if (idpStr == null) {
            throw new BusinessException(tenantInfo + "该租户暂不支持单点登录");
        }
        AbstractIdProvider idProvider;
        try {
            idProvider = mapper.readValue(idpStr, AbstractIdProvider.class);
        } catch (JsonProcessingException e) {
            throw new BusinessException(e);
        }
        return idProvider;
    }

    <T extends IdProviderHandler> T chooseHandler(AbstractIdProvider idProvider, List<T> handlers) {
        List<T> supportsHandlerList = new ArrayList<>();
        List<T> emailDomainSupportsHandlerList = new ArrayList<>();
        String emailDomainName = idProvider.getEmailDomainName();
        emailDomainName = StringUtil.isNotEmpty(emailDomainName)?emailDomainName:"";
        for (T handler : handlers) {
            if (!handler.supports(idProvider)) {
                continue;
            }
            Set<String> emailDomainNameSet = this.getEmailDomainNames(handler.getClass());
            if (CollectionUtil.isNullOrEmpty(emailDomainNameSet)) {
                continue;
            }
            if (emailDomainNameSet.size()==1 && emailDomainNameSet.contains(CoreBaseConstants.ALL_STAR)) {
                supportsHandlerList.add(handler);
                continue;
            }
            if (emailDomainNameSet.contains(emailDomainName.toLowerCase())) {
                emailDomainSupportsHandlerList.add(handler);
                continue;
            }
        }

        T chosenHandler = null;
        if (CollectionUtil.isNotEmpty(emailDomainSupportsHandlerList)) {
            chosenHandler = emailDomainSupportsHandlerList.get(0);
            log.debug("成功匹配租户服务实现: " + chosenHandler.getClass().getCanonicalName());
        }
        if (chosenHandler==null && CollectionUtil.isNotEmpty(supportsHandlerList)) {
            chosenHandler = supportsHandlerList.get(0);
            log.debug("成功匹配主服务实现: " + chosenHandler.getClass().getCanonicalName());
        }
        if (chosenHandler == null) {
            throw new BusinessException("no handler for " + idProvider.getClass());
        }
        return chosenHandler;
    }

    protected Set<String> getEmailDomainNames(Class<?> clazz){
        EmailDomainName emailDomainNameAnnotation = clazz.getAnnotation(EmailDomainName.class);
        Set<String> emailDomainNameSet = new TreeSet<>();
        if (emailDomainNameAnnotation!=null) {
            String[] emailDomainNames = emailDomainNameAnnotation.value();
            if (emailDomainNames == null || emailDomainNames.length == 0) {
                throw new RuntimeException("@EmailDomainName value不允许为空");
            }
            for (String domainName : emailDomainNames) {
                emailDomainNameSet.add(domainName.toLowerCase());
            }
            if (emailDomainNameSet.contains(CoreBaseConstants.ALL_STAR)) {
                throw new RuntimeException("@EmailDomainName value不允许为" + CoreBaseConstants.ALL_STAR);
            }
        } else {
            emailDomainNameSet.add(CoreBaseConstants.ALL_STAR);
        }
        return emailDomainNameSet;
    }

    private static String SSO_IDP_EMAIL_DOMAIN_NAME = "sso.idp.email.domain.name.";
    private static String SSO_IDP_TENANT_CODE = "sso.idp.tenant.code.";
    
}
