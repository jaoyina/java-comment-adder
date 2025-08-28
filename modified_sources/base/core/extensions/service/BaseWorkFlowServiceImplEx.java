package com.deloitte.tms.base.core.extensions.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Priority;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.base.service.IBaseWorkFlowService;
import com.deloitte.tms.base.core.base.service.impl.BaseWorkFlowServiceImpl;
import com.deloitte.tms.base.core.runtime.BaseSystemGatewayWFUtils;
import com.deloitte.tms.base.core.runtime.workflow.WFConst;
import com.deloitte.tms.base.core.runtime.workflow.WFStepAction;
import com.deloitte.tms.base.core.runtime.workflow.util.BaseWorkFlowStepDataUtil;
import com.deloitte.tms.base.core.wf.dto.WFInstanceDTO;
import com.deloitte.tms.base.core.wf.dto.WFStepDataDTO;
import com.deloitte.tms.base.core.wf.dto.WFWorkListDTO;
import com.deloitte.tms.base.core.wf.service.IWFInstanceService;
import com.deloitte.tms.base.core.wf.service.IWFStepDataService;
import com.deloitte.tms.base.core.wf.service.IWFWorkListService;
import com.deloitte.tms.base.workflow.beans.StepDataResponse;
import com.deloitte.tms.base.workflow.beans.WorkListResponse;
import com.deloitte.tms.base.workflow.enums.WFActionEnum;
import com.deloitte.tms.base.workflow.enums.WFStatusEnum;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.StringUtil;

import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.r8.wf.util.domain.WFInstance;
import net.ibizsys.central.r8.wf.util.domain.WFTaskWay;
import net.ibizsys.central.util.PageRequest;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.dataentity.action.IPSDEAction;
import net.ibizsys.model.dataentity.ds.IPSDEDataSet;
import net.ibizsys.runtime.SystemRuntimeException;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.dataentity.IDataEntityRuntimeContext;
import net.ibizsys.runtime.dataentity.action.IDEActionPluginRuntime;
import net.ibizsys.runtime.dataentity.ds.IDEDataSetPluginRuntime;
import net.ibizsys.runtime.security.UserContext;
import net.ibizsys.runtime.util.ActionSessionManager;
import net.ibizsys.runtime.util.IAction;

@Priority(100)
@Service
public class BaseWorkFlowServiceImplEx extends BaseWorkFlowServiceImpl {

	@Autowired
	private PlatformTransactionManager txManager;

	@Autowired
	BaseSystemGatewayWFUtils baseSystemGatewayWFUtils;

	@Autowired
	IWFInstanceService wfInstanceService;

	@Autowired
	IWFStepDataService wfStepDataService;

	@Autowired
	IWFWorkListService wfWorkListService;

	@Override
	protected BaseWorkFlowDTO onStartWorkflow(BaseWorkFlowDTO dto) throws Throwable {
		BaseWorkFlowDTO temp = new BaseWorkFlowDTO();
		dto.copyTo(temp);

//        SearchContextDTO ctx = new SearchContextDTO();
//        ctx.eq(IBaseWorkFlowService.FIELD_BASE_WORK_FLOWID, dto.getBaseWorkFlowId());
//        if (!this.getDataEntityRuntime().existsData(ctx)) {
		// 涉及到回调操作，先提交创建
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		// 事物隔离级别，开启新事务
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		TransactionStatus status = txManager.getTransaction(def);
		try {
			this.save(dto);
			txManager.commit(status);
		} catch (Exception e) {
			txManager.rollback(status);
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "创建BaseWorkFlow发生错误" + e.getMessage());
		}
//        }

