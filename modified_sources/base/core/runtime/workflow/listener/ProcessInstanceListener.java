package com.deloitte.tms.base.core.runtime.workflow.listener;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.UserTask;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEventType;
import org.flowable.common.engine.impl.event.FlowableEntityEventImpl;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.TaskService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.AbstractFlowableEngineEventListener;
import org.flowable.engine.delegate.event.FlowableActivityEvent;
import org.flowable.engine.delegate.event.FlowableCancelledEvent;
import org.flowable.engine.delegate.event.FlowableMultiInstanceActivityEvent;
import org.flowable.engine.delegate.event.FlowableProcessStartedEvent;
import org.flowable.engine.delegate.event.impl.FlowableActivityEventImpl;
import org.flowable.engine.delegate.event.impl.FlowableEntityWithVariablesEventImpl;
import org.flowable.engine.delegate.event.impl.FlowableMultiInstanceActivityEventImpl;
import org.flowable.engine.delegate.event.impl.FlowableProcessStartedEventImpl;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.flowable.task.service.impl.persistence.entity.TaskEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.runtime.BaseSystemGatewayWFUtils;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import com.deloitte.tms.base.core.runtime.workflow.FlowUser;
import com.deloitte.tms.base.core.runtime.workflow.WFConst;
import com.deloitte.tms.base.core.runtime.workflow.util.BaseWorkFlowStepDataUtil;
import com.deloitte.tms.base.core.wf.dto.WFInstanceDTO;
import com.deloitte.tms.base.core.wf.dto.WFStepDTO;
import com.deloitte.tms.base.core.wf.dto.WFStepDataDTO;
import com.deloitte.tms.base.core.wf.dto.WFWorkListDTO;
import com.deloitte.tms.base.core.wf.service.IWFWorkListService;
import com.deloitte.tms.core.context.DttR8CoreContextUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.session.ServiceContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.ibizsys.central.ISystemGateway;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.tps.TPSServiceClient;
import net.ibizsys.central.r8.tps.util.domain.SysTodo;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.SystemRuntimeException;

/**
 * flowable 回调处理
 */
@Component
public class ProcessInstanceListener extends AbstractFlowableEngineEventListener {
	private static final ILogger log=LoggerFactory.getLogger(ProcessInstanceListener.class);
	
    @Autowired
    BaseSystemGatewayWFUtils baseSystemGatewayWFUtils;

    @Autowired
    ISystemGateway systemGateway;

    @Autowired
    @Lazy
    private TaskService taskService;

    @Autowired
    @Lazy
    private RepositoryService repositoryService;

    @Autowired
    private TPSServiceClient tpsServiceClient;

    /*** 获取SystemRuntime的值
 * @return 返回ISystemRuntime类型的对象
 */
    public ISystemRuntime getSystemRuntime() {
        return systemGateway.getSystemRuntime(ISystemRuntime.class, false);
    }

    @Override
    protected void entityDeleted(FlowableEngineEntityEvent event) {
//        TaskEntity taskEntity = (TaskEntity) event.getEntity();
//        tpsServiceClient.cancelTask(taskEntity.getId());
    }

