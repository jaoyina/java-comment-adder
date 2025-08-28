package com.deloitte.tms.base.core.extensions.workflow.strategy;

import java.util.ArrayList;
import java.util.List;

import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.util.string.StringUtil;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.dataentity.service.IDEService;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.IEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.common.dto.BasePtcFilingDTO;
import com.deloitte.tms.base.core.common.service.IBasePtcFilingService;
import com.deloitte.tms.base.workflow.beans.MessageOption;
import com.deloitte.tms.base.workflow.enums.WFActionEnum;
import com.deloitte.tms.base.workflow.enums.WFStatusEnum;
import com.deloitte.tms.base.workflow.strategy.def.IEntityInfoStrategy;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;

@Slf4j
public class BasePtcFilingStrategy implements IEntityInfoStrategy {

	/*** 获取EntityService的值
 * @return 返回IDEService类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public IDEService getEntityService() throws Exception {
		return SpringContextHolder.getBean(IBasePtcFilingService.class);
	}

	/*** 获取NewEntity的值
 * @return 返回IEntity类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public IEntity getNewEntity() throws Exception {
		try {
			return getEntityService().getDataEntityRuntime().createEntity();
		} catch (Throwable e) {
			throw new TmsRuntimeException(e);
		}
	}

	/*** 执行getEntityId操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getEntityId(IEntity entity) throws Exception {
		return (String) entity.get(BasePtcFilingDTO.FIELD_BASEPTCFILINGID);
	}

	/*** 执行setEntityId操作
 * @param entity 实体对象
 * @param s 字符串参数
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public void setEntityId(IEntity entity, String s) throws Exception {
		entity.set(BasePtcFilingDTO.FIELD_BASEPTCFILINGID, s);
	}

	/*** 保存或存储数据
 * @param entity 实体对象
 * @param wfCode 代码
 * @param wfStep 字符串参数
 * @param wfStatus 状态
 * @param action 字符串参数
 * @param wfType 类型
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	@Transactional(rollbackFor = Throwable.class, propagation = Propagation.REQUIRES_NEW)
	public void saveWorkFlowInfo(IEntity entity, String wfCode, String wfStep, String wfStatus, String action,
								 String wfType) throws Exception {
		String status = null;

		if (WFActionEnum.WF_ACTION_CANCEL.getCode().equals(action)) {
			status = StaticDict.WfStatus.ITEM_10.getValue();
		} else {
			// 审批状态
			if (wfStatus != null) {
				WFStatusEnum wfStatus2 = WFStatusEnum.getEnumFromWFStatus(wfStatus);
				switch (wfStatus2) {
					case WF_STATUS_UNSUBMIT:
						status = StaticDict.WfStatus.ITEM_10.getValue();
						break;
					case WF_STATUS_INPROGRESS:
						status = StaticDict.WfStatus.ITEM_20.getValue();
						break;
					case WF_STATUS_APPROVE:
						status = StaticDict.WfStatus.ITEM_40.getValue();
						break;
					case WF_STATUS_REJECT:
						status = StaticDict.WfStatus.ITEM_30.getValue();
						break;
					default:
						break;
				}
			}
		}

		// 更新状态
		if (!StringUtil.isEmpty(status)) {
			entity.set(BasePtcFilingDTO.FIELD_WFSTATUS, status);
		}

		try {
			getEntityService().getDataEntityRuntime().executeAction("Save", null, new Object[]{entity}, true);
		} catch (Throwable e) {
			throw new Exception(e);
		}

	}

	/*** 执行getBaseTaxPayerId操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getBaseTaxPayerId(IEntity entity) throws Exception {
		return (String) entity.get(BasePtcFilingDTO.FIELD_BASETAXPAYERID);
	}

	/*** 执行getBaseTaxPayerName操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getBaseTaxPayerName(IEntity entity) throws Exception {
		return (String) entity.get(BasePtcFilingDTO.FIELD_BASETAXPAYERNAME);
	}

	/*** 执行getPeriodType操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getPeriodType(IEntity entity) throws Exception {
		return null;
	}

	/*** 执行getWorkFlowCode操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getWorkFlowCode(IEntity entity) throws Exception {
		return "BASE_PTC_FILING";
	}

	/*** 执行getDeptId操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getDeptId(IEntity entity) throws Exception {
		return (String) entity.get(BasePtcFilingDTO.FIELD_ORGSECTORID4DATA);
	}

	/*** 执行getOrgId操作
 * @param entity 实体对象
 * @return 返回字符串结果
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public String getOrgId(IEntity entity) throws Exception {
		return (String) entity.get(BasePtcFilingDTO.FIELD_ORGID4DATA);
	}

	/*** 执行getMessageOption操作
 * @param entity 实体对象
 * @param wfCode 代码
 * @param action 字符串参数
 * @param status 状态
 * @param wfType 类型
 * @param wfStep 字符串参数
 * @return 返回List<MessageOption>类型的列表
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public List<MessageOption> getMessageOption(IEntity entity, String wfCode, String action, String status,
			String wfType, String wfStep) throws Exception {
		List<MessageOption> options = new ArrayList<>();
		BasePtcFilingDTO rh = (BasePtcFilingDTO) entity;

		IBaseTaxPayerService taxpayerService = SpringContextHolder.getBean(IBaseTaxPayerService.class);
		BaseTaxPayerDTO taxpayer = null;
		try {
			taxpayer = taxpayerService.get(rh.getBaseTaxpayerID());
		} catch (Throwable e) {
			throw new TmsRuntimeException(e);
		}

		String declare = "BASE_PTC_FILING_DECLARE";

		int type = MessageOption.LASTLIVEACTORS;
		MessageOption audit = new MessageOption("10", StaticDict.MsgImportanceLevel.NORMAL.getValue(),
				StaticDict.MsgType.INTERNAL.getValue(), StaticDict.MsgContentType.HTML.getValue(), null, declare, type, null, null,
				null, null, null, entity, taxpayer);
		options.add(audit);
		audit = new MessageOption("10", StaticDict.MsgImportanceLevel.NORMAL.getValue(),
				StaticDict.MsgType.EMAIL.getValue(), StaticDict.MsgContentType.HTML.getValue(), null, declare, type, null, null,
				null, null, null, entity, taxpayer);
		options.add(audit);
		
		return options;
	}
}
