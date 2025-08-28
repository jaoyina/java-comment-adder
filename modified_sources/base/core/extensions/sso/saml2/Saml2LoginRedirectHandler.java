package com.deloitte.tms.base.core.extensions.sso.saml2;

import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthRedirectHelper;
import com.deloitte.tms.base.core.extensions.sso.saml2.exception.Error;
import com.deloitte.tms.base.core.extensions.sso.saml2.exception.SettingsException;
import com.deloitte.tms.base.core.extensions.sso.saml2.exception.XMLEntityException;
import com.deloitte.tms.base.core.extensions.sso.saml2.settings.SettingsBuilder;
import com.deloitte.tms.base.core.extensions.sso.saml2.toolkit.Auth;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@Slf4j
@Component
public class Saml2LoginRedirectHandler implements AuthRedirectHelper {
    /*** 执行authRedirectUrl操作
 * @param idProvider 参数
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 */
    @Override
    public String authRedirectUrl(AbstractIdProvider idProvider, HttpServletRequest httpRequest) {
        SamlIdProvider samlIdProvider = (SamlIdProvider) idProvider;
        String redirectUrl = null;
        try {
            Auth auth = new Auth(new SettingsBuilder().fromConfig(samlIdProvider.getOneloginConfigKeyPrefix()).build(), null, null);
            String returnTo = CoreContextUtil.getContextProperty("SAML2GATEWAYBASEURL", "");
            redirectUrl = auth.login(returnTo, false, false, false, true);

        } catch (IOException | SettingsException e) {
            log.error(e.getMessage(), e);
            throw new TmsRuntimeException(e);
        }
        return redirectUrl;
    }

    /*** 执行logoutUrl操作
 * @param idProvider 参数
 * @param httpRequest 请求对象
 * @return 返回字符串结果
 */
    @Override
    public String logoutUrl(AbstractIdProvider idProvider, HttpServletRequest httpRequest) {
        SamlIdProvider samlIdProvider = (SamlIdProvider) idProvider;
        String logoutUrl = null;
        try {
            Auth auth = new Auth(new SettingsBuilder().fromConfig(samlIdProvider.getOneloginConfigKeyPrefix()).build(), null, null);
            String returnTo = CoreContextUtil.getContextProperty("SAML2GATEWAYBASEURL", "");
            logoutUrl = auth.logout(returnTo, null, null, true, null);

        } catch (IOException | SettingsException | XMLEntityException e) {
            log.error(e.getMessage(), e);
            throw new TmsRuntimeException(e);
        }
        return logoutUrl;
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
