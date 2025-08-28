package com.deloitte.tms.base.core.runtime;

import com.deloitte.tms.base.core.runtime.workflow.wfrole.*;
import net.ibizsys.central.backend.ISysBackendTaskRuntime;
import net.ibizsys.central.r8.backend.R8WFCallbackBackendTaskRuntime;
import net.ibizsys.model.backservice.IPSSysBackService;
import net.ibizsys.model.codelist.IPSCodeList;
import net.ibizsys.model.wf.IPSWFRole;
import net.ibizsys.runtime.backend.SysBackendTaskPredefinedTypes;
import net.ibizsys.runtime.backend.SysBackendTaskTypes;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.wf.IWFRoleRuntime;
import org.springframework.util.StringUtils;

public class SystemRuntime extends SystemRuntimeBase {

    @Override
    protected ICodeListRuntime createDynamicCodeListRuntime(IPSCodeList iPSCodeList) {
        return new DynamicCodeListRuntime();
    }

    protected ISysBackendTaskRuntime createSysBackendTaskRuntime(IPSSysBackService iPSSysBackService) {
        ISysBackendTaskRuntime iSysBackendTaskRuntime = this.getRuntimeObject(iPSSysBackService.getPSSysSFPlugin(), ISysBackendTaskRuntime.class, true);
        if (iSysBackendTaskRuntime != null) {
            return iSysBackendTaskRuntime;
        }

        if (StringUtils.hasLength(iPSSysBackService.getTaskType())) {
            if (SysBackendTaskTypes.PREDEFINED.equals(iPSSysBackService.getTaskType())) {
                if (SysBackendTaskPredefinedTypes.WFCALLBACK.equals(iPSSysBackService.getPredefinedType())) {
                    return new R8WFCallbackBackendTaskRuntime();
                }
            }
        }
        return super.createSysBackendTaskRuntime(iPSSysBackService);
    }

    /*** 执行createWFRoleRuntime操作
 * @param iPSWFRole 角色
 * @return 返回IWFRoleRuntime类型的对象
 */
    @Override
    public IWFRoleRuntime createWFRoleRuntime(IPSWFRole iPSWFRole) {
        if ("FirstApproval".equals(iPSWFRole.getCodeName())) {
            return new FirstApprovalRoleRuntime();
        }
        if ("SecondApproval".equals(iPSWFRole.getCodeName())) {
            return new SecondApprovalRoleRuntime();
        }
        if ("ThirdApprover".equals(iPSWFRole.getCodeName())) {
            return new ThirdApproverRoleRuntime();
        }
        if ("FourthApprover".equals(iPSWFRole.getCodeName())) {
            return new FourthApproverRoleRuntime();
        }
        if ("FifthApprover".equals(iPSWFRole.getCodeName())) {
            return new FifthApproverRoleRuntime();
        }
        return super.createWFRoleRuntime(iPSWFRole);
    }
}
