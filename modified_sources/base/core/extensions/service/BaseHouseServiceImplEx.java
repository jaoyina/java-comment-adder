package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.*;
import com.deloitte.tms.base.core.base.service.*;
import com.deloitte.tms.base.core.base.service.impl.BaseHouseServiceImpl;
import com.deloitte.tms.base.core.runtime.dict.StaticDict;
import com.deloitte.tms.base.core.util.EntityUtils;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.util.date.DateUtils;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.generic.DateUtil;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.IEntity;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.dataentity.dataimport.IDEDataImportRuntime;
import net.ibizsys.runtime.security.UserContext;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.deloitte.tms.core.util.excel.ExcelUtil.getCellValue;

@Priority(100)
@Service
@Slf4j
public class BaseHouseServiceImplEx extends BaseHouseServiceImpl {

    private static String MATCHCNT = "matchCnt";
    private static String MISMATCHCNT = "mismatchCnt";

    private static final ExecutorService threadPool = ServiceHelper
            .newFixedThreadPool("dealBaseHourse-threadPool", 8);

    @Autowired
    IBaseOrgService baseOrgService;

    @Autowired
    IFilingFormatService filingFormatService;

    @Autowired
    IBaseBuildingService baseBuildingService;

    @Autowired
    IBaseStageService baseStageService;

    @Autowired
    IFormatDetailService formatDetailService;

    @Autowired
    IBaseProjectReportService baseProjectReportService;

    @Autowired
    IBaseProjectService baseProjectService;

    @Value("${ibiz.filePath:/app/file/}")
    private String fileRoot;


