package com.deloitte.tms.base.core.service;

import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.IR8SystemGatewayWFUtils;
import net.ibizsys.central.r8.service.R8WFResourceBase;
import net.ibizsys.central.r8.wf.util.domain.WFInstance;
import net.ibizsys.central.r8.wf.util.domain.WFProcessDefinition;
import net.ibizsys.central.r8.wf.util.domain.WFProcessNode;
import net.ibizsys.central.r8.wf.util.domain.WFTaskWay;
import net.ibizsys.central.r8.wf.WFTaskSearchContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController("R8WFResource")
public class BaseWorkflowResource extends R8WFResourceBase {

    @Autowired
    IR8SystemGateway ir8SystemGateway;

    private IR8SystemGatewayWFUtils systemGatewayWFUtils;

    /*** 获取SystemGatewayWFUtils的值
 * @return 返回IR8SystemGatewayWFUtils类型的对象
 */
    public IR8SystemGatewayWFUtils getSystemGatewayWFUtils() {
        if (systemGatewayWFUtils == null)
            systemGatewayWFUtils = ir8SystemGateway.getSystemGatewayWFUtils();
        return systemGatewayWFUtils;
    }

    @Override
    protected boolean onWFDeploy(List<Map<String, Object>> bpmnfiles) {
        return this.getSystemGatewayWFUtils().wfDeploy(bpmnfiles);
    }

    @Override
    protected List<WFProcessDefinition> onGetWFProcessDefinitions(String system, String appname, String entity) {
        return this.getSystemGatewayWFUtils().getWFProcessDefinitions(system, appname, entity);
    }

    /*** 执行onWFStart操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param businessKey 字符串参数
 * @param wfInstance 参数
 * @return 返回WFInstance类型的对象
 */
    @Override
    public WFInstance onWFStart(String system, String appname, String entity, String businessKey, WFInstance wfInstance) {
        return this.getSystemGatewayWFUtils().wfStart(system, appname, entity, businessKey, wfInstance);
    }

    @Override
    protected WFInstance onWFSubmit(String system, String appname, String entity, String businessKey, String taskId, WFTaskWay taskWay) {
        return this.getSystemGatewayWFUtils().wfSubmit(system, appname, entity, businessKey, taskId, taskWay);
    }

    @Override
    protected void onWFCancel(String system, String appname, String entity, String businessKey, WFInstance wfInstance) {
        super.onWFCancel(system, appname, entity, businessKey, wfInstance);
    }
    @Override
    protected void onWFWithdraw(String system, String appname, String entity, String businessKey, WFInstance wfInstance) {
        super.onWFWithdraw(system, appname, entity, businessKey, wfInstance);
    }

    @Override
    protected WFProcessNode onGetWFStep(String system, String appname, String entity, String processDefinitionKey, String taskDefinitionKey) {
        return this.getSystemGatewayWFUtils().getWFStep(system, appname, entity, processDefinitionKey, taskDefinitionKey);
    }

    @Override
    protected List<WFTaskWay> onGetWFLink(String system, String appname, String entity, String businessKey, String taskDefinitionKey, WFProcessNode node) {
        return this.getSystemGatewayWFUtils().getWFLink(system, appname, entity, businessKey, taskDefinitionKey, node);
    }

    @Override
    protected Map<String, Map<String, Object>> onGetBusinessKeys(String system, String appname, String entity, String instTag, String instTag2, String userId, WFTaskSearchContext context) {
        return this.getSystemGatewayWFUtils().getBusinessKeys(system, appname, entity, instTag, instTag2, userId, context);
    }
}
