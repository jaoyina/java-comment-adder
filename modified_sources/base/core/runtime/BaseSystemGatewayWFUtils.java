package com.deloitte.tms.base.core.runtime;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deloitte.tms.base.core.demodel.dto.DataEntityDTO;
import com.deloitte.tms.base.core.demodel.service.IDataEntityService;
import com.deloitte.tms.base.core.jobs.dto.JobsInfoDTO;
import com.deloitte.tms.base.core.jobs.service.IJobsInfoService;
import com.deloitte.tms.base.core.runtime.util.RuleUtils;
import com.deloitte.tms.base.core.runtime.workflow.FlowUser;
import com.deloitte.tms.base.core.runtime.workflow.ProcFunction;
import com.deloitte.tms.base.core.runtime.workflow.TaskType;
import com.deloitte.tms.base.core.runtime.workflow.WFConst;
import com.deloitte.tms.base.core.runtime.workflow.dto.WFTaskDTO;
import com.deloitte.tms.base.core.runtime.workflow.mapper.WFCoreMapper;
import com.deloitte.tms.base.core.runtime.workflow.security.SecurityUtils;
import com.deloitte.tms.base.core.wf.dto.*;
import com.deloitte.tms.base.core.wf.service.IWFUserGroupDetailService;
import com.deloitte.tms.base.core.wf.service.IWFUserGroupService;
import com.deloitte.tms.base.core.wf.service.IWFWorkListService;
import com.deloitte.tms.base.core.wf.service.IWFWorkflowService;
import com.deloitte.tms.core.constants.CommonConstants;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.ibizsys.central.dataentity.IDataEntityRuntime;
import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.IR8SystemGatewayWFUtils;
import net.ibizsys.central.r8.ou.util.domain.Emp;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.r8.wf.IR8WFRoleRuntime;
import net.ibizsys.central.r8.wf.WFTaskSearchContext;
import net.ibizsys.central.r8.wf.util.domain.WFInstance;
import net.ibizsys.central.r8.wf.util.domain.WFProcessDefinition;
import net.ibizsys.central.r8.wf.util.domain.WFProcessNode;
import net.ibizsys.central.r8.wf.util.domain.WFTaskWay;
import net.ibizsys.central.util.EntityDTO;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.wf.IPSWFRole;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.backend.SysBackendTaskPredefinedTypes;
import net.ibizsys.runtime.backend.SysBackendTaskTypes;
import net.ibizsys.runtime.dataentity.action.CheckKeyStates;
import net.ibizsys.runtime.util.*;
import net.ibizsys.runtime.wf.IWFRoleRuntime;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.*;
import org.flowable.common.engine.impl.identity.Authentication;
import org.flowable.editor.language.json.converter.BpmnJsonConverter;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.DeploymentBuilder;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.identitylink.service.impl.persistence.entity.IdentityLinkEntity;
import org.flowable.task.api.DelegationState;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.ui.modeler.domain.AbstractModel;
import org.flowable.ui.modeler.domain.Model;
import org.flowable.ui.modeler.model.AppDefinitionRepresentation;
import org.flowable.ui.modeler.model.ModelKeyRepresentation;
import org.flowable.ui.modeler.model.ModelRepresentation;
import org.flowable.ui.modeler.serviceapi.AppDefinitionService;
import org.flowable.ui.modeler.serviceapi.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.expression.MapAccessor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.expression.spel.SpelParseException;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import javax.annotation.Priority;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Priority(100)
public class BaseSystemGatewayWFUtils implements IR8SystemGatewayWFUtils {
	private static final ILogger log = LoggerFactory.getLogger(BaseSystemGatewayWFUtils.class);

	@Autowired
	private IR8SystemGateway iR8SystemGateway;

	@Autowired
	@Lazy
	private RepositoryService repositoryService;

	@Autowired
	@Lazy
	private ModelService modelService;

	@Autowired
	@Lazy
	private AppDefinitionService appDefinitionService;

	@Autowired
	@Lazy
	private RuntimeService runtimeService;

	@Autowired
	@Lazy
	private TaskService taskService;

	@Autowired
	private WFCoreMapper wfCoreMapper;

	@Autowired
	private IWFWorkflowService iWFWorkflowService;

	@Autowired
	private IWFUserGroupService iWFUserGroupService;

	@Autowired
	private IWFWorkListService iWFWorkListService;

	@Autowired
	private IDataEntityService iDataEntityService;

	private final BpmnXMLConverter bpmnXMLConverter = new BpmnXMLConverter();

	private final BpmnJsonConverter bpmnJsonConverter = new BpmnJsonConverter();

	private final ExpressionParser parser = new SpelExpressionParser();

	protected static ObjectMapper MAPPER = new ObjectMapper();

	/*** 执行wfDeploy操作
 * @param bpmnfiles 文件对象
 * @return 返回布尔值结果
 */
	@Override
	public boolean wfDeploy(List<Map<String, Object>> bpmnfiles) {
		boolean result = false;
		if (!bpmnfiles.isEmpty()) {
			for (Map<String, Object> bpmnfile : bpmnfiles) {
				for (Map.Entry<String, Object> entry : bpmnfile.entrySet()) {
					try {
						result = wfdeploy(entry.getKey(), String.valueOf(entry.getValue()));
					} catch (Exception e) {
						throw new SystemRuntimeException(null, String.format("部署流程失败：%s", e.getMessage()));
					}
				}
			}
		}
		return result;
	}

	/*** 执行wfdeploy操作
 * @param bpmnFileName 名称
 * @param bpmnModel 字符串参数
 * @return 返回布尔值结果
 */
	public synchronized boolean wfdeploy(String bpmnFileName, String bpmnModel) {
		log.info("部署流程[{}]:{}", bpmnFileName, bpmnModel);
		StringBuilder deployInfo = new StringBuilder();
		if (StringUtils.isEmpty(bpmnModel)) {
			log.error(String.format("解析失败，无法获取流程文件[%s]", bpmnFileName));
			deployInfo.append(String.format("解析失败，无法获取流程文件[%s] \r\n", bpmnFileName));
			return false;
		}

		String[] params = bpmnFileName.split(":");
		if (params.length != 3) {
			log.error(bpmnFileName + "流程配置Key有误");
			deployInfo.append(bpmnFileName).append("解析失败，没有发布系统配置").append("\r\n");
			return false;
		}

		String system = params[0];
		String workflowCodeName = params[1];
		String workflowVersion = params[2];

		XMLStreamReader reader = null;
		try {
			XMLInputFactory factory = XMLInputFactory.newInstance();
			factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
			factory.setProperty(XMLInputFactory.SUPPORT_DTD, true);
			reader = factory.createXMLStreamReader(new ByteArrayInputStream(bpmnModel.getBytes()));
			BpmnModel model = bpmnXMLConverter.convertToBpmnModel(reader);
			List<Process> processes = model.getProcesses();
			Process curProcess;
			if (CollectionUtils.isEmpty(processes)) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "解析失败，没有找到流程配置信息");
			}
			curProcess = model.getMainProcess();
			String bookings = "";
			String refgroups = "";
			if (!curProcess.getExtensionElements().containsKey("field")) {
				log.error(bpmnFileName + "没有实体订阅");
				throw new SystemRuntimeException(this.getSystemRuntime(), bpmnFileName + "解析失败，没有实体订阅配置");
			}
			Map<String, String> bookingapps = new HashMap<>();
			Map<String, String> bookingmobs = new HashMap<>();
			for (ExtensionElement field : curProcess.getExtensionElements().get("field")) {
				if ("bookings".equals(field.getAttributes().get("name").get(0).getValue())) {
					bookings = field.getChildElements().get("string").get(0).getElementText();
				}
				if ("refgroups".equals(field.getAttributes().get("name").get(0).getValue())) {
					refgroups = field.getChildElements().get("string").get(0).getElementText();
				}
				if ("isvalid".equals(field.getAttributes().get("name").get(0).getValue())) {
				}
				if (field.getAttributes().get("name").get(0).getValue().startsWith("bookingapps_")) {
					String bookingapp = field.getChildElements().get("string").get(0).getElementText();
					if (!StringUtils.isEmpty(bookingapp)) {
						String[] arr = field.getAttributes().get("name").get(0).getValue().split("_");
						if (arr.length > 1) {
							bookingapps.put(arr[1], bookingapp);
						}
					}
				}
				if (field.getAttributes().get("name").get(0).getValue().startsWith("bookingmobs_")) {
					String bookingmob = field.getChildElements().get("string").get(0).getElementText();
					if (!StringUtils.isEmpty(bookingmob)) {
						String[] arr = field.getAttributes().get("name").get(0).getValue().split("_");
						if (arr.length > 1) {
							bookingmobs.put(arr[1], bookingmob);
						}
					}
				}
			}
			if (StringUtils.isEmpty(bookings)) {
				log.error(bpmnFileName + "没有实体订阅");
				throw new SystemRuntimeException(this.getSystemRuntime(), bpmnFileName + "没有实体订阅");
			}
			if (!StringUtils.isEmpty(refgroups)) {
				// TODO 创建用户组
				List<WFUserGroupDTO> listGroup = new ArrayList<>();
				for (String refgroup : refgroups.split(",")) {
					String[] groupParam = refgroup.split("[\\|]");
					if (groupParam.length == 3) {
						WFUserGroupDTO wfGroup = new WFUserGroupDTO();
						wfGroup.setWFUserGroupId(KeyValueUtils.genUniqueId(system, groupParam[0]));
						wfGroup.setWFUserGroupName(groupParam[1]);
						wfGroup.setTag(groupParam[0]);
						wfGroup.setType(groupParam[2]);
						wfGroup.setSystem(system);
						iWFUserGroupService.save(wfGroup);
						listGroup.add(wfGroup);
					}
				}
			}
			Integer version = Integer.parseInt(workflowVersion);
			ModelKeyRepresentation appKeyInfo = modelService.validateModelKey(null, AbstractModel.MODEL_TYPE_APP,
					system);
			if (!appKeyInfo.isKeyAlreadyExists()) {
				ModelRepresentation modelRepresentation = new ModelRepresentation();
				modelRepresentation.setKey(system);
				modelRepresentation.setName(system);
				modelRepresentation.setModelType(AbstractModel.MODEL_TYPE_APP);
				String json = modelService.createModelJson(modelRepresentation);
				appKeyInfo.setId(modelService
						.createModel(modelRepresentation, json, SecurityUtils.getCurrentUserObject()).getId());
			}
			AppDefinitionRepresentation appModel = appDefinitionService.getAppDefinition(appKeyInfo.getId());
			boolean bchange = false;

