package com.deloitte.tms.base.core.extensions.custom.impl;

import com.deloitte.tms.base.core.base.dto.BaseTaxInfStaffDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.service.IBaseTaxInfStaffService;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.extensions.custom.ITaxEnterpriseMobileService;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.dminterface.entity.ITaxEnterpriseMobile;
import com.deloitte.tms.dminterface.service.TaxEnterpriseService;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("TaxEnterpriseMobileServiceImpl")
public class TaxEnterpriseMobileServiceImpl extends AbstractCoreServiceImpl implements ITaxEnterpriseMobileService {
    @Autowired
    IBaseTaxInfStaffService baseTaxInfStaffService;

    /**
     * 查询办税员信息
     * @param mobile
     * @param subMobile
     * @return
     * @throws Throwable
     */
    protected List<BaseTaxInfStaffDTO> findStaff(String mobile, String subMobile) throws Throwable {
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseTaxInfStaffService.FIELD_MOBILE_PHONE, mobile);
        sc.eq(IBaseTaxInfStaffService.FIELD_FIXED_PHONE, subMobile);
        sc.eq(IBaseTaxInfStaffService.FIELD_IS_DEC, 1);
        List<BaseTaxInfStaffDTO> list = baseTaxInfStaffService.selectDefault(sc);
//        if (list.isEmpty()) {
//            throw new BusinessException("找不到对应的办税员信息");
//        } else {
            return list;
//        }
    }


    /*** 执行bindMobile操作
 * @param payer 参数
 */
    @Override
    public void bindMobile(BaseTaxPayerDTO payer) {
        try {
            TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);

            // 获取办税员
            List<BaseTaxInfStaffDTO> data = findStaff(payer.getVOldMobile(), payer.getVSubMobile());

            ITaxEnterpriseMobile mobile = new ITaxEnterpriseMobile();
            mobile.setSub_mobile(payer.getVSubMobile());
            if (StringUtil.isNotEmpty(payer.getVNewMobile())&&StringUtil.isNotEmpty(payer.getVOldMobile())) {
                mobile.setMode(ITaxEnterpriseMobile.MODE_REBIND);
                mobile.setOld_mobile(payer.getVOldMobile());
                mobile.setNew_mobile(payer.getVNewMobile());
            } else {
                mobile.setMode(ITaxEnterpriseMobile.MODE_BIND);
                mobile.setNew_mobile(payer.getVOldMobile()!=null?payer.getVOldMobile():payer.getVNewMobile());
            }

            // 执行换绑
            if (service.doTaxEnterpriseMobile(mobile)&&StringUtil.isNotEmpty(mobile.getNew_mobile())&&!data.isEmpty()) {
                data.stream().forEach(e->e.setMobilePhone(mobile.getNew_mobile()));
                baseTaxInfStaffService.rawUpdate(data, false);
            }
        } catch (Throwable e) {
            throw new BusinessException(e);
        }
    }

    /*** 执行unbindMobile操作
 * @param payer 参数
 */
    @Override
    public void unbindMobile(BaseTaxPayerDTO payer) {
        try {
            TaxEnterpriseService service = ServiceFactory.getService(TaxEnterpriseService.class);

            // 获取办税员
            List<BaseTaxInfStaffDTO> data = findStaff(payer.getVOldMobile(), payer.getVSubMobile());

            ITaxEnterpriseMobile mobile = new ITaxEnterpriseMobile();
            mobile.setMode(ITaxEnterpriseMobile.MODE_UNBIND);
            mobile.setSub_mobile(payer.getVSubMobile());
            mobile.setOld_mobile(payer.getVOldMobile());
            // 执行解绑
            if (service.doTaxEnterpriseMobile(mobile)) {
                data.stream().forEach(e->e.setMobilePhone(null));
                baseTaxInfStaffService.rawUpdate(data, false);
            }
        } catch (Throwable e) {
            throw new BusinessException(e);
        }
    }
}
