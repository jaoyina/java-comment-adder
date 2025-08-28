package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.base.dto.BaseOrgHisDTO;
import com.deloitte.tms.base.core.base.service.IBaseOrgHisService;
import com.deloitte.tms.base.core.base.service.impl.BaseOrgHisServiceImpl;
import com.deloitte.tms.base.srv.util.BeanUtil;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.enums.WhereExpressionTypeEnums;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.repository.mybatis.WhereExpression;
import com.deloitte.tms.core.util.database.DatabaseUtil;
import com.deloitte.tms.core.util.date.DateUtil;
import com.deloitte.tms.core.util.date.DateUtils;
import com.deloitte.tms.core.util.generic.CollectionUtil;
import com.deloitte.tms.core.util.string.IdGenerator;
import com.deloitte.tms.core.util.thread.LockUtil;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.IEntity;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.codelist.ICodeListRuntime;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Priority(100)
@Service
@Slf4j
public class BaseOrgHisServiceImplEx extends BaseOrgHisServiceImpl {

    @Autowired
    BaseOrgServiceImplEx baseOrgService;

    @Autowired
    BaseOrgHisServiceImplEx baseOrgHisService;

    @Autowired
    BaseOrgServiceImplEx baseOrgServiceImplEx;

    protected static Map<String, List<BaseOrgHisDTO> > parentIdMap = new HashMap<>();

    protected static Map<String, BaseOrgHisDTO> orgIdMap = new HashMap<>();

    List<BaseOrgHisDTO> orgHisDTOList = new ArrayList<>();

    @Override
    protected void onOrgHisSync(BaseOrgHisDTO dto)  {
        log.info("数据备份按钮前========》");
        try {
            //baseOrgService.onUpdateOrgLevel(new BaseOrgDTO());
            log.info("Starting save org snapshot ######################");
            copyOrgs();
        } catch (Throwable e) {
            throw new BusinessException("数据备份失败：" + e.getMessage());
        }

    }

    /*** 保存或存储数据
 */
    @Scheduled(cron = "${OrgSnapShotCron:0 18 23 28-31 * ?}")
    /**
     * 此方法给默认自动每月底备份组织快照。
     */
    public void saveOrgSnapShotCron() {
        final Calendar c = Calendar.getInstance();
        // 判断是否月底最后一天
        if (c.get(Calendar.DATE) == c.getActualMaximum(Calendar.DATE)) {
            String lockKey = "saveOrgSnapShotCron";
            boolean lock = LockUtil.lockGlobal(lockKey, 60 * 60, false);
            if(!lock) {
            	log.info("组织备份没有获取到全局锁");
            	return;
            }
            log.info("Starting save org snapshot at the last day of month ######################");
            try {
                copyOrgs();
            } catch (Throwable e) {
                throw new BusinessException("月底自动数据备份失败：" + e.getMessage());
            }finally {
            	LockUtil.unlockGlobal(lockKey);
            }
        }
    }