			for (String booking : bookings.split(",")) {
				// 模型校验
				String workflowModelCheckKey = KeyValueUtils.genMD5Ex(bpmnModel);
				// 标记实例中 系统流程 key
				String processDefinitionKey = KeyValueUtils.genUniqueId(system, workflowCodeName, workflowModelCheckKey,
						workflowVersion, booking);
				WFWorkflowDTO old = new WFWorkflowDTO();
				old.setWFWorkflowId(processDefinitionKey);
				if (CheckKeyStates.EXIST == iWFWorkflowService.checkKey(old)) {
//                    old = iWFWorkflowService.get(processDefinitionKey);
					continue;
				}
				// 平台流程版本没有变化 但是流程模型发生变化,对应到flowable中也是新的流程
				// WFWorkflow对应的version需要删除,生成新的WFWorkflow
				if (true) {
					SearchContextDTO ctx = new SearchContextDTO();
					ctx.eq(IWFWorkflowService.FIELD_SYSTEM, system);
					ctx.eq(IWFWorkflowService.FIELD_WFWORKFLOWNAME, workflowCodeName);
					ctx.eq(IWFWorkflowService.FIELD_WFVERSION, version);
					List<WFWorkflowDTO> existsWorkflows = iWFWorkflowService.selectDefault(ctx);
					for (WFWorkflowDTO existsWorkflow : existsWorkflows) {
						existsWorkflow.setWFState(2);
						iWFWorkflowService.update(existsWorkflow);
					}

				}
				WFWorkflowDTO wfWorkflowDTO = new WFWorkflowDTO();
				wfWorkflowDTO.setWFWorkflowId(processDefinitionKey);
				wfWorkflowDTO.setWFWorkflowName(workflowCodeName);
				wfWorkflowDTO.setSystem(system);
				wfWorkflowDTO.setWFVersion(version);
				wfWorkflowDTO.setDataEntity(booking);
//                if (bookingapps.containsKey(booking)) {
//                    String[] arr = bookingapps.get(booking).split(",");
//                    String serviceIds = "";
//                    for (String str : arr) {
//                        if (StringUtils.isEmpty(str)) {
//                            continue;
//                        }
//                        if (!StringUtils.isEmpty(serviceIds)) {
//                            serviceIds += ",";
//                        }
//                        serviceIds = serviceIds + system + "-" + str;
//                    }
//                    wfWorkflowDTO.setWebServiceIds(serviceIds);
//                }
//                if (bookingmobs.containsKey(booking)) {
//                    String[] arr = bookingmobs.get(booking).split(",");
//                    String serviceIds = "";
//                    for (String str : arr) {
//                        if (StringUtils.isEmpty(str)) {
//                            continue;
//                        }
//                        if (!StringUtils.isEmpty(serviceIds)) {
//                            serviceIds += ",";
//                        }
//                        serviceIds = serviceIds + system + "-" + str;
//                    }
//                    wfWorkflowDTO.setMobileServiceIds(serviceIds);
//                }

				// 准备部署流程文件
				// 设置 部署流程 中的 流程 id
				curProcess.setId(processDefinitionKey);
				byte[] bs = bpmnXMLConverter.convertToXML(model);
				String bmpmfileId = DigestUtils.md5DigestAsHex(bs);

				String fileRoot = SpringContextHolder.getApplicationContext().getEnvironment()
						.getProperty("ibiz.filePath", "/app/file/");
				String fileFullPath = fileRoot + "ibizutil" + File.separator + bmpmfileId + File.separator
						+ processDefinitionKey + ".bpmn20.xml";
				File file = new File(fileFullPath);
				File parent = new File(file.getParent());
				if (!parent.exists()) {
					parent.mkdirs();
				}
				try(FileOutputStream out = new FileOutputStream(fileFullPath)) {
					out.write(bs);
				}
				ObjectNode modelNode = bpmnJsonConverter.convertToJson(model);
				ModelRepresentation demodel = new ModelRepresentation();
				demodel.setKey(processDefinitionKey);
				demodel.setName(curProcess.getName());
				demodel.setDescription(curProcess.getDocumentation());
				demodel.setModelType(AbstractModel.MODEL_TYPE_BPMN);
				ModelKeyRepresentation modelKeyInfo = modelService.validateModelKey(null, AbstractModel.MODEL_TYPE_BPMN,
						processDefinitionKey);
				Model newModel;

				if (!modelKeyInfo.isKeyAlreadyExists()) {
					newModel = modelService.createModel(demodel, modelNode == null ? "" : modelNode.toString(),
							SecurityUtils.getCurrentUserObject());
				} else {
					newModel = modelService.saveModel(modelKeyInfo.getId(), curProcess.getName(), processDefinitionKey,
							curProcess.getDocumentation(), modelNode == null ? "" : modelNode.toString(), true, "",
							SecurityUtils.getCurrentUserObject());
				}

//                boolean replace = false;
//                if (appModel.getDefinition() != null && appModel.getDefinition().getModels() != null) {
//                    for (AppModelDefinition appdef : appModel.getDefinition().getModels()) {
//                        if (appdef.getId().equals(newModel.getId())) {
//                            appdef.setName(newModel.getName());
//                            appdef.setVersion(newModel.getVersion());
//                            appdef.setLastUpdated(newModel.getLastUpdated());
//                            appdef.setLastUpdatedBy(newModel.getLastUpdatedBy());
//                            appdef.setDescription(newModel.getDescription());
//                            replace = true;
//                            bchange = true;
//                        }
//                    }
//                }
//                if (!replace) {
//                    AppModelDefinition appdef = new AppModelDefinition();
//                    appdef.setId(newModel.getId());
//                    appdef.setName(newModel.getName());
//                    appdef.setVersion(newModel.getVersion());
//                    appdef.setCreatedBy(newModel.getCreatedBy());
//                    appdef.setModelType(newModel.getModelType());
//                    appdef.setLastUpdated(newModel.getLastUpdated());
//                    appdef.setLastUpdatedBy(newModel.getLastUpdatedBy());
//                    appdef.setDescription(newModel.getDescription());
//                    if (appModel.getDefinition() != null && appModel.getDefinition().getModels() == null) {
//                        appModel.getDefinition().setModels(new ArrayList<>());
//                    }
//                    appModel.getDefinition().getModels().add(appdef);
//                    bchange = true;
//                }

				DeploymentBuilder deploymentBuilder = repositoryService.createDeployment().name(curProcess.getName())
						.key(processDefinitionKey).disableSchemaValidation()
						.addInputStream(fileFullPath, new ByteArrayInputStream(bs));

				Deployment deployment = deploymentBuilder.deploy();
				wfWorkflowDTO.setWFLogicName(curProcess.getName());
				wfWorkflowDTO.setWFState(1);
				wfWorkflowDTO.setWFModel(
						"[{\"id\":\"" + bmpmfileId + "\",\"name\":\"" + processDefinitionKey + ".bpmn20.xml\"}]");
				wfWorkflowDTO.setMD5Check(bmpmfileId);
				iWFWorkflowService.save(wfWorkflowDTO);

				log.info("部署流程 name:" + curProcess.getName() + " key " + deployment.getKey() + " deploy " + deployment);
				deployInfo.append(curProcess.getName()).append(" key:").append(processDefinitionKey).append("，部署成功").append("\r\n");

			}
//            if (bchange) {
//                AppDefinitionSaveRepresentation savemodel = new AppDefinitionSaveRepresentation();
//                savemodel.setPublish(false);
//                savemodel.setAppDefinition(appModel);
//                appDefinitionService.updateAppDefinition(appModel.getId(), savemodel);
//            }
			return true;
		} catch (Throwable e) {
			throw new SystemRuntimeException(this.getSystemRuntime(), bpmnFileName + "BPMN模型创建流程异常" + e.getMessage());
		} finally {
			try {
				if(reader != null) {
					reader.close();
				}
			} catch (XMLStreamException e) {
			}
		}
	}

	/*** 执行getWFProcessDefinitions操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @return 返回List<WFProcessDefinition>类型的列表
 */
	@Override
	public List<WFProcessDefinition> getWFProcessDefinitions(String system, String appname, String entity) {
		SearchContextDTO ctx = new SearchContextDTO().eq(IWFWorkflowService.FIELD_WFSTATE, 1)
				.eq(IWFWorkflowService.FIELD_SYSTEM, system).eq(IWFWorkflowService.FIELD_DATAENTITY, entity);
		ctx.setPageable(PageRequest.of(1, Integer.MAX_VALUE));
		ctx.setPageSort(Sort.by(Sort.Order.desc(IWFWorkflowService.FIELD_WFVERSION)));
		List<WFProcessDefinition> wfProcessDefinitions = new ArrayList<>();
		try {
			List<WFWorkflowDTO> wfProcessDefinitionDTOS = iWFWorkflowService.selectDefault(ctx);
			wfProcessDefinitionDTOS.stream().forEach(dto -> {
				WFProcessDefinition wfProcessDefinition = new WFProcessDefinition();
				wfProcessDefinition.setDefinitionkey(dto.getWFWorkflowId());
				wfProcessDefinition.setDefinitionname(dto.getWFLogicName());
				wfProcessDefinition.setDeploykey(dto.getWFWorkflowId());
				wfProcessDefinition.setDcsystemid(dto.getSystem());
				wfProcessDefinition.setModelversion(dto.getWFVersion());
				wfProcessDefinition.setPssystemid(dto.getSystem());
				wfProcessDefinitions.add(wfProcessDefinition);
			});
		} catch (Throwable e) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "获取指定实体流程发生错误", e);
		}
		return wfProcessDefinitions;
	}

	/*** 执行wfStart操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param businessKey 字符串参数
 * @param instance 参数
 * @return 返回WFInstance类型的对象
 */
	@Override
	public WFInstance wfStart(String system, String appname, String entity, String businessKey, WFInstance instance) {
		String userId = ServiceContext.getRealUserId();
		if (org.springframework.util.StringUtils.isEmpty(userId)) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "未传入当前用户");
		}
		Integer version;
		String processDefinitionKey = instance.getProcessdefinitionkey();
		if (org.springframework.util.StringUtils.isEmpty(processDefinitionKey)) {
			try {
				List<WFProcessDefinition> definitions = this.getWFProcessDefinitions(system, "", entity);
				if (definitions.isEmpty()) {
					throw new SystemRuntimeException(null, "未找到对应的工作流配置");
				}
				processDefinitionKey = definitions.get(0).getDefinitionkey();
				version = definitions.get(0).getModelversion();
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "未找到对应的工作流配置", throwable);
			}
		} else {
			try {
				WFWorkflowDTO definition = iWFWorkflowService.get(processDefinitionKey);
				version = definition.getWFVersion();
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "未找到对应的工作流配置", throwable);
			}
		}
