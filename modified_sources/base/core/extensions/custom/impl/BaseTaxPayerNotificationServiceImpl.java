package com.deloitte.tms.base.core.extensions.custom.impl;

import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgService;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.common.dto.CodeItemDTO;
import com.deloitte.tms.base.core.extensions.custom.IBaseOrgNotificationService;
import com.deloitte.tms.base.core.extensions.custom.IBaseTaxPayerNotificationService;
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
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@Service("BaseTaxPayerNotificationServiceImpl")
public class BaseTaxPayerNotificationServiceImpl extends AbstractCoreServiceImpl implements IBaseTaxPayerNotificationService {
    private static final String MSG_CODE = "BASE_TAX_PAYER_CHANGE";

    @Autowired
    IBaseUserDeptOrgService baseUserDeptOrgService;
    @Autowired
    IBaseOrgService baseOrgService;

    private static final ExecutorService threadPool = ServiceHelper
            .newFixedThreadPool("Payer-Change-Notification-threadPool", 20);

    /*** 发送数据或消息
 * @param orgs 参数
 * @param type 类型
 */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void sendMsg(Collection<BaseTaxPayerDTO> orgs, BaseNotificationTypeEnum type) {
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
                    for (BaseTaxPayerDTO org: orgs) {
                        try {
                            MsgQueueUtils.addToMsgSendQueueEntity("20", com.deloitte.tms.base.srv.msgqueue.StaticDict.MsgImportanceLevel.NORMAL.getValue(), msgType, null, getUserIdFromTaxPayer(org, type), null, null,
                                    DateUtils.getCurrentTimeStamp(), MSG_CODE, org.getOrgId4Data(), null, MsgQueueUtils.mergeUser_intersection, org, item);
                        } catch (Exception e) {
                            log.error("纳税主体"+org.getBase_tax_payername()+type.getText()+"消息发送失败");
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
     * 按纳税主体获取用户
     * @param payer
     * @return
     * @throws Throwable
     */
    protected List<String> getUserIdFromTaxPayer(BaseTaxPayerDTO payer, BaseNotificationTypeEnum type) {
        try {
            List<BaseOrgDTO> orgs = new ArrayList<>();
            if (type == BaseNotificationTypeEnum.CREATE) {
                // 创建时直接使用纳税主体组织
                if (payer.getOrgId4Data()!=null) {
                    orgs.add(baseOrgService.get(payer.getOrgId4Data()));
                }
            } else {
                // 否则使用所有组织
                SearchContextDTO sc = new SearchContextDTO();
                sc.eq(IBaseOrgService.FIELD_TAX_PAYER_ID, payer.getBase_tax_payerid());
                orgs = baseOrgService.selectDefault(sc);
            }

            if (orgs.isEmpty()) {
                return new ArrayList<>();
            } else {
                String org = String.join(";", orgs.stream().map(BaseOrgDTO::getBaseorgid).collect(Collectors.toSet()));
                SearchContextDTO sc = new SearchContextDTO();
                sc.in(IBaseUserDeptOrgService.FIELD_BASEORGID, org);
                List<BaseUserDeptOrgDTO> list = baseUserDeptOrgService.selectDefault(sc);
                return list.stream().map(BaseUserDeptOrgDTO::getUser_id).collect(Collectors.toList());
            }
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