    private void copyOrgs() throws Throwable {
        final Calendar c = Calendar.getInstance();
        String dbType = DatabaseUtil.getCoreDatabaseType().toString();

        Timestamp levelstartdate = getLevelDate("FIRST");
        Timestamp thisDate = getLevelDate("THIS");
        Timestamp levelenddate = getLevelDate("LAST");

        WhereExpression periodWhere = new WhereExpression(IBaseOrgHisService.FIELD_PERIOD, WhereExpressionTypeEnums.EQ, thisDate.toString().substring(0,7));
        baseOrgHisService.rawRemoveWhere(periodWhere);

        // 分批查询历史组织数据
        int pageSize = 1000; // 每页大小
        int offset = 0;
        boolean hasMore = true;
        Map<Object, Object> levelStartMap = new HashMap<>();
        Map<String, String> levelCodeMap = new HashMap<>();

        while (hasMore) {
            String sql = "select BASEORGID,LEVEL_START_DATE,LEVEL_END_DATE, CREATEDATE, UPDATEDATE from t_baseorg_his where CREATEDATE is not null order by UPDATEDATE ";

            // 根据数据库类型添加分页语句
            if("mysql".equalsIgnoreCase(dbType)) {
                sql += "LIMIT " + pageSize + " OFFSET " + offset;
            } else if("postgresql".equalsIgnoreCase(dbType)) {
                sql += "LIMIT " + pageSize + " OFFSET " + offset;
            } else if("oracle".equalsIgnoreCase(dbType)) {
                sql = "SELECT * FROM (SELECT a.*, ROWNUM rn FROM (" + sql + ") a WHERE ROWNUM <= " + (offset + pageSize) +
                        ") WHERE rn > " + offset;
            } else if("sqlserver".equalsIgnoreCase(dbType)) {
                sql = "SELECT * FROM (SELECT *, ROW_NUMBER() OVER (ORDER BY UPDATEDATE) as row_num FROM (" + sql +
                        ") a ) b WHERE row_num BETWEEN " + (offset + 1) + " AND " + (offset + pageSize);
            }

            List<BaseOrgHisDTO> etList = this.executeSelectSQL(sql, new ArrayList<>());
            if (etList.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }

            log.info("本月获取上个月的结束时间========》");
            for (BaseOrgHisDTO et : etList) {
                int month = DateUtils.getMonth((Date) et.get("LEVEL_END_DATE"));
                levelStartMap.put(et.get("BASEORGID"), DateUtil.getFirstDayOfMonth(DateUtil.addDay((Date) et.get("LEVEL_END_DATE"), 4)));
                //if((c.get(Calendar.MONTH) + 1) == month) {
                //levelStartMap.put(et.get("BASEORGID"),et.getLevelEndDate());
                // }
            }
        }

        String sqlStr = "select o.BASEORGID,o.ORG_CODE,o.BASEORGNAME,o.IS_ENABLE,o.START_DATE,o.DEACTIVATE_DATE,o.SHORT_NAME,o.TAX_PAYER_NAME,o.PARENT_REGION_ORG,o.LEVELCODE,"
                + "o.PARENT_ID as PARENT_ORGID,o.PARENT_CODE,o.PARENT_NAME,o.ATTRIBUTE1,o.ATTRIBUTE2,o.ATTRIBUTE3,o.ATTRIBUTE4,o.ATTRIBUTE5,o.ATTRIBUTE6,o.ATTRIBUTE7,o.ATTRIBUTE8,"
                + "o.ATTRIBUTE9,o.ATTRIBUTE10, t.TAX_PAYER_CODE,t.REGISTRATION_CONTACT_PROVINCE as PROVINCE,t.REGISTRATION_CONTACT_CITY as CITY,t.REGISTRATION_CONTACT_AREA as DISTRICT,"
                + "t.ATTRIBUTE1 as TAX_PAYER_ATTRIBUTE1,t.ATTRIBUTE2 as TAX_PAYER_ATTRIBUTE2,t.ATTRIBUTE3 as TAX_PAYER_ATTRIBUTE3,t.ATTRIBUTE4 as TAX_PAYER_ATTRIBUTE4,"
                + "t.ATTRIBUTE5 as TAX_PAYER_ATTRIBUTE5,t.ATTRIBUTE6 as TAX_PAYER_ATTRIBUTE6,t.ATTRIBUTE7 as TAX_PAYER_ATTRIBUTE7,t.ATTRIBUTE8 as TAX_PAYER_ATTRIBUTE8,"
                + "t.ATTRIBUTE9 as TAX_PAYER_ATTRIBUTE9,t.ATTRIBUTE10 as TAX_PAYER_ATTRIBUTE10,t.ATTRIBUTE_DATE1 as TAX_PAYER_ATTRIBUTE_DATE1,t.ATTRIBUTE_DATE2 as TAX_PAYER_ATTRIBUTE_DATE2,"
                + "t.PLATE from t_base_tax_payer t right join t_baseorg o on t.base_tax_payerid = o.tax_payer_id";

        List<BaseOrgDTO> entityList = baseOrgService.executeSelectSQL(sqlStr, new ArrayList<>());
        List<BaseOrgHisDTO> baseOrgHisList = new ArrayList<>();
        List<BaseOrgDTO> baseOrgList = baseOrgService.selectDefault(new SearchContextDTO());

        for (BaseOrgDTO baseOrg : baseOrgList) {
            levelCodeMap.put(baseOrg.getBaseorgid(), baseOrg.getLevelCode());
        }
        for (IEntity entity : entityList) {
            BaseOrgHisDTO baseOrgHis = new BaseOrgHisDTO();
            entity.copyTo(baseOrgHis);
            if (!ObjectUtils.isEmpty(entity.get("PARENT_ORGID")) && !"null".equals(entity.get("PARENT_ORGID"))) {
                String parentId = (String)entity.get("PARENT_ORGID");
                baseOrgHis.setParentLevelCode(levelCodeMap.get(parentId));
                baseOrgHis.setReLevelCode(levelCodeMap.get(parentId));
            }
            if (!ObjectUtils.isEmpty(entity.get("PLATE")) && !"null".equals(entity.get("PLATE"))) {
                ICodeListRuntime plate = this.getSystemRuntime().getCodeListRuntime("ThePlate");
                baseOrgHis.setPlate(plate.getText(entity.get("PLATE")));
            }
            log.debug("============>LevelStartDate:" + levelStartMap.get(entity.get("BASEORGID")));
            if (ObjectUtils.isEmpty(levelStartMap.get(entity.get("BASEORGID")))) {
                baseOrgHis.setLevelStartDate(levelstartdate);
            } else {
                baseOrgHis.setLevelStartDate(new Timestamp(((Date)levelStartMap.get(entity.get("BASEORGID"))).getTime()));
            }
            baseOrgHis.setUuid(IdGenerator.getUUID());
            baseOrgHis.setBaseOrgHisId(IdGenerator.getUUID());
            baseOrgHis.setLevelEndDate(levelenddate);
            baseOrgHis.setQueryDate(baseOrgHis.getLevelStartDate());
            baseOrgHis.setPeriod(DateUtils.getCurrentDate().substring(0, 7));
            baseOrgHisList.add(baseOrgHis);
        }
        long startInsert = System.currentTimeMillis();
        log.info(String.format("baseOrgHisList批量入库开始时间[%s],记录数[%s]条", startInsert,baseOrgHisList.size()));
        if(dbType.equals("postgresql")){
            String limit = CoreContextUtil.getContextProperty("base.postgresql.batchno", "500", "批量插入PG库的条数。");
            List<List<BaseOrgHisDTO>> groupList = CollectionUtil.splitList(baseOrgHisList, Integer.parseInt(limit));
            for (List<BaseOrgHisDTO> subList : groupList) {
                this.rawCreate(subList, false);
            }
        }else {
            this.rawCreate(baseOrgHisList, false);
        }
        long endInsert = System.currentTimeMillis();
        log.info(String.format("baseOrgHisList批量入库结束时间[%s],总耗时[%s]ms",endInsert,endInsert-startInsert));
    }

