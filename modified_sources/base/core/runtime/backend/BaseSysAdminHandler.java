//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package com.deloitte.tms.base.core.runtime.backend;

import com.baomidou.jobs.api.JobsResponse;
import com.baomidou.jobs.exception.JobsException;
import com.baomidou.jobs.handler.IJobsHandler;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.runtime.backend.SysBackendTaskPredefinedTypes;
import net.ibizsys.runtime.backend.SysBackendTaskTypes;
import net.ibizsys.runtime.security.IUserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Priority;

@Component("SysAdminDeamonJobHandler")
@Priority(100)
public class BaseSysAdminHandler implements IJobsHandler {

    @Autowired
    IR8SystemGateway systemGateway;

    public BaseSysAdminHandler() {
    }

    /*** 执行execute操作
 * @param tenantId 唯一标识符字符串
 * @param param 字符串参数
 * @return 返回JobsResponse类型的对象
 * @throws JobsException 当发生Jobs相关错误时抛出
 */
    public JobsResponse execute(String tenantId, String param) throws JobsException {
        try {
            String[] args = null;
            IUserContext iUserContext = this.createUserContext(args);
            String strSystemId = null;
            if (systemGateway.getSystemRuntime(ISystemRuntime.class, true) != null) {
                strSystemId = systemGateway.getSystemRuntime(ISystemRuntime.class, true).getDeploySystemId();
            }
            Object obj = this.systemGateway.invokeBackendTask(strSystemId,
                    SysBackendTaskTypes.PREDEFINED,
                    SysBackendTaskPredefinedTypes.SYSADMIN,
                    null,
                    param,
                    iUserContext,
                    null);
            return JobsResponse.ok();
        } catch (Throwable throwable) {
//            throw new SystemRuntimeException(null, "", throwable);
            return JobsResponse.failed(throwable.getMessage());
        }
    }

    protected IUserContext getUserContext() {
        return AuthenticationUser.getAuthenticationUser();
    }

    private IUserContext createUserContext(String[] args) throws Exception {
        AuthenticationUser authuserdetail = new AuthenticationUser();
        authuserdetail.setUserid("SYSTEM");
        authuserdetail.setUsername("SYSTEM");
        authuserdetail.setPersonid("SYSTEM");
        authuserdetail.setPersonname("SYSTEM");
        authuserdetail.setSuperuser(1);
//        authuserdetail.setSrfdcid(args[0]);
//        authuserdetail.setSrfsystemid(args[1]);
//        authuserdetail.setSrfdcsystemid(args[2]);
        return authuserdetail;
    }
}
