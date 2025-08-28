package com.deloitte.tms.base.core.runtime.workflow;

import net.ibizsys.central.r8.security.AuthTokenUtil;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.wf.util.domain.WFInstance;
import net.ibizsys.central.r8.wf.util.domain.WFProcessNode;
import net.ibizsys.central.r8.wf.util.domain.WFTaskWay;
import net.ibizsys.runtime.SystemRuntimeException;
import org.flowable.bpmn.model.*;
import org.flowable.common.engine.api.identity.AuthenticationContext;
import org.flowable.common.engine.impl.identity.UserIdAuthenticationContext;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

public class WFConst {

    /**
     * 上下文参数
     */
    public final static String ACTIVEDATA = "activedata";

    /**
     * 加签用户
     */
    public final static String BEFORESIGN_USER = "srfwfannotator";

    /**
     * 转办用户
     */
    public final static String REASSIGN_USER = "srfwftransferor";

    /**
     * 转办用户
     */
    public final static String WFSENDCOPY = "srfwfcc";

    /**
     * 排序属性
     */
    public final static String WFORDER = "srfwforderandreverse";

    /**
     * 审批意见
     */
    public final static String WFMEMO = "srfwfmemo";

    /**
     * 工作流超时
     */
    public final static String WFTIMTOUT = "srfwftimeout";

    /**
     * 超时属性时间格式
     */
    public final static String WFTIMTOUT_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 工作流权限（拒绝访问）
     */
    public static final Integer DENY = -1;
    /**
     * 工作流权限（只读）
     */
    public static final Integer READ = 1;
    /**
     * 工作流权限（读写）
     */
    public static final Integer UPDATE = 3;

    public static final String  TPS_WFTASK = "WFTASK";

    public static final String  TPS_SENDCOPY = "WFCC";


