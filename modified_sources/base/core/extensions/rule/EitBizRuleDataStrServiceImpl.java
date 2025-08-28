package com.deloitte.tms.base.core.extensions.rule;

import com.deloitte.tms.base.core.extensions.custom.IEntitySearchService;
import com.deloitte.tms.base.core.extensions.rule.core.ModelProperty;
import com.deloitte.tms.base.core.extensions.rule.md.*;
import com.deloitte.tms.base.core.extensions.rule.utils.ReflectUtils;
import com.deloitte.tms.base.core.rulesetting.dto.*;
import com.deloitte.tms.base.core.rulesetting.service.*;
import com.deloitte.tms.base.dto.DataEntityBean;
import com.deloitte.tms.base.dto.DataEntityFieldBean;
import com.deloitte.tms.base.service.IDataEntitySearchService;
import com.deloitte.tms.base.service.util.DataEntitySearchServiceUtil;
import com.deloitte.tms.core.enums.SubSystemEnums;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.model.dataentity.IPSDataEntity;
import net.ibizsys.model.dataentity.defield.IPSDEField;
import net.sf.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.Column;
import java.lang.reflect.Field;
import java.util.*;

@Service("EitBizRuleDataStrServiceImpl")
public class EitBizRuleDataStrServiceImpl extends AbstractCoreServiceImpl implements IEitBizRuleDatastrService {

    @Autowired
    IBaseBizRuleDataStrService iEitBizRuleDataStrService;
    @Autowired
    IBaseBizDatastrDtlService iEitBizDatastrDtlService;
    @Autowired
    IBaseStructureMatchService iDataStructureMatchService;
    @Autowired
    IBaseMDValueSetService iEitMDValueSetService;
    @Autowired
    IBaseMDValueSetSubService iEitMDValueSetSubService;
    @Autowired
    IBaseMdInDescService ieitMdInDescService;

    private static Map<String, Class> dttMdEntities = new HashMap<>();
    static {
        dttMdEntities.put("INCOME_AFTER_RECON", VatMdIncomeAftRecon.class);
        dttMdEntities.put("TMS_VAT_INPUT_SPEC_INV_L", VatMdInputSpec.class);
        dttMdEntities.put("TMS_VAT_PASS_TRANSPORT_L", VatMdPassTrans.class);
        dttMdEntities.put("TMS_VAT_SALES_LEDGER", VatMdSalesLedger.class);
        dttMdEntities.put("CLOSING_PROJECT_SALES", NlatMdClosingProjectSales.class);
        dttMdEntities.put("PRESALE_PROJECT", NlatMdPresaleProject.class);
        dttMdEntities.put("BASE_HOUSE_SALES_DETAILS", BaseMdHouseSales.class);
        dttMdEntities.put("BASE_FINANCIAL_REPORT", BaseMdFinancialReport.class);
        dttMdEntities.put("VAT_MD_LOSS_ON_FA", VatMdLossOnFa.class);
        dttMdEntities.put("BASE_ACC_JE", BaseMdAccJE.class);
    }

    /*** 执行copyEitBizRuleDataStr操作
 * @param dataStrId 唯一标识符字符串
 * @return 返回字符串结果
 */
    @Override
    public String copyEitBizRuleDataStr(String dataStrId) {
        try {
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,dataStrId);

            BaseBizRuleDataStrDTO oldRule = iEitBizRuleDataStrService.selectOne(sc,true);

            //EitBizRuleDataStrService ruleService = EitBizRuleDataStrService.getInstance();
            if (oldRule == null) {
                throw new TmsRuntimeException("需要复制的规则不存在，请刷新页面重新选择。");
            }
            sc = new SearchContextDTO();
            sc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_RULE_DATASTRID,dataStrId);
            //EitBizDatastrDtlService dtlService = EitBizDatastrDtlService.getInstance();
            List<BaseBizDatastrDtlDTO> oldRuleDtls = iEitBizDatastrDtlService.selectDefault(sc);