//        String processInstanceBusinessKey = system + ":" + appname + ":" + entity + ":k-" + businessKey;
        if (runtimeService.createProcessInstanceQuery().processDefinitionKey(processDefinitionKey)
				.processInstanceBusinessKey(businessKey).count() > 0) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "已经启动过流程，不能重复提交");
		}
		Map<String, Object> variables = new HashMap<>();
		variables.put("businessKey", businessKey);
		variables.put(WFConst.ACTIVEDATA, instance.get(WFConst.ACTIVEDATA));
		// variables.put("curuser",getCurUser());
		variables.put("cloud-serviceid", (system + "-" + appname).toLowerCase());
		variables.put("system", system);
		variables.put("appname", appname);
		variables.put("entitys", entity);
		variables.put("wfversion", version);
		if (instance.get(WFConst.ACTIVEDATA) instanceof Map) {
			Map activedata = (Map) instance.get(WFConst.ACTIVEDATA);
			if (activedata.containsKey("wftype"))
				variables.put("wftype", activedata.get("wftype"));
			if (activedata.containsKey("wfcode"))
				variables.put("wfcode", activedata.get("wfcode"));
		}
		// 根据流程定义启动流程
//		Authentication.setAuthenticatedUserId(userId);
		Authentication.setAuthenticationContext(WFConst.createAuthenticationContext());
		ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(processDefinitionKey,
                businessKey, variables);// 流程定时标识、业务标识、变量
		instance.setBusinesskey(businessKey);
		instance.setId(processInstance.getId());
		instance.setName(processInstance.getName());
		instance.setProcessdefinitionkey(processInstance.getProcessDefinitionKey());
		instance.setProcessdefinitionname(processInstance.getProcessDefinitionName());
		if (processInstance.getStartTime() != null) {
			instance.setStarttime(new Timestamp(processInstance.getStartTime().getTime()));
		}
		instance.setStartuserid(processInstance.getStartUserId());
		return instance;
	}

	/*** 执行wfSubmit操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param businessKey 字符串参数
 * @param taskId 唯一标识符字符串
 * @param taskWay 任务
 * @return 返回WFInstance类型的对象
 */
	@Override
	public WFInstance wfSubmit(String system, String appname, String entity, String businessKey, String taskId,
			WFTaskWay taskWay) {
		String userId = ServiceContext.getRealUserId();
		if (org.springframework.util.StringUtils.isEmpty(userId)) {
			throw new SystemRuntimeException(null, "未传入当前用户");
		}
		if (org.springframework.util.StringUtils.isEmpty(taskId)) {
			taskId = taskWay.getTaskid();
		}
//        String processInstanceBusinessKey = system + ":" + appname + ":" + entity + ":k-" + businessKey;
        Map<String, Object> variables = new HashMap<>();
		variables.put("sequenceFlowId", taskWay.getSequenceflowid());
		variables.put("sequenceFlowName", taskWay.getSequenceflowname());
		variables.put("cloud-serviceid", (system + "-" + appname).toLowerCase());

		Map activeData;
		if (taskWay.get(WFConst.ACTIVEDATA) != null && taskWay.get(WFConst.ACTIVEDATA) instanceof Map) {
			activeData = (Map) taskWay.get(WFConst.ACTIVEDATA);
		} else {
			activeData = new HashMap();
		}
		Map<String, Object> transientVariables = new HashMap<>();
		transientVariables.put(WFConst.ACTIVEDATA, activeData);

		// 根据流程定义启动流程
//		Authentication.setAuthenticatedUserId(userId);
		Authentication.setAuthenticationContext(WFConst.createAuthenticationContext());

		WFInstance instance = new WFInstance();
		Task curTask = taskService.createTaskQuery().taskId(taskId).singleResult();

		// 加签任务处理
		if (curTask != null && DelegationState.PENDING == curTask.getDelegationState()) {
			if (!userId.equals(curTask.getAssignee())) {
				throw new SystemRuntimeException(null, String.format("任务正在加签中，等待[%s]用户处理", userId));
			} else {
				taskService.resolveTask(taskId);
//                tpsServiceClient.resolveTask(taskId, userId);
			}
		} else {
			// 常规任务处理
			taskService.complete(taskId, variables, transientVariables);
			// 在这里抓异常的话，
			// cn.ibizlab.util.errors.ExceptionTranslator
			// 就没办法统一抓到异常
//			try {
//				taskService.complete(taskId, variables, transientVariables);
//			}catch (Exception e){
//				e.printStackTrace();
//				throw new BadRequestAlertException("提交任务失败","","");
//			}
		}
		instance.setBusinesskey(businessKey);
		return instance;
	}

	/*** 执行wfCancel操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param businessKey 字符串参数
 * @param instance 参数
 */
	@Override
	public void wfCancel(String system, String appname, String entity, String businessKey, WFInstance instance) {
		ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
				.processInstanceBusinessKey(businessKey).singleResult();
		if (processInstance == null)
			throw new SystemRuntimeException(this.getSystemRuntime(),
					String.format("无法获取业务数据[%s]对应的流程实例", businessKey));
		String processInstanceId = processInstance.getProcessInstanceId();
		runtimeService.deleteProcessInstance(processInstanceId, "撤销流程");
	}

	/*** 执行wfWithdraw操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param businessKey 字符串参数
 * @param instance 参数
 */
	@Override
	public void wfWithdraw(String system, String appname, String entity, String businessKey, WFInstance instance) {
		// 发起人撤回
		ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
				.processInstanceBusinessKey(businessKey).singleResult();
		if (processInstance == null)
			throw new SystemRuntimeException(this.getSystemRuntime(),
					String.format("无法获取业务数据[%s]对应的流程实例", businessKey));
		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
		if (!curUser.getUserid().equals(processInstance.getStartUserId())) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "必须在流程中且为提交人");
		}
		String processInstanceId = processInstance.getProcessInstanceId();