    private static Timestamp getLevelDate(String key){
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        String day = null;
        String keys = "THIS,FIRST,LAST";
        if("THIS".equals(key)){
            day = DateUtil.getComplexDateString(cal.getTime());
        }
        if ("FIRST".equals(key)) {
            day = DateUtil.getComplexDateString(DateUtil.getFirstDayOfMonth(cal.getTime()));
        }
        if ("LAST".equals(key)) {
            day = DateUtil.getComplexDateString(DateUtil.getLastDayOfMonth(cal.getTime()));
        }
        if(!keys.contains(key)){//根据指定月份获取下个月的第一天
            cal.set(Calendar.MONTH, Integer.parseInt(key));
            day = DateUtil.getComplexDateString(DateUtil.getFirstDayOfMonth(cal.getTime()));
        }
        return Timestamp.valueOf(day);
    }

    @Override
    protected void onRenewData(BaseOrgHisDTO dto) {
        String start_date = dto.getAttribute11().toString();
        String end_date = dto.getAttribute12().toString();
        String sql = "select * from T_BASEORG_HIS where BASEORGID = ? and PERIOD between ? and ?";
        List<Object> paramList = new ArrayList<>();
//        paramList.add(dto.getBaseOrgHisId());
        paramList.add(dto.getBaseOrgId());
        paramList.add(start_date);
        paramList.add(end_date);
        List<BaseOrgHisDTO> selectBaseOrgHisList = this.executeSelectSQL(sql, paramList);
        for (BaseOrgHisDTO bod : selectBaseOrgHisList){
            bod.setShortName(dto.getShortName());
            bod.setStartDate(dto.getStartDate());
            bod.setDeactivateDate(dto.getDeactivateDate());
            bod.setIsEnable(dto.getIsEnable());
            bod.setParentCode(dto.getParentCode());
            bod.setParentOrgId(dto.getParentOrgId());
            bod.setParentName(dto.getParentName());
            bod.setTaxPayeName(dto.getTaxPayeName());
            bod.setTaxPayerCode(dto.getTaxPayerCode());
            bod.setPlate(dto.getPlate());
            bod.setDistrict(dto.getDistrict());
            bod.setCity(dto.getCity());
            bod.setProvince(dto.getProvince());
            bod.setRegionCode(dto.getRegionCode());
            bod.setAttribute11(dto.getAttribute11());
            bod.setAttribute12(dto.getAttribute12());
        }
        if(!selectBaseOrgHisList.isEmpty()) {
            this.rawUpdate(selectBaseOrgHisList, false);
        }
    }