    @Override
    protected void processStarted(FlowableProcessStartedEvent evt) {
    	ServiceContext.setEntityOptimisticLockEnabled(false);
        FlowableProcessStartedEventImpl event = (FlowableProcessStartedEventImpl) evt;
        ExecutionEntityImpl executionEntity = (ExecutionEntityImpl) event.getEntity();
        String businessKey = (String) executionEntity.getVariable("businessKey");
        String system = executionEntity.getVariable("system").toString();
        String processDefinitionKey = executionEntity.getProcessDefinitionKey();
        String entity = executionEntity.getVariable("entitys").toString();
        Map setting = baseSystemGatewayWFUtils.getProcessGlobalSetting(executionEntity.getProcessDefinitionId());
        String wfstepfield = "";
        if (setting.containsKey("wfstepfield" + "_" + entity)) {
            wfstepfield = setting.get("wfstepfield" + "_" + entity).toString();
        }
        String wfinstfield = "";
        if (setting.containsKey("wfinstfield" + "_" + entity)) {
            wfinstfield = setting.get("wfinstfield" + "_" + entity).toString();
        }
        String udstatefield = "";
        if (setting.containsKey("udstatefield" + "_" + entity)) {
            udstatefield = setting.get("udstatefield" + "_" + entity).toString();
        }
        String wfstatefield = "";
        if (setting.containsKey("wfstatefield" + "_" + entity)) {
            wfstatefield = setting.get("wfstatefield" + "_" + entity).toString();
        }
        String udstateingval = "30";
        if (setting.containsKey("udstateingval" + "_" + entity)) {
            udstateingval = setting.get("udstateingval" + "_" + entity).toString();
        }
        String wffinishval = null;
        if (setting.containsKey("wffinishval" + "_" + entity)) {
            wffinishval = setting.get("wffinishval" + "_" + entity).toString();
        }
        String wferrorval = null;
        if (setting.containsKey("wferrorval" + "_" + entity)) {
            wferrorval = setting.get("wferrorval" + "_" + entity).toString();
        }
        String wfverfield = "";
        if (setting.containsKey("wfverfield" + "_" + entity)) {
            wfverfield = setting.get("wfverfield" + "_" + entity).toString();
        }
        String majortext_field = "";
        Object objMajortext;
        String majortext = null;
        Map activedata = (Map) executionEntity.getVariable(WFConst.ACTIVEDATA);
        if (setting.containsKey("majortext" + "_" + entity)) {
            majortext_field = setting.get("majortext" + "_" + entity).toString();
            if (activedata != null) {
                objMajortext = activedata.get(majortext_field);
                majortext = ObjectUtils.isEmpty(objMajortext) ? "流程实例" : String.valueOf(objMajortext);
                executionEntity.setVariable("majortext", majortext);
            }
        }
        String orgfield = "";
        if (setting.containsKey("orgfield" + "_" + entity)) {
            orgfield = setting.get("orgfield" + "_" + entity).toString();
        }
        String procDefKey = executionEntity.getProcessDefinitionKey();
        String processDefName = null;
        if (executionEntity.getParent() != null) {
            processDefName = executionEntity.getParent().getProcessDefinitionName();
        }
        executionEntity.setVariable("wfstepfield", wfstepfield);
        executionEntity.setVariable("wfinstfield", wfinstfield);
        executionEntity.setVariable("udstatefield", udstatefield);
        executionEntity.setVariable("udstateingval", udstateingval);
        executionEntity.setVariable("wffinishval", wffinishval);
        executionEntity.setVariable("wferrorval", wferrorval);
        executionEntity.setVariable("wfstatefield", wfstatefield);
        executionEntity.setVariable("wfverfield", wfverfield);
        executionEntity.setVariable("majortextfield", majortext_field);
        executionEntity.setVariable("orgfield", orgfield);
        executionEntity.setVariable("processdefkey", executionEntity.getProcessDefinitionKey());
        executionEntity.setVariable("processbusinesskey", processDefinitionKey);
        executionEntity.setVariable("processdefname", processDefName);

        JSONObject callbackArg = new JSONObject();
        if (!StringUtils.isEmpty(wfinstfield)) {
            callbackArg.put(wfinstfield, executionEntity.getProcessInstanceId());
        }
        if (!StringUtils.isEmpty(wfstatefield)) {
            callbackArg.put(wfstatefield, 1);
        }
        if (!StringUtils.isEmpty(udstatefield)) {
            callbackArg.put(udstatefield, udstateingval);
        }
        if ((!StringUtils.isEmpty(wfverfield)) && (executionEntity.getVariable("wfversion") != null)) {
            callbackArg.put(wfverfield, Integer.parseInt(executionEntity.getVariable("wfversion").toString()));
        }

        //工作流回调
        if (callbackArg.size() > 0) {
            IEntityDTO instance = WFConst.getInstance(event.getExecution());
            if (instance != null) {
                callbackArg.put("srfwfinstance", instance);
            }
            callbackArg.put("businessKey", businessKey);
            try {
                baseSystemGatewayWFUtils.executeCallback(system, entity, "wfUpdate", callbackArg);
            } catch (Throwable throwable) {
                log.error("流程回调失败" + throwable);
                throw new SystemRuntimeException(this.getSystemRuntime(), "流程回调失败:" + throwable, throwable);
            }
        }

        Object objAppId = executionEntity.getVariable("appname");
        String appId = ObjectUtils.isEmpty(objAppId) ? "" : String.valueOf(objAppId);
        if (StringUtils.isEmpty(system) || StringUtils.isEmpty(entity) || StringUtils.isEmpty(businessKey) || StringUtils.isEmpty(appId)) {
            throw new SystemRuntimeException(null, "获取系统信息失败");
        }

        //创建工作流实例
        ExecutionEntityImpl pEntity = executionEntity.getParent();
        if (pEntity != null) {
            WFInstanceDTO instance = new WFInstanceDTO()
                    .setWFWorkflowId(pEntity.getProcessDefinitionKey())
//                    .setProcessDefinitionName(pEntity.getProcessDefinitionName())
                    .setWFInstanceName(ObjectUtils.isEmpty(majortext) ? "流程实例" : majortext)
                    .setStartTime(new Timestamp(System.currentTimeMillis()))
                    .setRealInstId(pEntity.getProcessInstanceId())
                    .setSystem(system)
//                    .setAppId(appId)
                    .setDataEntity(entity)
                    .setBusinessKey(businessKey)
                    .setWFVersion(0)
                    .setUserData(businessKey)
                    .setWFState("1");
//            instance.setWFInstanceId(KeyValueUtils.genUniqueId(system, processDefinitionKey, entity, businessKey));
            instance.setWFInstanceId(pEntity.getProcessInstanceId());
            AuthenticationUser user = FlowUser.getCurUser().getUser();
            if (user != null) {
                instance.setOwner(user.getPersonid());
                instance.setStartUserId(user.getPersonid());
                instance.setStartUserName(ServiceContext.getRealUsername());
            }
            if (activedata.containsKey("wftype"))
                instance.setWfType(String.valueOf(activedata.get("wftype")));
            if (activedata.containsKey("wfcode"))
                instance.setWfCode(String.valueOf(activedata.get("wfcode")));
            try {
                this.getSystemRuntime().getWFInstanceService().save(instance);
            } catch (Throwable throwable) {
                throw new SystemRuntimeException(this.getSystemRuntime(), "创建流程实例失败", throwable);
            }
            executionEntity.setVariable("wfinstanceid", instance.getWFInstanceId());
        }

        //准备步骤tags数据，用于查询指定步骤下的待办
        Map<String, UserTask> userTasks = getModelStepByKey(procDefKey);
        Map<String, String> userTags = new HashMap<>();
        if (!ObjectUtils.isEmpty(userTasks)) {
            for (Map.Entry<String, UserTask> entry : userTasks.entrySet()) {
                UserTask userTask = entry.getValue();
                String useTag = WFConst.getParam(userTask, "form", "usertag");
                if (!StringUtils.isEmpty(useTag)) {
                    userTags.put(entry.getKey(), useTag);
                }
            }
            executionEntity.setVariable("usertags", userTags);
        }
    }

