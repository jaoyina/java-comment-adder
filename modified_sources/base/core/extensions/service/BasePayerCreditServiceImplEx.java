package com.deloitte.tms.base.core.extensions.service;

import java.sql.Timestamp;
import java.util.List;

import javax.annotation.Priority;

import org.apache.commons.lang.time.DateUtils;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.base.dto.BasePayerCreditDTO;
import com.deloitte.tms.base.core.base.service.impl.BasePayerCreditServiceImpl;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;

@Priority(100)
@Service
@Slf4j
public class BasePayerCreditServiceImplEx extends BasePayerCreditServiceImpl {

    @Override
    protected void onBeforeCreate(BasePayerCreditDTO credit) throws Throwable{
        try {
            super.onBeforeCreate(credit);
            checkDate(credit);
        } catch (Throwable e) {
            log.error("新增失败：" + e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "新增失败" + e.getMessage());
        }
    }

    @Override
    protected void onBeforeUpdate(BasePayerCreditDTO credit) throws Throwable {
        try {
            super.onBeforeUpdate(credit);
            checkDate(credit);
        } catch (Throwable e) {
            log.error("修改失败：" + e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "修改失败" + e.getMessage());
        }
    }

    /*** 执行checkDate操作
 * @param credit 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void checkDate(BasePayerCreditDTO credit) throws Throwable {
        // 新建和编辑时，生效日期不得重叠
        //头表标识
        String hid = credit.getBaseTaxpayerID();
        String type = credit.getCreditType();
        Timestamp startDate = credit.getStartDate();
        Timestamp endDate = credit.getEndDate();

        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(this.FIELD_BASE_TAX_PAYERID, hid);
        searchContextDTO.eq(this.FIELD_CREDIT_TYPE, type);
        List<BasePayerCreditDTO> listAll	= this.selectDefault(searchContextDTO);
        for(BasePayerCreditDTO et : listAll){
            if(!et.getBasePayerCreditId().equals(credit.getBasePayerCreditId())){
                Timestamp etStartDate = et.getStartDate();
                Timestamp etEndDate = et.getEndDate();
                if((startDate == null && endDate == null)|| (etStartDate == null && etEndDate == null)){
//                    throw new Exception(this.getWebContext().getLocalization("ERROR.STD.UPLOAD.EFFECTPERIOD.OVERLAP", "无法保存，有效期间重叠!"));
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                }else
                if(etStartDate == null) {
                    if( startDate == null){
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                    }else if(etEndDate.after(startDate) ) {
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                    }
                }else if(startDate == null){
                    if(endDate.after(etStartDate) ) {
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                    }
                }else
                if(endDate == null ){
                    if( etEndDate == null){
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                    }else if(etEndDate.after(startDate) || DateUtils.isSameDay(etEndDate,startDate)){
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                    }
                }else if(etEndDate == null){
                    if(!endDate.before(etStartDate)|| DateUtils.isSameDay(endDate,etStartDate)){
                        throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                    }
                }else if(((startDate.before(etEndDate)|| DateUtils.isSameDay(startDate,etEndDate))&&(startDate.after(etStartDate)||  DateUtils.isSameDay(startDate,etStartDate)))
                        ||((endDate.before(etEndDate)|| DateUtils.isSameDay(endDate,etEndDate))&&(endDate.after(etStartDate)|| DateUtils.isSameDay(endDate,etStartDate)))
                        ||((startDate.before(etStartDate)|| DateUtils.isSameDay(startDate,etStartDate))&&(endDate.after(etEndDate)|| DateUtils.isSameDay(endDate,etEndDate)))){
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "无法保存，有效期间重叠!");
                }
            }
        }
    }
}
