package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.extensions.custom.IEntitySearchService;
import com.deloitte.tms.base.core.extensions.rule.IEitBizDatastrdtlService;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizDatastrDtlDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizRuleDataStrDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizRuleDataStrService;
import com.deloitte.tms.base.core.rulesetting.service.impl.BaseBizDatastrDtlServiceImpl;
import com.deloitte.tms.base.dto.DataEntityBean;
import com.deloitte.tms.base.dto.DataEntityFieldBean;
import com.deloitte.tms.core.enums.SubSystemEnums;
import com.deloitte.tms.core.service.ServiceFactory;

import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.*;

/**
 * Created by breeze on 2022/7/5.
 */
@Priority(100)
@Service
public class BaseBizDatastrDtlServiceImplEx extends BaseBizDatastrDtlServiceImpl {

    @Autowired
    IBaseBizRuleDataStrService iEitBizRuleDataStrService;
    @Autowired
    IEitBizDatastrdtlService iEitBizDatastrdtlService;

    /*** 执行create操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void create(BaseBizDatastrDtlDTO dto) throws Throwable {
        try {
            iEitBizDatastrdtlService.checkEntity(dto);
            super.create(dto);
            iEitBizDatastrdtlService.onAfterCreateEntity(dto);
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    /*** 更新相关数据
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void update(BaseBizDatastrDtlDTO dto) throws Throwable {
        try {
            iEitBizDatastrdtlService.checkEntity(dto);
            super.update(dto);
            iEitBizDatastrdtlService.onAfterUpdateEntity(dto);
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    /*** 移除
 * @param keys 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void remove(List<String> keys) throws Throwable {
        try {
            super.remove(keys);
            for(String key : keys){
                iEitBizDatastrdtlService.onAfterRemoveEntity(key);
            }
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    /*** 执行fetchValueSetCodeList操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseBizDatastrDtlDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseBizDatastrDtlDTO> fetchValueSetCodeList(ISearchContextDTO dto) throws Throwable {
        List<BaseBizDatastrDtlDTO> result = new ArrayList<>();
        try{
            //页面上选择的数据源表
            String dataStrId = (String)dto.get("datastrid");
            if(StringUtils.isEmpty(dataStrId)){
                return new PageImpl<>(result);
            }

            String systemName = DataObject.getStringValue(dto.get("system_name"), SubSystemEnums.EIT.name());

            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,dataStrId);
            BaseBizRuleDataStrDTO str = iEitBizRuleDataStrService.selectOne(sc,true);
            if(str == null) {
                return new PageImpl<>(result);
            }
            String selectDataSrc = str.getTaxType();
            
            IEntitySearchService service = ServiceFactory.getService(IEntitySearchService.class);
            DataEntityBean data = service.findEntityBySystem(systemName, selectDataSrc, true);
            
            List<BaseBizDatastrDtlDTO> dataList = new ArrayList<>();
            if (data!=null) {
	            for (DataEntityFieldBean dataEntityFieldBean : data.getFields()) {
	                BaseBizDatastrDtlDTO eitBizDatastrDtlDTO = new BaseBizDatastrDtlDTO();
	                eitBizDatastrDtlDTO.set("value", dataEntityFieldBean.getFieldTableName());
	                eitBizDatastrDtlDTO.set("puretext", dataEntityFieldBean.getFieldName());
	                eitBizDatastrDtlDTO.set("text", makeEntityText(dataEntityFieldBean));
	                dataList.add(eitBizDatastrDtlDTO);
	            }
            }

            return new PageImpl<>(dataList);
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }


    private String makeEntityText(DataEntityFieldBean dataEntityFieldBean) {
        return DataObject.getStringValue(dataEntityFieldBean.getFieldTableName(), "")
                + "（" + DataObject.getStringValue(dataEntityFieldBean.getFieldName(), "") + "）";
    }
}
