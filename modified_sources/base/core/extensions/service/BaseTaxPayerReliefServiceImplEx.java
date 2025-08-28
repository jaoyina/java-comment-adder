package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerReliefDTO;
import com.deloitte.tms.base.core.base.dto.BaseTaxReliefDTO;
import com.deloitte.tms.base.core.base.service.IBaseTaxPayerService;
import com.deloitte.tms.base.core.base.service.impl.BaseTaxPayerReliefServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;

@Priority(100)
@Service
@Slf4j
public class BaseTaxPayerReliefServiceImplEx extends BaseTaxPayerReliefServiceImpl {

    @Autowired
    IBaseTaxPayerService baseTaxPayerService;

    @Override
    protected void onBeforeCreate(BaseTaxPayerReliefDTO et) throws Throwable {
        fillInfo(et);
        super.onBeforeCreate(et);
    }

    protected void onBeforeUpdate(BaseTaxPayerReliefDTO et) throws Throwable {
        fillInfo(et);
        super.onBeforeCreate(et);
    }

    /*** 执行fillInfo操作
 * @param et 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void fillInfo(BaseTaxPayerReliefDTO et) throws Throwable{
        //        if(et.isBase_tax_payeridDirty()) {
        if(et.getBase_tax_payerid()!=null) {
            if((true&&et.getBase_tax_payerid()==null)||(true&&et.getBaseTaxPayername()==null)) {
                BaseTaxPayerDTO parentEntity  = baseTaxPayerService.get(et.getBase_tax_payerid());
                if(true&&et.getBaseTaxPayername()==null) {
                    et.setBaseTaxPayername(parentEntity.getBase_tax_payername());
                }
            }

        } else {
            et.setBaseTaxPayername(null);
        }

        if(et.getBaseTaxReliefId()!=null) {
            if((true&&et.getBaseTaxReliefId()==null)||(true&&et.getTaxType()==null)||(true&&et.getBaseTaxReliefName()==null)||(true&&et.getReliefCode()==null)||(true&&et.getIsFilingNeed()==null)) {
                BaseTaxPayerReliefDTO parentEntity  = this.get(et.getBaseTaxPayerReliefId());
                if(true&&et.getTaxType()==null) {
                    et.setTaxType(parentEntity.getTaxType());
                }
                if(et.getBaseTaxReliefName()==null) {
                    et.setBaseTaxReliefName(parentEntity.getBaseTaxReliefName());
                }
                if(true&&et.getReliefCode()==null) {
                    et.setReliefCode(parentEntity.getReliefCode());
                }
                if(true&&et.getIsFilingNeed()==null) {
                    et.setIsFilingNeed(parentEntity.getIsFilingNeed());
                }
            }

        } else {
            et.setTaxType(null);
            et.setBaseTaxReliefName(null);
            et.setReliefCode(null);
            et.setIsFilingNeed(null);
        }
    }

}