    @Override
    protected BaseHouseDTO onSpecialHandling(BaseHouseDTO dto) throws Throwable {
//        String houseDetialSaleId = objectTurnStr(dto.get("srfkeys"));
        String houseDetialSaleId = objectTurnStr(dto.get("basehouseid"));
        //ba配置叫code实际上是id
        String baseProjectid = objectTurnStr(dto.get("baseprojectcode"));
        //ba配置叫code实际上是id
        String baseStageid = objectTurnStr(dto.get("basestagecode"));
        // 申报大类
        String filingFormatTypea = objectTurnStr(dto.get("filingformattypea"));
        // 申报小类
        String filingFormatsubtypea = objectTurnStr(dto.get("filingformatsubtypea"));
        //预征率
        String collectionRatea = objectTurnStr(dto.get("collectionratea"));
        // 税局申报项目ID
        String baseProjectReportid = objectTurnStr(dto.get("baseprojectreportid"));
        String vatTaxMethod = objectTurnStr(dto.get("vattaxmethod"));


        //2021-11-03
        String vatPeriodRulesa = objectTurnStr(dto.get("vatperiodrulesa"));
        String vatCarriedDatea = objectTurnStr(dto.get("vatcarrieddatea"));
        String eitPeriodRulesa = objectTurnStr(dto.get("eitperiodrulesa"));
        String eitDeliveryDatea = objectTurnStr(dto.get("eitdeliverydatea"));
        String eitsPeriodRulesa = objectTurnStr(dto.get("eitsperiodrulesa"));
        String eitsDeliveryDatea = objectTurnStr(dto.get("eitsdeliverydatea"));
        Map<String, ArrayList<BaseHouseDTO>> hashMap = new HashMap<>(64);
        for (String id : houseDetialSaleId.split(",")) {

            SearchContextDTO contextDTO = new SearchContextDTO();
            contextDTO.eq(FIELD_BASE_HOUSEID, id);
            BaseHouseDTO baseHouse = this.selectOne(contextDTO, true);


            if (StringUtils.isNotEmpty(filingFormatTypea)) {
                baseHouse.setFilingFormatTypeA(filingFormatTypea);

            }
            if (StringUtils.isNotEmpty(filingFormatsubtypea)) {

                baseHouse.setFilingFormatSubtypeA(filingFormatsubtypea);

            }
            if (StringUtils.isNotEmpty(collectionRatea)) {
                BigDecimal bigDecimal = BigDecimal.valueOf((Double.parseDouble(collectionRatea)));

                BigDecimal setScale = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_DOWN);
                baseHouse.setCollectionRateA(setScale);
            }

            if (StringUtils.isNotEmpty(baseProjectReportid)) {

                baseHouse.setBaseProjectReportid(baseProjectReportid);

                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(baseProjectReportService.FIELD_BASE_PROJECT_REPORTID, baseProjectReportid);
                BaseProjectReportDTO baseProjectReport = baseProjectReportService.selectOne(searchContextDTO, true);

                baseHouse.setBaseProjectReportName(baseProjectReport.getBaseProjectReportName());
            }
            if (StringUtils.isNotEmpty(baseProjectid)) {

                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(baseProjectService.FIELD_BASE_PROJECTCODE, baseProjectid);
                BaseProjectDTO baseProjectDTO = baseProjectService.selectOne(searchContextDTO, true);

                baseHouse.setBaseProjectname(baseProjectDTO.getBaseProjectname());
                baseHouse.setBaseProjectcode(baseProjectDTO.getBaseProjectcode());
                baseHouse.setBaseProjectId(baseProjectid);
            }
            if (StringUtils.isNotEmpty(baseStageid)) {

                SearchContextDTO searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(baseStageService.FIELD_BASE_STAGE_CODE, baseStageid);
                BaseStageDTO baseStageDTO = baseStageService.selectOne(searchContextDTO, true);

                baseHouse.setBaseStageCode(baseStageDTO.getBaseStageCode());
                baseHouse.setBaseStageName(baseStageDTO.getBaseStageName());
                baseHouse.setBaseStageId(baseStageid);
            }

            //2021-11-03
            if (StringUtils.isNotEmpty(vatPeriodRulesa)) {
                baseHouse.setVatPeriodRulesA(vatPeriodRulesa);
            }
            if (StringUtils.isNotEmpty(vatCarriedDatea)) {
                baseHouse.setVatCarriedDateA(new Timestamp(DateUtil.parse(vatCarriedDatea, "yyyy-MM-dd").getTime()));
            }

            if (StringUtils.isNotEmpty(eitPeriodRulesa)) {
                baseHouse.setEitPeriodRulesA(eitPeriodRulesa);
            }
            if (StringUtils.isNotEmpty(eitDeliveryDatea)) {
                baseHouse.setEitDeliveryDateA(new Timestamp(DateUtil.parse(eitDeliveryDatea, "yyyy-MM-dd").getTime()));
            }

//            if (StringUtils.isNotEmpty(eitsPeriodRulesa)) {
//                baseHouse.setEitsPeriodRulesA(eitsPeriodRulesa);
//            }
//            if (StringUtils.isNotEmpty(eitsDeliveryDatea)) {
//                baseHouse.setEitsDeliveryDateA(new Timestamp(DateUtil.parse(eitsDeliveryDatea, "yyyy-MM-dd").getTime()));
//            }
            if (StringUtils.isNotEmpty(vatTaxMethod)) {
                baseHouse.setVatTaxMethod(vatTaxMethod);
            }

            this.save(baseHouse);
            String baseorgid = baseHouse.getBaseorgid();
            ArrayList<BaseHouseDTO> arrayList = hashMap.get(baseorgid);
            if (arrayList == null) {
                arrayList = new ArrayList<>();
            }
            hashMap.put(baseorgid, arrayList);
            arrayList.add(baseHouse);

        }
        hashMap.forEach((k, v) -> {
            if (!CollectionUtil.isNullOrEmpty(v)) {
                try {
                    dealBaseHouse(k, v, UserContext.getCurrent().getUserid());
                } catch (Throwable e) {
                    throw new RuntimeException("调用数据处理逻发生异常");
                }
            }

        });
        BaseHouseDTO baseHouseDTO = new BaseHouseDTO();
        baseHouseDTO.set("result", "处理成功" + houseDetialSaleId.split(";").length + "条");
        return baseHouseDTO;
    }

    /**
     * 转换传参格式，防止空指针
     *
     * @param obj
     * @return
     */
    public static String objectTurnStr(Object obj) {
        return ObjectUtils.isNotEmpty(obj) ? obj.toString() : "";
    }


    @Override
    protected void onDataProcess(BaseHouseDTO dto) throws Throwable {

        String baseorgid = dto.getBaseorgid();

        log.info("大表处理逻辑开始 baseOrgid:" + baseorgid);
        long startime = System.currentTimeMillis();
        // 计算有多少条数据没有匹配上，有多少条数据已经匹配上
        Map<String, Integer> sumMap = new ConcurrentHashMap<>();
        sumMap.put(MATCHCNT, 0);
        sumMap.put(MISMATCHCNT, 0);
        try {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(baseOrgService.FIELD_BASEORGID, baseorgid);
            BaseOrgDTO bo = baseOrgService.selectOne(searchContextDTO, true);

            if (ObjectUtils.isNotEmpty(bo)) {

                searchContextDTO = new SearchContextDTO();
                searchContextDTO.eq(this.FIELD_ORG_ID_DATA, baseorgid);
                List<BaseHouseDTO> select = this.selectDefault(searchContextDTO);

                // 开启多线程批量处理数据
                // 计算最大容量
                if (!CollectionUtil.isNullOrEmpty(select)) {
                    dealBaseHouse(baseorgid, select, UserContext.getCurrent().getUserid());
                }
                long endtime = System.currentTimeMillis();
                log.info("大表处理逻辑结束baseorgid:" + baseorgid + "orgName:" + bo.getBaseorgname()
                        + "selectSize:" + select.size() + "耗时:" + (endtime - startime) / 1000 + "s");
                BaseHouseDTO result = new BaseHouseDTO();
                result.set("result", "处理成功" + select.size() + "条");
//                return result;
            }
        } catch (Throwable e) {
            throw new RuntimeException("数据处理失败：" + e.getMessage());
        }
//        return null;
    }

    /*** 执行dealBaseHouse操作
 * @param baseorgid 唯一标识符字符串
 * @param select 参数
 * @param userId 唯一标识符字符串
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void dealBaseHouse(String baseorgid, List<BaseHouseDTO> select, String userId) throws Throwable {
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(baseOrgService.FIELD_BASEORGID, baseorgid);
        BaseOrgDTO bo = baseOrgService.selectOne(searchContextDTO, true);

        String sql = "select * from t_base_project_report_l where base_project_reportid in(select base_project_reportid from t_base_project_report where base_tax_payerid in (select tax_payer_id from T_baseorg\r\n "
                + " where baseorgid= ? ) )";

        List<Object> sp = new ArrayList<>();
        sp.add(baseorgid);
        List<BaseHouseDTO> selectRaw = this.executeSelectSQL(sql, sp);
        Map<String, BaseProjectReportDTO> baseProjectRepotMap = getBaseProjectRepotMap(baseorgid);
        HashMap<String, Timestamp> getbaseBuildingMap = getbaseBuildingMap(baseorgid);
        Map<String, BaseFilingRuleSetDTO> baseFilingRuleSetMap = getBaseFilingRuleSetMap();
        Map<String, BaseFilingRuleSetDTO> baseFilingRuleSetRuleTypeInTaxPeriodRulesTaxAmountMethodMap = getBaseFilingRuleSetRuleTypeInTaxPeriodRulesTaxAmountMethodMap();
        Map<String, FormatDetailDTO> formatDetailCodeMap = getFormatDetailCodeMap();
        Map<String, Object> getbilingDate = getbilingDate(baseorgid);
        Map<String, Date[]> signDateAndonLineSignDateByLvatHouseConTract = getSignDateAndonLineSignDateByLvatHouseConTract(baseorgid);

        List<FilingFormatDTO> filingFormatAll = filingFormatService.selectDefault(new SearchContextDTO());

        int groupSize = 1000;
        // 将List进行分组
        List<List<BaseHouseDTO>> lists = CollectionUtil.splitList(select, groupSize);
        // 每1000条数据分成一组，每组跑一个线程
        CountDownLatch cdl = new CountDownLatch(lists.size());
        for (List<BaseHouseDTO> list : lists) {

            Thread thread = new Thread(() -> {
                Map<String, Integer> countMap;
                try {
                    countMap = doProducessHandle(list, getbaseBuildingMap, filingFormatAll,
                            selectRaw, bo, baseorgid, userId, baseFilingRuleSetMap,
                            baseFilingRuleSetRuleTypeInTaxPeriodRulesTaxAmountMethodMap, formatDetailCodeMap, getbilingDate, signDateAndonLineSignDateByLvatHouseConTract, baseProjectRepotMap);
                } catch (Throwable e) {
                    throw new BusinessException(e);
                } finally {
                    cdl.countDown();
                }
            });
            threadPool.execute(thread);
        }
        cdl.await();
    }

    //返回basehouseid 作为key的hashMap value位date数组  object[0] 对呀房间的房屋销售合同台账的签约日期 object[1] 对呀房间的房屋销售合同台账的网签日期
    public Map<String, Date[]> getSignDateAndonLineSignDateByLvatHouseConTract(String baseorgid) throws Throwable {
        String selectSql = "SELECT BASE_HOUSEID,SIGN_DATE,ONLINE_SIGN_DATE FROM T_LVAT_HOUSE_CONTRACT WHERE CONTRACT_STATUS='active' and org_id_data=? and BASE_HOUSEID is not null GROUP BY BASE_HOUSEID,SIGN_DATE,ONLINE_SIGN_DATE";

        List<Object> sqlParamList = new ArrayList<>();
        sqlParamList.add(baseorgid);
        List<BaseHouseDTO> selectRaw = this.executeSelectSQL(selectSql, sqlParamList);

        Map<String, Date[]> signDateAndonLineSignDateMap = new HashMap<>(selectRaw.size());
        selectRaw.forEach(ie -> {
            try {
                String baseHouseid = (String) ie.get("BASE_HOUSEID");
                Date signDate = ie.get("SIGN_DATE") != null ? DateUtil.parseStringDate(ie.get("SIGN_DATE").toString(), "yyyy-MM-dd") : null;
                Date onLineSignDate = ie.get("ONLINE_SIGN_DATE") != null ? DateUtil.parseStringDate(ie.get("ONLINE_SIGN_DATE").toString(), "yyyy-MM-dd") : null;
                Date[] signDateAndonLineSignDate = {signDate, onLineSignDate};
                signDateAndonLineSignDateMap.put(baseHouseid, signDateAndonLineSignDate);

            } catch (Exception e) {
                log.debug("获取房屋销售合同台账签约日期，网签日期发生异常" + e.getMessage());
            }
        });
        return signDateAndonLineSignDateMap;


    }

    private Map<String, BaseProjectReportDTO> getBaseProjectRepotMap(String baseorgid) throws Throwable {
        String sql = "select * from t_base_project_report where base_tax_payerid in (select tax_payer_id from T_baseorg where baseorgid= ? )";
        List<Object> sp = new ArrayList<>();
        sp.add(baseorgid);
        List<BaseHouseDTO> selectRaw = this.executeSelectSQL(sql, sp);

        Map<String, BaseProjectReportDTO> hashMap = new HashMap<>(selectRaw.size());
        for (BaseHouseDTO ie : selectRaw) {
            BaseProjectReportDTO baseProjectReport = new BaseProjectReportDTO();
            ie.copyTo(baseProjectReport);
            hashMap.put(baseProjectReport.getBaseProjectReportId(), baseProjectReport);
        }
        return hashMap;
    }


    // 得到basebuilding map
    public HashMap<String, Timestamp> getbaseBuildingMap(String baseorgid) throws Throwable {
        String selectSql = "select ORG_CODE_DATA ,BASE_STAGE_CODE,BASE_BUILDINGCODE,ATTRIBUTE10A from t_base_building where org_id_data=?";
        List<Object> sp = new ArrayList<>();
        sp.add(baseorgid);
        List<BaseBuildingDTO> selectRaw = baseBuildingService.executeSelectSQL(selectSql, sp);
        HashMap<String, Timestamp> hashMap = new HashMap<>(256);
        for (IEntity ie : selectRaw) {
            BaseBuildingDTO baseBuilding = new BaseBuildingDTO();
            ie.copyTo(baseBuilding);
            String orgCode4Data = baseBuilding.getOrgCode4Data();
            String baseStageCode = baseBuilding.getBaseStageCode();
            String baseBuildingCode = baseBuilding.getBaseBuildingCode();
            Timestamp attribute10a = baseBuilding.getAttribute10A();
            String key = orgCode4Data + "-" + baseStageCode + "-" + baseBuildingCode;
            hashMap.put(key, attribute10a);

        }
        return hashMap;

    }

    //获取申报参数map
    public Map<String, BaseFilingRuleSetDTO> getBaseFilingRuleSetMap() throws Throwable {
        //RULE_TYPE 代码表 RuleTypeCodeListModel
        String selectSql = "select * from T_BASE_FILING_RULE_SET WHERE  RULE_TYPE IN('taxPeriodRules') AND IS_ENABLE='1'";
        List<BaseStageDTO> selectRaw = baseStageService.executeSelectSQL(selectSql, new ArrayList<>());
        Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap = new HashMap<>(32);
        for (IEntity ie : selectRaw) {
            BaseFilingRuleSetDTO baseFilingRuleSet = new BaseFilingRuleSetDTO();
            ie.copyTo(baseFilingRuleSet);
            if (filterBaseFilingRuleSet(baseFilingRuleSet)) {
                continue;
            }
            String suitableRange = baseFilingRuleSet.getSuitableRange();
            String ruleType = baseFilingRuleSet.getRuleType();
            //适用范围-纳税主体
            String key = null;
            if (StaticDict.Suitable_range.ITEM_30.getValue().equals(suitableRange)) {
                String baseTaxPayerid = baseFilingRuleSet.getBaseTaxPayerid();
                key = baseTaxPayerid + "-" + ruleType + "-" + baseFilingRuleSet.getTaxType();
                //适用范围-纳税主体
            } else if (StaticDict.Suitable_range.ITEM_20.getValue().equals(suitableRange)) {
                String estateType = baseFilingRuleSet.getEstateType();
                key = estateType + "-" + ruleType + "-" + baseFilingRuleSet.getTaxType();
                //适用范围-全局
            } else if (StaticDict.Suitable_range.ITEM_10.getValue().equals(suitableRange)) {
                key = ruleType + "-" + baseFilingRuleSet.getTaxType();

            }
            ruleTypeBaseFilingRuleSetMap.put(key, baseFilingRuleSet);
        }
        return ruleTypeBaseFilingRuleSetMap;


    }

    //获取申报参数map
    public Map<String, BaseFilingRuleSetDTO> getBaseFilingRuleSetRuleTypeInTaxPeriodRulesTaxAmountMethodMap() throws Throwable {
        //RULE_TYPE 代码表 RuleTypeCodeListModel
        String selectSql = "select * from T_BASE_FILING_RULE_SET WHERE  RULE_TYPE IN('taxAmountMethod') AND IS_ENABLE='1'";
        List<BaseStageDTO> selectRaw = baseStageService.executeSelectSQL(selectSql, new ArrayList<>());
        Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap = new HashMap<>(32);
        for (IEntity ie : selectRaw) {
            BaseFilingRuleSetDTO baseFilingRuleSet = new BaseFilingRuleSetDTO();
            ie.copyTo(baseFilingRuleSet);
            if (filterBaseFilingRuleSet(baseFilingRuleSet)) {
                continue;
            }
            String suitableRange = baseFilingRuleSet.getSuitableRange();
            String ruleType = baseFilingRuleSet.getRuleType();
            //适用范围-纳税主体
            String key = null;
            if (StaticDict.Suitable_range.ITEM_30.getValue().equals(suitableRange)) {
                String baseTaxPayerid = baseFilingRuleSet.getBaseTaxPayerid();
                key = baseTaxPayerid + "-" + ruleType + "-" + baseFilingRuleSet.getTaxType();
                //适用范围-纳税主体
            } else if (StaticDict.Suitable_range.ITEM_20.getValue().equals(suitableRange)) {
                String estateType = baseFilingRuleSet.getEstateType();
                key = estateType + "-" + ruleType + "-" + baseFilingRuleSet.getTaxType();
                //适用范围-全局
            } else if (StaticDict.Suitable_range.ITEM_10.getValue().equals(suitableRange)) {
                key = ruleType + "-" + baseFilingRuleSet.getTaxType();

            }
            ruleTypeBaseFilingRuleSetMap.put(key, baseFilingRuleSet);
        }
        return ruleTypeBaseFilingRuleSetMap;


    }

    /*** 获取FormatDetailCodeMap的值
 * @return 返回Map<String,FormatDetailDTO>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public Map<String, FormatDetailDTO> getFormatDetailCodeMap() throws Throwable {
        SearchContextDTO sc = new SearchContextDTO();
        sc.eq(formatDetailService.FIELD_WHETHERSTART, "1");
        List<FormatDetailDTO> select = formatDetailService.selectDefault(sc);
        Map<String, FormatDetailDTO> formatDetailCodeMap = new HashMap<>(32);
        for (FormatDetailDTO detail : select) {
            Timestamp commencementDate = detail.getCommencementDate();
            Timestamp expiryDate = detail.getExpiryDate();
            if ((commencementDate != null && commencementDate.after(new Date(System.currentTimeMillis()))) || (expiryDate != null && expiryDate.before(new Date()))) {
                continue;
            }
            formatDetailCodeMap.put(detail.getFormatDetailCode(), detail);
        }
        return formatDetailCodeMap;
    }

    private Map<String, Integer> doProducessHandle(List<BaseHouseDTO> select,
                                                   HashMap<String, Timestamp> getbaseBuildingMap, List<FilingFormatDTO> filingFormatAll,
                                                   List<BaseHouseDTO> selectRaw, BaseOrgDTO bo,
                                                   String baseorgid, String userId, Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap,
                                                   Map<String, BaseFilingRuleSetDTO> getBaseFilingRuleSetRuleTypeInTaxPeriodRulesTaxAmountMethodMap,
                                                   Map<String, FormatDetailDTO> getFormatDetailCodeMap, Map<String, Object> getbilingDate,
                                                   Map<String, Date[]> signDateAndonLineSignDateByLvatHouseConTract, Map<String, BaseProjectReportDTO> baseProjectRepotMap) throws Throwable {
        // 计算有多少条数据没有匹配上，有多少条数据已经匹配上
        Map<String, Integer> countMap = new HashMap<>();
        countMap.put(MATCHCNT, 0);
        countMap.put(MISMATCHCNT, 0);
        ArrayList<BaseHouseDTO> arrayList = new ArrayList<>();
        for (BaseHouseDTO baseHouse : select) {
            try {
                long startime1 = System.currentTimeMillis();
                setBillingDate(baseHouse, getbilingDate);
                setSignDateAnOnLineSignDate(baseHouse, signDateAndonLineSignDateByLvatHouseConTract);
                setCarriedPeriodAndDeliveryPeriod(baseHouse, ruleTypeBaseFilingRuleSetMap, bo);
                setHourseType(baseHouse);
                setUpOrDown(baseHouse, getFormatDetailCodeMap);
                setAttributeAndVatTaxMethod(baseHouse, getBaseFilingRuleSetRuleTypeInTaxPeriodRulesTaxAmountMethodMap, bo);
                this.afterDeal(baseHouse, filingFormatAll, selectRaw, countMap, false, baseProjectRepotMap);
                baseHouse.setUpdateDate(new Timestamp(System.currentTimeMillis()));//更新时间
                baseHouse.setUpdateMan(userId);
                baseHouse.set("SRF_PERSONID", userId);
                long endtime1 = System.currentTimeMillis();
                arrayList.add(baseHouse);


            } catch (Exception e) {
                continue;
            }

        }
        this.rawUpdate(arrayList, false);
        return countMap;
    }

    private void setSignDateAnOnLineSignDate(BaseHouseDTO baseHouse,
                                             Map<String, Date[]> signDateAndonLineSignDateByLvatHouseConTract) {
        Date[] dates = signDateAndonLineSignDateByLvatHouseConTract.get(baseHouse.getBaseHouseId());
        if (dates != null) {
            doIfNotNull(baseHouse::setSignDate, dates[0]);
            doIfNotNull(baseHouse::setOnlineSignDate, dates[1]);
        } else {
            doIfNotNull(baseHouse::setSignDate, null);
            doIfNotNull(baseHouse::setOnlineSignDate, null);
        }

    }

    private void doIfNotNull(Consumer<Timestamp> consumer, Date value) {
        if (value != null) {
            consumer.accept(new Timestamp(value.getTime()));
        } else {
            consumer.accept(null);
        }
    }


    boolean filterBaseFilingRuleSet(BaseFilingRuleSetDTO baseFilingRuleSet) {
        Timestamp commencementDate = baseFilingRuleSet.getStartDate();
        Timestamp expiryDate = baseFilingRuleSet.getDeactivateDate();
        if ((commencementDate != null && commencementDate.after(new Date(System.currentTimeMillis()))) || (expiryDate != null && expiryDate.before(new Date()))) {
            return true;
        }
        return false;

    }


    /*** 执行afterDeal操作
 * @param baseHouse 参数
 * @param filingFormatAll 参数
 * @param selectRaw 参数
 * @param countMap 数量
 * @param isSpecial 布尔值参数
 * @param baseProjectRepotMap 映射数据
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public void afterDeal(BaseHouseDTO baseHouse, List<FilingFormatDTO> filingFormatAll, List<BaseHouseDTO> selectRaw,
                          Map<String, Integer> countMap, boolean isSpecial, Map<String, BaseProjectReportDTO> baseProjectRepotMap) throws Throwable {

        // 本期是否提前开票
        ArrayList<BaseProjectReportLDTO> select = getReportList(baseHouse, selectRaw);

        boolean mismatch = false;
        if (!select.isEmpty()) {
            BaseProjectReportLDTO baseProjectReportL = select.get(0);
            String baseProjectReportId = baseProjectReportL.getBaseProjectReportId();
            BaseProjectReportDTO baseProjectReport = baseProjectRepotMap.get(baseProjectReportId);
            baseHouse.setBaseProjectReportid(baseProjectReportId);
            baseHouse.setCollectionMethod(baseProjectReportL.getCollectionMethod());
            baseHouse.setTaxBase(baseProjectReportL.getTaxBase());

            boolean b = baseProjectReport != null;

            if (b) {
                baseHouse.setBaseProjectReportName(baseProjectReport.getTaxBaseProjectname());
                Timestamp signDate = baseHouse.getSignDate();
                Timestamp onlineSignDate = baseHouse.getOnlineSignDate();
                if (signDate == null && onlineSignDate == null && baseProjectReport.getReportSubmitDate() != null) {
                    baseHouse.setSettledSaleHouse(1);
                } else {
                    if (baseHouse.getOnlineSignDate() != null) {
                        doSetSettledSaleHouse(baseHouse::setSettledSaleHouse, baseProjectReport.getReportSubmitDate(), baseHouse::getOnlineSignDate);

                    } else {
                        doSetSettledSaleHouse(baseHouse::setSettledSaleHouse, baseProjectReport.getReportSubmitDate(), baseHouse::getSignDate);
                    }
                }
                dataMappingNew(filingFormatAll, baseProjectReport.getBaseProjectReportId(), baseHouse, countMap,
                        isSpecial);
            } else {
                mismatch = true;
                setIsNull(baseHouse);
            }

        } else {
            mismatch = true;
            baseHouse.setBaseProjectReportid(null);
            baseHouse.setCollectionMethod(null);

            baseHouse.setTaxBase(null);
            baseHouse.setBaseProjectReportName(null);
            setIsNull(baseHouse);
        }


        // 统计没有匹配上的数量
        if (mismatch) {
            int count = countMap.get(MISMATCHCNT);
            countMap.put(MISMATCHCNT, ++count);
        }
        setFilingFormatAttribute(baseHouse);
    }

    private void setFilingFormatAttribute(BaseHouseDTO baseHouse) {
        if (baseHouse.getCollectionRateA() != null) {
            baseHouse.setCollectionRate(baseHouse.getCollectionRateA());
        } else {
            baseHouse.setCollectionRate(baseHouse.getCollectionRateD());
        }

        if (baseHouse.getFilingFormatTypeA() != null) {
            baseHouse.setFilingFormatType(baseHouse.getFilingFormatTypeA());
        } else {
            baseHouse.setFilingFormatType(baseHouse.getFilingFormatTypeD());
        }


        if (baseHouse.getFilingFormatSubtypeA() != null) {
            baseHouse.setFilingFormatSubtype(baseHouse.getFilingFormatSubtypeA());
        } else {
            baseHouse.setFilingFormatSubtype(baseHouse.getFilingFormatSubtypeD());
        }

    }

    /*** 执行doSetSettledSaleHouse操作
 * @param setSettledSaleHouse 集合数据
 * @param reportSubmitDateTime 日期时间
 * @param singeDateAndonLineSingeDate 日期时间
 */
    public void doSetSettledSaleHouse(Consumer<Integer> setSettledSaleHouse, Timestamp reportSubmitDateTime, Supplier<Timestamp> singeDateAndonLineSingeDate) {

        if (reportSubmitDateTime == null) {
            setSettledSaleHouse.accept(0);
            return;
        }
        Timestamp singeDateAndonLineSingeDateTime = singeDateAndonLineSingeDate.get();
        if (singeDateAndonLineSingeDateTime == null) {
            return;
        }

        if (DateUtils.format(singeDateAndonLineSingeDateTime, "yyyy-MM").compareTo(DateUtils.format(reportSubmitDateTime, "yyyy-MM")) < 0) {
            setSettledSaleHouse.accept(0);
        } else {
            setSettledSaleHouse.accept(1);
        }

    }

    /*** 设置IsNull的值
 * @param baseHouse 参数
 */
    public void setIsNull(BaseHouseDTO baseHouse) {

        baseHouse.setCollectionRateD(null);

        baseHouse.setSettledSaleHouse(null);
        baseHouse.setFilingFormatTypeD(null);


        baseHouse.setFilingFormatSubtypeD(null);


        baseHouse.setPreCollectionRate(null);
        baseHouse.setPreFilingFormatType(null);
        baseHouse.setPreFilingFormatSubtype(null);


    }


    private void dataMappingNew(List<FilingFormatDTO> filingFormatAll, String baseProjectReportId,
                                BaseHouseDTO baseHouse, Map<String, Integer> countMap, boolean isSpecial) throws Throwable {

        List<FilingFormatDTO> filingFormats = new ArrayList();
        for (FilingFormatDTO format : filingFormatAll) {
            if (baseProjectReportId.equals(format.getBaseProjectReportId())) {

                if (!StaticDict.YesNo.ITEM_1.getValue().equals(format.getWhetherStart() != null ? format.getWhetherStart().toString() : null)) {
                    continue;
                }
                Timestamp commencementDate = format.getCommencementDate();
                if (commencementDate != null && commencementDate.after(new Date(System.currentTimeMillis()))) {
                    continue;
                }
                Timestamp expiryDate = format.getExpiryDate();
                if (expiryDate != null && expiryDate.before(new Date(System.currentTimeMillis()))) {
                    continue;
                }
                filingFormats.add(format);


            }
        }

        // 是否匹配明细业态编码，true为匹配，false为不匹配
        Map<String, Boolean> isMatchMap = new HashMap<>();
        isMatchMap.put("isMatchFlag", false);
        boolean setNullFlag = false;
        boolean sePretNullFlag = false;

        for (FilingFormatDTO ff : filingFormats) {

            boolean compareKpi = compareKpi(baseHouse, ff, null, isMatchMap);
            if (compareKpi) {
                BigDecimal collecTionRate = ff.getCollectionRate();
                BigDecimal setScale = collecTionRate.setScale(2, BigDecimal.ROUND_HALF_DOWN);
                baseHouse.setCollectionRate(setScale);
                baseHouse.setFilingFormatType(ff.getFilingFormatType());
                baseHouse.setFilingFormatSubtype(ff.getFilingFormatSubtype());
                setNullFlag = true;
            }
            compareKpi = compareKpi(baseHouse, ff, "PRE", isMatchMap);
            if (compareKpi) {
                BigDecimal collecTionRate = ff.getCollectionRate();
                BigDecimal setScale = collecTionRate.setScale(2, BigDecimal.ROUND_HALF_DOWN);
                baseHouse.setPreCollectionRate(setScale);
                baseHouse.setPreFilingFormatType(ff.getFilingFormatType());
                baseHouse.setPreFilingFormatSubtype(ff.getFilingFormatSubtype());
                sePretNullFlag = true;
            }

        }
        //没有匹配上，置空，清掉上次的匹配结果
        if (!setNullFlag) {
            baseHouse.setCollectionRate(null);
            baseHouse.setFilingFormatType(null);
            baseHouse.setFilingFormatSubtype(null);

        }
        if (!sePretNullFlag) {
            baseHouse.setPreCollectionRate(null);
            baseHouse.setPreFilingFormatType(null);
            baseHouse.setPreFilingFormatSubtype(null);

        }
        // 特殊处理按钮和数据处理匹配判断不同，特殊处理判断是否绑上税局申报项目名称，如果绑上就算匹配上了
        if (isSpecial && StringUtils.isNotEmpty(baseHouse.getBaseProjectReportName())) {
            isMatchMap.put("isMatchFlag", true);
        }
        // 统计有多少条数据没有匹配上，有多少条数据已经匹配上
        if (isMatchMap.get("isMatchFlag")) {
            int count = countMap.get(MATCHCNT);
            countMap.put(MATCHCNT, ++count);
        } else {
            int count = countMap.get(MISMATCHCNT);
            countMap.put(MISMATCHCNT, ++count);
        }
    }


    private boolean compareKpi(BaseHouseDTO baseHouse, FilingFormatDTO ff, String actAndPre,
                               Map<String, Boolean> isMatchMap) {

        BigDecimal apa = baseHouse.getActPropertyArea() != null ? baseHouse.getActPropertyArea() : null;

        if ("PRE".equals(actAndPre)) {
            apa = baseHouse.getPrePropertyArea() != null ? baseHouse.getPrePropertyArea() : null;
        }

        if (apa == null) {
            return false;
        }
        BigDecimal price = baseHouse.getUnitPrice() != null ? baseHouse.getUnitPrice() : null;
        // ----------------------------------子段待添加----------------------------
        BigDecimal income = baseHouse.getGrossPresaleIncome() != null ? baseHouse.getGrossPresaleIncome() : null;
        //
        BigDecimal areaMaximum = ff.getAreaMaximum();
        BigDecimal areaMinimum = ff.getAreaMinimum();

        BigDecimal unitPriceMinimum = ff.getUnitPriceMinimum();
        BigDecimal unitPriceMaximum = ff.getUnitPriceMaximum();

        BigDecimal totalPriceMinimum = ff.getTotalPriceMinimum();
        BigDecimal totalPriceMaximum = ff.getTotalPriceMaximum();

        String formatDetailCode = ff.getFormatDetailCode();
        String formatDetailCode2 = baseHouse.getFormatDetailCode();


        //预测套内建筑面积
        BigDecimal preUnitConstraArea = baseHouse.getPreUnitConstraArea() != null ? baseHouse.getPreUnitConstraArea() : null;

        BigDecimal unitConstraAreaMaximum = ff.getUnitConstraAreaMaximum();
        BigDecimal unitConstraAreaMinimum = ff.getUnitConstraAreaMinimum();

        //容积率
        BigDecimal floorAreaRatio = baseHouse.getFloorAreaRatio();
        BigDecimal farMaximum = ff.getFarMaximum();
        BigDecimal farMinimum = ff.getFarMinimum();

        if (!formatDetailCode.equals(formatDetailCode2)) {
            return false;
        }

        isMatchMap.put("isMatchFlag", true);

        boolean f1 = false;
        boolean f2 = false;
        boolean f3 = false;
        boolean f4 = false;
        boolean f5 = false;

        if (areaMaximum == null && areaMinimum == null) {
            f1 = true;
        }
        //20210902新增判断开始
        if (unitConstraAreaMaximum == null && unitConstraAreaMinimum == null) {
            f4 = true;
        } else {
            if (preUnitConstraArea != null) {
                if (unitConstraAreaMaximum == null && preUnitConstraArea.compareTo(unitConstraAreaMinimum) > 0) {
                    f4 = true;
                }
                if (unitConstraAreaMinimum == null && preUnitConstraArea.compareTo(unitConstraAreaMaximum) <= 0) {
                    f4 = true;
                }
                if (unitConstraAreaMaximum != null && unitConstraAreaMinimum != null && preUnitConstraArea.compareTo(unitConstraAreaMinimum) > 0 && preUnitConstraArea.compareTo(unitConstraAreaMaximum) <= 0) {
                    f4 = true;
                }
            }
        }
        if (farMaximum == null && farMinimum == null) {
            f5 = true;
        } else {

            if (floorAreaRatio != null) {
                if (farMaximum != null && floorAreaRatio.compareTo(farMinimum) > 0) {
                    f5 = true;
                }
                if (farMinimum != null && floorAreaRatio.compareTo(farMaximum) <= 0) {
                    f5 = true;
                }
                if (farMaximum != null && farMinimum != null && floorAreaRatio.compareTo(farMinimum) > 0 && floorAreaRatio.compareTo(farMaximum) <= 0) {
                    f5 = true;
                }
            }
        }
        //20210902新增判断结束


        if (apa != null) {
            if (areaMaximum != null) {
                if (areaMinimum != null && apa.compareTo(areaMaximum) <= 0 && apa.compareTo(areaMinimum) > 0) {
                    f1 = true;
                }
                if (areaMinimum == null && apa.compareTo(areaMaximum) <= 0) {
                    f1 = true;
                }

            } else if (areaMaximum == null && areaMinimum != null && apa.compareTo(areaMinimum) > 0) {
                f1 = true;
            }

        }
        // unitPriceMaximum unitPriceMinimum price
        if (unitPriceMaximum == null && unitPriceMinimum == null) {
            f2 = true;
        } else if (unitPriceMaximum != null && unitPriceMinimum != null) {
            if (price != null && (price.compareTo(unitPriceMaximum) <= 0 && price.compareTo(unitPriceMinimum) > 0)) {

                f2 = true;

            }

        } else if (unitPriceMaximum != null && unitPriceMinimum == null) {
            if (price != null && price.compareTo(unitPriceMaximum) <= 0) {

                f2 = true;

            }
        } else if (unitPriceMaximum == null && unitPriceMinimum != null && price != null && price.compareTo(unitPriceMinimum) > 0) {
            f2 = true;
        }

        if (totalPriceMaximum == null && totalPriceMinimum == null) {
            f3 = true;
        } else if (income != null) {
            if (totalPriceMaximum != null && totalPriceMinimum != null) {

                if (income.compareTo(totalPriceMaximum) <= 0 && income.compareTo(totalPriceMinimum) > 0) {
                    f3 = true;
                }


            } else if (totalPriceMaximum != null && totalPriceMinimum == null) {

                if (income.compareTo(totalPriceMaximum) <= 0) {
                    f3 = true;
                }

            } else if (totalPriceMaximum == null && totalPriceMinimum != null && income.compareTo(totalPriceMinimum) > 0) {


                f3 = true;


            }


        }
        return (f1 && f2 && f3 && f4 && f5);

    }


    /*** 执行getReportList操作
 * @param baseHouse 参数
 * @param bprorgs 参数
 * @return 返回ArrayList<BaseProjectReportLDTO>类型的列表
 * @throws Exception 当发生相关错误时抛出
 */
    public ArrayList<BaseProjectReportLDTO> getReportList(BaseHouseDTO baseHouse, List<BaseHouseDTO> bprorgs)
            throws Exception {

        String bldCode = baseHouse.getBaseBuildingCode();
        String baseStgaeCode = baseHouse.getBaseStageCode();
        String baseProjectCode = baseHouse.getBaseProjectcode();

        ArrayList<BaseProjectReportLDTO> select = new ArrayList<>();

        ArrayList<BaseProjectReportLDTO> select1 = new ArrayList<>();

        ArrayList<BaseProjectReportLDTO> select2 = new ArrayList<>();

        for (IEntity ie : bprorgs) {
            BaseProjectReportLDTO bpjr = new BaseProjectReportLDTO();
            ie.copyTo(bpjr);
            String projectCode = bpjr.getBaseProjectCode();
            if (StringUtils.isNotEmpty(projectCode) && projectCode.equals(baseProjectCode)) {
                select.add(bpjr);
            }
        }

        if (select.size() > 0) {
            if (select.size() == 1) {
                BaseProjectReportLDTO baseProjectReportL = select.get(0);
                String baseStageCode = baseProjectReportL.getBaseStageCode();
                if (StringUtils.isEmpty(baseStageCode)) {
                    return select;
                }
            }
            if (!select.isEmpty()) {

                for (BaseProjectReportLDTO bpjr : select) {

                    if (StringUtils.isNotEmpty(bpjr.getBaseStageCode())
                            && baseStgaeCode.equals(bpjr.getBaseStageCode())) {
                        select1.add(bpjr);
                    }

                }

                if (select1.size() == 1) {
                    BaseProjectReportLDTO baseProjectReportL = select1.get(0);
                    String bldCode2 = baseProjectReportL.getBldCode();

                    if (StringUtils.isEmpty(bldCode2)) {
                        return select1;
                    }

                }

                if (!select1.isEmpty()) {

                    for (BaseProjectReportLDTO bpjr : select1) {

                        if (StringUtils.isNotEmpty(bpjr.getBldCode()) && bldCode.equals(bpjr.getBldCode())) {
                            select2.add(bpjr);
                        }

                    }
                    return select2;
                }
            }

        }

        return select;

    }

    /*** 执行setBillingDate操作
 * @param baseHouse 参数
 * @param getbilingDate 日期时间
 */
    public void setBillingDate(BaseHouseDTO baseHouse, Map<String, Object> getbilingDate) {
        Object object = getbilingDate.get(baseHouse.getBaseHouseId());
        if (object == null) {
            baseHouse.setBillingDate(null);
        } else {
            baseHouse.setBillingDate((Timestamp) object);
        }
    }

    /*** 执行setCarriedPeriodAndDeliveryPeriod操作
 * @param baseHouse 参数
 * @param ruleTypeBaseFilingRuleSetMap 映射数据
 * @param bo 参数
 */
    public void setCarriedPeriodAndDeliveryPeriod(BaseHouseDTO baseHouse, Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap, BaseOrgDTO bo) {

        setCarriedPeriod(baseHouse, ruleTypeBaseFilingRuleSetMap, bo);
        setDeliveryPeriod(baseHouse, ruleTypeBaseFilingRuleSetMap, bo);


    }

    //设置carriedPeriod
    private void setCarriedPeriod(BaseHouseDTO baseHouse, Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap, BaseOrgDTO bo) {

        //先通过纳税主体找对应配置
        String key = bo.getTax_payer_id() + "-" + StaticDict.RuleType.TAXPERIODRULES.getValue() + "-" + StaticDict.TaxTypeSetting.VAT.getValue();
        BaseFilingRuleSetDTO baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        //通过板块找
        if (baseFilingRuleSet == null) {
            key = bo.getPlate() + "-" + StaticDict.RuleType.TAXPERIODRULES.getValue() + "-" + StaticDict.TaxTypeSetting.VAT.getValue();
            baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        }
        //找全局
        if (baseFilingRuleSet == null) {
            key = StaticDict.RuleType.TAXPERIODRULES.getValue() + "-" + StaticDict.TaxTypeSetting.VAT.getValue();
            baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        }
        //没找到就不处理了
        if (baseFilingRuleSet == null) {
            baseHouse.setCarriedPeriod(null);
            baseHouse.setVatCarriedDate(null);
            return;
        }

        String carriedPeriodRules = baseFilingRuleSet.getTaxPeriodRules();
        ArrayList<Timestamp> arrayList = new ArrayList<>();
        //CarriedPeriodRules可能配置单个也有可能多个，单个直接去对应日期，多个放到集合排序取第一个
        for (String carriedPeriodRule : carriedPeriodRules.split(",")) {
            if (StaticDict.CarriedPeriodRules.BILLINGDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getBillingDate());
            }
            if (StaticDict.CarriedPeriodRules.DELIVERYDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getDeliveryDate());
            }
            if (StaticDict.CarriedPeriodRules.INCOMECARRIEDDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getIncomeCarriedDate());
            }
            if (StaticDict.CarriedPeriodRules.ACTDELIVERYDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getActDeliveryDate());
            }
            if (StaticDict.CarriedPeriodRules.RECORDDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getRecordDate());
            }


        }
        arrayList.removeAll(Collections.singleton(null));
        Collections.sort(arrayList);
        if (!arrayList.isEmpty()) {
            baseHouse.setCarriedPeriod(DateFormatUtils.format(arrayList.get(0), "yyyy-MM"));
            baseHouse.setVatCarriedDate(arrayList.get(0));
        } else {
            baseHouse.setCarriedPeriod(null);
            baseHouse.setVatCarriedDate(null);

        }

    }

    /*** 执行getbilingDate操作
 * @param orgid 唯一标识符字符串
 * @return 返回Map<String,Object>类型的映射
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public Map<String, Object> getbilingDate(String orgid) throws Throwable {
        String seletcSql = "select BILLING_DATE,BASE_HOUSEID from t_TMS_VAT_DR_LEG_HOUSE where TAX_RATE IS NOT NULL and TAX_RATE!=0 and org_id_data=? and BILLING_DATE is not null and BASE_HOUSEID is not null order by BILLING_DATE";
        List<Object> sqlParamList = new ArrayList<>();
        sqlParamList.add(orgid);
        List<BaseHouseDTO> selectRaw = this.executeSelectSQL(seletcSql, sqlParamList);
        Map<String, Object> hashMap = new HashMap<>(32);
        for (IEntity ie : selectRaw) {
            String baseHouceid = (String) ie.get("BASE_HOUSEID");
            Object billingDate = ie.get("BILLING_DATE");
            if (hashMap.containsKey(baseHouceid)) {
                continue;
            }
            hashMap.put(baseHouceid, billingDate);
        }
        return hashMap;
    }


    /*** 设置HourseType的值
 * @param baseHouse 参数
 */
    public void setHourseType(BaseHouseDTO baseHouse) {
        Timestamp signDate = baseHouse.getSignDate();
        Timestamp recordDate = baseHouse.getRecordDate();
        if (signDate == null && recordDate == null) {
            baseHouse.setHouseType(StaticDict.HouseType.FUTUREHOUSE.getValue());
        } else if (signDate == null && recordDate != null) {
            baseHouse.setHouseType(StaticDict.HouseType.COMPLETEHOUSE.getValue());
        } else if (signDate != null && recordDate == null) {
            baseHouse.setHouseType(StaticDict.HouseType.FUTUREHOUSE.getValue());
        } else {
            if (signDate.after(recordDate)) {
                baseHouse.setHouseType(StaticDict.HouseType.COMPLETEHOUSE.getValue());
            } else if (recordDate.after(signDate)) {
                baseHouse.setHouseType(StaticDict.HouseType.FUTUREHOUSE.getValue());
            } else {
                baseHouse.setHouseType(StaticDict.HouseType.COMPLETEHOUSE.getValue());
            }
        }
    }


    /*** 执行setUpOrDown操作
 * @param baseHouse 参数
 * @param formatDetailCodeMap 映射数据
 * @throws Exception 当发生相关错误时抛出
 */
    public void setUpOrDown(BaseHouseDTO baseHouse, Map<String, FormatDetailDTO> formatDetailCodeMap) throws Exception {
        String formatDetailCode = baseHouse.getFormatDetailCode();
        FormatDetailDTO formatDetail = formatDetailCodeMap.get(formatDetailCode);
        if (formatDetail == null) {
            baseHouse.setUpOrDown(null);
        } else {
            baseHouse.setUpOrDown(formatDetail.getUpOrDown());
        }

    }


    /*** 执行setAttributeAndVatTaxMethod操作
 * @param baseHouse 参数
 * @param ruleTypeBaseFilingRuleSetMap 映射数据
 * @param bo 参数
 */
    public void setAttributeAndVatTaxMethod(BaseHouseDTO baseHouse, Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap, BaseOrgDTO bo) {
        //先通过纳税主体找对应配置

        String key = bo.getTax_payer_id() + "-" + StaticDict.RuleType.TAXAMOUNTMETHOD.getValue() + "-" + StaticDict.TaxTypeSetting.VAT.getValue();
        BaseFilingRuleSetDTO baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        Timestamp billingDate = baseHouse.getBillingDate();
        String carriedPeriod = baseHouse.getCarriedPeriod();
        if (billingDate != null) {
            String formatTime = DateFormatUtils.format(billingDate, "yyyy-MM");
            if (formatTime.equals(carriedPeriod)) {
                baseHouse.setAttribute1(StaticDict.VatTaxMethod.BILING.getValue());
                baseHouse.setVatTaxMethod(StaticDict.VatTaxMethod.BILING.getValue());
                return;
            }
        }


        //通过板块找
        if (baseFilingRuleSet == null) {
            key = bo.getPlate() + "-" + StaticDict.RuleType.TAXAMOUNTMETHOD.getValue() + "-" + StaticDict.TaxTypeSetting.VAT.getValue();
            baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        }
        //找全局
        if (baseFilingRuleSet == null) {
            key = StaticDict.RuleType.TAXAMOUNTMETHOD.getValue() + "-" + StaticDict.TaxTypeSetting.VAT.getValue();
            baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        }
        //没找到就不处理了
        if (baseFilingRuleSet == null) {
            baseHouse.setAttribute1(null);
            baseHouse.setVatTaxMethod(null);

        } else {
            String attribute1 = baseHouse.getAttribute1();
            String vatTaxMethod = baseHouse.getVatTaxMethod();
            //判断【默认增值税清算计税金额口径（BASE_HOUSE：ATTRIBUTE1）】与【增值税清算计税金额口径（BASE_HOUSE：VAT_TAX_METHOD）】是否相同，
            //若相同，则使用【参数规则设置表（BASE_FILING_RULE_SET）】中最新的配置更新这两列；
            //若不同，则使用【参数规则设置表（BASE_FILING_RULE_SET）】中最新的配置更新【默认增值税清算计税金额口径（BASE_HOUSE：ATTRIBUTE1）】，
            //但不更新【增值税清算计税金额口径（BASE_HOUSE：VAT_TAX_METHOD）】。
            //相同情况
            if (attribute1 == null && vatTaxMethod == null) {
                baseHouse.setAttribute1(baseFilingRuleSet.getTaxAmountMethod());
                baseHouse.setVatTaxMethod(baseFilingRuleSet.getTaxAmountMethod());
            }
            if (attribute1 != null && vatTaxMethod != null && attribute1.equals(vatTaxMethod)) {
                baseHouse.setAttribute1(baseFilingRuleSet.getTaxAmountMethod());
                baseHouse.setVatTaxMethod(baseFilingRuleSet.getTaxAmountMethod());
            }
            //不同
            if (attribute1 != null && !attribute1.equals(vatTaxMethod)) {
                baseHouse.setAttribute1(baseFilingRuleSet.getTaxAmountMethod());

            }
            if (vatTaxMethod != null && !vatTaxMethod.equals(attribute1)) {
                baseHouse.setAttribute1(baseFilingRuleSet.getTaxAmountMethod());

            }


        }
    }

    /*** 执行setrecordDate操作
 * @param getbaseBuildingMap 映射数据
 * @param detail 详细信息
 */
    public void setrecordDate(HashMap<String, Timestamp> getbaseBuildingMap, BaseHouseDTO detail) {
        String orgCode4Data = detail.getOrgCode4Data();
        String baseStgaeCode = detail.getBaseStageCode();
        String bldCode = detail.getRoomCode();
        String key = orgCode4Data + "-" + baseStgaeCode + "-" + bldCode;
        Timestamp timestamp = getbaseBuildingMap.get(key);
        if (timestamp != null) {
            detail.setRecordDate(timestamp);
        }


    }


    private void setDeliveryPeriod(BaseHouseDTO baseHouse, Map<String, BaseFilingRuleSetDTO> ruleTypeBaseFilingRuleSetMap,
                                   BaseOrgDTO bo) {


        //先通过纳税主体找对应配置
        String key = bo.getTax_payer_id() + "-" + StaticDict.RuleType.TAXPERIODRULES.getValue() + "-" + StaticDict.TaxTypeSetting.PREEIT.getValue();
        BaseFilingRuleSetDTO baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        //通过板块找
        if (baseFilingRuleSet == null) {
            key = bo.getPlate() + "-" + StaticDict.RuleType.TAXPERIODRULES.getValue() + "-" + StaticDict.TaxTypeSetting.PREEIT.getValue();
            baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        }
        //找全局
        if (baseFilingRuleSet == null) {
            key = StaticDict.RuleType.TAXPERIODRULES.getValue() + "-" + StaticDict.TaxTypeSetting.PREEIT.getValue();
            baseFilingRuleSet = ruleTypeBaseFilingRuleSetMap.get(key);
        }
        //没找到就不处理了
        if (baseFilingRuleSet == null) {
            baseHouse.setDeliveryPeriod(null);
            baseHouse.setEitDeliveryDate(null);
            return;
        }
        String deliveryPeriodRules = baseFilingRuleSet.getTaxPeriodRules();
        ArrayList<Timestamp> arrayList = new ArrayList<>();
        //deliveryPeriodRules可能配置单个也有可能多个，单个直接去对应日期，多个放到集合排序取第一个
        for (String carriedPeriodRule : deliveryPeriodRules.split(",")) {

            if (StaticDict.CarriedPeriodRules.BILLINGDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getBillingDate());
            }
            if (StaticDict.CarriedPeriodRules.DELIVERYDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getDeliveryDate());
            }
            if (StaticDict.CarriedPeriodRules.INCOMECARRIEDDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getIncomeCarriedDate());
            }
            if (StaticDict.CarriedPeriodRules.ACTDELIVERYDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getActDeliveryDate());
            }
            if (StaticDict.CarriedPeriodRules.RECORDDATE.getValue().equals(carriedPeriodRule)) {
                arrayList.add(baseHouse.getRecordDate());
            }
        }
        arrayList.removeAll(Collections.singleton(null));
        Collections.sort(arrayList);
        if (!arrayList.isEmpty()) {
            baseHouse.setDeliveryPeriod(DateUtil.formatTime(arrayList.get(0), "yyyy-MM"));
            baseHouse.setEitDeliveryDate(arrayList.get(0));
        } else {
            baseHouse.setDeliveryPeriod(null);
            baseHouse.setEitDeliveryDate(null);
        }


    }

    /*** 执行onBatchImport操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onBatchImport(BaseHouseDTO dto) throws Throwable {
            JSONArray filedata = (JSONArray) JSONArray.parse((String)dto.get("filedata"));
            JSONObject jsonObject = filedata.getJSONObject(0);
            String fileId = EntityUtils.objectTurnStr(jsonObject.get("id"));
            String filename = EntityUtils.objectTurnStr(jsonObject.get("name"));
            String filepath = this.fileRoot + "ibizutil" + File.separator + fileId + File.separator + filename;
            filepath = filepath.replaceAll("\\\\", "/");
            try(FileInputStream fis = new FileInputStream(filepath)){

            List<Map<String, Object>> importDataList = new ArrayList<>();
            try(Workbook wb = WorkbookFactory.create(fis)) {
                FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
                Sheet sheet = wb.getSheetAt(0);
                if (sheet.getPhysicalNumberOfRows() == 0) {
                    throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "未定义导入标识");
                }

            Map<Integer, String> captionMap = new HashMap<>();
            Row captionRow = sheet.getRow(0);
            for (int i = 0; i< captionRow.getPhysicalNumberOfCells(); i++) {
                captionMap.put(i, captionRow.getCell(i).getStringCellValue());
            }
            for (int i = 1; i < sheet.getPhysicalNumberOfRows(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                Map<String, Object> data = new HashMap<>();
                for (int j = 0; j<captionMap.size(); j++) {
//                    data.put(captionMap.get(j), evaluator);
                    data.put(captionMap.get(j), getCellValue(row.getCell(j), evaluator));
                }
                importDataList.add(data);
                }
            }
            IDEDataImportRuntime ideDataImportRuntime = this.getDataEntityRuntime().getDEDataImportRuntime("BatchImport");
            ideDataImportRuntime.importData(dto, importDataList, true);

        }catch (Throwable e) {
            throw new DataEntityRuntimeException(null, String.format("导入失败:%s", e.getMessage()));
        }
    }
}