    @Override
    protected void processCompleted(FlowableEngineEntityEvent evt) {
    	ServiceContext.setEntityOptimisticLockEnabled(false);
        org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl event = ((org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl) evt);
        FlowableEventType eventType = event.getType();
        if (eventType == FlowableEngineEventType.PROCESS_COMPLETED) {
            ExecutionEntityImpl executionEntity = (ExecutionEntityImpl) event.getEntity();
            AuthenticationUser user = AuthenticationUser.getAuthenticationUser();
            String system = executionEntity.getVariable("system").toString();
            String processDefinitionKey = executionEntity.getVariable("processdefkey").toString();
            String businessKey = executionEntity.getVariable("businessKey").toString();
            String entity = executionEntity.getVariable("entitys").toString();
            String wfstepfield = executionEntity.getVariable("wfstepfield").toString();
            Object wffinishval = executionEntity.getVariable("wffinishval");
            if (ObjectUtils.isEmpty(wffinishval)) {
                wffinishval = "30";
            }

            //更新流程实例
            WFInstanceDTO procInst = new WFInstanceDTO()
                    .setSystem(system)
                    .setDataEntity(entity)
                    .setBusinessKey(businessKey)
                    .setWFState("2")
                    .setEndTime(new Timestamp(System.currentTimeMillis()))
                    .setUpdateDate(new Timestamp(System.currentTimeMillis()));
//            procInst.setWFInstanceId(KeyValueUtils.genUniqueId(system, processDefinitionKey, entity, businessKey));
            procInst.setWFInstanceId(executionEntity.getProcessInstanceId());
            if (user != null) {
                procInst.setUpdateMan(user.getPersonid());
            }
            if (!StringUtils.isEmpty(procInst.getWFInstanceId())) {
                try {
                    this.getSystemRuntime().getWFInstanceService().save(procInst);
                } catch (Throwable throwable) {
                    throw new SystemRuntimeException(this.getSystemRuntime(), "流程完成更新流程实例发生错误", throwable);
                }
            }

            //工作流回调
//            JSONObject callbackArg = new JSONObject();
//            if (!ObjectUtils.isEmpty(executionEntity.getVariable("udstatefield"))) {
//                callbackArg.put(executionEntity.getVariable("udstatefield").toString(), wffinishval);
//            }
//            if (!StringUtils.isEmpty(wfstepfield)) {
//                callbackArg.put(wfstepfield, "");
//            }
//            if (callbackArg.size() > 0) {
//                IEntityDTO instance = WFConst.getInstance((DelegateExecution) event.getEntity());
//                if (instance != null) {
//                    callbackArg.put("srfwfinstance", instance);
//                }
//                callbackArg.put("businessKey", businessKey);
//                try {
//                    baseSystemGatewayWFUtils.executeCallback(system, entity, "wfUpdate", callbackArg);
//                } catch (Throwable throwable) {
//                    log.error("流程回调失败" + throwable);
//                }
//            }
        }
    }


    @Override
    protected void processCancelled(FlowableCancelledEvent evt) {
    	ServiceContext.setEntityOptimisticLockEnabled(false);
        try {
            //更新流程实例 关闭 取消
            WFInstanceDTO procInst = this.getSystemRuntime().getWFInstanceService().get(evt.getProcessInstanceId());
            procInst.resetActiveStepId();
            procInst.resetActiveStepName();
            procInst.setWFState("3");
            this.getSystemRuntime().getWFInstanceService().save(procInst);

            //worklist清空
            IWFWorkListService iWFWorkListService = this.getSystemRuntime().getWFWorkListService();
            SearchContextDTO worklistctx = new SearchContextDTO();
            worklistctx.eq(IWFWorkListService.FIELD_WFINSTANCEID, procInst.getWFInstanceId());
            worklistctx.eq(IWFWorkListService.FIELD_CANCELFLAG, 0);
            try {
                List<WFWorkListDTO> workListDTOS = iWFWorkListService.selectDefault(worklistctx);
                if (CollectionUtils.isNotEmpty(workListDTOS)) {
                    List<WFWorkListDTO> updateWorkListDTOS = new ArrayList<>();
                    for (WFWorkListDTO workListDTO : workListDTOS) {
                        WFWorkListDTO updateWFWorkListDTO = new WFWorkListDTO();
                        updateWFWorkListDTO.setWFWorkListId(workListDTO.getWFWorkListId());
                        updateWFWorkListDTO.setCancelFlag(1);
                        updateWFWorkListDTO.setUpdateDate(new Timestamp(System.currentTimeMillis()));
                        updateWorkListDTOS.add(updateWFWorkListDTO);
                    }
                    iWFWorkListService.rawUpdate(updateWorkListDTOS, false);
                }
            } catch (Throwable throwable) {
                throw new SystemRuntimeException(null, "处理WFWORKLIST数据失败:" + throwable.getMessage());
            }

            WFStepDataDTO stepDataDTO = new WFStepDataDTO();
            stepDataDTO.setWFStepDataName("流程取消");
            stepDataDTO.setWFStepId(procInst.getActiveStepId());
            stepDataDTO.setWFStepName(procInst.getActiveStepName());
            stepDataDTO.setConnectionName("流程取消");
            stepDataDTO.setActorId(ServiceContext.getRealUserId());
            stepDataDTO.setActorName(ServiceContext.getRealUsername());
            stepDataDTO.setActionTime(new Timestamp(System.currentTimeMillis()));
            stepDataDTO.setMemo(String.valueOf(evt.getCause()));//增加用户备注memo
            stepDataDTO.setWFInstanceId(procInst.getWFInstanceId());
            stepDataDTO.setUserData(procInst.getBusinessKey());
            stepDataDTO.setWfType(procInst.getWfType());
            stepDataDTO.setWfCode(procInst.getWfCode());

            //取消 修改workflowbase状态
            BaseWorkFlowDTO baseWorkFlowDTO = new BaseWorkFlowDTO();
            baseWorkFlowDTO.setBaseWorkFlowId(procInst.getBusinessKey());
            baseWorkFlowDTO.resetWfStep();
            baseWorkFlowDTO.setWFState(3);
            baseWorkFlowDTO.setWfStatus("10");
            this.getSystemRuntime().getBaseWorkFlowService().update(baseWorkFlowDTO);

            // 处理后再保存
            stepDataDTO = BaseWorkFlowStepDataUtil.processWfStepData(baseWorkFlowDTO, stepDataDTO, procInst, false);
            this.getSystemRuntime().getWFStepDataService().create(stepDataDTO);

        } catch (Throwable throwable) {
        	log.error(throwable);
            throw new SystemRuntimeException(null, "流程取消时保存流程步骤数据失败:" + throwable.getMessage());
        }
    }

