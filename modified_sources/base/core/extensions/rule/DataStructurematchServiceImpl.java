package com.deloitte.tms.base.core.extensions.rule;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.extensions.rule.market.DimensionCombinationMatch;
import com.deloitte.tms.base.core.extensions.rule.market.MarketInit;
import com.deloitte.tms.base.core.extensions.rule.utils.IbzSysUtils;
import com.deloitte.tms.base.core.extensions.service.BaseBizRuleDataStrServiceImplEx;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizDatastrDtlDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseBizRuleDataStrDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseMDValueSetSubDTO;
import com.deloitte.tms.base.core.rulesetting.dto.BaseStructureMatchDTO;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizDatastrDtlService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseBizRuleDataStrService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseMDValueSetSubService;
import com.deloitte.tms.base.core.rulesetting.service.IBaseStructureMatchService;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.service.AbstractCoreServiceImpl;
import com.deloitte.tms.core.util.string.StringUtil;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.IEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service("DataStructureMatchServiceImpl")
public class DataStructurematchServiceImpl extends AbstractCoreServiceImpl implements IDataStructurematchService {
    private final ThreadLocal<Map<String, Object>> uniquneMap = new ThreadLocal();
    private static String splitChar = "Φ";


    @Autowired
    IBaseBizRuleDataStrService iEitBizRuleDataStrService;
    @Autowired
    IBaseMDValueSetSubService iEitMDValueSetSubService;
    @Autowired
    IBaseBizDatastrDtlService iEitBizDatastrDtlService;
    @Autowired
    MarketInit marketInit;
    @Autowired
    IEitBizRuleDatastrService iEitBizRuleDatastrService;

