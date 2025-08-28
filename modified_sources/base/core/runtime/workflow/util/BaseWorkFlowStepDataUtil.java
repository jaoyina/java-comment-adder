package com.deloitte.tms.base.core.runtime.workflow.util;

import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.base.service.IBaseWorkFlowService;
import com.deloitte.tms.base.core.common.dto.OrgUserDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDTO;
import com.deloitte.tms.base.core.common.service.IOrgUserService;
import com.deloitte.tms.base.core.common.service.IUserRoleService;
import com.deloitte.tms.base.core.wf.dto.WFInstanceDTO;
import com.deloitte.tms.base.core.wf.dto.WFStepDataDTO;
import com.deloitte.tms.base.core.wf.dto.WFWorkListDTO;
import com.deloitte.tms.base.core.wf.service.IWFStepDataService;
import com.deloitte.tms.base.core.wf.service.IWFWorkListService;
import com.deloitte.tms.base.workflow.enums.WFStatusEnum;
import com.deloitte.tms.base.workflow.enums.WFStepEnum;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.codelist.IPSCodeItem;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import net.ibizsys.runtime.security.UserContext;

import java.util.List;
import java.util.stream.Collectors;

public class BaseWorkFlowStepDataUtil {
    protected static ILogger logger = LoggerFactory.getLogger(BaseWorkFlowStepDataUtil.class);

    private static String mapLogicName(String name) {
        if (name == null) {
            return null;
        }
        switch (name) {
            case "启动流程":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.START", name);
            case "流程取消":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.CLOSE", name);
            case "撤销流程":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.CANCEL", name);
            case "一级审批":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.FIRST", name);
            case "二级审批":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.SECOND", name);
            case "三级审批":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.THIRD", name);
            case "四级审批":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.FORTH", name);
            case "五级审批":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.FIFTH", name);
            case "提交人":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.LOGIC.OWNER", name);
            default:
                return name;
        }
    }

    private static String mapStepName(String name) {
        if (name == null) {
            return null;
        }
        switch (name) {
            case "启动流程":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.TRACE.START", name);
            case "流程取消":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.TRACE.CLOSE", name);
            case "撤销流程":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.TRACE.CANCEL", name);
            case "审核不通过":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.TRACE.REJECT", name);
            case "审核通过":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.TRACE.APPROVE", name);
            case "流程通过":
                return UserContext.getCurrent().getLocalization("DEF.LNAME.WFSTEPDATA.TRACE.FINISH", name);
            default:
                return name;
        }
    }