    @Override
    protected void multiInstanceActivityStarted(FlowableMultiInstanceActivityEvent evt) {
        // 多实例（会签）
        int all_role_cnt;
        Set groupUserIds = null;
        Map result;
        FlowableMultiInstanceActivityEventImpl event = (FlowableMultiInstanceActivityEventImpl) evt;
        DelegateExecution execution = event.getExecution();
        UserTask task = (UserTask) execution.getCurrentFlowElement();
        String strCandidate = WFConst.getParam(task, "form", "candidateUsersList");
        if (StringUtils.isEmpty(strCandidate)) {
            throw new SystemRuntimeException(null, "获取流程用户失败");
        }
        Set<String> groups = new HashSet(Arrays.asList(strCandidate.split("\\|\\|")));
        Map activeData = (HashMap) execution.getVariable(WFConst.ACTIVEDATA);

        //串行多实例，排序
        if (event.isSequential()) {
            String order = ObjectUtils.isEmpty(activeData.get(WFConst.WFORDER)) ? null : String.valueOf(activeData.get(WFConst.WFORDER));
            result = baseSystemGatewayWFUtils.getUsersByGroup(groups, "srfwforder", execution);
//            List<SysEmployeeDTO> groupUsers = (List<SysEmployeeDTO>) result.get("groupUsers");
            all_role_cnt = (int) result.get("all_role_cnt");
//            groupUserIds = baseSystemGatewayWFUtils.getUserIds(baseSystemGatewayWFUtils.sort(groupUsers, order));
        } else {
            //并行多实例，无需排序
            result = baseSystemGatewayWFUtils.getUsersByGroup(groups, null, execution);
            groupUserIds = (Set) result.get("groupUsers");
            all_role_cnt = (int) result.get("all_role_cnt");
        }

        if (ObjectUtils.isEmpty(groupUserIds)) {
            throw new SystemRuntimeException(null, String.format("工作流操作失败，无法获取[%s]步骤用户", task.getName()));
        }

        //设置多实例节点操作用户
        event.getExecution().setVariableLocal("candidateUsersList", groupUserIds);
        event.getExecution().setVariableLocal("all_roles_cnt", all_role_cnt);
    }

    @Override
    protected void taskCreated(FlowableEngineEntityEvent evt) {
        try {
            String userTag = null;
            FlowableEntityEventImpl event = ((FlowableEntityEventImpl) evt);
            TaskEntity taskEntity = (TaskEntity) event.getEntity();
            Object entityName = taskEntity.getVariable("entitys");
            Map activeData = (HashMap) taskEntity.getVariable(WFConst.ACTIVEDATA);
            String taskDefinitionKey = taskEntity.getTaskDefinitionKey();
            String strUserIds = baseSystemGatewayWFUtils.getUserIds2(taskEntity.getIdentityLinks());
            Object procDefKey = taskEntity.getVariable("processdefkey");
            Object procDefName = taskEntity.getVariable("processdefname");
            Object procBusinessKey = taskEntity.getVariable("processbusinesskey");
            Object userTags = taskEntity.getVariable("usertags");
            String processDefKey = procDefKey == null ? "" : String.valueOf(procDefKey);
            String processDefName = procDefName == null ? "" : String.valueOf(procDefName);
            String processBusinessKey = procBusinessKey == null ? "" : String.valueOf(procBusinessKey);
            if (!ObjectUtils.isEmpty(userTags) && userTags instanceof Map) {
                Map tags = (Map) userTags;
                userTag = tags.get(taskDefinitionKey) == null ? null : tags.get(taskDefinitionKey).toString();
            }
            //创建tps待办
            SysTodo task = new SysTodo();
            task.setTitle(taskEntity.getDescription());
            task.setTodotype(WFConst.TPS_WFTASK);
            task.setUserid(strUserIds);
            task.setBizkey(taskEntity.getCategory());
            task.setBiztype(String.valueOf(entityName));
            task.setParam01(taskEntity.getId());
            task.setParam02(processDefKey);
            task.setParam03(taskEntity.getTaskDefinitionKey());
            task.setParam04(processDefName);
            task.setParam05(taskEntity.getName());
            task.setParam06(userTag);
            task.setClobparam01(processBusinessKey);

            //添加超时策略
            Object wftimeout = activeData.get(WFConst.WFTIMTOUT);
            if (!ObjectUtils.isEmpty(wftimeout)) {
                SimpleDateFormat sdf = new SimpleDateFormat(WFConst.WFTIMTOUT_FORMAT);
                task.setDuedate(new Timestamp(sdf.parse(String.valueOf(wftimeout)).getTime()));
            } else {
                Date timeout = taskEntity.getDueDate();
                if (!StringUtils.isEmpty(timeout)) {
                    task.setDuedate(new Timestamp(timeout.getTime()));
                }
            }
//            tpsServiceClient.createTask(task);

        } catch (ParseException e) {
            throw new SystemRuntimeException(null, "工作流交互失败" + e);
        }
    }