//		runtimeService.deleteProcessInstance(processInstanceId, "流程撤回");
		runtimeService.deleteProcessInstance(processInstanceId, net.ibizsys.central.r8.util.domain.DataObject.getStringValue(instance.get("srfwfmemo"), ""));
	}

	/*** 执行getWFStep操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param processDefinitionKey 字符串参数
 * @param taskDefinitionKey 任务
 * @return 返回WFProcessNode类型的对象
 */
	@Override
	public WFProcessNode getWFStep(String system, String appname, String entity, String processDefinitionKey,
			String taskDefinitionKey) {
		WFProcessNode processNode = new WFProcessNode();
		UserTask userTask = WFConst.getModelStepByKey(processDefinitionKey).get(taskDefinitionKey);
		if (userTask != null && !org.springframework.util.StringUtils.isEmpty(processDefinitionKey)
				&& !org.springframework.util.StringUtils.isEmpty(taskDefinitionKey)) {
			Map<String, String> attributes = WFConst.getAllParam(userTask, "form");
			if (!org.springframework.util.ObjectUtils.isEmpty(attributes)) {
				for (Map.Entry<String, String> entry : attributes.entrySet()) {
					processNode.set(entry.getKey(), entry.getValue());
				}
			}
			processNode.setUsertaskname(userTask.getName());
		}
		processNode.setProcessdefinitionkey(processDefinitionKey);
		processNode.setUsertaskid(taskDefinitionKey);

		return processNode;
	}

	/*** 执行getWFLink操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param businessKey 字符串参数
 * @param taskDefinitionKey 任务
 * @param node 参数
 * @return 返回List<WFTaskWay>类型的列表
 */
	@Override
	public List<WFTaskWay> getWFLink(String system, String appname, String entity, String businessKey,
			String taskDefinitionKey, WFProcessNode node) {
		Map activeData = null;
		if (node != null && node.get(WFConst.ACTIVEDATA) != null && node.get(WFConst.ACTIVEDATA) instanceof Map) {
			activeData = (Map) node.get(WFConst.ACTIVEDATA);
		}
		List<WFTaskWay> taskWays = new ArrayList<>();
//        String processInstanceBusinessKey = system + ":" + appname + ":" + entity + ":k-" + businessKey;
        String userId = AuthenticationUser.getAuthenticationUser().getPersonid();
		log.info("############################# getWFLink userId:" + userId);
		if (org.springframework.util.StringUtils.isEmpty(userId)) {
			return taskWays;
		}
		TaskQuery query = taskService.createTaskQuery().taskCandidateOrAssigned(userId)
				.processInstanceBusinessKey(businessKey);
		if (!org.springframework.util.StringUtils.isEmpty(taskDefinitionKey)) {
			query.taskDefinitionKey(taskDefinitionKey);
		}
		List<Task> list = query.orderByTaskCreateTime().desc().listPage(0, 1);
		log.info("############################# getWFLink list size:" + list.size());
		if (list.isEmpty()) {
			return taskWays;
		}
		Task task = list.get(0);
		if ((!org.springframework.util.StringUtils.isEmpty(task.getProcessDefinitionId()))
				&& (!org.springframework.util.StringUtils.isEmpty(task.getTaskDefinitionKey()))) {
			log.info("############################# getWFLink start Task ProcessDefinitionId:"
					+ task.getProcessDefinitionId() + "| TaskDefinitionKey:" + task.getTaskDefinitionKey());
			UserTask userTask = WFConst.getModelStepById(task.getProcessDefinitionId())
					.get(task.getTaskDefinitionKey());
			// 设置流程表单
			WFConst.setProcessForm(userTask);
			if (userTask != null && userTask.getOutgoingFlows() != null) {
				log.info("############################# getWFLink userTask OutgoingFlows size:"
						+ userTask.getOutgoingFlows().size());
				for (SequenceFlow sequenceFlow : userTask.getOutgoingFlows()) {
					String userLinkCond = WFConst.getParam(sequenceFlow, "form", "customCond");

					// TODO 暂时注释
//                    if (!StringUtils.isEmpty(userLinkCond) && !WFScopeUtils.parse(userLinkCond, activeData)) {
//                        continue;
//                    }
					WFTaskWay way = new WFTaskWay();
					way.setSequenceflowid(sequenceFlow.getId());
					way.setSequenceflowname(sequenceFlow.getName());
					if (task.getProcessDefinitionId().indexOf(":") > 0) {
						way.setProcessdefinitionkey(task.getProcessDefinitionId().split(":")[0]);
					}
					way.setTaskid(task.getId());
					way.setProcessinstanceid(task.getProcessInstanceId());
					way.setTaskdefinitionkey(task.getTaskDefinitionKey());
					way.setProcessinstancebusinesskey(businessKey);
					// 设置流程交互表单
					WFConst.setTaskWayForm(sequenceFlow, way);
					taskWays.add(way);
				}
				// 加签逻辑
				String procFuncs = WFConst.getParam(userTask, "form", "procfunc");
				if (DelegationState.PENDING == task.getDelegationState() && userId.equals(task.getAssignee())
						&& !org.springframework.util.StringUtils.isEmpty(procFuncs)
						&& procFuncs.contains(ProcFunction.ADDSTEPBEFORE.value)) {
					WFTaskWay way = WFConst.getFuncWay(task, ProcFunction.FINISH.value, null);
					log.info("############################# getWFLink procfunc ");
					if (way != null) {
						taskWays.add(way);
					}
					return taskWays;
				}
				// 流程辅助功能
				List<WFTaskWay> functions = WFConst.getProcessFunc(task, userTask);
				log.info("############################# getWFLink functions size:" + functions.size());
				if (!functions.isEmpty()) {
					taskWays.addAll(functions);
				}
			}
		}
		log.info("############################# getWFLink taskWays size:" + taskWays.size());
		return taskWays;
	}

	/*** 执行getBusinessKeys操作
 * @param system 字符串参数
 * @param appname 名称
 * @param entity 实体对象
 * @param instTag 标签
 * @param instTag2 标签
 * @param userId 唯一标识符字符串
 * @param context 上下文信息
 * @return 返回Map<String,Map<String,Object>>类型的映射
 */
	@Override
	public Map<String, Map<String, Object>> getBusinessKeys(String system, String appname, String entity,
			String instTag, String instTag2, String userId, WFTaskSearchContext context) {
		AuthenticationUser user = AuthenticationUser.getAuthenticationUser();
		Map<String, Map<String, Object>> businessKeys = new HashMap<>();
		Page<WFTaskDTO> tasks = null;
		if (org.springframework.util.StringUtils.isEmpty(userId)) {
			userId = AuthenticationUser.getAuthenticationUser().getPersonid();
		}

		if (org.springframework.util.StringUtils.isEmpty(userId)) {
			return businessKeys;
		}

//        String strTaskType = context.getSrfwf();
		String strTaskType = "todo";
		TaskType tasktype = TaskType.valueOf(strTaskType.toUpperCase());
		if (tasktype == null) {
			throw new SystemRuntimeException(this.getSystemRuntime(), String.format("未能识别的待办类型[%s]", strTaskType));
		}

		if (tasktype != TaskType.DRAFT) {
			List<String> keys = new ArrayList<>();
			this.getWFProcessDefinitions(system, "app", entity).forEach(def -> keys.add(def.getDefinitionkey()));
			if (org.springframework.util.ObjectUtils.isEmpty(keys)) {
				return businessKeys;
			}
			// 查询指定步骤下的待办
			String wfstepid = context.getN_taskdefinitionkey_eq();
			if (!org.springframework.util.StringUtils.isEmpty(wfstepid) && !wfstepid.contains("tid-")) {
				Set<String> wfsteps = new HashSet<>();
				for (String processDefKey : keys) {
					Map<String, UserTask> usertasks = WFConst.getModelStepByKey(processDefKey);
					if (!org.springframework.util.ObjectUtils.isEmpty(usertasks)) {
						for (Map.Entry<String, UserTask> entry : usertasks.entrySet()) {
							String userStepId = entry.getValue().getId();
							String userTag = WFConst.getParam(entry.getValue(), "form", "usertag");
							if (!org.springframework.util.StringUtils.isEmpty(userTag)
									&& StringUtils.equals(userTag, wfstepid)) {
								wfsteps.add(entry.getKey());
							}
						}
					}
				}
				if (!wfsteps.isEmpty()) {
					context.getSelectCond().in("TaskDefinitionKey", wfsteps);
				} else {
					return businessKeys;
				}
			} else if (wfstepid != null && wfstepid.contains("tid-")) {
				// 第二种根据步骤查询方式前端传tid进来查询
				context.getSelectCond().in("TaskDefinitionKey", wfstepid);
			}
			context.getSelectCond().in("DefinitionKey", keys);
		}

//        user.getSessionParams().put("srfpersonid", "52EFF976-C825-42BF-A221-695AD538CF21");
		context.setSessioncontext(user.getSessionParams());

		if (tasktype == TaskType.TOREAD) {
			tasks = wfCoreMapper.searchUnReadTask(new Page(1, Integer.MAX_VALUE), context, context.getSelectCond());
		} else if (tasktype == TaskType.DONE) {
			tasks = wfCoreMapper.searchDoneTask(new Page(1, Integer.MAX_VALUE), context, context.getSelectCond());
		} else if (tasktype == TaskType.FINISH) {
			tasks = wfCoreMapper.searchFinishTask(new Page(1, Integer.MAX_VALUE), context, context.getSelectCond());
		} else if (tasktype == TaskType.CC || tasktype == TaskType.HAVEREAD) {
			tasks = wfCoreMapper.searchSendCopyTask(new Page(1, Integer.MAX_VALUE), context, context.getSelectCond());
		} else if (tasktype == TaskType.TODO) {
			tasks = wfCoreMapper.searchMyTask(new Page(1, Integer.MAX_VALUE), context, context.getSelectCond());
		} else if (tasktype == TaskType.ALL) {
			tasks = wfCoreMapper.searchAllTask(new Page(1, Integer.MAX_VALUE), context, context.getSelectCond());
		} else if (tasktype == TaskType.DRAFT) {
//            WFProcessInstanceSearchContext ctx= new WFProcessInstanceSearchContext();
//            ctx.setN_dcsystemid_eq(system);
//            ctx.setN_entityid_eq(entity);
//            ctx.setN_createman_eq(user.getPersonid());
//            ctx.setN_wfstate_eq(StaticDict.WFStates.ITEM_0.getValue());
//            ctx.setPage(context.getPage());
//            ctx.setSize(context.getSize());
//            Page<WFProcessInstance> undoInst = instanceService.searchDefault(ctx);
//            if(!ObjectUtils.isEmpty(undoInst.getContent())){
//                for(WFProcessInstance instance : undoInst.getContent()){
//                    if(!StringUtils.isEmpty(instance.getBusinesskey())) {
//                        businessKeys.put(instance.getBusinesskey(), new HashMap<>());
//                    }
//                }
//            }
			return businessKeys;
		}
		if (!org.springframework.util.ObjectUtils.isEmpty(tasks)) {
			for (WFTaskDTO task : tasks.getRecords()) {
				Object key = task.getProcessInstanceBusinessKey();
				if (key != null) {
					String str = key.toString();
					if (str.indexOf(":k-") > 0) {
						str = str.split(":k-")[1];
					}
					Map<String, Object> params = new HashMap();
					params.put("srfprocessdefinitionkey", task.getProcessDefinitionKey());
					params.put("srftaskdefinitionkey", task.getTaskDefinitionKey());
					params.put("srftaskid", task.getId());
					businessKeys.put(str, params);
				}
			}
		}
		return businessKeys;
	}

	/*** 执行getProcessGlobalSetting操作
 * @param definitionId 唯一标识符字符串
 * @return 返回Map<String,Object>类型的映射
 */
	public Map<String, Object> getProcessGlobalSetting(String definitionId) {
		HashMap<String, Object> setting = new HashMap();
		Process process = repositoryService.getBpmnModel(definitionId).getMainProcess();
		for (ExtensionElement field : process.getExtensionElements().get("field")) {
			if ((!StringUtils.isEmpty(field.getAttributes().get("name").get(0).getValue()))
					&& (!StringUtils.isEmpty(field.getChildElements().get("string").get(0).getElementText())))
				setting.put(field.getAttributes().get("name").get(0).getValue(),
						field.getChildElements().get("string").get(0).getElementText());
		}
		return setting;
	}

	/*** 执行execute操作
 * @param delegateExecution 参数
 * @param activedata 数据内容
 * @throws Exception 当发生相关错误时抛出
 */
	public void execute(DelegateExecution delegateExecution, Object activedata) throws Exception {
		if (delegateExecution.getCurrentFlowElement() instanceof ServiceTask && activedata instanceof Map) {
			ServiceTask task = (ServiceTask) delegateExecution.getCurrentFlowElement();
			String system = (String) delegateExecution.getVariable("system");
			String businessKey = (String) delegateExecution.getVariable("businessKey");
			if (org.springframework.util.StringUtils.isEmpty(businessKey)) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "执行工作流服务发生异常，无法获取业务数据键值");
			}
			Map entity = new HashMap();
			String serviceEntity = "";
			String serviceDEAction = "";
			String emptyHandle = "";
			for (FieldExtension fieldExtension : task.getFieldExtensions()) {
				if ("service-entity".equals(fieldExtension.getFieldName())) {
					serviceEntity = fieldExtension.getStringValue();
				} else if ("service-deaction".equals(fieldExtension.getFieldName())) {
					serviceDEAction = fieldExtension.getStringValue();
				} else if (fieldExtension.getFieldName().startsWith("params-")) {
					String key = fieldExtension.getFieldName().split("-")[1];
					entity.put(key, fieldExtension.getStringValue());
				}
			}
			if (!org.springframework.util.StringUtils.isEmpty(serviceDEAction)
					&& "create".equalsIgnoreCase(serviceDEAction)) {
				if (activedata instanceof Map) {
					Map datas = (Map) activedata;
					datas.putAll(entity);
					entity.clear();
					entity.putAll(datas);
				}
			}
			entity.put("businessKey", businessKey);
			if ((org.springframework.util.StringUtils.isEmpty(serviceEntity)
					|| org.springframework.util.StringUtils.isEmpty(serviceDEAction))
					&& org.springframework.util.StringUtils.isEmpty(emptyHandle)) {
				return;
			}
			if ("create".equalsIgnoreCase(serviceDEAction)) {
				this.executeCallback(system, serviceEntity, "create", entity);
			} else if ("update".equalsIgnoreCase(serviceDEAction)) {
				this.executeCallback(system, serviceEntity, "update", entity);
			} else if ("remove".equalsIgnoreCase(serviceDEAction)) {
				this.executeCallback(system, serviceEntity, "remove", entity);
			} else if ("save".equalsIgnoreCase(serviceDEAction)) {
				this.executeCallback(system, serviceEntity, "save", entity);
			} else if ("get".equalsIgnoreCase(serviceDEAction)) {
				this.executeCallback(system, serviceEntity, "get", entity);
			} else if ("getdraft".equalsIgnoreCase(serviceDEAction)) {
			} else if ("checkkey".equalsIgnoreCase(serviceDEAction)) {
			} else {
				this.executeCallback(system, serviceEntity, serviceDEAction, entity);
			}
		}
	}

	private void fillTenantFilter(SearchContextDTO jobsInfoCtx) {
		boolean tenantEnabled = CoreConfigHelper.isTenantFilterEnabled();
		String tenantId = ServiceContext.getTenantId();
		if (StringUtil.isEmpty(tenantId)) {
			tenantId = CommonConstants.ALL_STAR;
		}
		if (!tenantEnabled) {
//			jobsInfoCtx.nvl(IJobsInfoService.FIELD_TENANT_ID);
			SearchGroupCond allTenantConds = jobsInfoCtx.and();
			allTenantConds.setCondOp(Conditions.OR);

			List<ISearchCond> allTenantCondList = new ArrayList<>();
			allTenantConds.setSearchConds(allTenantCondList);

			SearchFieldCond nullCond = new SearchFieldCond();
			nullCond.setFieldName(IJobsInfoService.FIELD_TENANT_ID);
			nullCond.setCondOp(Conditions.ISNULL);
			allTenantCondList.add(nullCond);

			SearchFieldCond allCond = new SearchFieldCond();
			allCond.setFieldName(IJobsInfoService.FIELD_TENANT_ID);
			allCond.setCondOp(Conditions.EQ);
			allCond.setValue(CommonConstants.ALL_STAR);
			allTenantCondList.add(allCond);
		}
	}

	/**
	 * 执行工作流job回调
	 *
	 * @param strDEName
	 * @param callBackAction
	 * @param callBackArg
	 */
	public IEntityDTO executeCallback(String system, String strDEName, String callBackAction, Map callBackArg) {
		FlowUser curUser = FlowUser.getCurUser();
		AuthenticationUser curUser2 = curUser.getUser();

		SearchContextDTO jobsInfoCtx = new SearchContextDTO().like(IJobsInfoService.FIELD_APP, system)
				.eq(IJobsInfoService.FIELD_TASKTYPE, SysBackendTaskTypes.PREDEFINED)
				.eq(IJobsInfoService.FIELD_PREDEFINEDTYPE, SysBackendTaskPredefinedTypes.WFCALLBACK);

		fillTenantFilter(jobsInfoCtx);

		JobsInfoDTO jobsInfo = null;
		try {
			jobsInfo = this.getSystemRuntime().getJobsInfoService().selectOne(jobsInfoCtx, true);
		} catch (Throwable throwable) {
			log.warn("工作流回调操作失败，无法获取回调作业: " + IJobsInfoService.FIELD_APP + "=" + system + ", tenantId="
					+ ServiceContext.getTenantId());
			throw new SystemRuntimeException(this.getSystemRuntime(), "工作流回调操作失败，无法获取回调作业");
		}
		if (jobsInfo == null) {
			log.warn("工作流回调操作失败，无法获取回调作业: " + IJobsInfoService.FIELD_APP + "=" + system + ", tenantId="
					+ ServiceContext.getTenantId());
			throw new SystemRuntimeException(this.getSystemRuntime(), "工作流回调操作失败，无法获取回调作业");
		}else{
			JSONObject jobParam = new JSONObject();
			jobParam.put("action", callBackAction);
			jobParam.put("dename", strDEName);
			jobParam.put("data", callBackArg);
			try {
				ObjectMapper objectMapper = new ObjectMapper();
				jobsInfo.setParam(objectMapper.writeValueAsString(jobParam));
				this.getSystemRuntime().getJobsInfoService().execute(jobsInfo);
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "工作流回调操作失败，无法获取回调作业", throwable);
			}
		}
		return jobsInfo;
	}

	/**
	 * 执行工作流job回调 获取审批用户
	 *
	 * @param system
	 * @param strGroup
	 * @param callBackArg
	 * @return
	 */
	public IEntityDTO executeCallbackWFUser(String system, String strGroup, Map callBackArg) {
		FlowUser curUser = FlowUser.getCurUser();
		AuthenticationUser curUser2 = curUser.getUser();

		SearchContextDTO jobsInfoCtx = new SearchContextDTO().like(IJobsInfoService.FIELD_APP, system)
				.eq(IJobsInfoService.FIELD_TASKTYPE, SysBackendTaskTypes.PREDEFINED)
				.eq(IJobsInfoService.FIELD_PREDEFINEDTYPE, SysBackendTaskPredefinedTypes.WFCALLBACK);

		fillTenantFilter(jobsInfoCtx);

		JobsInfoDTO jobsInfo = null;
		try {
			jobsInfo = this.getSystemRuntime().getJobsInfoService().selectOne(jobsInfoCtx,true);
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "工作流回调操作失败，无法获取回调作业");
		}
		if (jobsInfo == null) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "工作流回调操作失败，无法获取回调作业");
		}else{
			JSONObject jobParam = new JSONObject();
			jobParam.put("actiontype", "WFUSER");
			jobParam.put("action", strGroup);
			jobParam.put("data", callBackArg);
			try {
				ObjectMapper objectMapper = new ObjectMapper();
				jobsInfo.setParam(objectMapper.writeValueAsString(jobParam));
				this.getSystemRuntime().getJobsInfoService().execute(jobsInfo);
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "工作流回调获取审批用户操作失败，无法获取回调作业", throwable);
			}
		}
		return jobsInfo;
	}

	/**
	 * 获取角色成员
	 *
	 * @param groups
	 * @param execution
	 * @return
	 */
	public Map getUsersByGroup(Set<String> groups, String groupMode, DelegateExecution execution) {
		Map result = new HashMap();
		Map activeData = (Map) execution.getVariable(WFConst.ACTIVEDATA);
		Set processRoles = new HashSet();
		Set<String> processUserIds = new HashSet();
		Set<IEntityDTO> groupUsers = new LinkedHashSet();
		if (!ObjectUtils.isEmpty(groups)) {
			for (String group : groups) {
				if (group.contains(WFConst.ACTIVEDATA)) {
					for (String elUserId : group.split("\\|")) {
						ExpressionParser parser = new SpelExpressionParser();
						StandardEvaluationContext context = new StandardEvaluationContext();
						Expression exp = parser.parseExpression(elUserId);
						context.addPropertyAccessor(new MapAccessor());
						context.setVariable(WFConst.ACTIVEDATA, activeData);
						String userIds = exp.getValue(context, String.class);
						if (!StringUtils.isEmpty(userIds)) {
							for (String userId : userIds.split(",")) {
								if (!StringUtils.isEmpty(userId)) {
									processUserIds.add(userId);
									processRoles.add(group);
								}
							}
						}
					}
				}
				if (group.contains("baseSystemGatewayWFUtils.getGroupUsers")) {
                    EvaluationContext oldContext = new StandardEvaluationContext();
					oldContext.setVariable("baseSystemGatewayWFUtils", this);
					oldContext.setVariable("execution", execution);
					Expression oldExp;
					try {
						oldExp = parser.parseExpression(group);
					} catch (SpelParseException e) {
						throw new SystemRuntimeException(this.getSystemRuntime(), "解析表达式失败", e);
					}
					List<WFUserGroupDetailDTO> users = oldExp.getValue(oldContext, List.class);
					if (!CollectionUtils.isEmpty(users)) {
//                        users.forEach(groupMember -> {
//                            String roleId;
//
//                            if (!ObjectUtils.isEmpty(groupMember.getMdeptId())) {
//                                roleId = String.format("%s_%s", groupMember.getGroupId(), groupMember.getMdeptId());
//                            } else {
//                                roleId = groupMember.getGroupId();
//                            }
//                            processRoles.add(roleId);
//                            groupUsers.add(groupMember);
//                            processUserIds.add(groupMember.getUserId());
//                        });
					}
				}
			}
			// 区分是否需要排序
			if ("srfwforder".equalsIgnoreCase(groupMode)) {
				List<IEntityDTO> allUsers = new ArrayList<>();
//                if (processUserIds.size() > 0) {
//                    SearchContextDTO ctx = new SearchContextDTO()
//                            .in(ISysEmployeeService.FIELD_USERID, processUserIds);
//                    List<SysEmployeeDTO> users = null;
//                    try {
//                        users = this.getSystemRuntime().getSysEmployeeService().selectDefault(ctx);
//                    } catch (Throwable throwable) {
//                        throw new SystemRuntimeException(this.getSystemRuntime(), "解析表达式失败", throwable);
//                    }
//                    if (users.size() > 0) {
//                        allUsers.addAll(users);
//                    }
//                }
				if (!groupUsers.isEmpty()) {
					allUsers.addAll(groupUsers);
				}
				// 需要排序，返回emp信息
				result.put("groupUsers", allUsers);
			} else {
				// 无需排序，只返回userid
				result.put("groupUsers", processUserIds);
			}
			result.put("all_role_cnt", processRoles.size());
		}
		return result;
	}

	/**
	 * 清除角色中其他成员待办任务
	 *
	 * @param userRoles
	 * @param execution
	 */
	public void deleteRoleTask(Set userRoles, DelegateExecution execution) {
		Object processInstanceId = execution.getProcessInstanceId();
		if (ObjectUtils.isEmpty(processInstanceId)) {
			throw new SystemRuntimeException(null, "无法获取流程实例");
		}
		Set<String> roleUserIds = getUsersByRole(userRoles, execution);
		if (!roleUserIds.isEmpty()) {
			Map param = new HashMap();
			param.put("userids", roleUserIds);
			param.put("processinstanceid", processInstanceId);
			List<Map> tasks = new ArrayList<>();
//            List<Map> tasks = wfCoreMapper.searchUserTask(param);
			if (!tasks.isEmpty()) {
				for (Map task : tasks) {
					Object taskId = task.get("id");
					Object executionId = task.get("execution");
					if (!ObjectUtils.isEmpty(executionId)) {
						runtimeService.deleteMultiInstanceExecution(String.valueOf(executionId), false);
					}
					if (!ObjectUtils.isEmpty(taskId)) {
						// TODO 取消任务
//                        tpsServiceClient.cancelTask(taskId.toString());
					}
				}
			}
		}
	}

	/**
	 * 获取用户所属的工作流角色
	 *
	 * @param userId
	 * @param execution
	 * @return
	 */
	public Set<String> getRoleByUserId(String userId, DelegateExecution execution) {
		Set roles = new HashSet();
		if (!ObjectUtils.isEmpty(userId)) {
			String candidateUsers = WFConst.getParam(execution.getCurrentFlowElement(), "form", "candidateUsersList");
			if (!StringUtils.isEmpty(candidateUsers)) {
				Map executionMap = (Map) execution.getVariable(WFConst.ACTIVEDATA);
				String[] groups = candidateUsers.split("\\|\\|");
				try {
					if (groups.length > 0) {
						for (String group : groups) {
							if (group.contains(WFConst.ACTIVEDATA)) {
								for (String elUserId : group.split("\\|")) {
									StandardEvaluationContext context = new StandardEvaluationContext();
									Expression exp = parser.parseExpression(elUserId);
									context.addPropertyAccessor(new MapAccessor());
									context.setVariable(WFConst.ACTIVEDATA, executionMap);
									String processUserId = exp.getValue(context, String.class);
									if (!StringUtils.isEmpty(processUserId) && processUserId.contains(userId)) {
										roles.add(group);
									}
								}
							}
							if (group.contains("baseSystemGatewayWFUtils.getGroupUsers")) {
                                EvaluationContext oldContext = new StandardEvaluationContext();
								oldContext.setVariable("baseSystemGatewayWFUtils", this);
								oldContext.setVariable("execution", execution);
								Expression oldExp = parser.parseExpression(group);
								List<WFUserGroupDetailDTO> users = oldExp.getValue(oldContext, List.class);
								if (!CollectionUtils.isEmpty(users)) {
									users.forEach(groupMember -> {
//                                        if (!ObjectUtils.isEmpty(groupMember.getUserId()) && userId.equals(groupMember.getUserId())) {
//                                            String roleId;
//                                            if (!ObjectUtils.isEmpty(groupMember.getGroupId())) {
//                                                roleId = String.format("%s_%s", groupMember.getGroupId(), groupMember.getMdeptId());
//                                            } else {
//                                                roleId = groupMember.getGroupId();
//                                            }
//                                            roles.add(roleId);
//                                        }
									});
								}
							}
						}
					}
				} catch (SpelEvaluationException see) {
					throw new SystemRuntimeException(this.getSystemRuntime(),
							String.format("工作流步骤缺少[%s]，请检查表单传入参数是否正确", groups), see);
				}
			}
		}
		return roles;
	}

	/**
	 * 获取角色成员
	 *
	 * @param roles
	 * @param execution
	 * @return
	 */
	public Set<String> getUsersByRole(Set roles, DelegateExecution execution) {
		Set userIds = new HashSet();
		if (!ObjectUtils.isEmpty(roles)) {
			String candidateUsers = WFConst.getParam(execution.getCurrentFlowElement(), "form", "candidateUsersList");
			if (!StringUtils.isEmpty(candidateUsers)) {
				Map executionMap = (Map) execution.getVariable(WFConst.ACTIVEDATA);
				String[] groups = candidateUsers.split("\\|\\|");
				if (groups.length > 0) {
					for (String group : groups) {
						if (group.contains(WFConst.ACTIVEDATA) && roles.contains(group)) {
							for (String elUserId : group.split("\\|")) {
								ExpressionParser parser = new SpelExpressionParser();
								StandardEvaluationContext context = new StandardEvaluationContext();
								Expression exp = parser.parseExpression(elUserId);
								context.addPropertyAccessor(new MapAccessor());
								context.setVariable(WFConst.ACTIVEDATA, executionMap);
								String processUserId = exp.getValue(context, String.class);
								if (StringUtils.isEmpty(processUserId)) {
									userIds.add(processUserId);
								}
							}
						}
						if (group.contains("baseSystemGatewayWFUtils.getGroupUsers")) {
							EvaluationContext oldContext = new StandardEvaluationContext();
							oldContext.setVariable("baseSystemGatewayWFUtils", this);
							oldContext.setVariable("execution", execution);
							Expression oldExp = parser.parseExpression(group);
							List<WFUserGroupDetailDTO> users = oldExp.getValue(oldContext, List.class);
							if (!CollectionUtils.isEmpty(users)) {
								users.forEach(groupMember -> {
//                                    if (!ObjectUtils.isEmpty(groupMember.getUserId())) {
//                                        String roleId;
//                                        if (!ObjectUtils.isEmpty(groupMember.getMdeptId())) {
//                                            roleId = String.format("%s_%s", groupMember.getGroupId(), groupMember.getMdeptId());
//                                        } else {
//                                            roleId = groupMember.getGroupId();
//                                        }
//                                        if (roles.contains(roleId)) {
//                                            userIds.add(groupMember.getUserId());
//                                        }
//                                    }
								});
							}
						}
					}
				}
			}
		}
		return userIds;
	}

