package com.deloitte.tms.base.core.extensions.thd.sso.oauth2;

import com.alibaba.fastjson.JSON;
import com.deloitte.tms.base.core.extensions.sso.AbstractIdProvider;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeDto;
import com.deloitte.tms.base.core.extensions.sso.AuthCodeHandler;
import com.deloitte.tms.base.core.extensions.sso.AuthTokenVo;
import com.deloitte.tms.base.core.extensions.sso.annotation.EmailDomainName;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2AuthorizationServer;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointHandler;
import com.deloitte.tms.base.core.extensions.sso.oauth2.OAuth2TokenEndpointResp;
import com.deloitte.tms.base.core.util.Base64Util;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.util.file.JsonUtil;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.web.resttemplate.OkHttpRestTemplate;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.Objects;

@Component
@EmailDomainName({THDConstant.EMAIL_DOMAIN_NAME_QA,THDConstant.EMAIL_DOMAIN_NAME})
public class THDOAuth2TokenEndpointHandler extends OAuth2TokenEndpointHandler implements AuthCodeHandler {
    private static final ILogger LOG = LoggerFactory.getLogger(THDOAuth2TokenEndpointHandler.class.getName());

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
            Object sub = infoMap.get("unique_name");
            if (sub!=null) {
                userEmail = String.valueOf(sub);
            }
        }
        AuthTokenVo vo = new AuthTokenVo();
        vo.setUserEmail(userEmail);
        vo.getAttributes().put(OAUTH2_ACCESS_TOKEN_DTO, resp);
        return vo;
    }
}
