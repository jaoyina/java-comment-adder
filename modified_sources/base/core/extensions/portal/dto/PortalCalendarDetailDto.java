package com.deloitte.tms.base.core.extensions.portal.dto;

import java.io.Serializable;
import java.util.Date;

public class PortalCalendarDetailDto implements Serializable {
    private String baseTaxPayername;
    private String taxType;
    private Date ruleDeadline;
    private String endDay;

    /*** 获取BaseTaxPayername的值
 * @return 返回字符串结果
 */
    public String getBaseTaxPayername() {
        return baseTaxPayername;
    }

    /*** 设置BaseTaxPayername的值
 * @param baseTaxPayername 名称
 */
    public void setBaseTaxPayername(String baseTaxPayername) {
        this.baseTaxPayername = baseTaxPayername;
    }

    /*** 获取TaxType的值
 * @return 返回字符串结果
 */
    public String getTaxType() {
        return taxType;
    }

    /*** 设置TaxType的值
 * @param taxType 类型
 */
    public void setTaxType(String taxType) {
        this.taxType = taxType;
    }

    /*** 获取RuleDeadline的值
 * @return 返回Date类型的对象
 */
    public Date getRuleDeadline() {
        return ruleDeadline;
    }

    /*** 设置RuleDeadline的值
 * @param ruleDeadline 参数
 */
    public void setRuleDeadline(Date ruleDeadline) {
        this.ruleDeadline = ruleDeadline;
    }

    /*** 获取EndDay的值
 * @return 返回字符串结果
 */
    public String getEndDay() {
        return endDay;
    }

    /*** 设置EndDay的值
 * @param endDay 字符串参数
 */
    public void setEndDay(String endDay) {
        this.endDay = endDay;
    }
}