//    public Set<String> getUserIds(List<SysEmployeeDTO> groupUsers) {
//        Set<String> groupUserIds = new HashSet<>();
//        if (!ObjectUtils.isEmpty(groupUsers)) {
//            for (SysEmployeeDTO e : groupUsers) {
//                groupUserIds.add(e.getUserId());
//            }
//        }
//        return groupUserIds;
//    }

	/**
	 * 获取用户id
	 *
	 * @param identityLinks
	 * @return
	 */
	public String getUserIds2(List<IdentityLinkEntity> identityLinks) {
		if (!ObjectUtils.isEmpty(identityLinks) && !identityLinks.isEmpty()) {
			return identityLinks.stream().map(IdentityLinkEntity::getUserId).distinct()
					.collect(Collectors.joining(";"));
		}
		return null;
	}

	/**
	 * 获取工作流用户（返回用户标识字符串 userid,userid2）
	 *
	 * @param groupIds
	 * @param delegateExecution
	 * @return
	 */
	public String getGroupUsers(String groupIds, DelegateExecution delegateExecution) {
		String strUsers = "";
		Set<WFUserGroupDetailDTO> groupMembers = getGroupUsers2(groupIds, delegateExecution);
		if (!ObjectUtils.isEmpty(groupMembers)) {
			Set<String> memberIds = new HashSet<>();
			for (WFUserGroupDetailDTO groupMember : groupMembers) {
				if (!ObjectUtils.isEmpty(groupMember.getWFUserId())) {
					memberIds.add(groupMember.getWFUserId());
				}
			}
			if (!ObjectUtils.isEmpty(memberIds)) {
				strUsers = String.join(",", memberIds);
			}
		}
		return strUsers;
	}

	/**
	 * 获取工作流用户（返回用户集合）
	 *
	 * @param groupIds
	 * @param delegateExecution
	 * @return
	 */
	public Set<WFUserGroupDetailDTO> getGroupUsers2(String groupIds, DelegateExecution delegateExecution) {
		Set<String> orgList = new HashSet<>();
		Set<String> deptList = new HashSet<>();
		Set<WFUserGroupDetailDTO> memberList = new HashSet<>();
		Object system = delegateExecution.getVariable("system");
		Object activedata = delegateExecution.getVariable(WFConst.ACTIVEDATA);

		// FIXME 测试
		if (false) {
			WFUserGroupDetailDTO dto = new WFUserGroupDetailDTO();
			dto.setWFUserId(AuthenticationUser.getAuthenticationUser().getUserid());
			memberList.add(dto);
			return memberList;
		}
		WFConst.getInstance(delegateExecution);

		if (delegateExecution == null || activedata == null) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "获取业务数据失败");
		}
		String[] groups = groupIds.split(",");
		for (String groupId : groups) {
			String userData = "";
			String userData2 = "";
			if (groupId.indexOf("|") > 0) {
				String[] arg = groupId.split("[|]");
				if (arg.length == 3) {
					groupId = arg[0];
					if (arg[1] != null) {
						userData = arg[1].toLowerCase();
					}
					if (arg[2] != null) {
						userData2 = arg[2].toLowerCase();
					}
				}
			}
			if ((!StringUtils.isEmpty(userData)) && (!StringUtils.isEmpty(userData2))) {
				for (String field : userData2.split(";")) {
					Object fieldvalue = null;
					if (field.indexOf("srf") == 0) {
						FlowUser curUser = FlowUser.getCurUser();
						if (curUser != null && curUser.getUser() != null) {
							fieldvalue = curUser.getUser().getSessionParams().get(field);
						}
					} else {
						if (activedata instanceof Map) {
							fieldvalue = ((Map) activedata).get(field) == null ? "srfnullvalue"
									: ((Map) activedata).get(field);
						}
					}
					if (fieldvalue != null) {
						if ("org".equals(userData)) {
							orgList.addAll(Arrays.asList(String.valueOf(fieldvalue).split(",")));
						} else if ("dept".equals(userData)) {
							deptList.addAll(Arrays.asList(String.valueOf(fieldvalue).split(",")));
						}
					}
				}
			}
			WFUserGroupDTO group;
			try {
				String strGroupKey = KeyValueUtils.genUniqueId(system, groupId);
				group = this.getSystemRuntime().getWFUserGroupService().get(strGroupKey);
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "用户组失败");
			}
			List<WFUserGroupDetailDTO> list = getGroupMember(group, delegateExecution);
			if (list != null) {
				for (WFUserGroupDetailDTO member : list) {
					// TODO 角色 组织 部门范围判断
//                    String orgId = member.getOrgid();
//                    String deptId = member.getMdeptId();
					if (ObjectUtils.isEmpty(orgList) && ObjectUtils.isEmpty(deptList)) {
						memberList.add(member);
					} else {
//                        if ((!ObjectUtils.isEmpty(orgId) && orgList.contains(orgId)) || (!ObjectUtils.isEmpty(deptId) && deptList.contains(deptId))) {
//                            memberList.add(member);
//                        }
					}
				}
			}
		}
		return memberList;
	}

	/**
	 * 获取组成员
	 *
	 * @param group
	 * @param delegateExecution
	 * @return
	 */
	private List<WFUserGroupDetailDTO> getGroupMember(WFUserGroupDTO group, DelegateExecution delegateExecution) {
		ExecutionEntityImpl executionEntity = (ExecutionEntityImpl) delegateExecution;
		Map<String, Object> variables = delegateExecution.getVariables();
		Map activeData = (Map) variables.get(WFConst.ACTIVEDATA);
		String groupType = group.getType();
		List<WFUserGroupDetailDTO> list = new ArrayList<>();
		if (StringUtils.isEmpty(groupType)) {
			return list;
		}
		if ("USERGROUP".equalsIgnoreCase(groupType)) {
			SearchContextDTO ctx = new SearchContextDTO().eq(IWFUserGroupDetailService.FIELD_WFUSERGROUPID,
					group.getWFUserGroupId());
			List<WFUserGroupDetailDTO> wfMembers = null;
			try {
				wfMembers = this.getSystemRuntime().getWFUserGroupDetailService().selectDefault(ctx);
				for (WFUserGroupDetailDTO member : wfMembers) {
					list.add(member);
				}
			} catch (Throwable throwable) {
				throw new SystemRuntimeException(this.getSystemRuntime(), "获取工作流操作用户失败，无法获取当前用户信息");
			}
		} else if (groupType.startsWith("DEDATASET") || "CUSTOM".equalsIgnoreCase(groupType)) {
//            IEntityDTO callBack = this.executeCallbackWFUser(group.getSystem(), group.getTag(), activeData);
//            if (!ObjectUtils.isEmpty(callBack)) {
//                JobsResponse callbackresult = (JobsResponse) callBack.any().get("response");
//                String msg = callbackresult.getMsg();
//                if ("执行成功".equals(msg)) {
//                    return list;
//                }
//                try {
//                    List<Emp> emps = MAPPER.readValue(msg, new TypeReference<List<Emp>>() {
//                    });
//                    if (CollectionUtils.isNotEmpty(emps)) {
//                        for (Emp emp : emps) {
//                            WFUserGroupDetailDTO member = new WFUserGroupDetailDTO();
//                            member.setWFUserId(emp.getUserid());
//                            list.add(member);
//                        }
//                    }
//                } catch (JsonProcessingException e) {
//                    throw new SystemRuntimeException(this.getSystemRuntime(), String.format("回调获取审批用户失败:%s", e.getMessage()));
//                }
//            }

			// 德勤 目前不涉及角色回调其他系统 可以直接处理
			IPSWFRole iPSWFRole = this.getSystemRuntime().getPSWFRole(group.getTag());
			if (iPSWFRole == null) {
				throw new SystemRuntimeException(this.getSystemRuntime(), String.format("无效的流程角色[%s]", group.getTag()));
			}
			IWFRoleRuntime iWFRoleRuntime = this.getSystemRuntime().getWFRoleRuntime(iPSWFRole);
			IR8WFRoleRuntime ir8WFRoleRuntime = (IR8WFRoleRuntime) iWFRoleRuntime;

			EntityDTO roleActiveData = null;
			if (activeData != null) {
				roleActiveData = new EntityDTO();
				Map<String, Object> dataMap = MAPPER.convertValue(activeData, new TypeReference<Map<String, Object>>() {
				});
				for (String key : dataMap.keySet()) {
					roleActiveData.set(key, dataMap.get(key));
				}
			}
			List<Emp> emps = ir8WFRoleRuntime.getEmps(roleActiveData);
			for (Emp emp : emps) {
				WFUserGroupDetailDTO member = new WFUserGroupDetailDTO();
				member.setWFUserId(emp.getUserid());
				member.setWFUserName(emp.getUsername());
				list.add(member);
			}
		}

		// 补充 WFWORKLIST 数据
		if (CollectionUtils.isNotEmpty(list)) {
			try {
				String strWFInstance = (String) variables.get("wfinstanceid");
				WFInstanceDTO wfInstanceDTO = this.getSystemRuntime().getWFInstanceService().get(strWFInstance);
				List<WFWorkListDTO> workListDTOS = new ArrayList<>();
				for (WFUserGroupDetailDTO groupDetailDTO : list) {
					WFWorkListDTO wfWorkListDTO = new WFWorkListDTO();
					wfWorkListDTO.setWFWorkListId(UuidGenerator.getUUID());
					wfWorkListDTO.setWFWorkListName(groupDetailDTO.getWFUserName());
					wfWorkListDTO.setWFActorId(groupDetailDTO.getWFUserId());
					wfWorkListDTO.setWFWorkflowId(executionEntity.getProcessDefinitionKey());
					wfWorkListDTO.setWFInstanceId(strWFInstance);
					wfWorkListDTO.setWFStepId(wfInstanceDTO.getActiveStepId());
					wfWorkListDTO.setWFStepName(wfInstanceDTO.getActiveStepName());
					wfWorkListDTO.setUserData((String) variables.get("businessKey"));
					// 对应实体标识
					SearchContextDTO ctx = new SearchContextDTO();
					ctx.eq(IDataEntityService.FIELD_DENAME, String.valueOf(variables.get("entitys")).toUpperCase());
					List<DataEntityDTO> entities = iDataEntityService.selectDefault(ctx);
					if (entities.isEmpty()) {
						throw new RuntimeException(String.format("未找到流程实体对应配置：%s", variables.get("entitys")));
					}
					wfWorkListDTO.setUserData4(entities.get(0).getDEId());
					wfWorkListDTO.setCancelFlag(0);
					wfWorkListDTO.setCancelInform(0);
					wfWorkListDTO.setWorkInform(0);
					wfWorkListDTO.setCreateDate(new Timestamp(System.currentTimeMillis()));
					wfWorkListDTO.setUpdateDate(new Timestamp(System.currentTimeMillis()));
					workListDTOS.add(wfWorkListDTO);
					iWFWorkListService.save(wfWorkListDTO);
				}
//                iWFWorkListService.rawCreate(workListDTOS, false);
			} catch (Throwable e) {
				log.error(e);
				throw new SystemRuntimeException(this.getSystemRuntime(),
						String.format("获取流程用户，创建WFWorklist发送错误:%s", e.getMessage()));
			}
		}
		return list;
	}

	/**
	 * 工作流连接条件
	 *
	 * @param finalObject
	 * @param option
	 * @param exp
	 * @return
	 */
	public boolean test(Object finalObject, String option, Object exp) {
		return RuleUtils.test(finalObject, option, exp);
	}

	// /**