    @Override
    protected void onRefreshLevelCode(BaseOrgHisDTO dto) {
        String start_date = dto.getAttribute11().toString().substring(0,7);
        String end_date = dto.getAttribute12().toString().substring(0,7);
        String sql = "select * from T_BASEORG_HIS where PERIOD between ? and ?";
        List<Object> paramList = new ArrayList<>();
        paramList.add(start_date);
        paramList.add(end_date);
        List<BaseOrgHisDTO> selectBaseOrgHisList = this.executeSelectSQL(sql, paramList);
        Map<String, List<BaseOrgHisDTO>> orgHisMap = new HashMap<>();
        for (BaseOrgHisDTO bod : selectBaseOrgHisList){
            if(orgHisMap.containsKey(bod.getPeriod())){
                orgHisMap.get(bod.getPeriod()).add(bod);
            }else{
                ArrayList<BaseOrgHisDTO> orgHisList = new ArrayList<>();
                orgHisList.add(bod);
                orgHisMap.put(bod.getPeriod(), orgHisList);
            }
        }
        for (Map.Entry<String, List<BaseOrgHisDTO>> entry : orgHisMap.entrySet()) {
            List<BaseOrgHisDTO> orgHisList = entry.getValue();
            onUpdateOrgHisLevelInternal(orgHisList);
        }
    }

    protected void onUpdateOrgHisLevelInternal(List<BaseOrgHisDTO> list) {
        log.info("刷新组织层级开始---------------");
        parentIdMap.clear();
        orgIdMap.clear();
        orgHisDTOList = new ArrayList<>();

        for(BaseOrgHisDTO iEntity : list){
            String orgId = (String)iEntity.get(IBaseOrgHisService.FIELD_BASEORGID);
            String parentId = (String)iEntity.get(IBaseOrgHisService.FIELD_PARENT_ORGID);
            List<BaseOrgHisDTO> dtoList = parentIdMap.get(parentId);
            if(dtoList == null || dtoList.isEmpty()){
                dtoList = new ArrayList<>();
                parentIdMap.put(parentId, dtoList);
            }
            dtoList.add(iEntity);
            orgIdMap.put(orgId, iEntity);
        }

        updateLevelCode(null);
        int count = 0;
        log.info("需要修改的组织数量：-----------------" + orgHisDTOList.size());
        if (!orgHisDTOList.isEmpty()) {
            this.rawUpdate(orgHisDTOList, false);
        }
    }