    @Override
    protected void taskCompleted(FlowableEngineEntityEvent evt) {
        try {
            FlowableEntityWithVariablesEventImpl event = (FlowableEntityWithVariablesEventImpl) evt;
            TaskEntity taskEntity = (TaskEntity) event.getEntity();
            AuthenticationUser user = FlowUser.getCurUser().getUser();
            if (user == null) {
                throw new SystemRuntimeException(null, "获取用户信息失败");
            }

            Object procDefKey = taskEntity.getVariable("processdefkey");
            Object objBusinessKey = taskEntity.getVariable("businessKey");
            Object objInstanceId = taskEntity.getVariable("wfinstanceid");
            String processDefKey = procDefKey == null ? "" : String.valueOf(procDefKey);
            String businessKey = objBusinessKey == null ? "" : String.valueOf(objBusinessKey);
            String instanceId = ObjectUtils.isEmpty(objInstanceId) ? "" : String.valueOf(objInstanceId);
            Object objSystem = taskEntity.getVariable("system");
            Object objEntity = taskEntity.getVariable("entitys");
            Object objWFType = taskEntity.getVariable("wftype");
            Object objWFCode = taskEntity.getVariable("wfcode");
            String system = ObjectUtils.isEmpty(objSystem) ? "" : objSystem.toString();
            String entity = ObjectUtils.isEmpty(objEntity) ? "" : objEntity.toString();
            Object objAppId = taskEntity.getVariable("appname");
            String appId = ObjectUtils.isEmpty(objAppId) ? "" : String.valueOf(objAppId);

            if (StringUtils.isEmpty(system) || StringUtils.isEmpty(entity) || StringUtils.isEmpty(businessKey) || StringUtils.isEmpty(appId)) {
                throw new SystemRuntimeException(null, "获取系统信息失败");
            }

            //添加处理意见
            if (taskEntity.getTaskDefinitionKey().startsWith("tid-")) {
                Object data = taskEntity.getVariable(WFConst.ACTIVEDATA);
                Object link = taskEntity.getVariable("sequenceFlowName");

                if (data != null && (data instanceof Map) && link != null) {
                    Map activeData = (Map) data;
//                    taskService.addComment(taskEntity.getId(), taskEntity.getProcessInstanceId(), link.toString(), "");
                    // TODO 步骤数据 WFSTEPDATA
                    WFStepDataDTO stepDataDTO = new WFStepDataDTO();
                    stepDataDTO.setWFStepDataName(String.valueOf(link));
                    String[] taskKeys = taskEntity.getTaskDefinitionKey().split("-");
                    if (taskKeys.length > 1) {
                        stepDataDTO.setWFStepName(taskKeys[1]);
                    }
                    stepDataDTO.setConnectionName(String.valueOf(link));
                    stepDataDTO.setActorId(ServiceContext.getRealUserId());
                    stepDataDTO.setActorName(ServiceContext.getRealUsername());
                    stepDataDTO.setActionTime(new Timestamp(System.currentTimeMillis()));
                    if (activeData.get(WFConst.WFMEMO) != null) {
                        stepDataDTO.setMemo(activeData.get(WFConst.WFMEMO).toString());
                    }
                    stepDataDTO.setWFInstanceId(instanceId);
                    stepDataDTO.setUserData(businessKey);
                    if (objWFType != null)
                        stepDataDTO.setWfType(String.valueOf(objWFType));
                    if (objWFCode != null)
                        stepDataDTO.setWfCode(String.valueOf(objWFCode));

                    // TODO WFWORKLIST 处理
                    IWFWorkListService iWFWorkListService = this.getSystemRuntime().getWFWorkListService();
                    //IWFWorkList2Service iWFWorkList2Service = this.getSystemRuntime().getWFWorkList2Service();

                    SearchContextDTO ctx = new SearchContextDTO();
                    ctx.eq(IWFWorkListService.FIELD_WFINSTANCEID, instanceId);
                    try {
                        List<WFWorkListDTO> workListDTOS = iWFWorkListService.selectDefault(ctx);
                        if (CollectionUtils.isNotEmpty(workListDTOS)) {
                            List<WFWorkListDTO> updateWorkListDTOS = new ArrayList<>();
                            for (WFWorkListDTO workListDTO : workListDTOS) {
                                WFWorkListDTO updateWFWorkListDTO = new WFWorkListDTO();
                                updateWFWorkListDTO.setWFWorkListId(workListDTO.getWFWorkListId());
                                updateWFWorkListDTO.setCancelFlag(1);
                                updateWFWorkListDTO.setUpdateDate(new Timestamp(System.currentTimeMillis()));
                                updateWorkListDTOS.add(updateWFWorkListDTO);
                            }
                            iWFWorkListService.rawUpdate(updateWorkListDTOS, false);
                        }
                    } catch (Throwable throwable) {
                        throw new SystemRuntimeException(null, "处理WFWORKLIST数据失败:" + throwable.getMessage());
                    }

                    // 更新后再更新步骤
                    try {
                        WFInstanceDTO instanceDTO = this.getSystemRuntime().getWFInstanceService().get(instanceId);
                        stepDataDTO.setWFStepId(instanceDTO.getActiveStepId());
                        stepDataDTO.setWFStepName(instanceDTO.getActiveStepName());

                        // 获取工作流
                        BaseWorkFlowDTO baseWorkFlowDTO = this.getSystemRuntime().getBaseWorkFlowService().get(instanceDTO.getUserData());
                        stepDataDTO = BaseWorkFlowStepDataUtil.processWfStepData(baseWorkFlowDTO, stepDataDTO, instanceDTO, false);
                        this.getSystemRuntime().getWFStepDataService().create(stepDataDTO);
                    } catch (Throwable throwable) {
                        throw new SystemRuntimeException(null, "保存流程步骤数据失败:" + throwable.getMessage());
                    }
                }
            }

            //多实例(all|role:any)实现逻辑
            if (event.getExecution() != null && event.getExecution().getParent() != null) {
                Object allRolesCnt = event.getExecution().getParent().getVariableLocal("all_roles_cnt");
                Object completeRoles = event.getExecution().getParent().getVariableLocal("complete_roles");
                Object completeRolesCnt = event.getExecution().getParent().getVariableLocal("complete_roles_cnt");
                String nextCond = WFConst.getNextCond(event.getExecution(), event.getExecution().getVariable("sequenceFlowId"));

                if (!ObjectUtils.isEmpty(allRolesCnt) && "ALL|ROLE:ANY".equalsIgnoreCase(nextCond)) {
                    Set userRoles = baseSystemGatewayWFUtils.getRoleByUserId(user.getPersonid(), event.getExecution());
                    if (!ObjectUtils.isEmpty(userRoles)) {
                        Set user_complete_roles;
                        //节点是否已有用户提交，若有，则从数据库中获取已提交的用户
                        if (!ObjectUtils.isEmpty(completeRolesCnt) && !ObjectUtils.isEmpty(completeRoles)) {
                            ObjectMapper mapper = new ObjectMapper();
                            user_complete_roles = mapper.readValue(mapper.writeValueAsString(completeRoles), Set.class);
                        } else {
                            //首次提交，未包含提交用户
                            user_complete_roles = new HashSet();
                        }
                        //将当前用户存储到已提交列表中
                        user_complete_roles.addAll(userRoles);
                        event.getExecution().getParent().setVariableLocal("complete_roles", user_complete_roles);
                        event.getExecution().getParent().setVariableLocal("complete_roles_cnt", user_complete_roles.size());
                        //清除与其他人员的待办信息
                        if ((int) allRolesCnt > 1 && (int) allRolesCnt != user_complete_roles.size()) {
                            baseSystemGatewayWFUtils.deleteRoleTask(userRoles, event.getExecution());
                        }
                    }
                }
            }

            // 提交tps任务
//            tpsServiceClient.completeTask(taskEntity.getId(), user.getPersonid());

            // 创建历史任务

            // TODO 步骤数据 WFSTEPDATA
//            WFHistoryDTO hisTask = new WFHistoryDTO()
//                    .setAuthor(user.getPersonid())
//                    .setAuthorName(ServiceContext.getRealUsername())
//                    .setProcessDefKey(processDefKey)
//                    .setProcessInstanceBusinessKey(businessKey)
//                    .setTaskId(taskEntity.getId())
//                    .setTaskDefinitionKey(taskEntity.getTaskDefinitionKey())
//                    .setRealInstId(taskEntity.getProcessInstanceId())
//                    .setProcessInstanceId(instanceId)
//                    .setDCSystemId(system)
//                    .setAppId(appId)
//                    .setEntityId(entity)
//                    .setTime(new Timestamp(System.currentTimeMillis()));
//            try {
//                this.getSystemRuntime().getWFHistoryService().create(hisTask);
//            } catch (Throwable throwable) {
//                throw new SystemRuntimeException(this.getSystemRuntime(), "创建历史任务", throwable);
//            }

        } catch (JsonProcessingException e) {
            throw new SystemRuntimeException(this.getSystemRuntime(), "工作流交互失败" + e);
        }

    }

