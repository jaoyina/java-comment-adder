package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.extensions.rule.core.ModelProperty;
import com.deloitte.tms.base.core.extensions.rule.md.*;
import com.deloitte.tms.base.core.extensions.rule.utils.ReflectUtils;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMDValueSetDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetService;
import com.deloitte.tms.base.core.rulesetting.service.impl.BaseMDValueSetServiceImpl;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.model.dataentity.IPSDataEntity;
import net.ibizsys.model.dataentity.defield.IPSDEField;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import javax.persistence.Column;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Created by breeze on 2022/7/5.
 */
@Priority(100)
@Service
public class BaseMDValueSetServiceImplEx extends BaseMDValueSetServiceImpl {


    private static Map<String, Class> dttMdEntities = new HashMap<>();
    static {
        dttMdEntities.put("INCOME_AFTER_RECON", VatMdIncomeAftRecon.class);
        dttMdEntities.put("TMS_VAT_INPUT_SPEC_INV_L", VatMdInputSpec.class);
        dttMdEntities.put("TMS_VAT_PASS_TRANSPORT_L", VatMdPassTrans.class);
        dttMdEntities.put("TMS_VAT_SALES_LEDGER", VatMdSalesLedger.class);
        dttMdEntities.put("CLOSING_PROJECT_SALES", NlatMdClosingProjectSales.class);
        dttMdEntities.put("PRESALE_PROJECT", NlatMdPresaleProject.class);
        dttMdEntities.put("BASE_HOUSE_SALES_DETAILS", BaseMdHouseSales.class);
    }


    /*** 执行fetchValueSetCodeList操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseMDValueSetDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseMDValueSetDTO> fetchValueSetCodeList(ISearchContextDTO dto) throws Throwable {
        List<BaseMDValueSetDTO> result = new ArrayList<>();
        try {
            //页面上选择的数据源表
            String selectDataSrc = (String)dto.get("selectDataSrc");
            if(StringUtils.isEmpty(selectDataSrc)){
                return new PageImpl<>(result);
            }

            //通用字段
            List<String> commonField = new ArrayList<>();
            commonField.add(IBaseMDValueSetService.FIELD_BASE_COMPANY_CODE_DATA);
            commonField.add(IBaseMDValueSetService.FIELD_BASE_COMPANY_ID_DATA);
            commonField.add(IBaseMDValueSetService.FIELD_CREATEDATE);
            commonField.add(IBaseMDValueSetService.FIELD_CREATEMAN);
            commonField.add(IBaseMDValueSetService.FIELD_DELETEDTIME);
            commonField.add(IBaseMDValueSetService.FIELD_DELETED_FLAG);
            commonField.add(IBaseMDValueSetService.FIELD_DELETEMAN);
            commonField.add(IBaseMDValueSetService.FIELD_ORGSECTOR_CODE_DATA);
            commonField.add(IBaseMDValueSetService.FIELD_ORGSECTOR_ID_DATA);
            commonField.add(IBaseMDValueSetService.FIELD_ORG_CODE_DATA);
            commonField.add(IBaseMDValueSetService.FIELD_ORG_ID_DATA);
            commonField.add(IBaseMDValueSetService.FIELD_UPDATEDATE);
            commonField.add(IBaseMDValueSetService.FIELD_UPDATEMAN);

            //根据选择的实体物理名，加载对应实体的字段
            IPSDataEntity dEModel = this.getSystemRuntime().getDataEntityRuntime(selectDataSrc).getPSDataEntity();
            IPSDEField dEField;
            if(dttMdEntities.containsKey(selectDataSrc.toUpperCase())) {
                Collection<Field> fields = ReflectUtils.getAllFileds(dttMdEntities.get(selectDataSrc.toUpperCase()));

                for(Field field : fields) {
                    if(field.getName().equalsIgnoreCase("id")) continue;
                    Column col = field.getAnnotation(Column.class);
                    if(col == null) continue;
                    ModelProperty modelProperty = field.getAnnotation(ModelProperty.class);
                    if (commonField.contains(col.name())) {
                        continue;
                    }

                    BaseMDValueSetDTO eitMDValueSetDTO = new BaseMDValueSetDTO();
                    eitMDValueSetDTO.set("text", col.name() + " (" + modelProperty.comment() + ")");
                    eitMDValueSetDTO.set("value", col.name());
                    eitMDValueSetDTO.set("pureText", modelProperty.comment());
                    result.add(eitMDValueSetDTO);
                }
            }
            else if(dEModel != null){
                //将获取的值转换成下拉框用列表
                Iterator<IPSDEField> dEFields = dEModel.getAllPSDEFields().iterator();
                commonField.add(dEModel.getKeyPSDEField().getName());

                while (dEFields.hasNext()) {
                    dEField = dEFields.next();

                    if(commonField.contains(dEField.getName())){
                        continue;
                    }

                    BaseMDValueSetDTO eitMDValueSetDTO = new BaseMDValueSetDTO();
                    eitMDValueSetDTO.set("text", dEField.getName() + " (" + dEField.getLogicName() + ")");
                    eitMDValueSetDTO.set("value", dEField.getName());
                    eitMDValueSetDTO.set("pureText", dEField.getLogicName());
                    result.add(eitMDValueSetDTO);
                }
            }
            return new PageImpl<>(result);
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }
}