            String sql = "select *from T_EIT_DATASTR_MATCH where EIT_BIZ_RULE_DATASTRID = ?";
            List<Object> params = new ArrayList<>();
            params.add(dataStrId);
            //DataStructureMatchService matchService = DataStructureMatchService.getInstance();
            List<BaseStructureMatchDTO> matches = iDataStructureMatchService.executeSelectSQL(sql,params);

            BaseBizRuleDataStrDTO newRule = new BaseBizRuleDataStrDTO();
            oldRule.copyTo(newRule);
            newRule.setId(UuidGenerator.getUUID());
            newRule.setDataStrName(newRule.getDataStrName()+"_复制结果");
            iEitBizRuleDataStrService.save(newRule);

            if (!oldRuleDtls.isEmpty()) {
                List<BaseBizDatastrDtlDTO> newRuleDtls = new ArrayList<>();
                for (BaseBizDatastrDtlDTO oldDtl : oldRuleDtls) {
                    BaseBizDatastrDtlDTO newDtl = new BaseBizDatastrDtlDTO();
                    oldDtl.copyTo(newDtl);

                    newDtl.setValue_set_id(copyEitMdValueSet(oldDtl.getValue_set_id()));
                    newDtl.setEitBizDatastrDtlId(newDtl.getValue_set_id());
                    newDtl.setEitBizRuleData(newRule.getId());
                    newRuleDtls.add(newDtl);
                }
                iEitBizDatastrDtlService.rawCreate(newRuleDtls,false);
                //IbzSysUtils.executeRawBatchInsert(newRuleDtls, dtlService, EitBizDatastrDtlDEModel.getInstance(), 1000);
            }

            if (!matches.isEmpty()) {
                List<BaseStructureMatchDTO> newMatches = new ArrayList<>();
                for (BaseStructureMatchDTO oldMatch : matches) {
                    BaseStructureMatchDTO newMatch = new BaseStructureMatchDTO();
                    oldMatch.copyTo(newMatch);

                    newMatch.setEIT_DATASTR_MATCHID(UuidGenerator.getUUID());
                    newMatch.setId(newRule.getId());
                    newMatches.add(newMatch);
                }
                iDataStructureMatchService.rawCreate(newMatches,false);
                //IbzSysUtils.executeRawBatchInsert(newMatches, matchService, DataStructureMatchDEModel.getInstance(), 5000);
            }

