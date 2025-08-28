package com.deloitte.tms.base.core.extensions.sso.oauth2;

import com.deloitte.tms.core.util.string.StringUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OAuth2TokenEndpointResp {
    private Integer code;
    private Boolean success;
    private String message;
    private String traceId;
    private String host;
    private String timestamp;
    private String data;

    private String error;
    private String error_description;

    @JsonProperty("access_token")
    private String accessToken;
    @JsonProperty("token_type")
    private String tokenType;
    @JsonProperty("refresh_token")
    private String refreshToken;
    @JsonProperty("expires_in")
    private String expiresIn;
    private String scope;

    private String phone;
    private String fullName;
    private String userId;
    private String email;

    /*** 获取Success的值
 * @return 返回布尔值结果
 */
    public Boolean getSuccess() {
        if (success!=null) {
            return success;
        }
        success = StringUtil.isNotEmpty(accessToken);
        return success;
    }
}
