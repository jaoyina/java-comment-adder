package com.deloitte.tms.base.core.extensions.sso.saml2;

import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeDto;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeHandler;
import com.deloitte.tms.base.core.extensions.sso.AuthTokenVo;
import com.deloitte.tms.base.core.extensions.sso.saml2.settings.SettingsBuilder;
import com.deloitte.tms.base.core.extensions.sso.saml2.toolkit.Auth;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class SamlResponseAuthHander implements AuthCodeHandler {
    /*** 执行getUserEmail操作
 * @param idProvider 参数
 * @param authCodeDto 数据传输对象
 * @param httpRequest 请求对象
 * @return 返回AuthTokenVo类型的对象
 */
    @Override
    public AuthTokenVo getUserEmail(AbstractIdProvider idProvider, AuthCodeDto authCodeDto, HttpServletRequest httpRequest) {
        SamlIdProvider samlIdProvider = (SamlIdProvider) idProvider;
        AuthTokenVo res = new AuthTokenVo();
        try {
            Auth auth = new Auth(new SettingsBuilder().fromConfig(samlIdProvider.getOneloginConfigKeyPrefix()).build(), httpRequest, null);
            log.info("sso/saml.do SAML2SSO START - processResponse ");
            auth.processResponse();
            if (log.isDebugEnabled()) log.debug("sso/saml.do auth:" + auth);
            if (auth.isAuthenticated() && auth.getErrors().isEmpty()) {

                String userName = auth.getNameId();
                log.info("sso/saml.do SAML2SSO userName is ===>" + userName);
                res.setUserEmail(userName);
//                log.info("sso/saml.do SAML2SSO successUrl is ===>" + successUrl);
            } else {
                String errorMsg = "Your SSO account is UNAUTHORIZED, please contact the admin of AD ";
                log.error("sso/saml.do SAML2SSO request is UNAUTHORIZED ");
//                redirectUrl = redirectUrl + "&error=" + URLEncoder.encode(errorMsg, DEFAULT_ENCODE);
//                attributesModelMap.addAttribute("error", errorMsg);
//                redirectView.setUrl(redirectUrl);
            }
        } catch (Exception e1) {
            log.error(ExceptionHandleHelper.stackTrace(e1));
            String errorMsg = "SAML2SSO exception occur:" + e1.getMessage();
            log.error("sso/saml.do " + errorMsg, e1);
//            redirectUrl = redirectUrl + "&error=" + URLEncoder.encode(errorMsg, DEFAULT_ENCODE);
//            attributesModelMap.addAttribute("error", errorMsg);
//            redirectView.setUrl(redirectUrl);
        }

        return res;
    }

    /*** 执行supports操作
 * @param idProvider 参数
 * @return 返回布尔值结果
 */
    @Override
    public boolean supports(AbstractIdProvider idProvider) {
        return idProvider instanceof SamlIdProvider;
    }
}
