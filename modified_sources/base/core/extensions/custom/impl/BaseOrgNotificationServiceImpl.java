package com.deloitte.tms.base.core.extensions.custom.impl;

import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.common.dto.CodeItemDTO;
import com.deloitte.tms.base.core.extensions.custom.IBaseOrgNotificationService;
import com.deloitte.tms.base.core.extensions.custom.enums.BaseNotificationTypeEnum;
import com.deloitte.tms.base.core.security.dto.BaseUserDeptOrgDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserDeptOrgService;
import com.deloitte.tms.base.srv.msgqueue.MsgQueueUtils;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.date.DateUtils;
import com.deloitte.tsuite.core.dict.StaticDict;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@Service("BaseOrgNotificationServiceImpl")
public class BaseOrgNotificationServiceImpl extends AbstractCoreServiceImpl implements IBaseOrgNotificationService {
    private static final String MSG_CODE = "BASE_ORG_CHANGE";

    @Autowired
    IBaseUserDeptOrgService baseUserDeptOrgService;

    private static final ExecutorService threadPool = ServiceHelper
            .newFixedThreadPool("Org-Change-Notification-threadPool", 20);

    /*** 发送数据或消息
 * @param orgs 参数
 * @param type 类型
 */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void sendMsg(Collection<BaseOrgDTO> orgs, BaseNotificationTypeEnum type) {
        try {
            List<String> userIds = new ArrayList<>();
            List<Integer> msgType = new ArrayList<>();
            msgType.add(StaticDict.MsgType.INTERNAL.getValue());
            msgType.add(StaticDict.MsgType.EMAIL.getValue());
            String token = ServiceContext.getToken();

            threadPool.execute(new Runnable(){
                @Override
                public void run() {
                    CodeItemDTO item = new CodeItemDTO();
                    item.setCodeItemName(type.getText());

                    ServiceContext.setToken(token);
                    for (BaseOrgDTO org: orgs) {
                        try {
                            int mode = MsgQueueUtils.mergeUser_configMode;
                            List<String> userids = new ArrayList<>();
                            if (type != BaseNotificationTypeEnum.CREATE) {
                                // 非创建时使用组织过滤
                                mode = MsgQueueUtils.mergeUser_intersection;
                                userids = getUserIdFromOrg(org.getBaseorgid());
                            }

                            MsgQueueUtils.addToMsgSendQueueEntity("20", com.deloitte.tms.base.srv.msgqueue.StaticDict.MsgImportanceLevel.NORMAL.getValue(), msgType, null, userids, null, null,
                                    DateUtils.getCurrentTimeStamp(), MSG_CODE, org.getBaseorgid(), null, mode, org, item);
                        } catch (Exception e) {
                            log.error("组织"+org.getOrgCode()+type.getText()+"消息发送失败");
                            log.error(e);
                        }
                    }
                }
            });
        } catch (Throwable e) {
            log.error(e);
        }
    }

    /**
     * 按组织获取用户
     * @param orgId
     * @return
     * @throws Throwable
     */
    protected List<String> getUserIdFromOrg(String orgId) {
        try {
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseUserDeptOrgService.FIELD_BASEORGID, orgId);
            List<BaseUserDeptOrgDTO> list = baseUserDeptOrgService.selectDefault(sc);
            return list.stream().map(BaseUserDeptOrgDTO::getUser_id).collect(Collectors.toList());
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
