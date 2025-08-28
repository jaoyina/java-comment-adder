package com.deloitte.tms.base.core.extensions.rule.market;


import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by jasonbwang on 21/02/2017.
 */
public class DefaultDimensionCombinationMatch implements DimensionCombinationMatch {
    Map<Integer, String> dimensionMap;
    String matchCode;
    String matchName;
    String resultCode;
    String resultCode2;
    String resultCode3;
    String resultCode4;
    String validationCode;
    String validationName;
    String priority;
    Date startDate;
    Date endDate;

    /*** 获取Priority的值
 * @return 返回字符串结果
 */
    @Override
    public String getPriority() {
        return priority;
    }

    /*** 设置Priority的值
 * @param priority 字符串参数
 */
    @Override
    public void setPriority(String priority) {
        this.priority = priority;
    }

    /*** 获取DimensionMap的值
 * @return 返回Map<Integer,String>类型的映射
 */
    @Override
    public Map<Integer, String> getDimensionMap() {
        return dimensionMap;
    }

    /*** 获取ResultCode的值
 * @return 返回字符串结果
 */
    @Override
    public String getResultCode() {
        return resultCode;
    }

    /*** 设置DimensionMap的值
 * @param dimensionMap 映射数据
 */
    public void setDimensionMap(Map<Integer, String> dimensionMap) {
        this.dimensionMap = dimensionMap;
    }

    /*** 获取MatchCode的值
 * @return 返回字符串结果
 */
    @Override
    public String getMatchCode() {
        return matchCode;
    }

    /*** 设置MatchCode的值
 * @param matchCode 代码
 */
    public void setMatchCode(String matchCode) {
        this.matchCode = matchCode;
    }

    /*** 获取MatchName的值
 * @return 返回字符串结果
 */
    @Override
    public String getMatchName() {
        return matchName;
    }

    /*** 设置MatchName的值
 * @param matchName 名称
 */
    public void setMatchName(String matchName) {
        this.matchName = matchName;
    }

    /*** 设置ResultCode的值
 * @param resultCode 结果对象
 */
    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    /*** 获取ResultCode2的值
 * @return 返回字符串结果
 */
    public String getResultCode2() {
        return resultCode2;
    }

    /*** 设置ResultCode2的值
 * @param resultCode2 结果对象
 */
    public void setResultCode2(String resultCode2) {
        this.resultCode2 = resultCode2;
    }

    /*** 获取ResultCode3的值
 * @return 返回字符串结果
 */
    public String getResultCode3() {
        return resultCode3;
    }

    /*** 设置ResultCode3的值
 * @param resultCode3 结果对象
 */
    public void setResultCode3(String resultCode3) {
        this.resultCode3 = resultCode3;
    }

    /*** 获取ResultCode4的值
 * @return 返回字符串结果
 */
    public String getResultCode4() {
        return resultCode4;
    }

    /*** 设置ResultCode4的值
 * @param resultCode4 结果对象
 */
    public void setResultCode4(String resultCode4) {
        this.resultCode4 = resultCode4;
    }

    /*** 获取ValidationCode的值
 * @return 返回字符串结果
 */
    @Override
    public String getValidationCode() {
        return validationCode;
    }

    /*** 设置ValidationCode的值
 * @param validationCode 唯一标识符字符串
 */
    public void setValidationCode(String validationCode) {
        this.validationCode = validationCode;
    }
    /*** 获取ValidationName的值
 * @return 返回字符串结果
 */
    @Override
    public String getValidationName() {
        return validationName;
    }

    /*** 设置ValidationName的值
 * @param validationName 唯一标识符字符串
 */
    public void setValidationName(String validationName) {
        this.validationName = validationName;
    }


    /*** 获取StartDate的值
 * @return 返回Date类型的对象
 */
    public Date getStartDate() {
        return startDate;
    }

    /*** 设置StartDate的值
 * @param startDate 日期时间
 */
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    /*** 获取EndDate的值
 * @return 返回Date类型的对象
 */
    public Date getEndDate() {
        return endDate;
    }

    /*** 设置EndDate的值
 * @param endDate 日期时间
 */
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

}