    /**
     * 获取当前审批人
     * @param wfinstance
     * @return
     * @throws Exception
     */
    private static String getActiveWorkListByInstance(WFInstanceDTO wfinstance) throws Throwable {
        if (wfinstance!=null) {
            IWFWorkListService iwfWorkListService = SpringContextHolder.getBean(IWFWorkListService.class);
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IWFWorkListService.FIELD_WFINSTANCEID, wfinstance.getWFInstanceId());
            sc.eq(IWFWorkListService.FIELD_CANCELFLAG, 0);
            List<WFWorkListDTO> list = iwfWorkListService.selectDefault(sc);
            if (!list.isEmpty()) {
                return list.stream().map(WFWorkListDTO::getWFActorId).collect(Collectors.joining(";"));
            }
        }
        return null;
    }

    /**
     * 获取角色名
     *
     * @param roleIds
     * @return
     * @throws Exception
     */
    private static String convertRole(String roleIds) throws Throwable {
        if (roleIds != null) {
            IUserRoleService userRoleService = SpringContextHolder.getBean(IUserRoleService.class);
            SearchContextDTO sc = new SearchContextDTO();
            sc.in(IUserRoleService.FIELD_USERROLEID, roleIds);
            List<UserRoleDTO> roles = userRoleService.selectDefault(sc);
            if (!roles.isEmpty()) {
                return roles.stream().map(UserRoleDTO::getUserRoleName).collect(Collectors.joining(" "));
            } else {
                return "";
            }
        } else {
            return "";
        }
    }

    private static String mapNext(String wfStep, BaseWorkFlowDTO baseWorkFlow, WFInstanceDTO wfinstance) throws Throwable {
        String userIds = getActiveWorkListByInstance(wfinstance);

        switch (WFStepEnum.getEnumFromWFStep(wfStep)) {
            case WF_STEP_FIRST: return mapStepName("一级审批")+"|"+(!StringUtil.isEmpty(baseWorkFlow.getFirstApproverID())
                    ? convertRole(baseWorkFlow.getFirstApproverID())+": " : "" )+convertUser(userIds);
            case WF_STEP_SECOND: return mapStepName("二级审批")+(!StringUtil.isEmpty(baseWorkFlow.getSecondApproverID())
                    ? convertRole(baseWorkFlow.getSecondApproverID())+": " : "" )+convertUser(userIds);
            case WF_STEP_THIRD: return mapStepName("三级审批")+(!StringUtil.isEmpty(baseWorkFlow.getThirdApproverID())
                    ? convertRole(baseWorkFlow.getThirdApproverID())+": " : "" )+convertUser(userIds);
            case WF_STEP_FOURTH: return mapStepName("四级审批")+(!StringUtil.isEmpty(baseWorkFlow.getFourthApproverID())
                    ? convertRole(baseWorkFlow.getFourthApproverID())+": " : "" )+convertUser(userIds);
            case WF_STEP_FIFTH: return mapStepName("五级审批")+(!StringUtil.isEmpty(baseWorkFlow.getFifthApproverID())
                    ? convertRole(baseWorkFlow.getFifthApproverID())+": " : "" )+convertUser(userIds);
            default: return null;
        }
    }

    /**
     * 获取用户名
     *
     * @param userIds
     * @return
     * @throws Exception
     */
    private static String convertUser(String userIds) throws Throwable {
        IOrgUserService orgUserService = SpringContextHolder.getBean(IOrgUserService.class);
        ICodeListRuntime model = orgUserService.getSystemRuntime().getCodeListRuntime("SysOperator");
        if (userIds != null) {
            StringBuilder sb = new StringBuilder();
            String[] ids = userIds.split(";");
            for (String s : ids) {
                IPSCodeItem item = model.getPSCodeItem(s);
                if (item!=null) {
                    sb.append(" " + item.getText());
                } else {
                    SearchContextDTO sc = new SearchContextDTO();
                    sc.eq(IOrgUserService.FIELD_ORGUSERID, s);
                    List<OrgUserDTO> users = orgUserService.selectDefault(sc);
                    if (!users.isEmpty()) {
                        sb.append(" " + users.get(0).getUserData());
                    }
                }
            }

            return sb.toString();
        } else {
            return "";
        }
    }

    /*** 处理相关业务逻辑
 * @param baseWorkFlowDTO 数据传输对象
 * @param stepData 数据内容
 * @param instance 参数
 * @param isCancel 布尔值参数
 * @return 返回WFStepDataDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public static WFStepDataDTO processWfStepData(BaseWorkFlowDTO baseWorkFlowDTO, WFStepDataDTO stepData, WFInstanceDTO instance, boolean isCancel) throws Throwable {
        IWFStepDataService service = SpringContextHolder.getBean(IWFStepDataService.class);

        WFStepDataDTO tmp = (WFStepDataDTO) service.getDataEntityRuntime().createEntity();
        stepData.copyTo(tmp);

        try {
            // 默认不开启
            String auto = CoreContextUtil.getContextProperty("workflow.wfstepdata.auto", "0");
            if ("1".equals(auto)) {
                // 工作流类型代码表
                ICodeListRuntime codeList = service.getSystemRuntime().getCodeListRuntime("WF_CODE");

                // 重新填充信息
                String code = baseWorkFlowDTO.getWfCode();
                String stepName = stepData.getWFStepDataName();
                String logicName = stepData.getWFPLogicName();
                String owner = instance.getOwner();
                String status = baseWorkFlowDTO.getWfStatus();
                String step = baseWorkFlowDTO.getWfStep();

                // 存在下一步的情况
                if (!isCancel&&WFStatusEnum.getEnumFromWFStatus(status)==WFStatusEnum.WF_STATUS_APPROVE) {
                    // 审批通过，无下一步
                    stepName = "流程通过";
                } else if (!isCancel&&WFStatusEnum.getEnumFromWFStatus(status)==WFStatusEnum.WF_STATUS_INPROGRESS) {
                    // 审批中，获取角色及实际审批人
                    // 下一级
                    stepData.setNextTo(mapNext(step, baseWorkFlowDTO, instance));
                } else if (isCancel||WFStatusEnum.getEnumFromWFStatus(status)==WFStatusEnum.WF_STATUS_REJECT) {
                    //驳回下一步为提交人
                    stepData.setNextTo(mapLogicName("提交人") + "| " + convertUser(owner));
                }

                if (!StringUtil.isEmpty(code)) {
                    code = codeList.getPSCodeItem(code).getText();
                    stepData.setWfCode(code);
                    if (!StringUtil.isEmpty(logicName)) {
                        stepData.setWFPLogicName(code + "| " + mapLogicName(logicName));
                    }
                }

                if (!StringUtil.isEmpty(stepName)) {
                    stepData.setWFStepDataName(mapStepName(stepName));
                }

                if (!StringUtil.isEmpty(logicName)) {
                    if (!StringUtil.isEmpty(code)) {
                        stepData.setWFPLogicName(code + "| " + mapLogicName(logicName));
                    }
                }
            }
        } catch (Throwable e) {
            logger.error(e);
            return tmp;
        }
        return stepData;
    }
}