    @Override
    protected void activityStarted(FlowableActivityEvent evt) {
        FlowableActivityEventImpl event = ((FlowableActivityEventImpl) evt);
        ExecutionEntityImpl execution = (ExecutionEntityImpl) event.getExecution();
        String businessKey = execution.getVariable("businessKey").toString();
        FlowUser curUser = FlowUser.getCurUser();
        String system = execution.getVariable("system").toString();
        String processDefinitionKey = execution.getVariable("processdefkey").toString();
        String entity = execution.getVariable("entitys").toString();
        String wfstepField = execution.getVariable("wfstepfield").toString();

        if (StringUtils.isEmpty(system) || StringUtils.isEmpty(entity) || StringUtils.isEmpty(businessKey)) {
            throw new SystemRuntimeException(null, "更新工作流实例失败，无法获取系统信息");
        }

//        String strWFInstanceId = KeyValueUtils.genUniqueId(system, processDefinitionKey, entity, businessKey);
        String strWFInstanceId = execution.getProcessInstanceId();
        //流程步骤 处理
        WFStepDTO curWFStep = new WFStepDTO();
        try {
            String sql = String.format("SELECT WFSTEPID FROM T_SRFWFSTEP  WHERE WFINSTANCEID = '%s' AND ISFINISH = 0", strWFInstanceId);
            List<WFStepDTO> wfStepDTOS = this.getSystemRuntime().getWFStepService().executeSelectSQL(sql, null);
            if (CollectionUtils.isNotEmpty(wfStepDTOS)) {
                for (WFStepDTO wfStepDTO : wfStepDTOS) {
                    wfStepDTO.setIsFinish(1);
                    wfStepDTO.setEndTime(new Timestamp(System.currentTimeMillis()));
                    wfStepDTO.setUpdateDate(new Timestamp(System.currentTimeMillis()));
                }
                this.getSystemRuntime().getWFStepService().rawUpdate(wfStepDTOS, false);
            }

            curWFStep.setWFInstanceId(strWFInstanceId);
            curWFStep.setWFStepName(execution.getActivityId().split("-")[1]);
            curWFStep.setWFPName(execution.getActivityId());
            curWFStep.setWFPLogicName(execution.getActivityName());
            if ("startEvent".equals(evt.getActivityType())) {
            	curWFStep.setWFPLogicName("启动流程");
            }
            curWFStep.setIsFinish(0);
            curWFStep.setIsInteractive(execution.getActivityId().startsWith("tid-") ? 1 : 0);
            curWFStep.setStartTime(new Timestamp(System.currentTimeMillis()));

            this.getSystemRuntime().getWFStepService().create(curWFStep);
        } catch (Throwable throwable) {
            throw new SystemRuntimeException(this.getSystemRuntime(), "流程WFSTEP处理发生错误：" + throwable.getMessage(), throwable);
        }

        //更新流程实例（当前步骤）
        ServiceContext.setEntityOptimisticLockEnabled(false);
        WFInstanceDTO procInst = new WFInstanceDTO()
                .setSystem(system)
                .setDataEntity(entity)
                .setBusinessKey(businessKey)
                .setActiveStepId(curWFStep.getWFStepId())
                .setActiveStepName(execution.getActivityName())
                .setUpdateDate(new Timestamp(System.currentTimeMillis()));
        procInst.setWFInstanceId(strWFInstanceId);
        if (curUser != null) {
            procInst.setUpdateMan(curUser.getUser().getPersonid());
        }
        if (!StringUtils.isEmpty(procInst.getWFInstanceId())) {
            try {
                this.getSystemRuntime().getWFInstanceService().save(procInst);
            } catch (Throwable throwable) {
                throw new SystemRuntimeException(this.getSystemRuntime(), "流程完成更新流程实例发生错误", throwable);
            }
        }

        //工作流回调
        JSONObject callbackArg = new JSONObject();
        if (!StringUtils.isEmpty(wfstepField) && event.getActivityId().startsWith("tid-")) {
            callbackArg.put(wfstepField, event.getActivityId().split("-")[1]);
        }
        if (callbackArg.size() > 0) {
            IEntityDTO instance = WFConst.getInstance(execution);
            if (instance != null) {
                callbackArg.put("srfwfinstance", instance);
            }
            callbackArg.put("businessKey", businessKey);
            try {
                baseSystemGatewayWFUtils.executeCallback(system, entity, "wfUpdate", callbackArg);
            } catch (Throwable throwable) {
                log.error("流程回调失败" + throwable);
                throw new SystemRuntimeException(null, "流程回调失败：" + throwable.getMessage());
            }
        }
    }

