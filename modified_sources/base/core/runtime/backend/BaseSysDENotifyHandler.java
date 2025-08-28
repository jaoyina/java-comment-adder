package com.deloitte.tms.base.core.runtime.backend;

import com.baomidou.jobs.api.JobsResponse;
import com.baomidou.jobs.exception.JobsException;
import com.baomidou.jobs.handler.IJobsHandler;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.runtime.backend.SysBackendTaskPredefinedTypes;
import net.ibizsys.runtime.backend.SysBackendTaskTypes;
import net.ibizsys.runtime.security.IUserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("DENotifyDeamonJobHandler")
public class BaseSysDENotifyHandler implements IJobsHandler {

    @Autowired
    IR8SystemGateway systemGateway;

    /*** 执行execute操作
 * @param tenantId 唯一标识符字符串
 * @param param 字符串参数
 * @return 返回JobsResponse类型的对象
 * @throws JobsException 当发生Jobs相关错误时抛出
 */
    @Override
    public JobsResponse execute(String tenantId, String param) throws JobsException {
        try {
            String[] args = null;
            IUserContext iUserContext = this.createUserContext(args);
            String strSystemId = null;
            if (systemGateway.getSystemRuntime(ISystemRuntime.class, true) != null) {
                strSystemId = systemGateway.getSystemRuntime(ISystemRuntime.class, true).getDeploySystemId();
            }
            systemGateway.invokeBackendTask(strSystemId,
                    SysBackendTaskTypes.PREDEFINED,
                    SysBackendTaskPredefinedTypes.DENOTIFY,
                    null,
                    param, iUserContext,
                    null);
            return JobsResponse.ok();
        } catch (Throwable throwable) {
//            throw new SystemRuntimeException(null, "", throwable);
            return JobsResponse.failed(throwable.getMessage());
        }
    }

    /**
     * 构造系统用户上下文
     *
     * @return
     */
    protected IUserContext getUserContext() {
        return AuthenticationUser.getAuthenticationUser();
    }

    /**
     * @param args
     * @throws Exception
     */
    private IUserContext createUserContext(String[] args) throws Exception {
        AuthenticationUser authuserdetail = new AuthenticationUser();
        authuserdetail.setUserid("SYSTEM");
        authuserdetail.setUsername("SYSTEM");
        authuserdetail.setPersonid("SYSTEM");
        authuserdetail.setPersonname("SYSTEM");
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(authuserdetail, null, authuserdetail.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return authuserdetail;
    }

}