            return newRule.getId();
        } catch (TmsRuntimeException e) {
            throw e;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 执行copyEitMdValueSet操作
 * @param oldId 唯一标识符字符串
 * @return 返回字符串结果
 */
    public String copyEitMdValueSet(String oldId) {
        try {
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseMDValueSetService.FIELD_EIT_MD_VALUE_SETID,oldId);

            BaseMDValueSetDTO oldValueSet = iEitMDValueSetService.selectOne(sc,true);

            //EitMDValueSetService valueSetService = EitMDValueSetService.getInstance();
            if (oldValueSet == null) {
                throw new TmsRuntimeException("匹配规则配置的维度，指定的值集不存在，请更正或删除有问题的维度后再进行复制。");
            }
            sc = new SearchContextDTO();
            sc.eq(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SETID,oldId);
            //EitMDValueSetSubService subService = EitMDValueSetSubService.getInstance();
            List<BaseMDValueSetSubDTO> oldSubs = iEitMDValueSetSubService.selectDefault(sc);

            //EITMdInDescService inDescService = EITMdInDescService.getInstance();
            String inDescSql = "select in_desc.* from t_eit_md_in_desc in_desc, t_eit_md_value_set_sub sub where " +
                    " in_desc.value_set_sub_id = sub.eit_md_value_set_subid and sub.eit_md_value_setid= ? ";
            List<Object> spl = new ArrayList<>();
            spl.add(oldId);
            List<BaseMdInDescDTO> oldInDescs = ieitMdInDescService.executeSelectSQL(inDescSql, spl);

            BaseMDValueSetDTO newValueSet = new BaseMDValueSetDTO();
            oldValueSet.copyTo(newValueSet);
            newValueSet.setEIT_MD_VALUE_SETID(UuidGenerator.getUUID());
            iEitMDValueSetService.save(newValueSet);

            if (!oldSubs.isEmpty()) {
                Map<String, String> subIdMapper = new HashMap<>();
                List<BaseMDValueSetSubDTO> newSubs = new ArrayList<>();
                for (BaseMDValueSetSubDTO oldSub : oldSubs) {
                    BaseMDValueSetSubDTO newSub = new BaseMDValueSetSubDTO();
                    oldSub.copyTo(newSub);
                    newSub.setValueSetID(newValueSet.getEIT_MD_VALUE_SETID());
                    newSub.setEIT_MD_VALUE_SET_SUBID(UuidGenerator.getUUID());
                    subIdMapper.put(oldSub.getEIT_MD_VALUE_SET_SUBID(), newSub.getEIT_MD_VALUE_SET_SUBID());
                    newSubs.add(newSub);
                }
                iEitMDValueSetSubService.rawCreate(newSubs,false);
                //IbzSysUtils.executeRawBatchInsert(newSubs, subService, EitMDValueSetSubDEModel.getInstance(), 5000);

                List<BaseMdInDescDTO> newInDescs = new ArrayList<>();
                if (!oldInDescs.isEmpty()) {
                    for (BaseMdInDescDTO oldInDesc : oldInDescs) {
                        BaseMdInDescDTO newInDesc = new BaseMdInDescDTO();
                        oldInDesc.copyTo(newInDesc);
                        newInDesc.setValue_set_sub_id(subIdMapper.get(newInDesc.getValue_set_sub_id()));
                        newInDesc.setEITMdInDescId(UuidGenerator.getUUID());
                        newInDescs.add(newInDesc);
                    }
                    ieitMdInDescService.rawCreate(newInDescs,false);
                    //IbzSysUtils.executeRawBatchInsert(newInDescs, inDescService, EITMdInDescDEModel.getInstance(), 5000);
                }
            }

            return newValueSet.getEIT_MD_VALUE_SETID();
        } catch (TmsRuntimeException e) {
            throw e;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }


    /*** 执行fetchResultFieldCodeList操作
 * @param tax_type 类型
 * @return 返回List<JSONObject>类型的列表
 */
    public List<JSONObject> fetchResultFieldCodeList(String tax_type) {
        try {
            List<JSONObject> joList = new ArrayList<>();
            if (StringUtils.isEmpty(tax_type)) {
                return joList;
            }

            // 通用字段
            List<String> commonField = new ArrayList<>();
            commonField.add("BASE_COMPANY_CODE_DATA");
            commonField.add("BASE_COMPANY_ID_DATA");
            commonField.add("CREATEDATE");
            commonField.add("CREATEMAN");
            commonField.add("DELETEDTIME");
            commonField.add("DELETED_FLAG");
            commonField.add("DELETEMAN");
            commonField.add("ORGSECTOR_CODE_DATA");
            commonField.add("ORGSECTOR_ID_DATA");
            commonField.add("ORG_CODE_DATA");
            commonField.add("ORG_ID_DATA");
            commonField.add("UPDATEDATE");
            commonField.add("UPDATEMAN");

            // 根据选择的表实体物理名，加载对应实体的字段
            IPSDataEntity dEModel = iEitBizRuleDataStrService.getSystemRuntime().getDataEntityRuntime(tax_type).getPSDataEntity();
            IPSDEField dEField;
            if (dttMdEntities.containsKey(tax_type.toUpperCase())) {
                Collection<Field> fields = ReflectUtils.getAllFileds(dttMdEntities.get(tax_type.toUpperCase()));
                JSONObject jo;
                for (Field field : fields) {
                    if (field.getName().equalsIgnoreCase("id")) continue;
                    Column col = field.getAnnotation(Column.class);
                    if (col == null) continue;
                    ModelProperty modelProperty = field.getAnnotation(ModelProperty.class);
                    if (commonField.contains(col.name())) {
                        continue;
                    }

                    jo = new JSONObject();
                    jo.put("text", col.name() + " (" + modelProperty.comment() + ")");
                    jo.put("value", col.name());
                    jo.put("pureText", modelProperty.comment());
                    joList.add(jo);
                }
            } else if (dEModel != null) {
                // 将获取的值转换成下拉框用列表
                Iterator<IPSDEField> dEFields = dEModel.getAllPSDEFields().iterator();
                commonField.add(dEModel.getKeyPSDEField().getName());
                JSONObject jo;
                while (dEFields.hasNext()) {
                    dEField =  dEFields.next();

                    if (commonField.contains(dEField.getName())) {
                        continue;
                    }

                    jo = new JSONObject();
                    jo.put("text", dEField.getName() + " (" + dEField.getLogicName() + ")");
                    jo.put("value", dEField.getName());
                    jo.put("pureText", dEField.getLogicName());
                    joList.add(jo);
                }
            }
            return joList;
        }
        catch(Exception e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 执行getEntityCodeNameMapForBizRule操作
 * @param tax_type 类型
 * @return 返回Map<String,String>类型的映射
 */
    public Map<String, String> getEntityCodeNameMapForBizRule(String tax_type) {
        try {
            Map<String, String> fieldMap = new HashMap<>();
            // 通用字段
            List<String> commonField = new ArrayList<>();
            commonField.add("BASE_COMPANY_CODE_DATA");
            commonField.add("BASE_COMPANY_ID_DATA");
            commonField.add("CREATEDATE");
            commonField.add("CREATEMAN");
            commonField.add("DELETEDTIME");
            commonField.add("DELETED_FLAG");
            commonField.add("DELETEMAN");
            commonField.add("ORGSECTOR_CODE_DATA");
            commonField.add("ORGSECTOR_ID_DATA");
            commonField.add("ORG_CODE_DATA");
            commonField.add("ORG_ID_DATA");
            commonField.add("UPDATEDATE");
            commonField.add("UPDATEMAN");

            // 根据选择的表实体物理名，加载对应实体的字段
            IPSDataEntity dEModel = iEitBizRuleDataStrService.getSystemRuntime().getDataEntityRuntime(tax_type).getPSDataEntity();
            IPSDEField dEField;
            if (dttMdEntities.containsKey(tax_type.toUpperCase())) {
                Collection<Field> fields = ReflectUtils.getAllFileds(dttMdEntities.get(tax_type.toUpperCase()));

                for (Field field : fields) {
                    if (field.getName().equalsIgnoreCase("id")) continue;
                    Column col = field.getAnnotation(Column.class);
                    if (col == null) continue;
                    ModelProperty modelProperty = field.getAnnotation(ModelProperty.class);
                    if (commonField.contains(col.name())) {
                        continue;
                    }

                    fieldMap.put(col.name(), modelProperty.comment());
                }
            } else if (dEModel != null) {
                // 将获取的值转换成下拉框用列表
                Iterator<IPSDEField> dEFields = dEModel.getAllPSDEFields().iterator();
                commonField.add(dEModel.getKeyPSDEField().getName());
                JSONObject jo;
                while (dEFields.hasNext()) {
                    dEField = dEFields.next();

                    if (commonField.contains(dEField.getName())) {
                        continue;
                    }
                    fieldMap.put(dEField.getName(), dEField.getLogicName());
                }
            }
            return fieldMap;
        }
        catch(Exception e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 执行getEntityCodeNameForBizRule操作
 * @param tax_type 类型
 * @param systemName 名称
 * @return 返回Map<String,String>类型的映射
 */
    @Override
    public Map<String, String> getEntityCodeNameForBizRule(String tax_type, String systemName) {
        IEntitySearchService service = ServiceFactory.getService(IEntitySearchService.class);
        DataEntityBean data = service.findEntityBySystem(systemName, tax_type, true);
        
        Map<String, String> entityMap = new HashMap<>();
        if (data!=null) {
	        for (DataEntityFieldBean dataEntityFieldBean : data.getFields()) {
	            entityMap.put(dataEntityFieldBean.getFieldTableName(), dataEntityFieldBean.getFieldName());
	        }
        }
        return entityMap;
    }

}