    /*** 更新相关数据
 * @param parentId 唯一标识符字符串
 */
    public void updateLevelCode(String parentId) {
        List<BaseOrgHisDTO> lBaseOrg = parentIdMap.get(parentId);
        BaseOrgHisDTO parentOrg = orgIdMap.get(parentId);
        if (lBaseOrg != null && !lBaseOrg.isEmpty()) {
            for (int i = 0; i < lBaseOrg.size(); i++) {
                BaseOrgHisDTO et = lBaseOrg.get(i);
                String levelCode = "";
                if (parentOrg != null) {
                    levelCode = (String)parentOrg.get(IBaseOrgHisService.FIELD_LEVELCODE);
                }
                levelCode = levelCode + baseOrgServiceImplEx.getLevel(i + 1);
                if (!levelCode.equals(et.get(IBaseOrgHisService.FIELD_LEVELCODE))) {
                    et.set(IBaseOrgHisService.FIELD_LEVELCODE, levelCode);
                    orgHisDTOList.add(et);
                }
                updateLevelCode((String) et.get(IBaseOrgHisService.FIELD_BASEORGID));
            }
        }
    }

    @Override
    protected void onOrgCp(BaseOrgHisDTO dto) throws Throwable {
        String orgCode = dto.getOrgCode();
        String start_date = dto.getAttribute11().toString();
        String end_date = dto.getAttribute12().toString();
        Timestamp levelstartdate = getLevelDate("FIRST");
        Timestamp levelenddate = getLevelDate("LAST");
        List<String> periods = getMonthBetween(start_date, end_date);
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(BaseOrgHisServiceImplEx.FIELD_ORG_CODE, orgCode);
        List<BaseOrgHisDTO> baseOrgHisDtoList = this.selectDefault(searchContextDTO);
        Map<String, BaseOrgHisDTO> baseOrgHisMap = new HashMap<>();
        for(BaseOrgHisDTO baseOrgHisDto : baseOrgHisDtoList){
            baseOrgHisMap.put(baseOrgHisDto.getOrgCode() + "#" + baseOrgHisDto.getPeriod(), baseOrgHisDto);
        }
        StringBuilder existStr = new StringBuilder();
        StringBuilder nonexistStr = new StringBuilder();
        List<BaseOrgHisDTO> copyOrgHisDTOList = new ArrayList<>();
        for (String period : periods) {
            searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(BaseOrgHisServiceImplEx.FIELD_PERIOD, period);
            searchContextDTO.eq(BaseOrgHisServiceImplEx.FIELD_PARENT_ORGID, dto.getParentOrgId());
            List<BaseOrgHisDTO> pbaseOrgHisDtoList = this.selectDefault(searchContextDTO);
            if(pbaseOrgHisDtoList.isEmpty()){
                nonexistStr.append(period).append(" ");
            }
            if (!baseOrgHisMap.containsKey(orgCode+"#"+period)) {
                levelstartdate = new Timestamp(DateUtil.getFirstDayOfMonth(DateUtils.parseDate(period + "-01")).getTime());
                levelenddate = new Timestamp(getLastDayOfMonth(DateUtils.parseDate(period + "-01")).getTime());
                BaseOrgHisDTO newDto = new BaseOrgHisDTO();
                BeanUtil.copyBeans(dto, newDto);
                newDto.setUuid(IdGenerator.getUUID());
                newDto.setBaseOrgHisId(IdGenerator.getUUID());
                newDto.setPeriod(period);
                newDto.setLevelStartDate(levelstartdate);
                newDto.setLevelEndDate(levelenddate);
                newDto.setQueryDate(levelstartdate);
                copyOrgHisDTOList.add(newDto);
            }else{
                existStr.append(period).append(",");
            }
        }
        //校验上级组织是否有存在相应期间的数据。
        if(!nonexistStr.toString().isEmpty()){
            throw new BusinessException("期间 "+ nonexistStr + "未查询到组织 "+ dto.getParentName()+ ",请先在对应期间下新建组织。");
        }
        //检验是否已经有存在的相应期间的组织。
        if(!existStr.toString().isEmpty()){
            throw new BusinessException(existStr+"已存在组织" +orgCode+"请直接修改组织数据。");
        }else{
            this.rawUpdate(copyOrgHisDTOList, false);
        }
    }

