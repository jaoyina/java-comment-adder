package com.deloitte.tms.base.core.runtime.workflow.wfrole;

import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.common.dto.OrgUserDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDetailDTO;
import com.deloitte.tms.base.core.common.service.IUserRoleDetailService;
import com.deloitte.tms.base.core.runtime.workflow.util.BaseWorkFlowRoleUserUtil;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;

import net.ibizsys.central.r8.ou.util.domain.Emp;
import net.ibizsys.central.r8.wf.R8WFCustomerRoleRuntime;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;

public class FirstApprovalRoleRuntime extends R8WFCustomerRoleRuntime {
	private static ILogger log = LoggerFactory.getLogger(FirstApprovalRoleRuntime.class);

    /*** 执行getEmps操作
 * @param entity 实体对象
 * @return 返回List<Emp>类型的列表
 */
    @Override
    public List<Emp> getEmps(IEntityDTO entity) {
        //entity --> base_workflow
        /*List<Emp> emps = new ArrayList();
        Emp emp = new Emp();
        emp.setUserid("52EFF976-C825-42BF-A221-695AD538CF21");
        emp.setUsername("管理员");
        emps.add(emp);
        return emps;*/
        
        String userRoleIdField = BaseWorkFlowDTO.FIELD_FIRSTAPPROVERID;
        String userIdField = BaseWorkFlowDTO.FIELD_FIRSTAPPROVERUSERID;
        
        try {
			return BaseWorkFlowRoleUserUtil.getBaseWorkFlowWFRoleUser(entity, userRoleIdField, userIdField);
		} catch (Throwable e) {
			log.error(e);
			return new ArrayList<>();
		}
    }
}