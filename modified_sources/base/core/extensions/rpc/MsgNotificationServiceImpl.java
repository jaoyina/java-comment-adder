package com.deloitte.tms.base.core.extensions.rpc;

import com.deloitte.tms.base.core.base.dto.MsgIntNotificationDTO;
import com.deloitte.tms.base.core.base.service.IMsgIntNotificationService;
import com.deloitte.tms.base.service.IMsgNotificationService;
import com.deloitte.tms.core.annotation.RpcService;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.netflix.discovery.converters.Auto;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RpcService("MsgNotificationServiceImpl")
public class MsgNotificationServiceImpl implements IMsgNotificationService {
    @Autowired
    IMsgIntNotificationService msgIntNotificationService;

    /*** 执行finishMsg操作
 * @param entityId 唯一标识符字符串
 * @param list 列表数据
 */
    @Override
    public void finishMsg(String entityId, List<String> list) {
        try {
            SearchContextDTO selectCond = new SearchContextDTO();
            selectCond.eq(IMsgIntNotificationService.FIELD_FILEAT2, entityId);
            if (list != null) {
                selectCond.in(IMsgIntNotificationService.FIELD_DSTUSERS, String.join(";", list));
            }
            selectCond.eq(IMsgIntNotificationService.FIELD_ISDONE, 0);
            List<MsgIntNotificationDTO> select = msgIntNotificationService.selectDefault(selectCond);
            for (MsgIntNotificationDTO msgIntNotification : select) {
                msgIntNotification.setIsdone(1);
                msgIntNotification.setIsRead(1);
                msgIntNotificationService.save(msgIntNotification);
            }
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
