package com.deloitte.tms.base.core.extensions.rule.market;

import java.util.Date;
import java.util.Map;

/**
 * Created by jasonbwang on 21/02/2017.
 */
public interface DimensionCombinationMatch {
    /**
     * 维度索引和维度值映射
     *
     * @return
     */
    public Map<Integer, String> getDimensionMap();

    /**
     * 匹配组合代码
     *
     * @return
     */
    public String getMatchCode();
    /**
     * 匹配组合名称
     *
     * @return
     */
    public String getMatchName();
    /**
     * 匹配结果代码
     *
     * @return
     */
    public String getResultCode();
    /**
     * 匹配结果名称
     *
     * @return
     */
    public String getResultCode2();
    /**
     * 匹配结果名称
     *
     * @return
     */
    public String getResultCode3();
    /**
     * 匹配结果名称
     *
     * @return
     */
    public String getResultCode4();
    /**
     * 匹配校验目标代码
     *
     * @return
     */
    public String getValidationCode();
    /**
     * 匹配校验目标名称
     *
     * @return
     */
    public String getValidationName();

    /**
     * 优先级
     *
     * @return
     */
    public String getPriority();

    /**
     * 优先级
     *
     *
     */
    public void setPriority(String priority);

    /*** 获取StartDate的值
 * @return 返回Date类型的对象
 */
    public Date getStartDate();

    /*** 获取EndDate的值
 * @return 返回Date类型的对象
 */
    public Date getEndDate();
}