    @Override
    protected void activityCompleted(FlowableActivityEvent evt) {
        FlowableActivityEventImpl event = ((FlowableActivityEventImpl) evt);
        Object entityName = event.getExecution().getVariable("entitys");

        // TODO 步骤数据 WFSTEPDATA
        if("startEvent".equals(evt.getActivityType())) {
            try {
                event.getExecution().getCurrentFlowElement();
                String strWFInstance = event.getProcessInstanceId();
                WFInstanceDTO instance = this.getSystemRuntime().getWFInstanceService().get(strWFInstance);
                WFStepDataDTO stepDataDTO = new WFStepDataDTO();
                stepDataDTO.setWFStepDataName("启动流程");
                stepDataDTO.setWFStepId(instance.getActiveStepId());
                stepDataDTO.setWFStepName(instance.getActiveStepName());
                stepDataDTO.setConnectionName("启动流程");
                stepDataDTO.setWFPLogicName("启动流程");
                stepDataDTO.setActorId(ServiceContext.getRealUserId());
                stepDataDTO.setActorName(ServiceContext.getRealUsername());
                stepDataDTO.setActionTime(new Timestamp(System.currentTimeMillis()));
                stepDataDTO.setWFInstanceId(instance.getWFInstanceId());
                stepDataDTO.setUserData(instance.getBusinessKey());
                stepDataDTO.setWfType(instance.getWfType());
                stepDataDTO.setWfCode(instance.getWfCode());

                // 获取工作流
                BaseWorkFlowDTO baseWorkFlowDTO = this.getSystemRuntime().getBaseWorkFlowService().get(instance.getUserData());
                stepDataDTO = BaseWorkFlowStepDataUtil.processWfStepData(baseWorkFlowDTO, stepDataDTO, instance, false);

                this.getSystemRuntime().getWFStepDataService().create(stepDataDTO);
            } catch (Throwable throwable) {
                throw new SystemRuntimeException(null, "保存流程步骤数据失败");
            }
        }

        //工作流抄送角色
        if (event.getExecution().getCurrentFlowElement() instanceof UserTask) {
            UserTask userTask = (UserTask) event.getExecution().getCurrentFlowElement();
            String procFunc = WFConst.getParam(userTask, "form", "procfunc");
            if (!StringUtils.isEmpty(procFunc) && procFunc.contains("sendcopy")) {
                String sendCopyRoles = WFConst.getParam(userTask, "form", "senduser");
                if (!StringUtils.isEmpty(sendCopyRoles)) {
                    String sendCopyUsers = baseSystemGatewayWFUtils.getGroupUsers(sendCopyRoles, event.getExecution());
                    if (!StringUtils.isEmpty(sendCopyUsers)) {
                        Set<String> sendCopyUserIds = new HashSet<>(Arrays.asList(sendCopyUsers.split(",")));
                        //获取当前节点任务
                        List<Task> tasks = taskService.createTaskQuery().processInstanceId(event.getProcessInstanceId()).list();
                        if (ObjectUtils.isEmpty(tasks)) {
                            throw new SystemRuntimeException(null, "未能获取到[%s]运行任务");
                        }
                        String strUserIds = String.join(";", sendCopyUserIds);
                        Task task = tasks.get(0);
                        Object procDefKey = event.getExecution().getVariable("processdefkey");
                        Object procBusinessKey = event.getExecution().getVariable("processbusinesskey");
                        String processDefKey = procDefKey == null ? "" : String.valueOf(procDefKey);
                        String processBusinessKey = procBusinessKey == null ? "" : String.valueOf(procBusinessKey);
                        //创建tps抄送任务
                        SysTodo sendCopyTask = new SysTodo();
                        sendCopyTask.setTitle(task.getDescription());
                        sendCopyTask.setTodotype(WFConst.TPS_SENDCOPY);
                        sendCopyTask.setUserid(strUserIds);
                        sendCopyTask.setBizkey(task.getCategory());
                        sendCopyTask.setBiztype(String.valueOf(entityName));
                        sendCopyTask.setParam01(task.getId());
                        sendCopyTask.setParam02(processDefKey);
                        sendCopyTask.setParam03(task.getTaskDefinitionKey());
                        sendCopyTask.setClobparam01(processBusinessKey);
//                        tpsServiceClient.createSendCopyTask(sendCopyTask);
                        log.debug("正在生成抄送任务，抄送用户为:[{}]", strUserIds);
                    }
                }
            }
        }
    }

