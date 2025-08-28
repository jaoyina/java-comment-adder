package com.deloitte.tms.base.core.extensions.custom.impl;

import com.deloitte.tms.base.core.base.dto.BaseTaxInfStaffDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.IBaseTaxInfStaffService;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseAccountService;
import com.deloitte.tms.core.enums.WhereExpressionTypeEnums;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.repository.mybatis.WhereExpression;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;

import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseAccount;
import com.deloitte.tms.dminterface.service.TaxEnterpriseService;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.ActionSessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service("TaxEnterpriseAccountServiceImpl")
public class TaxEnterpriseAccountServiceImpl extends AbstractCoreServiceImpl implements ITaxEnterpriseAccountService {
    @Autowired
    IBaseTaxInfStaffService baseTaxInfStaffService;

    /*** 保存或存储数据
 * @param payer 参数
 * @param staff 参数
 * @return 返回字符串结果
 */
    @Override
    public String saveAccount(BaseTaxPayerDTO payer, BaseTaxInfStaffDTO staff) {
        try {
            String error = null;
            if (staff.getIsDec()!=null&&staff.getIsDec()==1&&staff.getIsSubDec()!=null&&staff.getIsSubDec()==1) {
                logger.debug(">>>开始保存直连多账号");
                if (StringUtil.isEmpty(payer.getCytUsercode())) {
                    throw new BusinessException("未创建企业信息");
                }

                TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
                ITaxEnterpriseAccount account = getAccountInfo(payer, staff);

                String id = service.doTaxEnterpriseAccount(account, false);
                int index = id.indexOf('|');
                if (index >= 0) {
                    logger.debug(">>>>多账号校验不通过，"+id);
                    error = id.substring(index + 1);
                    id = id.substring(0, index);
                }
                if (!id.equals(staff.getAccountId())) {
                    staff.setAccountId(id);
                    // 先落库
                    String finalId = id;
                    ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                        // 直接更新库，避免触发update附加逻辑
                        Map<String, Object> updateMap = new HashMap<>();
                        updateMap.put(IBaseTaxInfStaffService.FIELD_ACCOUNT_ID, finalId);
                        baseTaxInfStaffService.rawUpdateWhere(updateMap, new WhereExpression(IBaseTaxInfStaffService.FIELD_BASE_TAX_INF_STAFFID, WhereExpressionTypeEnums.EQ, staff.getBaseTaxInfStaffId()));
                        return null;
                    }, null);
                }
            }
            return error;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 执行createAccount操作
 * @param payer 参数
 * @return 返回字符串结果
 */
    @Override
    public String createAccount(BaseTaxPayerDTO payer) {
        try {
            List<String> errList = new ArrayList<>();
            if (payer.getCytUsercode()!=null) {
                TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
                logger.debug(">>>开始根据纳税主体创建托管账号");

                SearchContextDTO sc = new SearchContextDTO();
                sc.eq(IBaseTaxInfStaffService.FIELD_INF_STAFF, payer.getBase_tax_payerid());
                sc.eq(IBaseTaxInfStaffService.FIELD_IS_DEC, 1);
                sc.eq(IBaseTaxInfStaffService.FIELD_IS_SUB_DEC, 1);
                sc.nvl(IBaseTaxInfStaffService.FIELD_ACCOUNT_ID);
                List<BaseTaxInfStaffDTO> list = baseTaxInfStaffService.selectDefault(sc);
                logger.debug(">>>>共需创建托管账号:"+list.size());

                for (BaseTaxInfStaffDTO staff: list) {
                    String error = null;
                    try {
                        ITaxEnterpriseAccount account = getAccountInfo(payer, staff);

                        String id = service.doTaxEnterpriseAccount(account, false);
                        int index = id.indexOf('|');
                        if (index >= 0) {
                            logger.debug(">>>>多账号校验不通过，" + id);
                            error = id.substring(index + 1);
                            id = id.substring(0, index);
                        }
                        staff.setAccountId(id);

                        // 先落库
                        String finalId = id;
                        ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                            Map<String, Object> updateMap = new HashMap<>();
                            updateMap.put(IBaseTaxInfStaffService.FIELD_ACCOUNT_ID, finalId);
                            baseTaxInfStaffService.rawUpdateWhere(updateMap, new WhereExpression(IBaseTaxInfStaffService.FIELD_BASE_TAX_INF_STAFFID, WhereExpressionTypeEnums.EQ, staff.getBaseTaxInfStaffId()));
                            return null;
                        }, null);
                    } catch (Throwable ex) {
                        logger.debug(">>>>创建托管账号出错，跳过："+staff.getBaseTaxInfStaffId());
                        logger.error(ex);
                    }
                    if (StringUtil.isNotEmpty(error)) {
                        errList.add(error);
                    }
                }
            }
            return errList.isEmpty()?null:String.join(";",errList);
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /**
     * 填充信息
     * @param payer
     * @return
     * @throws Throwable
     */
    protected ITaxEnterpriseAccount getAccountInfo(BaseTaxPayerDTO payer, BaseTaxInfStaffDTO staff) throws Throwable {
        ITaxEnterpriseAccount account = new ITaxEnterpriseAccount();
        account.setTax_payer_id(payer.getBase_tax_payerid());
        account.setOrgId(payer.getCytUsercode());
        account.setAccountId(staff.getAccountId());
        account.setProvince(staff.getRegistrationContactProv());
        account.setCity(staff.getRegistrationContactCity());
        account.setLoginMethod(staff.getLoginMethod());
        account.setLoginAccount(staff.getLoginId());
        account.setLoginPassword(staff.getLoginPassword());
        account.setUserLoginMethod(staff.getPersonalLoginMethod());
        account.setUserType(staff.getTaxStaffType());
        account.setUserIdentification(staff.getCardNum());
        account.setUserLoginAccount(staff.getName());
        account.setUserLoginPassword(staff.getPersonalPassword());
        account.setTaxSubMobile(staff.getFixedPhone());
        account.setTaxMobile(staff.getMobilePhone());
        return account;
    }

