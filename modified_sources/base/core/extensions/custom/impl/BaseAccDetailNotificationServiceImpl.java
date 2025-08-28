package com.deloitte.tms.base.core.extensions.custom.impl;

import com.deloitte.tms.base.core.base.dto.BaseAccDTO;
import com.deloitte.tms.base.core.base.dto.BaseAccDetailsDTO;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.service.IBaseAccService;
import com.deloitte.tms.base.core.common.dto.CodeItemDTO;
import com.deloitte.tms.base.core.extensions.custom.IBaseAccDetailNotificationService;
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
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@Service("BaseAccDetailNotificationServiceImpl")
public class BaseAccDetailNotificationServiceImpl extends AbstractCoreServiceImpl implements IBaseAccDetailNotificationService {
    private static final String MSG_CODE = "BASE_ACC_CHANGE";

    @Autowired
    IBaseUserDeptOrgService baseUserDeptOrgService;
    @Autowired
    IBaseAccService baseAccService;

    private static final ExecutorService threadPool = ServiceHelper
            .newFixedThreadPool("AccDetail-Change-Notification-threadPool", 20);

    /*** 发送数据或消息
 * @param orgs 参数
 * @param type 类型
 */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void sendMsg(Collection<BaseAccDetailsDTO> orgs, BaseNotificationTypeEnum type) {
        try {
            List<Integer> msgType = new ArrayList<>();
            msgType.add(StaticDict.MsgType.INTERNAL.getValue());
            msgType.add(StaticDict.MsgType.EMAIL.getValue());
            String token = ServiceContext.getToken();

            Map<String, List<String>> userMap = new HashMap<>();

            threadPool.execute(new Runnable(){
                @Override
                public void run() {
                    CodeItemDTO item = new CodeItemDTO();
                    item.setCodeItemName(type.getText());

                    ServiceContext.setToken(token);

                    Map<String, String> map = findAccSetMap(orgs.stream().map(BaseAccDetailsDTO::getBaseAccId).collect(Collectors.toList()));
                    for (BaseAccDetailsDTO org: orgs) {
                        try {
                            List<String> userids;
                            if (map.containsKey(org.getBaseAccId())) {
                                String setId = map.get(org.getBaseAccId());
                                if (userMap.containsKey(setId)) {
                                    userids = userMap.get(setId);
                                } else {
                                    List<String> tmp = getUserIdFromSetBookid(setId);
                                    userMap.put(setId, tmp);
                                    userids = tmp;
                                }
                            } else {
                                continue;
                            }

                            int mode = MsgQueueUtils.mergeUser_intersection;

                            MsgQueueUtils.addToMsgSendQueueEntity("20", com.deloitte.tms.base.srv.msgqueue.StaticDict.MsgImportanceLevel.NORMAL.getValue(), msgType, null, userids, null, null,
                                    DateUtils.getCurrentTimeStamp(), MSG_CODE, org.getOrgId4Data(), null, mode, org, item);
                        } catch (Exception e) {
                            log.error("会计科目"+org.getAccCode()+type.getText()+"消息发送失败");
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
     * 按账套获取用户
     * @param setBookId
     * @return
     * @throws Throwable
     */
    protected List<String> getUserIdFromSetBookid(String setBookId) {
        try {
            String sql = "SELECT distinct t0.USER_ID FROM T_BASE_USER_DEPT_ORG t0, T_BASEORG t1 WHERE t0.BASEORGID = t1.BASEORGID AND t1.SET_BOOKS_ID=?";
            List<Object> spl = new ArrayList<>();
            spl.add(setBookId);

            List<BaseUserDeptOrgDTO> list = baseUserDeptOrgService.executeSelectSQL(sql, spl);
            return list.stream().map(BaseUserDeptOrgDTO::getUser_id).collect(Collectors.toList());
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    protected Map<String, String> findAccSetMap(List<String> accIds) {
        try {
            SearchContextDTO sc = new SearchContextDTO();
            sc.in(IBaseAccService.FIELD_BASE_ACCID, String.join(";",accIds));
            List<BaseAccDTO> list = baseAccService.selectDefault(sc);

            // 统计账套
            Map<String, String> map = new HashMap<>();
            for (BaseAccDTO dto: list) {
                map.put(dto.getBaseAccId(), dto.getBase_set_booksid());
            }
            return map;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
