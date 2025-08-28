package com.deloitte.tms.base.core.util;

import com.deloitte.tms.core.util.date.DateUtil;
import oracle.sql.TIMESTAMP;
import org.apache.commons.lang3.StringUtils;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Created by breeze on 2022/2/23.
 */
public class DataUtil {

    /*** 执行getTimestampValue操作
 * @param objValue 参数
 * @return 返回Timestamp类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    public static final Timestamp getTimestampValue(Object objValue) throws Exception {
        if(objValue == null) {
            return null;
        } else {
            Timestamp ti;
            if(objValue instanceof TIMESTAMP) {
                ti = TIMESTAMP.toTimestamp(((TIMESTAMP)objValue).toBytes());
                return ti;
            } else if(objValue instanceof Timestamp) {
                ti = (Timestamp)objValue;
                return ti;
            } else if(objValue instanceof Date) {
                Date date = (Date)objValue;
                return new Timestamp(date.getTime());
            } else {
                java.util.Date dt;
                if(objValue instanceof java.util.Date) {
                    dt = (java.util.Date)objValue;
                    return new Timestamp(dt.getTime());
                } else if(objValue instanceof String) {
                    String strValue = (String)objValue;
                    strValue = strValue.trim();
                    if(StringUtils.isEmpty(strValue)) {
                        return null;
                    } else {
                        java.util.Date date = DateHelper.parse((String)objValue);
                        return new Timestamp(date.getTime());
                    }
                } else if(objValue instanceof Long) {
                    Long lValue = (Long)objValue;
                    return new Timestamp(lValue.longValue());
                } else if(objValue instanceof Integer) {
                    int lValue = ((Integer)objValue).intValue();
                    return new Timestamp((long)lValue);
                } else if(objValue instanceof LocalDateTime) {
                    LocalDateTime lValue = (LocalDateTime)objValue;
                    return new Timestamp(DateUtil.localDateTimeToDate(lValue).getTime());
                } else {
                    dt = DateUtil.parseTimestampStringDate(objValue.toString());
                    if(dt != null) {
                        return new Timestamp(dt.getTime());
                    } else {
                        throw new Exception(String.format("无法转换时间: [%s], 类型=%s", new Object[]{objValue.toString(), objValue.getClass()}));
                    }
                }
            }
        }
    }

    /*** 执行getPreviousMonth操作
 * @param date 日期时间
 * @param monthNumber 整数参数
 * @return 返回字符串结果
 */
    public static String getPreviousMonth(String date, int monthNumber) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        YearMonth yearMonth = YearMonth.parse(date, formatter);
        YearMonth previousMonth = yearMonth.minusMonths(monthNumber);
        return previousMonth.format(formatter);
    }

    /*** 执行hasPeriodOverlap操作
 * @param start1 参数
 * @param end1 参数
 * @param start2 参数
 * @param end2 参数
 * @return 返回布尔值结果
 */
    public static boolean hasPeriodOverlap(Timestamp start1, Timestamp end1, Timestamp start2, Timestamp end2 ){
        if (start1.before(end2) && start2.before(end1)) {
            return true;
        }else{
            return false;
        }
    }
}
