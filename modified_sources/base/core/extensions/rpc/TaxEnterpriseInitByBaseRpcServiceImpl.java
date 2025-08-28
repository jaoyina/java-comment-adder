package com.deloitte.tms.base.core.extensions.rpc;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseOrgService;
import com.deloitte.tms.core.annotation.RpcService;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.thread.LockUtil;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseOrg;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseSearch;
import com.deloitte.tms.dminterface.entity.TaxEnterpriseSearchResponseBean;
import com.deloitte.tms.dminterface.service.ITaxEnterpriseInitByBaseRpcService;
import com.deloitte.tms.dminterface.service.TaxEnterpriseService;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.ActionSessionManager;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RpcService("TaxEnterpriseInitByBaseRpcServiceImpl")
public class TaxEnterpriseInitByBaseRpcServiceImpl extends AbstractCoreServiceImpl implements ITaxEnterpriseInitByBaseRpcService {
    @Autowired
    IBaseTaxPayerService baseTaxPayerService;

    /*** 执行insertData操作
 * @param s 字符串参数
 * @param s1 字符串参数
 * @param list 列表数据
 * @return 返回整数结果
 */
    @Override
    public int insertData(String s, String s1, List<Map<String, String>> list) {
        return 0;
    }

    /**
     * 获取需要刷新的纳税主体
     * @return
     */
    protected List<BaseTaxPayerDTO> findPayerForRefresh() throws Throwable {
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseTaxPayerService.FIELD_TAX_TASK_FINISH, 0);
        sc.nn(IBaseTaxPayerService.FIELD_TAX_TASK_ID);
        return baseTaxPayerService.selectDefault(sc);
    }

    /*** 执行refreshStatus操作
 * @param map 映射数据
 * @return 返回整数结果
 */
    @Override
    public int refreshStatus(Map<String, List<String>> map) {
        try {
            // 使用锁判断是否执行
            boolean canRefresh = LockUtil.lockGlobal("TaxEnterpriseRefresh-orgTax", 60*60, true);

            if (canRefresh) {
                try {
                    int total = 0;
                    List<BaseTaxPayerDTO> ids = findPayerForRefresh();
                    ITaxEnterpriseOrgService orgService = ServiceFactory.getService(ITaxEnterpriseOrgService.class);
                    if (!ids.isEmpty()) {
                        for (BaseTaxPayerDTO tax : ids) {
                            try {
                                ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                                    // 执行刷新
                                    orgService.refreshOrgTax(tax);
                                    return null;
                                }, null);
                                total++;
                            } catch (Throwable e) {
                                // 不影响后续
                                log.error(e);
                            }
                        }
                    }
                    return total;
                } finally {
                    // 解锁
                    LockUtil.unlockGlobal("TaxEnterpriseRefresh-orgTax");
                }
            } else {
                throw new BusinessException("企业税务信息采集直连更新后台任务仍在执行中");
            }
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
