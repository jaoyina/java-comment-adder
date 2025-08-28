package com.deloitte.tms.base.core.extensions.rule;

import com.deloitte.tms.base.core.extensions.rule.usrservice.USREitMDValueSetService;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizDatastrDtlDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizRuleDataStrDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMDValueSetDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizDatastrDtlService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizRuleDataStrService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetService;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.IEntity;
import net.ibizsys.central.util.SearchContextDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("EitBizDatastrdtlServiceImpl")
public class EitBizDatastrdtlServiceImpl extends AbstractCoreServiceImpl implements IEitBizDatastrdtlService {

    @Autowired
    IBaseBizDatastrDtlService iEitBizDatastrDtlService;
    @Autowired
    IBaseBizRuleDataStrService iEitBizRuleDataStrService;
    @Autowired
    IBaseMDValueSetService iEitMDValueSetService;

    /*** 执行onAfterCreateEntity操作
 * @param iEntity 实体对象
 * @return 返回IEntity类型的对象
 */
    @Override
    public IEntity onAfterCreateEntity(IEntity iEntity) {
        try {
            BaseBizDatastrDtlDTO dtl = (BaseBizDatastrDtlDTO) iEntity;
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,dtl.getEitBizRuleData());
            BaseBizRuleDataStrDTO str = iEitBizRuleDataStrService.selectOne(sc,true);

            BaseMDValueSetDTO vs = new BaseMDValueSetDTO();
            vs.setEIT_MD_VALUE_SETID(dtl.getEitBizDatastrDtlId());
            vs.setEitMdValueSetname(dtl.getEit_biz_datastrname() + "__筛选条件" + dtl.getEitBizDatastrDtlname()+"__"+dtl.getSourceField());
            vs.setDatastr(str.getTaxType());
            vs.setValueSetCode(dtl.getSourceField());
            vs.setIsEnable(1);
            iEitMDValueSetService.save(vs);

            dtl.setValue_set_id(vs.getEIT_MD_VALUE_SETID());
            dtl.setValueSetName(vs.getEitMdValueSetname());
            iEitBizDatastrDtlService.save(dtl);
        } catch (TmsRuntimeException e) {
            throw e;
        } catch (Throwable ex) {
            throw new TmsRuntimeException(ex);
        }
        return iEntity;
    }

    /*** 执行onAfterUpdateEntity操作
 * @param iEntity 实体对象
 * @return 返回IEntity类型的对象
 */
    @Override
    public IEntity onAfterUpdateEntity(IEntity iEntity) {
        try {
            BaseBizDatastrDtlDTO dtl = (BaseBizDatastrDtlDTO) iEntity;
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,dtl.getEitBizRuleData());
            BaseBizRuleDataStrDTO str = iEitBizRuleDataStrService.selectOne(sc,true);

            sc = new SearchContextDTO();
            sc.eq(IBaseMDValueSetService.FIELD_EIT_MD_VALUE_SETID,dtl.getValue_set_id());
            BaseMDValueSetDTO vs = iEitMDValueSetService.selectOne(sc,true);
            if (StringUtils.isNotEmpty(dtl.getValue_set_id()) && vs != null) {
                vs.setEitMdValueSetname(dtl.getEit_biz_datastrname() + "__筛选条件" + dtl.getEitBizDatastrDtlname()+"__"+dtl.getSourceField());
                vs.setDatastr(str.getTaxType());
                vs.setValueSetCode(dtl.getSourceField());
                vs.setIsEnable(1);
                iEitMDValueSetService.save(vs);
            } else {
                vs = new BaseMDValueSetDTO();
                vs.setEIT_MD_VALUE_SETID(dtl.getEitBizDatastrDtlId());
                vs.setEitMdValueSetname(dtl.getEit_biz_datastrname() + "__筛选条件" + dtl.getEitBizDatastrDtlname()+"__"+dtl.getSourceField());
                vs.setDatastr(str.getTaxType());
                vs.setValueSetCode(dtl.getSourceField());
                vs.setIsEnable(1);
                iEitMDValueSetService.save(vs);

                dtl.setValue_set_id(vs.getEIT_MD_VALUE_SETID());
                dtl.setValueSetName(vs.getEitMdValueSetname());
                iEitBizDatastrDtlService.save(dtl);
            }
        } catch (TmsRuntimeException e) {
            throw e;
        } catch (Throwable ex) {
            throw new TmsRuntimeException(ex);
        }
        return iEntity;
    }

    /*** 执行onAfterRemoveEntity操作
 * @param objKeyValue 参数
 */
    @Override
    public void onAfterRemoveEntity(Object objKeyValue) {
        try {
            USREitMDValueSetService setService = SpringContextHolder.getBean(USREitMDValueSetService.class);
            setService.doCascadeRemove((String) objKeyValue);
        } catch (TmsRuntimeException e) {
            throw e;
        } catch (Throwable ex) {
            throw new TmsRuntimeException(ex);
        }
    }

    /*** 执行checkEntity操作
 * @param iEntity 实体对象
 */
    @Override
    public void checkEntity(IEntity iEntity) {
        BaseBizDatastrDtlDTO dtl = (BaseBizDatastrDtlDTO) iEntity;
        if (StringUtils.isEmpty(dtl.getEitBizDatastrDtlname())) {
            throw new TmsRuntimeException("筛选条件名称不能为空。");
        } else if (StringUtils.isEmpty(dtl.getSourceField())) {
            throw new TmsRuntimeException("筛选字段名称不能为空。");
        } else if (StringUtils.isEmpty(dtl.getMatchType())) {
            throw new TmsRuntimeException("匹配类型不能为空。");
        }

        try {
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_RULE_DATASTRID, dtl.getEitBizRuleData());
            sc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_DATASTR_DTLNAME, dtl.getEitBizDatastrDtlname());
            List<BaseBizDatastrDtlDTO> dtls = iEitBizDatastrDtlService.selectDefault(sc);
            if (dtls.size() > 0) {
                if (dtl.getEitBizDatastrDtlId() == null ||
                        (dtl.getEitBizDatastrDtlId() != null && !dtls.get(0).getEitBizDatastrDtlId().equals(dtl.getEitBizDatastrDtlId()))) {
                    throw new TmsRuntimeException("筛选条件名称已经存在，不可重复创建。");
                }
            }
        } catch (TmsRuntimeException e) {
            throw e;
        } catch (Throwable ex) {
            throw new TmsRuntimeException(ex);
        }
    }
}