    /*** 判断FailOnException是否为真
 * @return 返回布尔值结果
 */
    @Override
    public boolean isFailOnException() {
        return false;
    }

    /*** 执行getModelStepById操作
 * @param definitionid 唯一标识符字符串
 * @return 返回Map<String,UserTask>类型的映射
 */
    public Map<String, UserTask> getModelStepById(String definitionid) {
        Map<String, UserTask> userTasks = new HashMap<String, UserTask>();
        Map<String, UserTask> map = new HashMap<>();
        for (FlowElement f : repositoryService.getBpmnModel(definitionid).getMainProcess().getFlowElements()) {
            if (f instanceof UserTask) {
                map.put(f.getId(), (UserTask) f);
            }
        }
        List<Map.Entry<String, UserTask>> infoIds = new ArrayList<Map.Entry<String, UserTask>>(map.entrySet());
        Collections.sort(infoIds, new Comparator<Map.Entry<String, UserTask>>() {
            public int compare(Map.Entry<String, UserTask> o1, Map.Entry<String, UserTask> o2) {
                String p1 = o1.getKey();
                String p2 = o2.getKey();
                return p1.compareTo(p2);
            }
        });
        for (Map.Entry<String, UserTask> entity : infoIds) {
            userTasks.put(entity.getKey(), entity.getValue());
        }
        return userTasks;
    }


    /*** 执行getModelStepByKey操作
 * @param definitionkey 字符串参数
 * @return 返回Map<String,UserTask>类型的映射
 */
    public Map<String, UserTask> getModelStepByKey(String definitionkey) {
        Map<String, UserTask> allTask = new HashMap<String, UserTask>();
        List<ProcessDefinition> list = repositoryService.createProcessDefinitionQuery().processDefinitionKey(definitionkey).orderByProcessDefinitionVersion().desc().list();
        boolean blastest = true;
        for (ProcessDefinition def : list) {
            Map<String, UserTask> userTasks = getModelStepById(def.getId());
            if (blastest) {
                allTask.putAll(userTasks);
                blastest = false;
            } else {
                for (String key : userTasks.keySet()) {
                    if (!allTask.containsKey(key)) {
                        String taskName = userTasks.get(key).getName() + "-历史版本v" + def.getVersion();
                        userTasks.get(key).setName(taskName);
                        allTask.put(key, userTasks.get(key));
                    }
                }
            }
        }
        return allTask;
    }

    /**
     * 流程表单
     *
     * @return
     */
    public IEntityDTO getFuncWay(Task task, String funcType, Map<String, String> attributes) {
        return null;
//        WFTaskWayDTO way = null;
//        try {
//            if (!StringUtils.isEmpty(funcType)) {
//                ProcFunction function = ProcFunction.valueOf(funcType.toUpperCase());
//                if (function != null) {
//                    way = new WFTaskWayDTO();
//                    way.set("type", function.value);
//                    way.setSequenceFlowName(function.text);
//                    way.setTaskId(task.getId());
//                    way.setTaskDefinitionKey(task.getTaskDefinitionKey());
//                    if (!ObjectUtils.isEmpty(attributes)) {
//                        if (function == ProcFunction.ADDSTEPBEFORE) {
//                            if (attributes.containsKey("process-utilform")) {
//                                way.set("sequenceFlowForm", attributes.get("process-utilform"));
//                            }
//                            if (attributes.containsKey("process-mobutilform")) {
//                                way.set("sequenceFlowMobForm", attributes.get("process-mobutilform"));
//                            }
//                            if (attributes.containsKey("process-utilformname")) {
//                                way.setSequenceFlowName(attributes.get("process-utilformname"));
//                            }
//                            if (attributes.containsKey("process-mobutilformname")) {
//                                way.setSequenceFlowName(attributes.get("process-mobutilformname"));
//                            }
//                        } else if (function == ProcFunction.ADDSTEPAFTER) {
//                            if (attributes.containsKey("process-util2form")) {
//                                way.set("sequenceFlowForm", attributes.get("process-util2form"));
//                            }
//                            if (attributes.containsKey("process-mobutil2form")) {
//                                way.set("sequenceFlowMobForm", attributes.get("process-mobutil2form"));
//                            }
//                            if (attributes.containsKey("process-util2formname")) {
//                                way.setSequenceFlowName(attributes.get("process-util2formname"));
//                            }
//                            if (attributes.containsKey("process-mobutil2formname")) {
//                                way.setSequenceFlowName(attributes.get("process-mobutil2formname"));
//                            }
//                        } else if (function == ProcFunction.REASSIGN) {
//                            if (attributes.containsKey("process-util3form")) {
//                                way.set("sequenceFlowForm", attributes.get("process-util3form"));
//                            }
//                            if (attributes.containsKey("process-mobutil3form")) {
//                                way.set("sequenceFlowMobForm", attributes.get("process-mobutil3form"));
//                            }
//                            if (attributes.containsKey("process-util3formname")) {
//                                way.setSequenceFlowName(attributes.get("process-util3formname"));
//                            }
//                            if (attributes.containsKey("process-mobutil3formname")) {
//                                way.setSequenceFlowName(attributes.get("process-mobutil3formname"));
//                            }
//                        }
//                    }
//
//                }
//            }
//        } catch (IllegalArgumentException e) {
//            return null;
//        }
//        return way;
    }

//    public Serializable getDefaultKey(WFProcessInstanceDTO instance) {
//        if ((!ObjectUtils.isEmpty(instance.getDCSystemId())) && (!ObjectUtils.isEmpty(instance.getEntityId())) && (!ObjectUtils.isEmpty(instance.getBusinessKey())))
//            return DigestUtils.md5DigestAsHex(String.format("%s||%s||%s", instance.getDCSystemId(), instance.getEntityId(), instance.getBusinessKey()).getBytes());
//        return null;
//    }
}