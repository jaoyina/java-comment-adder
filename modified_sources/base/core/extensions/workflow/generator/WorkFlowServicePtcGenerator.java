package com.deloitte.tms.base.core.extensions.workflow.generator;

import com.deloitte.tms.base.workflow.strategy.impl.*;
import com.deloitte.tsuite.core.workflow.BaseWorkFlow;
import org.springframework.stereotype.Component;

import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.base.service.IBaseRetWFConigService;
import com.deloitte.tms.base.core.base.service.IBaseWorkFlowService;
import com.deloitte.tms.base.core.extensions.workflow.strategy.BasePtcFilingStrategy;
import com.deloitte.tms.base.workflow.service.IWorkFlowServiceGenerator;
import com.deloitte.tms.base.workflow.service.WorkFlowService;
import com.deloitte.tms.base.workflow.strategy.def.IBaseWorkFlowInfoStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IBasicInfoStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IEntityInfoStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IEntityWorkFlowConvertStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowAPIStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowActorFilterStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowCodeGetterStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowConfigInfoStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowCreateStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowIdConvertStrategy;
import com.deloitte.tms.base.workflow.strategy.def.IWorkFlowSyncStrategy;

@Component(IWorkFlowServiceGenerator.BEAN_NAME_PREFIX + "Ptc")
/**
 * 房产税申报表审批组装
 * 
 * @author jacklshi
 *
 */
public class WorkFlowServicePtcGenerator implements IWorkFlowServiceGenerator {

	/*** 执行generateWorkFlowService操作
 * @return 返回WorkFlowService类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public WorkFlowService generateWorkFlowService() throws Exception {
		// 基础信息策略
		IEntityInfoStrategy entityInfoStrategy = new BasePtcFilingStrategy();
		IBaseWorkFlowInfoStrategy baseWorkFlowStrategy = new BaseWorkFlowInfoStrategy(IBaseWorkFlowService.class,
				BaseWorkFlowDTO.class);
		IWorkFlowConfigInfoStrategy workFlowConfigStrategy = new WorkFlowConfigInfoStrategy(
				IBaseRetWFConigService.class);
		IWorkFlowIdConvertStrategy workFlowIdConvertStrategy = new WorkFlowIdConvertBaseStrategy();

		IBasicInfoStrategy basicInfoStrategy = new BasicInfoStrategy(baseWorkFlowStrategy, workFlowConfigStrategy,
				entityInfoStrategy, workFlowIdConvertStrategy);

		// 工作流操作API策略
		IWorkFlowAPIStrategy workFlowAPIStrategy = new WorkFlowAPIStrategy();

		// 转换策略
		// ID转换策略

		IEntityWorkFlowConvertStrategy entityWorkFlowConvertStrategy = new EntityWorkFlowConvertStrategy(
				basicInfoStrategy);

		// 创建工作流策略
		// 获取工作流编码策略
		IWorkFlowCodeGetterStrategy workFlowCodeGetterStrategy = new WorkFlowCodeGetterEntityStrategy(basicInfoStrategy);
		// 审批用户过滤策略
		IWorkFlowActorFilterStrategy workFlowActorFilterStrategy = new WorkFlowActorOrgFilterStrategy(100, true, false,basicInfoStrategy);

		IWorkFlowCreateStrategy workFlowCreateStrategy = new WorkFlowCreateStrategy(basicInfoStrategy,
				workFlowCodeGetterStrategy, workFlowActorFilterStrategy, entityWorkFlowConvertStrategy);

		IWorkFlowSyncStrategy workFlowSyncStrategy = new WorkFlowSyncStrategy(basicInfoStrategy,
				entityWorkFlowConvertStrategy);

		// 获取工作流
		WorkFlowService bfs = new WorkFlowService(basicInfoStrategy, workFlowAPIStrategy, workFlowSyncStrategy,
				workFlowCreateStrategy);
		return bfs;
	}

}
