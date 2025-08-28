package com.deloitte.tms.base.core.util.sso;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthTokenUtil;
import net.ibizsys.central.r8.security.AuthenticationInfo;
import net.ibizsys.central.r8.security.AuthenticationUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SsoUtil {

    @Autowired
    private AuthTokenUtil authTokenUtil;
    @Autowired
    IR8SystemGatewayUAAUtils ir8SystemGatewayUAAUtils;

    /*** 执行doLogin操作
 * @param userName 名称
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
    public  String doLogin(String userName) throws Exception{
        AuthenticationUser authenticationUser = new AuthenticationUser();
        authenticationUser.setUsername(userName);
        return authTokenUtil.generateToken(authenticationUser);
    }

    /*** 执行getAuthInfoDoLogin操作
 * @param userName 名称
 * @return 返回AuthenticationInfo类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    public AuthenticationInfo getAuthInfoDoLogin(String userName) throws  Exception {
        String token = doLogin(userName);

        AuthenticationUser loadUserByUsername = ir8SystemGatewayUAAUtils.loadUserByUsername(userName);

        AuthenticationUser authenticationUser =new AuthenticationUser();
        authenticationUser.setUserid(loadUserByUsername.getUserid());
        authenticationUser.setUsername(loadUserByUsername.getUsername());
        authenticationUser.setPersonid(loadUserByUsername.getUserid());
        authenticationUser.setPersonname(loadUserByUsername.getUsername());
        authenticationUser.setLoginname(loadUserByUsername.getUsername());

        return new AuthenticationInfo(token, authenticationUser);
    }

    /*** 执行getDtoDoLogin操作
 * @param userName 名称
 * @return 返回SsoDto类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    public SsoDto getDtoDoLogin(String userName) throws Exception {

        SsoDto ssoDto = new SsoDto();
        ssoDto.setIbzuaaToken(doLogin(userName));

        AuthenticationUser loadUserByUsername = ir8SystemGatewayUAAUtils.loadUserByUsername(userName);

        AuthenticationUser authenticationUser =new AuthenticationUser();
        authenticationUser.setUserid(loadUserByUsername.getUserid());
        authenticationUser.setUsername(loadUserByUsername.getUsername());
        authenticationUser.setPersonid(loadUserByUsername.getUserid());
        authenticationUser.setPersonname(loadUserByUsername.getUsername());
        authenticationUser.setLoginname(loadUserByUsername.getUsername());
        ssoDto.setIbzuaaUser(authenticationUser);

        ssoDto.setLoginname(userName);
        ssoDto.setUsername(userName);
        return ssoDto;
    }

}
