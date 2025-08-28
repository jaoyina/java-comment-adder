package com.deloitte.tms.base.core.extensions.workflow.impl;

import com.deloitte.tms.core.exception.BusinessException;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.extensions.workflow.IPtcWorkFlowService;
import com.deloitte.tms.base.workflow.service.WorkFlowService;
import com.deloitte.tms.base.workflow.service.WorkFlowServiceGenerator;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;

@Primary
@Service("PtcWorkflowServiceImpl")
public class PtcWorkflowServiceImpl extends AbstractCoreServiceImpl implements IPtcWorkFlowService {

	private WorkFlowService wfService;

	/*** 获取WfService的值
 * @return 返回WorkFlowService类型的对象
 */
	@Override
	public WorkFlowService getWfService() {
		try {
			if (wfService==null) {
				wfService = WorkFlowServiceGenerator.generateWorkFlowService("Ptc", null);
			}
			return wfService;
		} catch (Exception e) {
			throw new BusinessException("未配置香港利得税工作流");
		}
	}
}