    /*** 移除Account
 * @param payer 参数
 * @param staff 参数
 */
    @Override
    public void removeAccount(BaseTaxPayerDTO payer, BaseTaxInfStaffDTO staff) {
        try {
            if (staff.getAccountId()!=null) {
                logger.debug(">>>开始删除直连多账号");
                String orgId = payer.getCytUsercode();
                String accountId = staff.getAccountId();

                if (StringUtil.isEmpty(orgId)) {
                    throw new BusinessException("未创建企业信息");
                } else if (StringUtil.isEmpty(accountId)) {
                    throw new BusinessException("未创建多账号信息");
                } else {
                    TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);
                    ITaxEnterpriseAccount account = new ITaxEnterpriseAccount();
                    account.setOrgId(orgId);
                    account.setAccountId(accountId);
                    account.setTax_payer_id(payer.getBase_tax_payerid());
                    service.doTaxEnterpriseAccount(account, true);

                    logger.debug(">>>>删除托管账号完成");
                    staff.setAccountId(null);

                    ActionSessionManager.getTransactionalUtil().required_new(objects -> {
                        baseTaxInfStaffService.rawUpdateDirectly(Collections.singletonList(staff));
//                        Map<String, Object> updateMap = new HashMap<>();
//                        updateMap.put(IBaseTaxInfStaffService.FIELD_ACCOUNT_ID, null);
//                        baseTaxInfStaffService.rawUpdateWhere(updateMap, new WhereExpression(IBaseTaxInfStaffService.FIELD_BASE_TAX_INF_STAFFID, WhereExpressionTypeEnums.EQ, staff.getBaseTaxInfStaffId()));
                        return null;
                    }, null);
                }
            }
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }
}