		WFInstance wfInstance = new WFInstance();
		dto.any().put("wf_type", dto.getWfType());
		wfInstance.set(WFConst.ACTIVEDATA, dto.any());
		baseSystemGatewayWFUtils.wfStart(getSystemRuntime().getDeploySystemId(), "app", this.getDataEntityRuntime().getName().toLowerCase(),
				dto.getBaseWorkFlowId(), wfInstance);
		dto = this.get(dto.getBaseWorkFlowId());
		return dto;
	}

	@Override
	protected BaseWorkFlowDTO onAgree(BaseWorkFlowDTO dto) throws Throwable {
		BaseWorkFlowDTO temp = new BaseWorkFlowDTO();
		dto.copyTo(temp);
		List<WFTaskWay> wfTaskWays = baseSystemGatewayWFUtils.getWFLink(getSystemRuntime().getDeploySystemId(), "app",
				this.getDataEntityRuntime().getName().toLowerCase(), dto.getBaseWorkFlowId(), null, null);
		if (wfTaskWays == null || wfTaskWays.size() == 0) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "用户无法处理该流程");
		}
		WFTaskWay wfTaskWay = null;
		for (WFTaskWay way : wfTaskWays) {
			if (WFStepAction.WFACTION_AGREE_MAP.containsKey(way.getSequenceflowid())) {
				wfTaskWay = way;
				break;
			}
		}
		if (wfTaskWay == null) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法获取流程审批节点");
		}
		dto = this.get(dto.getBaseWorkFlowId());
		temp.copyTo(dto);
		dto.any().put("wf_type", dto.getWfType());
		wfTaskWay.set(WFConst.ACTIVEDATA, dto.any());
		baseSystemGatewayWFUtils.wfSubmit(getSystemRuntime().getDeploySystemId(), "app", this.getDataEntityRuntime().getName().toLowerCase(),
				dto.getBaseWorkFlowId(), wfTaskWay.getTaskid(), wfTaskWay);

		dto = this.get(dto.getBaseWorkFlowId());
		return dto;
	}

	@Override
	protected BaseWorkFlowDTO onReject(BaseWorkFlowDTO dto) throws Throwable {
		BaseWorkFlowDTO temp = new BaseWorkFlowDTO();
		dto.copyTo(temp);
		List<WFTaskWay> wfTaskWays = baseSystemGatewayWFUtils.getWFLink(getSystemRuntime().getDeploySystemId(), "app",
				this.getDataEntityRuntime().getName().toLowerCase(), dto.getBaseWorkFlowId(), null, null);
		if (wfTaskWays == null || wfTaskWays.size() == 0) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "用户无法处理该流程");
		}
		WFTaskWay wfTaskWay = null;
		for (WFTaskWay way : wfTaskWays) {
			if (WFStepAction.WFACTION_REJECT_MAP.containsKey(way.getSequenceflowid())) {
				wfTaskWay = way;
				break;
			}
		}
		if (wfTaskWay == null) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法获取流程审批节点");
		}
		dto = this.get(dto.getBaseWorkFlowId());
		temp.copyTo(dto);
		dto.any().put("wf_type", dto.getWfType());
		wfTaskWay.set(WFConst.ACTIVEDATA, dto.any());
		baseSystemGatewayWFUtils.wfSubmit(getSystemRuntime().getDeploySystemId(), "app", this.getDataEntityRuntime().getName().toLowerCase(),
				dto.getBaseWorkFlowId(), wfTaskWay.getTaskid(), wfTaskWay);

		dto = this.get(dto.getBaseWorkFlowId());
		return dto;
	}

	/*** 执行onCancel操作
 * @param dto 数据传输对象
 * @return 返回BaseWorkFlowDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public BaseWorkFlowDTO onCancel(BaseWorkFlowDTO dto) throws Throwable {
//        WFInstance wfInstance = new WFInstance();
//
//        baseSystemGatewayWFUtils.wfCancel("base", "app",
//                this.getDataEntityRuntime().getName().toLowerCase(), dto.getBaseWorkFlowId(), wfInstance);
		AuthenticationUser user = AuthenticationUser.getAuthenticationUser();
		// 备注
		Object memo = dto.get(WFConst.WFMEMO);

		dto = this.get(dto.getBaseWorkFlowId());

		if (!"40".equals(dto.getWfStatus())) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "非可审批状态");
		}

		dto.setWfStatus("10");
		dto.setWFState(0);
		this.update(dto);

		// 流程实例 状态更新
		SearchContextDTO ctx = new SearchContextDTO();
		ctx.eq(IWFInstanceService.FIELD_REALINSTID, dto.getWFInstanceId());
		List<WFInstanceDTO> instanceDTOS = wfInstanceService.selectDefault(ctx);
		if (instanceDTOS.size() == 0)
			throw new SystemRuntimeException(this.getSystemRuntime(), "未找到对应流程实例");

		WFInstanceDTO instance = instanceDTOS.get(0);
		instance.resetActiveStepId();
		instance.resetActiveStepName();
		instance.setWFState("3");
		wfInstanceService.update(instance);

		// worklist清空
		IWFWorkListService iWFWorkListService = this.getSystemRuntime().getWFWorkListService();
		SearchContextDTO worklistctx = new SearchContextDTO();
		worklistctx.eq(IWFWorkListService.FIELD_WFINSTANCEID, dto.getWFInstanceId());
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

		// 登记流程步骤数据
		WFStepDataDTO stepDataDTO = new WFStepDataDTO();
		stepDataDTO.setWFStepDataName("撤销流程");
		stepDataDTO.setConnectionName("撤销流程");
		stepDataDTO.setWFPLogicName("撤销流程");
		stepDataDTO.setActorId(ServiceContext.getRealUserId());
		stepDataDTO.setActorName(ServiceContext.getRealUsername());
		stepDataDTO.setActionTime(new Timestamp(System.currentTimeMillis()));
		stepDataDTO.setWFInstanceId(instance.getWFInstanceId());
		stepDataDTO.setUserData(instance.getBusinessKey());
		stepDataDTO.setWfType(instance.getWfType());
		stepDataDTO.setWfCode(instance.getWfCode());
//		stepDataDTO.setWFStepId(instance.getActiveStepId())
//		stepDataDTO.setWFStepName(instance.getActiveStepName());
		// 备注
		stepDataDTO.setMemo(DataObject.getStringValue(memo, null));

		stepDataDTO = BaseWorkFlowStepDataUtil.processWfStepData(dto, stepDataDTO, instance, true);
		wfStepDataService.create(stepDataDTO);

		return dto;
	}

	/*** 执行onCancelByOwner操作
 * @param dto 数据传输对象
 * @return 返回BaseWorkFlowDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public BaseWorkFlowDTO onCancelByOwner(BaseWorkFlowDTO dto) throws Throwable {
		WFInstance wfInstance = new WFInstance();
		wfInstance.set("srfwfmemo", dto.get("srfwfmemo"));

		baseSystemGatewayWFUtils.wfWithdraw(getSystemRuntime().getDeploySystemId(), "app", this.getDataEntityRuntime().getName().toLowerCase(),
				dto.getBaseWorkFlowId(), wfInstance);
		dto = this.get(dto.getBaseWorkFlowId());
		return dto;
	}

	@Override
	protected BaseWorkFlowDTO onCheckAccessStatus(BaseWorkFlowDTO dto) throws Throwable {
		try {
			boolean canAccess = false;
			String actionName = (String) dto.get("WF_ACTION");
			String baseWorkFlowId = dto.getBaseWorkFlowId();

			if (StringUtil.isEmpty(actionName)) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
						UserContext.getCurrent().getLocalization("ERROR.STD.WORKFLOW.SERVICE.METHOD.PARAMATER.ISNULL",
								new String[] { "checkAccessStatus", "actionName" }, "工作流服务{0}方法参数:{1} 为空"));
			}
			if (StringUtil.isEmpty(baseWorkFlowId)) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
						UserContext.getCurrent().getLocalization("ERROR.STD.WORKFLOW.SERVICE.METHOD.PARAMATER.ISNULL",
								new String[] { "checkAccessStatus", "entityId" }, "工作流服务{0}方法参数:{1} 为空"));
			}

			// 是否在流程中
			boolean inProgress = false;
			// 是否在当前代办清单中
			boolean inWorkList = false;
			// 是否是提交人
			boolean isOwner = false;
			// 是否最后操作人
			boolean isLast = false;
			// 是否通过
			boolean isApprove = false;
			// 是否撤销
			boolean isCancel = false;

			// 检查是否在流程中
			SearchContextDTO sc = new SearchContextDTO();
			sc.eq(IBaseWorkFlowService.FIELD_BASE_WORK_FLOWID, baseWorkFlowId);
			sc.setPageable(PageRequest.of(1, Integer.MAX_VALUE));
//			List<Sort.Order> sortlist = new ArrayList<Sort.Order>();
//			sortlist.add(Sort.Order.desc(IBaseWorkFlowService.FIELD_CREATEDATE));
			sc.setPageSort(Sort.by(Sort.Order.desc(IBaseWorkFlowService.FIELD_CREATEDATE)));
			List<BaseWorkFlowDTO> list = this.selectDefault(sc);
			if (!list.isEmpty()) {
				BaseWorkFlowDTO wi = list.get(0);
				String wfStatus = wi.getWfStatus();

				if (WFStatusEnum.WF_STATUS_UNSUBMIT.getCode().equals(wfStatus)) {
					inProgress = false;
					isApprove = false;
				} else {

					// 查找提交人
					List<StepDataResponse> stepList = observe(baseWorkFlowId);
					long time = 0;
					String owner = "";

					long lasttime = 0;
					String last = "";
					String action = "";

					for (StepDataResponse step : stepList) {
						long createtime = step.getCreatedate().getTime();

						// 提交人
						if (WFActionEnum.WF_ACTION_START.getCode().equals(step.getWfplogicname())) {
							if (createtime > time) {
								time = createtime;
								owner = step.getActorid();
							}
						}

						// 最后操作人
						if (createtime > lasttime) {
							lasttime = createtime;
							last = step.getActorid();
							action = step.getWfplogicname();
						}
					}

					if (WFActionEnum.WF_ACTION_CANCEL.getCode().equals(action)) {
						isCancel = true;
					}

					if (WFStatusEnum.WF_STATUS_INPROGRESS.getCode().equals(wfStatus)) {
						inProgress = true;
						isApprove = false;

						// 所有者可以关闭流程
						if (ServiceContext.getRealUserId().equals(owner)) {
							isOwner = true;
						} else {
							isOwner = false;
						}

						// 最后一步操作是操作人且非启动流程可以撤回
						if (ServiceContext.getRealUserId().equals(last)
								&& !WFActionEnum.WF_ACTION_START.getCode().equals(action)) {
							isLast = true;
						} else {
							isLast = false;
						}
					} else if (WFStatusEnum.WF_STATUS_APPROVE.getCode().equals(wfStatus)) {
						inProgress = false;
						isApprove = true;
					} else if (WFStatusEnum.WF_STATUS_REJECT.getCode().equals(wfStatus)) {
						inProgress = false;
						isApprove = false;
					} else if (WFStatusEnum.WF_STATUS_UNSUBMIT.getCode().equals(wfStatus)) {
						// 撤回
						inProgress = false;
						isApprove = false;
					}
				}
			} else {
				inProgress = false;
				isApprove = false;
			}

			// 检查是否在当前清单中
			if (inProgress) {
				List<WorkListResponse> wlList = todoList(ServiceContext.getRealUserId());
				for (WorkListResponse wl : wlList) {
					if (baseWorkFlowId.equals(wl.getSrfkey())) {
						inWorkList = true;
						break;
					}
				}
			}
			WFActionEnum wfa = WFActionEnum.getEnumFromWFAction(actionName);
			switch (wfa) {
			case WF_ACTION_START:
				// 提交 - 必须不在流程中，如果是通过则需要撤销
				canAccess = !inProgress && (!isApprove || isCancel);
				break;
			case WF_ACTION_APPROVE:
				// 审批 - 必须在流程中且在代办中
				canAccess = inProgress && inWorkList;
				break;
			case WF_ACTION_REJECT:
				// 审批 - 必须在流程中且在代办中
				canAccess = inProgress && inWorkList;
				break;
			case WF_ACTION_RESTART:
				// 重启流程 - 必须在流程中
				canAccess = inProgress;
				break;
			case WF_ACTION_CANCEL:
				// 撤销流程 - 必须已审批并且之前不是撤销
				canAccess = isApprove && !isCancel;
				break;
			case WF_ACTION_CLOSE:
				// 本人关闭 - 必须在流程中且为提交人
				canAccess = inProgress && isOwner;
				break;
			case WF_ACTION_REVOKE:
				// 撤回 - 必须在流程中且是上一操作人
				canAccess = inProgress && isLast;
				break;
			default:
				canAccess = false;
				break;
			}

			BaseWorkFlowDTO result = new BaseWorkFlowDTO();
			result.set("WF_ACCESS", canAccess);
			return result;
		} catch (Exception e) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization(
					"ERROR.STD.WORKFLOW.SERVICE.CHECK.ERROR", new String[] { e.getMessage() }, "工作流操作检查发生错误: {0}"));
		}
	}

	@Override
	protected BaseWorkFlowDTO onCheckAllAccessStatus(BaseWorkFlowDTO dto) throws Throwable {
		try {
			String baseWorkFlowId = dto.getBaseWorkFlowId();
			if (StringUtil.isEmpty(baseWorkFlowId)) {
				throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
						UserContext.getCurrent().getLocalization("ERROR.STD.WORKFLOW.SERVICE.METHOD.PARAMATER.ISNULL",
								new String[] { "checkAccessStatus", "entityId" }, "工作流服务{0}方法参数:{1} 为空"));
			}

			/*
			 * String baseWorkFlowId = basicInfoStrategy.getWorkFlowIdConvertStrategy()
			 * .convertEnitityId2WorkFlowId(entityId);
			 */

			// 是否在流程中
			boolean inProgress = false;
			// 是否在当前代办清单中
			boolean inWorkList = false;
			// 是否是提交人
			boolean isOwner = false;
			// 是否是最后操作人
			boolean isLast = false;
			// 是否通过
			boolean isApprove = false;
			// 是否撤销
			boolean isCancel = false;

			// 检查是否在流程中
			SearchContextDTO sc = new SearchContextDTO();
			sc.eq(IBaseWorkFlowService.FIELD_BASE_WORK_FLOWID, baseWorkFlowId);
			sc.setPageable(PageRequest.of(1, Integer.MAX_VALUE));
