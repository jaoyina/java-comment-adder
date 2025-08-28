package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.extensions.rule.IDataStructurematchService;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizRuleDataStrDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseStructureMatchDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizRuleDataStrService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseStructureMatchService;
import com.deloitte.tms.base.core.rulesetting.service.impl.BaseStructureMatchServiceImpl;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by breeze on 2022/7/5.
 */

@Priority(100)
@Service
public class BaseStructureMatchServiceImplEx extends BaseStructureMatchServiceImpl {
    @Autowired
    IBaseBizRuleDataStrService iEitBizRuleDataStrService;
    @Autowired
    IDataStructurematchService iDataStructurematchService;

    /*** 执行fetchValueSetCodeList操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseStructureMatchDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseStructureMatchDTO> fetchValueSetCodeList(ISearchContextDTO dto) throws Throwable {
        List<BaseStructureMatchDTO> result = new ArrayList<>();
        try {
            String dataStrId = (String)dto.get("datastrid");
            result.add(iDataStructurematchService.fetchValueSetCodeList(dataStrId));
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
        return new PageImpl<>(result);
    }

    /*** 执行fetchLoadParentInfo操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseStructureMatchDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<BaseStructureMatchDTO> fetchLoadParentInfo(ISearchContextDTO dto) throws Throwable {
        List<BaseStructureMatchDTO> result = new ArrayList<>();
        try {
            String dataStrId = (String)dto.get("datastrid");
            result.add(iDataStructurematchService.loadParentInfo(dataStrId));
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
        return new PageImpl<>(result);
    }

    /*** 执行create操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void create(BaseStructureMatchDTO dto) throws Throwable {
        try {
            // 规则id
            String structureId = (String) dto.get("eit_biz_rule_datastrid");

            //校验有效开始/结束日期
            SearchContextDTO cond = new SearchContextDTO();
            cond.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,structureId);
            BaseBizRuleDataStrDTO dataStr = iEitBizRuleDataStrService.selectOne(cond,true);

            Date startDate = null;
            Date endDate = null;
            if (dataStr != null) {
                startDate = dataStr.getStartDate();
                endDate = dataStr.getEndDate();
            }

            if (dto.get(BaseStructureMatchDTO.FIELD_STARTDATE) == null) {
                dto.set(IBaseStructureMatchService.FIELD_START_DATE, startDate);
            }
            if (dto.get(BaseStructureMatchDTO.FIELD_ENDDATE) == null) {
                dto.set(IBaseStructureMatchService.FIELD_END_DATE, endDate);
            }

            if (dto.get(BaseStructureMatchDTO.FIELD_STARTDATE) == null
                    && dto.get(BaseStructureMatchDTO.FIELD_ENDDATE) == null) {
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(), UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.VALIDDATE", "请输入有效开始日/结束日。"));
            }

            SearchContextDTO sc = new SearchContextDTO();
            boolean allEmpty = true;
            if(StringUtil.isNotEmpty(dto.getTerm1())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM1, dto.getTerm1());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm2())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM2, dto.getTerm2());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm3())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM3, dto.getTerm3());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm4())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM4, dto.getTerm4());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm5())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM5, dto.getTerm5());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm6())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM6, dto.getTerm6());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm7())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM7, dto.getTerm7());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm8())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM8, dto.getTerm8());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm9())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM9, dto.getTerm9());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm10())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM10, dto.getTerm10());
                allEmpty = false;
            }
            if(allEmpty) {
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(),UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.NEW_MATCHING_TERM_ALL_EMPTY",
                        "筛选条件不能全部为空"));
            }
            sc.eq(IBaseStructureMatchService.FIELD_EIT_BIZ_RULE_DATASTRID, structureId);
            List<BaseStructureMatchDTO> matches = this.selectDefault(sc);

            if(!matches.isEmpty()) {
                matches = matches.stream().filter(match -> !((match.getEndDate()!=null && match.getEndDate().before(dto.getStartDate()))
                        || (dto.getEndDate()!=null && dto.getEndDate().before(match.getStartDate())))).collect(Collectors.toList());
                if(!matches.isEmpty()) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(),UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.NEW_MATCHING_EXIST_NO_DUPLICATION",
                            "新建匹配已存在，不能重复创建"));
                }
            }
            super.create(dto);
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }

    /*** 更新相关数据
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void update(BaseStructureMatchDTO dto) throws Throwable {
        try {
            // 规则id
            String structureId = dto.getId();
            //校验有效开始/结束日期
            SearchContextDTO cond = new SearchContextDTO();
            cond.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,structureId);
            BaseBizRuleDataStrDTO dataStr = iEitBizRuleDataStrService.selectOne(cond,true);

            Date startDate = null;
            Date endDate = null;
            if (dataStr != null) {
                startDate = dataStr.getStartDate();
                endDate = dataStr.getEndDate();
            }

            if (dto.get(BaseStructureMatchDTO.FIELD_STARTDATE) == null) {
                dto.set(IBaseStructureMatchService.FIELD_START_DATE, startDate);
            }
            if (dto.get(BaseStructureMatchDTO.FIELD_ENDDATE) == null) {
                dto.set(IBaseStructureMatchService.FIELD_END_DATE, endDate);
            }

            if (dto.get(BaseStructureMatchDTO.FIELD_STARTDATE) == null
                    && dto.get(BaseStructureMatchDTO.FIELD_ENDDATE) == null) {
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(),UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.VALIDDATE", "请输入有效开始日/结束日。"));
            }

            SearchContextDTO sc = new SearchContextDTO();
            boolean allEmpty = true;
            if(StringUtil.isNotEmpty(dto.getTerm1())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM1, dto.getTerm1());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm2())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM2, dto.getTerm2());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm3())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM3, dto.getTerm3());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm4())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM4, dto.getTerm4());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm5())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM5, dto.getTerm5());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm6())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM6, dto.getTerm6());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm7())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM7, dto.getTerm7());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm8())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM8, dto.getTerm8());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm9())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM9, dto.getTerm9());
                allEmpty = false;
            }
            if (StringUtil.isNotEmpty(dto.getTerm10())) {
                sc.eq(IBaseStructureMatchService.FIELD_TERM10, dto.getTerm10());
                allEmpty = false;
            }
            if(allEmpty) {
                throw new DataEntityRuntimeException(this.getDataEntityRuntime(),UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.NEW_MATCHING_TERM_ALL_EMPTY",
                        "筛选条件不能全部为空"));
            }
            sc.eq(IBaseStructureMatchService.FIELD_EIT_BIZ_RULE_DATASTRID, structureId);
            List<BaseStructureMatchDTO> matches = this.selectDefault(sc);

            if(!matches.isEmpty()) {
                matches = matches.stream().filter(match -> !match.getEIT_DATASTR_MATCHID().equals(dto.getEIT_DATASTR_MATCHID())
                        && !((match.getEndDate()!=null && match.getEndDate().before(dto.getStartDate()))
                        || (dto.getEndDate()!=null && dto.getEndDate().before(match.getStartDate()))))
                        .collect(Collectors.toList());
                if(!matches.isEmpty()) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(),UserContext.getCurrent().getLocalization("COMMON.EIT.MESSAGE.NEW_MATCHING_EXIST_NO_DUPLICATION",
                            "已经存在相同筛选条件的匹配，不能重复创建"));
                }
            }

            super.update(dto);
        }catch (Throwable e){
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), e.getMessage());
        }
    }
}
