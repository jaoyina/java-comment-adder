package com.deloitte.tms.base.core.runtime.workflow;

import net.ibizsys.central.r8.security.AuthenticationUser;
import org.flowable.common.engine.api.identity.AuthenticationContext;
import org.flowable.common.engine.impl.identity.Authentication;

import java.security.Principal;

public class FlowUser implements Principal {


    /*** 获取Name的值
 * @return 返回字符串结果
 */
    public String getName() {
        return this.user.getUserid();
    }

    private AuthenticationUser user;

    private String token;

    private String system;

    private String org;

    private String dept;

    /*** 获取User的值
 * @return 返回AuthenticationUser类型的对象
 */
    public AuthenticationUser getUser() {
        return user;
    }

    /*** 设置User的值
 * @param user 用户对象
 */
    public void setUser(AuthenticationUser user) {
        this.user = user;
    }

    /*** 获取Token的值
 * @return 返回字符串结果
 */
    public String getToken() {
        return token;
    }

    /*** 获取Dept的值
 * @return 返回字符串结果
 */
    public String getDept() {
        return dept;
    }

    /*** 设置Dept的值
 * @param dept 字符串参数
 */
    public void setDept(String dept) {
        this.dept = dept;
    }

    /*** 设置Token的值
 * @param token 令牌
 */
    public void setToken(String token) {
        this.token = token;
    }

    /*** 获取System的值
 * @return 返回字符串结果
 */
    public String getSystem() {
        return system;
    }

    /*** 设置System的值
 * @param system 字符串参数
 */
    public void setSystem(String system) {
        this.system = system;
    }

    /*** 获取Org的值
 * @return 返回字符串结果
 */
    public String getOrg() {
        return org;
    }

    /*** 设置Org的值
 * @param org 字符串参数
 */
    public void setOrg(String org) {
        this.org = org;
    }

    /*** 获取CurUser的值
 * @return 返回FlowUser类型的对象
 */
    public static FlowUser getCurUser()
    {
        AuthenticationContext context = Authentication.getAuthenticationContext();
        if(context!=null&&context.getPrincipal()!=null&&context.getPrincipal() instanceof FlowUser)
            return (FlowUser)context.getPrincipal();
        else
        {
            FlowUser user = new FlowUser();
            user.setUser(AuthenticationUser.getAuthenticationUser());
            return user;
        }

    }
}