//			List<Sort.Order> sortlist = new ArrayList<Sort.Order>();
//			sortlist.add(Sort.Order.desc(IBaseWorkFlowService.FIELD_CREATEDATE));
			sc.setPageSort(Sort.by(Sort.Order.desc(IBaseWorkFlowService.FIELD_CREATEDATE)));
			List<BaseWorkFlowDTO> list = this.selectDefault(sc);
			if (!list.isEmpty()) {
				BaseWorkFlowDTO wi = list.get(0);
				String wfStatus = wi.getWfStatus();

				if (WFStatusEnum.WF_STATUS_UNSUBMIT.getCode().equals(wfStatus)) {
					inProgress = false;
					isApprove = false;
				} else {
					// 按时间倒序获取记录
					List<StepDataResponse> stepList = observe(baseWorkFlowId);
					long time = 0;
					String owner = "";

					long lasttime = 0;
					String last = "";
					String action = "";

					for (StepDataResponse step : stepList) {
						long createtime = step.getCreatedate().getTime();

						// 提交人
						if (WFActionEnum.WF_ACTION_START.getCode().equals(step.getWfplogicname())) {
							if (createtime > time) {
								time = createtime;
								owner = step.getActorid();
							}
						}

						// 最后操作人
						if (createtime > lasttime) {
							lasttime = createtime;
							last = step.getActorid();
							action = step.getWfplogicname();
						}
					}

					if (WFActionEnum.WF_ACTION_CANCEL.getCode().equals(action)) {
						isCancel = true;
					}

					if (WFStatusEnum.WF_STATUS_INPROGRESS.getCode().equals(wfStatus)) {
						// 流程中
						inProgress = true;
						isApprove = false;

						if (ServiceContext.getRealUserId().equals(owner)) {
							isOwner = true;
						} else {
							isOwner = false;
						}

						if (ServiceContext.getRealUserId().equals(last)
								&& !WFActionEnum.WF_ACTION_START.getCode().equals(action)) {
							isLast = true;
						} else {
							isLast = false;
						}
					} else if (WFStatusEnum.WF_STATUS_APPROVE.getCode().equals(wfStatus)) {
						// 已通过
						inProgress = false;
						isApprove = true;
					} else if (WFStatusEnum.WF_STATUS_REJECT.getCode().equals(wfStatus)) {
						// 已驳回
						inProgress = false;
						isApprove = false;
					} else if (WFStatusEnum.WF_STATUS_UNSUBMIT.getCode().equals(wfStatus)) {
						// 已撤回 / 未提交
						inProgress = false;
						isApprove = false;
					}
				}
			} else {
				inProgress = false;
				isApprove = false;
			}

			// 检查是否在当前清单中
			if (inProgress) {
				List<WorkListResponse> wlList = todoList(ServiceContext.getRealUserId());
				for (WorkListResponse wl : wlList) {
					if (baseWorkFlowId.equals(wl.getSrfkey())) {
						inWorkList = true;
						break;
					}
				}
			}

			Map<String, Boolean> map = new HashMap<>();
			map.put(WFActionEnum.WF_ACTION_START.getCode(), !inProgress && (!isApprove || isCancel));
			map.put(WFActionEnum.WF_ACTION_APPROVE.getCode(), inProgress && inWorkList);
			map.put(WFActionEnum.WF_ACTION_REJECT.getCode(), inProgress && inWorkList);
			map.put(WFActionEnum.WF_ACTION_CANCEL.getCode(), isApprove && !isCancel);
			map.put(WFActionEnum.WF_ACTION_RESTART.getCode(), inProgress);
			map.put(WFActionEnum.WF_ACTION_CLOSE.getCode(), inProgress && isOwner);
			map.put(WFActionEnum.WF_ACTION_REVOKE.getCode(), inProgress && isLast);

			BaseWorkFlowDTO result = new BaseWorkFlowDTO();
			result.reload(map, true);
			return result;
		} catch (Exception e) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization(
					"ERROR.STD.WORKFLOW.SERVICE.CHECK.ERROR", new String[] { e.getMessage() }, "工作流操作检查发生错误: {0}"));
		}
	}

	private List<StepDataResponse> observe(String id) throws Throwable {
		if (StringUtil.isEmpty(id)) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "参数不完整!");
		}

		// 直接从库中获取
		List<StepDataResponse> dataList = new ArrayList<>();
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(IWFStepDataService.FIELD_USERDATA, id);
		sc.setPageable(PageRequest.of(1, Integer.MAX_VALUE));
