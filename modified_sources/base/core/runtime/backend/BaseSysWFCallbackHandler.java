package com.deloitte.tms.base.core.runtime.backend;

import javax.annotation.Priority;

import com.deloitte.tms.core.session.ServiceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.baomidou.jobs.api.JobsResponse;
import com.baomidou.jobs.exception.JobsException;
import com.baomidou.jobs.handler.IJobsHandler;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.util.string.StringUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.runtime.backend.SysBackendTaskPredefinedTypes;
import net.ibizsys.runtime.backend.SysBackendTaskTypes;
import net.ibizsys.runtime.security.IUserContext;

@Component("WFCallbackDeamonJobHandler")
@Priority(100)
public class BaseSysWFCallbackHandler implements IJobsHandler {
	private static ILogger log = LoggerFactory.getLogger(BaseSysWFCallbackHandler.class);

	@Autowired
	IR8SystemGateway systemGateway;

	protected static ObjectMapper MAPPER = new ObjectMapper();

	Object result = null;
	String errorMsg = "";

	/*** 执行execute操作
 * @param tenantId 唯一标识符字符串
 * @param param 字符串参数
 * @return 返回JobsResponse类型的对象
 * @throws JobsException 当发生Jobs相关错误时抛出
 */
	@Override
	public JobsResponse execute(String tenantId, String param) throws JobsException {
		try {
			log.debug("tenantId=" + tenantId + ", param=" + param);

			String[] args = null;
			IUserContext iUserContext = this.createUserContext(args, tenantId);

//            Object result = null;
			if (!StringUtils.isEmpty(tenantId)) {
				ServiceHelper.runAsSystemSession(tenantId, null, new Runnable() {
					@Override
					public void run() {
						try {
							ServiceContext.setEntityOptimisticLockEnabled(false);
							String strSystemId = null;
							if (systemGateway.getSystemRuntime(ISystemRuntime.class, true) != null) {
								strSystemId = systemGateway.getSystemRuntime(ISystemRuntime.class, true)
										.getDeploySystemId();
							}
							result = systemGateway.invokeBackendTask(strSystemId, SysBackendTaskTypes.PREDEFINED,
									SysBackendTaskPredefinedTypes.WFCALLBACK, null, param, iUserContext, null);
						} catch (Throwable e) {
							log.error(e);
							errorMsg = "error:" + e.getMessage();
						}
					}
				});
			} else {
				ServiceHelper.runAsSystemSession(new Runnable() {

					@Override
					public void run() {
						ServiceContext.setEntityOptimisticLockEnabled(false);
						String strSystemId = null;
						if (systemGateway.getSystemRuntime(ISystemRuntime.class, true) != null) {
							strSystemId = systemGateway.getSystemRuntime(ISystemRuntime.class, true)
									.getDeploySystemId();
						}
						try {
							result = systemGateway.invokeBackendTask(strSystemId, SysBackendTaskTypes.PREDEFINED,
									SysBackendTaskPredefinedTypes.WFCALLBACK, null, param, iUserContext, null);
						} catch (Throwable e) {
							log.error(e);
							errorMsg = "error:" + e.getMessage();
						}
					}
				});

			}

			if (result != null) {
				return JobsResponse.ok().setMsg(MAPPER.writeValueAsString(result));
			} else if (!StringUtil.isEmpty(errorMsg)) {
				return JobsResponse.failed(errorMsg);
			}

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
	private IUserContext createUserContext(String[] args, String tenantId) throws Exception {
		AuthenticationUser authuserdetail = new AuthenticationUser();
		authuserdetail.setUserid("SYSTEM");
		authuserdetail.setUsername("SYSTEM");
		authuserdetail.setPersonid("SYSTEM");
		authuserdetail.setPersonname("SYSTEM");
		authuserdetail.setSuperuser(1);
		authuserdetail.setTenant(tenantId);
		return authuserdetail;
	}

}
