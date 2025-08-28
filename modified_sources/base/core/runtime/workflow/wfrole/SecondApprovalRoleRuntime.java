package com.deloitte.tms.base.core.runtime.workflow.wfrole;

import net.ibizsys.central.r8.ou.util.domain.Emp;
import net.ibizsys.central.r8.wf.R8WFCustomerRoleRuntime;
import net.ibizsys.central.util.IEntityDTO;

import java.util.ArrayList;
import java.util.List;

import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.runtime.workflow.util.BaseWorkFlowRoleUserUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;

public class SecondApprovalRoleRuntime extends R8WFCustomerRoleRuntime {
	private static ILogger log = LoggerFactory.getLogger(SecondApprovalRoleRuntime.class);

    /*** 执行getEmps操作
 * @param entity 实体对象
 * @return 返回List<Emp>类型的列表
 */
    @Override
    public List<Emp> getEmps(IEntityDTO entity) {
        //entity --> base_workflow
    	String userRoleIdField = BaseWorkFlowDTO.FIELD_SECONDAPPROVERID;
        String userIdField = BaseWorkFlowDTO.FIELD_SECONDAPPROVERUSERID;
        
        try {
			return BaseWorkFlowRoleUserUtil.getBaseWorkFlowWFRoleUser(entity, userRoleIdField, userIdField);
		} catch (Throwable e) {
			log.error(e);
			return new ArrayList<>();
		}
    }
}