    /*** 执行fetchValueSetCodeList操作
 * @param dataStrId 唯一标识符字符串
 * @return 返回BaseStructureMatchDTO类型的对象
 */
    public BaseStructureMatchDTO fetchValueSetCodeList(String dataStrId) {
        try {
            BaseStructureMatchDTO result = new BaseStructureMatchDTO();
            //页面上选择的数据源表
            if (StringUtils.isEmpty(dataStrId)) {
                return result;
            }

            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_RULE_DATASTRID, dataStrId);
            sc.eq(IBaseBizDatastrDtlService.FIELD_ENABLED_FLAG, StaticDict.YesNo.ITEM_1.getValue());
            List<BaseBizDatastrDtlDTO> dtls = iEitBizDatastrDtlService.selectDefault(sc);

            JSONObject codelistItems = new JSONObject();
            for (BaseBizDatastrDtlDTO dtl : dtls) {
                sc = new SearchContextDTO();
                sc.eq(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SETID, dtl.getValue_set_id());
                sc.eq(IBaseMDValueSetSubService.FIELD_SUB_VALUE_SET_TYPE, dtl.getMatchType());
                sc.eq(IBaseMDValueSetSubService.FIELD_IS_ENABLE, 1);

                List<BaseMDValueSetSubDTO> subs = iEitMDValueSetSubService.selectDefault(sc);
                if (subs.isEmpty()) continue;

                JSONObject jo;
                List<JSONObject> joList = new ArrayList<JSONObject>();
                for (BaseMDValueSetSubDTO sub : subs) {
                    jo = new JSONObject();
                    jo.put("text", sub.getEitMdValueSetSubname());
                    jo.put("value", sub.getEitMdValueSetSubname());
                    jo.put("realtext", sub.getEitMdValueSetSubname());
                    joList.add(jo);
                }

                codelistItems.put("term" + dtl.getEitBizDatastrDtlname(), joList);
            }

            result.set("codeitems", codelistItems);
            return result;
        } catch (TmsRuntimeException te) {
            throw te;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 加载相关数据
 * @param dataStrId 唯一标识符字符串
 * @return 返回BaseStructureMatchDTO类型的对象
 */
    public BaseStructureMatchDTO loadParentInfo(String dataStrId) {
        try {
            BaseStructureMatchDTO result = new BaseStructureMatchDTO();
            //页面上选择的数据源表
            if (StringUtils.isEmpty(dataStrId)) {
                return result;
            }

            SearchContextDTO cond = new SearchContextDTO();
            cond.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID,dataStrId);
            BaseBizRuleDataStrDTO dataStr = iEitBizRuleDataStrService.selectOne(cond,true);


            Map<String, String> sourceFields;
            Map<String, String> targetFields;
            if (StringUtil.isNotEmpty(dataStr.getTaxType())) {
                sourceFields = iEitBizRuleDatastrService.getEntityCodeNameForBizRule(dataStr.getTaxType(), dataStr.getFromSystem());
            } else {
                sourceFields = new HashMap<>();
            }

            if (StringUtil.isNotEmpty(dataStr.getTargetDataType())) {
                targetFields = iEitBizRuleDatastrService.getEntityCodeNameForBizRule(dataStr.getTargetDataType(), dataStr.getSubSystem());
            } else {
                targetFields = new HashMap<>();
            }

            JSONObject data = new JSONObject();
            JSONObject dataStrData = new JSONObject(dataStr.any());

            if (StringUtil.isNotEmpty(dataStr.getResultCodeField()))
                dataStrData.put("RESULT_CODE_FIELD_NAME", targetFields.get(dataStr.getResultCodeField()));
            if (StringUtil.isNotEmpty(dataStr.getResultCodeField2()))
                dataStrData.put("RESULT_CODE_FIELD2_NAME", targetFields.get(dataStr.getResultCodeField2()));
            if (StringUtil.isNotEmpty(dataStr.getResultNameField()))
                dataStrData.put("RESULT_NAME_FIELD_NAME", targetFields.get(dataStr.getResultNameField()));
            if (StringUtil.isNotEmpty(dataStr.getResultNameField2()))
                dataStrData.put("RESULT_NAME_FIELD2_NAME", targetFields.get(dataStr.getResultNameField2()));

            data.put("dataStr", dataStrData);
            SearchContextDTO sc = new SearchContextDTO();
            sc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_RULE_DATASTRID, dataStrId);
            sc.eq(IBaseBizDatastrDtlService.FIELD_ENABLED_FLAG, StaticDict.YesNo.ITEM_1.getValue());
            List<BaseBizDatastrDtlDTO> dtls = iEitBizDatastrDtlService.selectDefault(sc);
            JSONArray ja = dtls.stream().map(dtl -> {
                try {
                    JSONObject jo = new JSONObject(dtl.any());
                    jo.put("SOURCE_FIELD_NAME", sourceFields.get(jo.get("SOURCE_FIELD")));
                    return jo;
                } catch (Exception e) {
                    throw new TmsRuntimeException(e);
                }

            }).collect(Collectors.toCollection(JSONArray::new));
            data.put("dataStrDtls", ja);

            result.set("data", data);
            return result;
        } catch (TmsRuntimeException te) {
            throw te;
        } catch (Throwable e) {
            throw new TmsRuntimeException(e);
        }
    }

    /*** 处理相关业务逻辑
 * @param matchVec 参数
 * @param locale 参数
 * @param index 索引
 * @return 返回Map<Integer,String>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public Map<Integer,String> processImportMatches(Vector<IEntity> matchVec, Locale locale, int index) throws Throwable {
        Map<Integer,String> errList = new LinkedHashMap<>();
        String structureId = BaseBizRuleDataStrServiceImplEx.getParam("parentSrfkey");
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(IBaseBizRuleDataStrService.FIELD_EIT_BIZ_RULE_DATASTRID, structureId);
        BaseBizRuleDataStrDTO dataStr = iEitBizRuleDataStrService.selectOne(sc,true);

//        String sql = "select *from T_EIT_BIZ_DATASTR_DTL where EIT_BIZ_RULE_DATASTRID=? " +
//                "and (ENABLED_FLAG IS NULL OR ENABLED_FLAG=1) order by EIT_BIZ_DATASTR_DTLNAME asc";
//        List<Object> params = new ArrayList<>();
//        params.add(structureId);
//        List<BaseBizDatastrDtlDTO> dtls = iEitBizDatastrDtlService.executeSelectSQL(sql,params);
        SearchContextDTO dtlSc = new SearchContextDTO();
        dtlSc.eq(IBaseBizDatastrDtlService.FIELD_EIT_BIZ_RULE_DATASTRID, structureId);
        dtlSc.or().nvl(IBaseBizDatastrDtlService.FIELD_ENABLED_FLAG).eq(IBaseBizDatastrDtlService.FIELD_ENABLED_FLAG, 1);
        dtlSc.setPageSort(Sort.by(Sort.Direction.ASC, IBaseBizDatastrDtlService.FIELD_EIT_BIZ_DATASTR_DTLNAME));
        List<BaseBizDatastrDtlDTO> dtls = iEitBizDatastrDtlService.selectDefault(dtlSc);
        if (dtls.isEmpty()) {
            throw new Throwable(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.MATCH_CHECK_FAILED", "未配置维度信息，请先配置。"));
        }

        int max = Integer.valueOf(dtls.get(dtls.size() - 1).getEitBizDatastrDtlname());
        Map<String, Set<String>> valueSetSubs = new HashMap<>();
        for (BaseBizDatastrDtlDTO dtl : dtls) {
            sc = new SearchContextDTO();
            sc.eq(IBaseMDValueSetSubService.FIELD_EIT_MD_VALUE_SETID, dtl.getValue_set_id());
            sc.eq(IBaseMDValueSetSubService.FIELD_SUB_VALUE_SET_TYPE, dtl.getMatchType());
            sc.eq(IBaseMDValueSetSubService.FIELD_IS_ENABLE, 1);

            List<BaseMDValueSetSubDTO> subs = iEitMDValueSetSubService.selectDefault(sc);
            if (subs.isEmpty()) continue;

            Set<String> subNames = subs.stream().map(BaseMDValueSetSubDTO::getEitMdValueSetSubname).collect(Collectors.toSet());
            valueSetSubs.put(dtl.getEitBizDatastrDtlname(), subNames);
        }

        if (uniquneMap.get() == null) {
            uniquneMap.set(new HashMap<>());
            List<DimensionCombinationMatch> matchs = marketInit.initMatches(structureId); // 该规则下的匹配
            for (DimensionCombinationMatch existingMatch : matchs) {
                Map<Integer, String> dimensionMap = existingMatch.getDimensionMap();
                String uniqueKey = "";
                for (int index2 = 0; index2 < max; index2++) {
                    uniqueKey += dimensionMap.get(index2) + splitChar;
                }
                uniquneMap.get().put(uniqueKey, uniqueKey);
            }
        }

        for (Object temp : matchVec) {
            index++;
            StringBuilder rowmsg = new StringBuilder();

            BaseStructureMatchDTO match = (BaseStructureMatchDTO) temp;
            match.set(IBaseStructureMatchService.FIELD_EIT_BIZ_RULE_DATASTRID, structureId);
            if (match.get(BaseStructureMatchDTO.FIELD_STARTDATE) == null) {
                match.set(IBaseStructureMatchService.FIELD_START_DATE, dataStr.getStartDate());
            }
            if (match.get(BaseStructureMatchDTO.FIELD_ENDDATE) == null) {
                match.set(IBaseStructureMatchService.FIELD_END_DATE, dataStr.getEndDate());
            }

            if (match.get(BaseStructureMatchDTO.FIELD_STARTDATE) == null
                    && match.get(BaseStructureMatchDTO.FIELD_ENDDATE) == null) {
                rowmsg.append(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.VALIDDATE", "匹配规则第一步未定义开始/结束日期，请给第三步匹配项添加开始/结束日期;"));
            }

            for (int i = 1; i <= 10; i++) {
                Object termName = match.get("term" + i);
                if(isNullOrEmpty(termName)) continue;

                String noStr = StringUtils.leftPad(String.valueOf(i), 2, "0");
                if (!valueSetSubs.containsKey(noStr)) {
                    rowmsg.append(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.UNDEF_DIMENS_TERM", "使用了没有定义维度的筛选条件" + noStr + ";"));
                    break;
                }

                if(!valueSetSubs.get(noStr).contains(termName)) {
                    rowmsg.append("筛选条件"+ noStr +"未在值集名称中定义;");
                }
            }

            String uniqueKey = "";
            for (int index2 = 1; index2 <= max; index2++) {
                uniqueKey += match.get("term" + index2) + splitChar;
            }
            if (uniquneMap.get().containsKey(uniqueKey)) {
                rowmsg.append(IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.MATCHING_EXIST_CHECK_IMPORT_DATA", "导入匹配已存在，请核对导入数据;"));
            } else {
                uniquneMap.get().put(uniqueKey, uniqueKey);
            }

            if (!StringUtils.isEmpty(rowmsg.toString())) {
                errList.put(index,IbzSysUtils.getLocaleMsg(locale, "COMMON.EIT.MESSAGE.MATCH_CHECK_FAILED", "验证失败, %1$s",rowmsg.toString()));
            }
        }
        uniquneMap.remove();
        return errList;
    }


    /*** 执行isNullOrEmpty操作
 * @param objValue 参数
 * @return 返回布尔值结果
 */
    public static final boolean isNullOrEmpty(Object objValue) {
        return objValue == null?true:length(objValue.toString()) == 0;
    }

    /*** 执行length操作
 * @param strValue 字符串参数
 * @return 返回整数结果
 */
    public static final int length(String strValue) {
        return strValue == null?0:strValue.length();
    }
}