//     * 审批用户排序（含去重）
//     *
//     * @param users 排序用户
//     * @param order 排序方向
//     * @return
//     */
//    public List<SysEmployeeDTO> sort(List<SysEmployeeDTO> users, String order) {
//        //去重
//        Map<String, SysEmployeeDTO> mapUsers = new HashMap<>();
//        users.forEach(user -> {
//            mapUsers.put(user.getUserId(), user);
//        });
//        //排序
//        List<SysEmployeeDTO> listUsers = new ArrayList<>(mapUsers.values());
//        if ("reverse".equalsIgnoreCase(order)) {
//            Collections.sort(listUsers, new Comparator<SysEmployeeDTO>() {
//                @Override
//                public int compare(SysEmployeeDTO user1, SysEmployeeDTO user2) {
//                    if (user1.getShowOrder() > user2.getShowOrder()) {
//                        return -1;
//                    }
//                    if (user1.getShowOrder().equals(user2.getShowOrder())) {
//                        return 0;
//                    }
//                    return 1;
//                }
//            });
//        } else {
//            Collections.sort(listUsers, new Comparator<SysEmployeeDTO>() {
//                @Override
//                public int compare(SysEmployeeDTO user1, SysEmployeeDTO user2) {
//                    if (!ObjectUtils.isEmpty(user1.getShowOrder()) && !ObjectUtils.isEmpty(user2.getShowOrder())) {
//                        int o1 = user1.getShowOrder();
//                        int o2 = user2.getShowOrder();
//                        if (o1 > o2) {
//                            return 1;
//                        }
//                        if (o1 == o2) {
//                            return 0;
//                        }
//                    }
//                    return -1;
//                }
//            });
//        }
//        return listUsers;
//    }
	public ISystemRuntime getSystemRuntime() {
		return iR8SystemGateway.getSystemRuntime(ISystemRuntime.class, false);
	}

	/*** 执行getDataEntityRuntime操作
 * @param strIdOrName 唯一标识符字符串
 * @return 返回IDataEntityRuntime类型的对象
 */
	public IDataEntityRuntime getDataEntityRuntime(String strIdOrName) {
		try {
			return getSystemRuntime().getDataEntityRuntime(strIdOrName);
		} catch (Exception e) {
			throw new SystemRuntimeException(this.getSystemRuntime(), String.format("获取[%s]Runtime失败", strIdOrName));
		}
	}
}