    /**
     * 将流程表单设置到请求头中
     *
     * @param userTask
     */
    public static void setProcessForm(UserTask userTask) {
        Object objReq = RequestContextHolder.currentRequestAttributes();
        if (!ObjectUtils.isEmpty(objReq) && objReq instanceof ServletRequestAttributes) {
            ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest req = attr.getRequest();
            Map<String, String> attributes = getAllParam(userTask, "form");
            if (!ObjectUtils.isEmpty(attributes)) {
                for (Map.Entry<String, String> entry : attributes.entrySet()) {
                    req.setAttribute(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    /**
     * 设置流程表单
     *
     * @param sequenceFlow
     * @param way
     */
    public static void setTaskWayForm(SequenceFlow sequenceFlow, WFTaskWay way) {
        Map<String, String> attributes = getAllParam(sequenceFlow, "form");
        if (!ObjectUtils.isEmpty(attributes)) {
            for (Map.Entry<String, String> entry : attributes.entrySet()) {
                way.set(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 获取流程节点指定参数
     *
     * @param element
     * @param property
     * @param attribute
     * @return
     */
    public static String getParam(FlowElement element, String property, String attribute) {
        List<ExtensionElement> formProps = element.getExtensionElements().get(property);
        if (formProps == null) {
            return null;
        }
        for (ExtensionElement prop : formProps) {
            if (prop.getAttributes() == null) {
                return null;
            }
            Map<String, List<ExtensionAttribute>> attributes = prop.getAttributes();
            if (attributes.containsKey(attribute)) {
                return ObjectUtils.isEmpty(attributes.get(attribute)) ? null : String.valueOf(attributes.get(attribute).get(0).getValue());
            }
        }
        return null;
    }

    /**
     * 获取流程节点所有参数
     *
     * @param element
     * @param property
     * @return
     */
    public static Map<String, String> getAllParam(FlowElement element, String property) {
        Map<String, String> params = new HashMap();
        if(element == null){
            throw new SystemRuntimeException(null,"获取流程节点参数失败");
        }
        List<ExtensionElement> formProps = element.getExtensionElements().get(property);
        if (formProps == null) {
            return null;
        }
        for (ExtensionElement prop : formProps) {
            if (prop.getAttributes() == null) {
                return null;
            }
            Map<String, List<ExtensionAttribute>> attributes = prop.getAttributes();
            for (String attribute : attributes.keySet()) {
                if (!ObjectUtils.isEmpty(attributes.get(attribute))) {
                    params.put(attribute, attributes.get(attribute).get(0).getValue());
                }
            }
        }
        return params;
    }

    /**
     * 流程表单
     *
     * @return
     */
    public static WFTaskWay getFuncWay(Task task, String funcType, Map<String, String> attributes) {
        WFTaskWay way = null;
        try {
            if (!StringUtils.isEmpty(funcType)) {
                ProcFunction function = ProcFunction.valueOf(funcType.toUpperCase());
                if (function != null) {
                    way = new WFTaskWay();
                    way.set("type", function.value);
                    way.setSequenceflowname(function.text);
                    way.setTaskid(task.getId());
                    way.setTaskdefinitionkey(task.getTaskDefinitionKey());
                    if (!ObjectUtils.isEmpty(attributes)) {
                        if (function == ProcFunction.ADDSTEPBEFORE) {
                            if (attributes.containsKey("process-utilform")) {
                                way.set("sequenceFlowForm", attributes.get("process-utilform"));
                            }
                            if (attributes.containsKey("process-mobutilform")) {
                                way.set("sequenceFlowMobForm", attributes.get("process-mobutilform"));
                            }
                            if (attributes.containsKey("process-utilformname")) {
                                way.setSequenceflowname(attributes.get("process-utilformname"));
                            }
                            if (attributes.containsKey("process-mobutilformname")) {
                                way.setSequenceflowname(attributes.get("process-mobutilformname"));
                            }
                        } else if (function == ProcFunction.ADDSTEPAFTER) {
                            if (attributes.containsKey("process-util2form")) {
                                way.set("sequenceFlowForm", attributes.get("process-util2form"));
                            }
                            if (attributes.containsKey("process-mobutil2form")) {
                                way.set("sequenceFlowMobForm", attributes.get("process-mobutil2form"));
                            }
                            if (attributes.containsKey("process-util2formname")) {
                                way.setSequenceflowname(attributes.get("process-util2formname"));
                            }
                            if (attributes.containsKey("process-mobutil2formname")) {
                                way.setSequenceflowname(attributes.get("process-mobutil2formname"));
                            }
                        } else if (function == ProcFunction.REASSIGN) {
                            if (attributes.containsKey("process-util3form")) {
                                way.set("sequenceFlowForm", attributes.get("process-util3form"));
                            }
                            if (attributes.containsKey("process-mobutil3form")) {
                                way.set("sequenceFlowMobForm", attributes.get("process-mobutil3form"));
                            }
                            if (attributes.containsKey("process-util3formname")) {
                                way.setSequenceflowname(attributes.get("process-util3formname"));
                            }
                            if (attributes.containsKey("process-mobutil3formname")) {
                                way.setSequenceflowname(attributes.get("process-mobutil3formname"));
                            }
                        }
                    }

                }
            }
        } catch (IllegalArgumentException e) {
            return null;
        }
        return way;
    }

    /**
     * 流程辅助功能
     *
     * @param userTask
     * @return
     */
    public static List<WFTaskWay> getProcessFunc(Task task, UserTask userTask) {
        List<WFTaskWay> taskWays = new ArrayList<>();
        String procFuncs = getParam(userTask, "form", "procfunc");
        if (!StringUtils.isEmpty(procFuncs)) {
            Map<String, String> attributes = getAllParam(userTask, "form");
            if (procFuncs != null) {
                for (String func : procFuncs.split(";")) {
                    WFTaskWay taskWay = getFuncWay(task, func, attributes);
                    if (taskWay != null) {
                        taskWays.add(taskWay);
                    }
                }
            }
        }
        return taskWays;
    }

    /**
     * 根据 DelegateExecution 获取工作流实例
     *
     * @param execution
     * @return
     */
    public static WFInstance getInstance(DelegateExecution execution) {
        if (execution == null && !(execution instanceof ExecutionEntityImpl)) {
            return null;
        }
        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        WFInstance instance = new WFInstance();
        instance.setProcessdefinitionkey(entity.getProcessDefinitionKey());
        instance.setBusinesskey(entity.getProcessInstanceBusinessKey());
        WFProcessNode node = new WFProcessNode();
        node.setProcessdefinitionkey(entity.getProcessDefinitionKey());
        node.setUsertaskid(entity.getActivityId());
        node.setUsertaskname(entity.getActivityName());
        FlowElement element = entity.getCurrentFlowElement();
        if (element != null) {
            Map<String, String> params = getAllParam(element, "form");
            if (!ObjectUtils.isEmpty(params)) {
                node.set("params", params);
            }
        }
        instance.set("usertask", node);
        return instance;
    }

    /**
     * 获取连接线条件 （all/any/all|role:any）
     *
     * @param execution
     * @param flowId
     * @return
     */
    public static String getNextCond(DelegateExecution execution, Object flowId) {
        if (!ObjectUtils.isEmpty(execution.getCurrentFlowElement()) && execution.getCurrentFlowElement() instanceof UserTask) {
            UserTask userTask = (UserTask) execution.getCurrentFlowElement();
            for (SequenceFlow flow : userTask.getOutgoingFlows()) {
                if (flowId.equals(flow.getId())) {
                    return getParam(flow, "form", "nextCondition");
                }
            }
        }
        return null;
    }

    /**
     * 获取用户信息
     *
     * @return
     */
    public static AuthenticationContext createAuthenticationContext() {
        UserIdAuthenticationContext context = new UserIdAuthenticationContext();
        AuthenticationUser user = AuthenticationUser.getAuthenticationUser();
        FlowUser principal = new FlowUser();
        principal.setUser(user);
        String token = "";
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            HttpServletRequest request = requestAttributes.getRequest();
            Object tk = request.getHeader("Authorization");
            if (tk != null) {
                token = tk.toString();
            }
        }
        if (StringUtils.isEmpty(token)) {
            AuthTokenUtil jwtTokenUtil = SpringContextHolder.getBean(AuthTokenUtil.class);
            try {
                token = "Bearer " + jwtTokenUtil.generateToken(user);
            } catch (Exception e) {
                throw new SystemRuntimeException(null, "流程处理构造用户上下文发生错误", e);
            }
        }

        principal.setToken(token);
        principal.setOrg(user.getOrgid());
        principal.setDept(user.getDeptid());
        principal.setSystem(user.getSrfsystemid());
        context.setPrincipal(principal);
        return context;
    }

    /*** 执行getModelStepByKey操作
 * @param definitionkey 字符串参数
 * @return 返回Map<String,UserTask>类型的映射
 */
    public static Map<String, UserTask> getModelStepByKey(String definitionkey) {
        RepositoryService repositoryService = SpringContextHolder.getBean(RepositoryService.class);
        Map<String, UserTask> allTask = new HashMap<>();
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

    /*** 执行getModelStepById操作
 * @param definitionid 唯一标识符字符串
 * @return 返回Map<String,UserTask>类型的映射
 */
    public static Map<String, UserTask> getModelStepById(String definitionid) {
        RepositoryService repositoryService = SpringContextHolder.getBean(RepositoryService.class);
        Map<String, UserTask> userTasks = new HashMap<>();
        Map<String, UserTask> map = new HashMap<>();
        for (FlowElement f : repositoryService.getBpmnModel(definitionid).getMainProcess().getFlowElements()) {
            if (f instanceof UserTask) {
                map.put(f.getId(), (UserTask) f);
            }
        }
        List<Map.Entry<String, UserTask>> infoIds = new ArrayList<>(map.entrySet());
        infoIds.sort((o1, o2) -> {
            String p1 = o1.getKey();
            String p2 = o2.getKey();
            return p1.compareTo(p2);
        });
        for (Map.Entry<String, UserTask> entity : infoIds) {
            userTasks.put(entity.getKey(), entity.getValue());
        }
        return userTasks;
    }
}