    /**
     * 找出2个日期之间的期间。
     * @param minDate
     * @param maxDate
     * @return 期间List<String>
     * @throws ParseException
     */
    public static List<String> getMonthBetween(String minDate, String maxDate) throws ParseException {
        ArrayList<String> result = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

        Calendar min = Calendar.getInstance();
        Calendar max = Calendar.getInstance();

        min.setTime(sdf.parse(minDate));
        min.set(min.get(Calendar.YEAR), min.get(Calendar.MONTH), 1);

        max.setTime(sdf.parse(maxDate));
        max.set(max.get(Calendar.YEAR), max.get(Calendar.MONTH), 2);

        while (min.before(max)) {
            result.add(sdf.format(min.getTime()));
            min.add(Calendar.MONTH, 1);
        }
        return result;
    }

    @Override
    protected void onUpdtParentOrg(BaseOrgHisDTO dto) throws Throwable {
        String srfKeys = (String)dto.get("baseorghisids");
        String[] baseOrgHisIds = srfKeys.split(",");
        String start_date = dto.getAttribute11().toString().substring(0,7);
        String end_date = dto.getAttribute12().toString().substring(0,7);
        List<String> periods = getMonthBetween(start_date, end_date);
        String sql = "select * from T_BASEORG_HIS where BASEORGID = ? and PERIOD between ? and ?";
        List<Object> paramList = new ArrayList<>();
        paramList.add(dto.getParentOrgId());
        paramList.add(start_date);
        paramList.add(end_date);
        List<BaseOrgHisDTO> selectBaseOrgHisList = this.executeSelectSQL(sql, paramList);
        if (!selectBaseOrgHisList.isEmpty()){
            for(BaseOrgHisDTO baseOrgHisDTO: selectBaseOrgHisList){
                periods.remove(baseOrgHisDTO.getPeriod());
            }
        }
        if(!periods.isEmpty()){
            throw new BusinessException("期间"+ StringUtils.join(periods.toArray(), ",")+"未查询到上级组织"+dto.getParentName()+"，请先在对应期间下新建组织！");
        }
        List<BaseOrgHisDTO> updateList = new ArrayList<>();
        StringBuilder errMsg = new StringBuilder();

        for(String baseOrgHisId : baseOrgHisIds){
            BaseOrgHisDTO newDto = new BaseOrgHisDTO();
            newDto.setBaseOrgHisId(baseOrgHisId);
            this.get(newDto, true);

            List<Object> oldOrgParamList = new ArrayList<>();
            List<String> oldOrgPeriods = getMonthBetween(start_date, end_date);
            oldOrgParamList.add(newDto.getBaseOrgId());
            oldOrgParamList.add(start_date);
            oldOrgParamList.add(end_date);
            List<BaseOrgHisDTO> oldBaseOrgHisList = this.executeSelectSQL(sql, oldOrgParamList);

            if (!oldBaseOrgHisList.isEmpty()){
                for(BaseOrgHisDTO baseOrgHisDTO: oldBaseOrgHisList){
                    oldOrgPeriods.remove(baseOrgHisDTO.getPeriod());
                }
            }
            if(!oldOrgPeriods.isEmpty()){
                errMsg.append("期间").append(StringUtils.join(oldOrgPeriods.toArray(), ",")).append("未查询到组织").append(newDto.getBaseOrgName()).append("，请先在对应期间下新建组织！");
            }
            updateList.addAll(oldBaseOrgHisList);
        }
        if (errMsg.length() > 0){
            throw new BusinessException(errMsg.toString());
        }

        for(BaseOrgHisDTO updateDto : updateList){
            updateDto.setParentOrgId(dto.getParentOrgId());
            updateDto.setParentCode(dto.getParentCode());
            updateDto.setParentName(dto.getParentName());
        }

        this.rawUpdate(updateList, false);
    }

    private static Date getLastDayOfMonth(Date dt) {
        Calendar calendar = DateUtil.transDateToCalendar(dt);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
}