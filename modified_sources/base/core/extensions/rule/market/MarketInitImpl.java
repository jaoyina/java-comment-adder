package com.deloitte.tms.base.core.extensions.rule.market;

import com.deloitte.tms.base.core.rulesetting.dto.BaseStructureMatchDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseStructureMatchService;
import com.deloitte.tms.core.util.generic.AssertHelper;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class MarketInitImpl implements MarketInit {

    @Autowired
    IBaseStructureMatchService iBaseStructureMatchService;

    /*** 初始化相关资源
 * @param structureId 唯一标识符字符串
 * @return 返回List<DimensionCombinationMatch>类型的列表
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public List<DimensionCombinationMatch> initMatches(String structureId) throws Throwable{
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseStructureMatchService.FIELD_EIT_BIZ_RULE_DATASTRID,structureId);
        List<BaseStructureMatchDTO> matches = iBaseStructureMatchService.selectDefault(sc);
        List<DimensionCombinationMatch> result = new ArrayList<>();
        Date today = new Date();
        for (BaseStructureMatchDTO match : matches) {
            //设置的有效开始日期/结束日期都为空，跳过
            //当前日期超出开始日期/结束日期范围，跳过
            if((match.getStartDate() == null && match.getEndDate() == null) ||
                    (match.getStartDate() != null && today.compareTo(match.getStartDate()) < 0) ||
                    (match.getEndDate() != null && today.compareTo(match.getEndDate()) > 0)){
                continue;
            }

            DefaultDimensionCombinationMatch tem = new DefaultDimensionCombinationMatch();
            Map<Integer, String> dimensionMap = new HashMap<>();
            if (AssertHelper.notEmpty(match.getTerm1())) {
                dimensionMap.put(0, match.getTerm1());
            }
            if (AssertHelper.notEmpty(match.getTerm2())) {
                dimensionMap.put(1, match.getTerm2());
            }
            if (AssertHelper.notEmpty(match.getTerm3())) {
                dimensionMap.put(2, match.getTerm3());
            }
            if (AssertHelper.notEmpty(match.getTerm4())) {
                dimensionMap.put(3, match.getTerm4());
            }
            if (AssertHelper.notEmpty(match.getTerm5())) {
                dimensionMap.put(4, match.getTerm5());
            }
            if (AssertHelper.notEmpty(match.getTerm6())) {
                dimensionMap.put(5, match.getTerm6());
            }
            if (AssertHelper.notEmpty(match.getTerm7())) {
                dimensionMap.put(6, match.getTerm7());
            }
            if (AssertHelper.notEmpty(match.getTerm8())) {
                dimensionMap.put(7, match.getTerm8());
            }
            if (AssertHelper.notEmpty(match.getTerm9())) {
                dimensionMap.put(8, match.getTerm9());
            }
            if (AssertHelper.notEmpty(match.getTerm10())) {
                dimensionMap.put(9, match.getTerm10());
            }
            tem.setDimensionMap(dimensionMap);
            tem.setMatchCode(match.getMatchCode());
            tem.setMatchName(match.getMatchName());
            tem.setResultCode(match.getTaxAccCode());
            tem.setResultCode2(match.getEitDatastrMatchname());
            tem.setResultCode3(match.getTaxAccCode2());
            tem.setResultCode4(match.getEitDatastrMatchname2());

            tem.setValidationCode(match.getValidationCode());
            tem.setValidationName(match.getValidationName());
            result.add(tem);
        }

        log.info("共初始化" + result.size() + "条匹配信息");
        return result;
    }
}