//		List<Sort.Order> sortlist = new ArrayList<Sort.Order>();
//		sortlist.add(Sort.Order.desc(IWFStepDataService.FIELD_CREATEDATE));
		sc.setPageSort(Sort.by(Sort.Order.desc(IWFStepDataService.FIELD_CREATEDATE)));

		List<WFStepDataDTO> stepList = wfStepDataService.selectDefault(sc);
		for (WFStepDataDTO step : stepList) {
			StepDataResponse sdr = convertWFStepData2StepDataResponse(step, this.getDataEntityRuntime().getName(),
					null);
			dataList.add(sdr);
		}

		return dataList;
	}

	private StepDataResponse convertWFStepData2StepDataResponse(WFStepDataDTO stepData, String deid, String wfid) {
		if (stepData == null) {
			return null;
		}

		StepDataResponse sdr = new StepDataResponse();
		sdr.setActorid(stepData.getActorId());
		sdr.setActorname(stepData.getActorName());
		sdr.setConnectionname(stepData.getConnectionName());
		sdr.setCreatedate(stepData.getCreateDate());
		sdr.setCreateman(stepData.getCreateMan());
		sdr.setMemo(stepData.getMemo());
		sdr.setUpdatedate(stepData.getUpdateDate());
		sdr.setUpdateman(stepData.getUpdateMan());
		sdr.setUserdata(stepData.getUserData());
		sdr.setWfactionlanrestag(stepData.getWFActionLanResTag());
		sdr.setWfinstanceid(stepData.getWFInstanceId());
		sdr.setWfinstancename(stepData.getWFInstanceName());
		sdr.setWfplogicname(stepData.getWFPLogicName());
		sdr.setWfstepdataid(stepData.getWFStepDataId());
		sdr.setWfstepdataname(stepData.getWFStepDataName());
		sdr.setWfstepid(stepData.getWFStepId());
		sdr.setWfsteplanrestag(stepData.getWFStepLanResTag());
		sdr.setWfstepname(stepData.getWFStepName());
		sdr.setSrfdeid(deid);
		sdr.setWfworkflowid(wfid);

		return sdr;
	}

	private List<WorkListResponse> todoList(String userid) throws Throwable {
		SearchContextDTO sc = new SearchContextDTO();
		sc.eq(IWFWorkListService.FIELD_WFACTORID, userid);
		sc.eq(IWFWorkListService.FIELD_CANCELFLAG, "0");
		List<WFWorkListDTO> list = wfWorkListService.selectDefault(sc);
		List<WorkListResponse> result = new ArrayList<>();
		for (WFWorkListDTO wl : list) {
			WorkListResponse wlr = convertWFWorkList2WorkListResponse(wl);
			result.add(wlr);
		}
		return result;
	}

	private WorkListResponse convertWFWorkList2WorkListResponse(WFWorkListDTO stepData) {
		if (stepData == null) {
			return null;
		}

		WorkListResponse wlr = new WorkListResponse();

		wlr.setActorid(stepData.getWFActorId());
		wlr.setCreatedate(stepData.getCreateDate());
		wlr.setSrfkey(stepData.getUserData());
		wlr.setWfinstanceid(stepData.getWFInstanceId());
		wlr.setWfinstancename(stepData.getWFInstanceName());
		wlr.setWfstepname(stepData.getWFStepName());
		wlr.setWfworkflowid(stepData.getWFWorkflowId());
		wlr.setWfworkflowname(stepData.getWFWorkflowName());

		return wlr;
	}

	@Override
	protected void onPrepare() {
		super.onPrepare();
		try {
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_CREATE, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeCreate(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterCreate(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_UPDATE, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeUpdate(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterUpdate(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_REMOVE, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					String dto = (String) args[0];
					onBeforeRemove(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterRemove(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_GET, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					String dto = (String) args[0];
					onBeforeGet(dto);
					BaseWorkFlowDTO result = (BaseWorkFlowDTO) iDataEntityRuntimeContext.executeActionReal(iPSDEAction,
							args, actionData);
					return onAfterGet(result, dto);
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_GETDRAFT, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeGetDraft(dto);
					BaseWorkFlowDTO result = (BaseWorkFlowDTO) iDataEntityRuntimeContext.executeActionReal(iPSDEAction,
							args, actionData);
					return onAfterGetDraft(result, dto);
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_AGREE, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					return ActionSessionManager.getTransactionalUtil().required(new IAction() {
						@Override
						public Object execute(Object[] args) throws Throwable {
							return onAgree((BaseWorkFlowDTO) args[0]);
						}
					}, args);
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_CANCEL, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					return ActionSessionManager.getTransactionalUtil().required(new IAction() {
						@Override
						public Object execute(Object[] args) throws Throwable {
							return onCancel((BaseWorkFlowDTO) args[0]);
						}
					}, args);
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_CANCELBYOWNER,
					new IDEActionPluginRuntime() {
						@Override
						public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext,
								IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
							return ActionSessionManager.getTransactionalUtil().required(new IAction() {
								@Override
								public Object execute(Object[] args) throws Throwable {
									return onCancelByOwner((BaseWorkFlowDTO) args[0]);
								}
							}, args);
						}
					});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_CHECKACCESSSTATUS,
					new IDEActionPluginRuntime() {
						@Override
						public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext,
								IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
							return ActionSessionManager.getTransactionalUtil().required(new IAction() {
								@Override
								public Object execute(Object[] args) throws Throwable {
									return onCheckAccessStatus((BaseWorkFlowDTO) args[0]);
								}
							}, args);
						}
					});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_CHECKALLACCESSSTATUS,
					new IDEActionPluginRuntime() {
						@Override
						public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext,
								IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
							return ActionSessionManager.getTransactionalUtil().required(new IAction() {
								@Override
								public Object execute(Object[] args) throws Throwable {
									return onCheckAllAccessStatus((BaseWorkFlowDTO) args[0]);
								}
							}, args);
						}
					});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_ENDWF, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeEndWF(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterEndWF(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_REJECT, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					return ActionSessionManager.getTransactionalUtil().required(new IAction() {
						@Override
						public Object execute(Object[] args) throws Throwable {
							return onReject((BaseWorkFlowDTO) args[0]);
						}
					}, args);
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_RESTARTWF, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeRestartWF(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterRestartWF(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_ROLLBACKWF, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeRollbackWF(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterRollbackWF(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_STARTWF, new IDEActionPluginRuntime() {
				@Override
				public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEAction iPSDEAction,
						Object[] args, Object actionData) throws Throwable {
					BaseWorkFlowDTO dto = (BaseWorkFlowDTO) args[0];
					onBeforeStartWF(dto);
					iDataEntityRuntimeContext.executeActionReal(iPSDEAction, args, actionData);
					onAfterStartWF(dto);
					return null;
				}
			});
			this.getDataEntityRuntime().registerDEActionPluginRuntime(ACTION_STARTWORKFLOW,
					new IDEActionPluginRuntime() {
						@Override
						public Object execute(IDataEntityRuntimeContext iDataEntityRuntimeContext,
								IPSDEAction iPSDEAction, Object[] args, Object actionData) throws Throwable {
							return ActionSessionManager.getTransactionalUtil().required(new IAction() {
								@Override
								public Object execute(Object[] args) throws Throwable {
									return onStartWorkflow((BaseWorkFlowDTO) args[0]);
								}
							}, args);
						}
					});

			// 结果集
			this.getDataEntityRuntime().registerDEDataSetPluginRuntime(DATASET_DEFAULT, new IDEDataSetPluginRuntime() {
				@Override
				public Object fetch(IDataEntityRuntimeContext iDataEntityRuntimeContext, IPSDEDataSet iPSDEDataSet,
						Object[] args, Object actionData) throws Throwable {
					return iDataEntityRuntimeContext.fetchDataSetReal(iPSDEDataSet, args, actionData);
				}
			});
		} catch (Throwable e) {
			throw new RuntimeException(String.format("准备实体服务发生异常，%s", e.getMessage()), e);
		}
	}

}
