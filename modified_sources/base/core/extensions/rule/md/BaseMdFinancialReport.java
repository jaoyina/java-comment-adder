package com.deloitte.tms.base.core.extensions.rule.md;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deloitte.tms.base.core.extensions.rule.core.BaseExternalMDEntity;
import com.deloitte.tms.base.core.extensions.rule.core.ModelProperty;

import javax.persistence.Entity;
import java.util.Date;

@Entity
@TableName(BaseMdFinancialReport.TABLE)


@ModelProperty(comment = "财务报表")
public class BaseMdFinancialReport extends BaseExternalMDEntity {
	public static final String TABLE = "T_BASE_FINANCIAL_REPORT";
	public static final String SEQ = TABLE;
	@TableId("BASE_FINANCIAL_REPORTID")
	@ModelProperty(comment = "财务报表标识")
	private String id;

	@TableField("ACCOUNTING_CLOSED")
	@ModelProperty(comment = "是否结账")
	private Integer accountingClosed;

	@TableField("ACCUM_AMOUNT")
	@ModelProperty(comment = "本年累计数")
	private Double accumAmount;

	@TableField("ADJ_AMOUNT")
	@ModelProperty(comment = "调整数")
	private Double adjAmount;

	@TableField("ATTRIBUTE1")
	@ModelProperty(comment = "拓展字段1")
	private String attribute1;

	@TableField("ATTRIBUTE2")
	@ModelProperty(comment = "拓展字段2")
	private String attribute2;

	@TableField("ATTRIBUTE3")
	@ModelProperty(comment = "拓展字段3")
	private String attribute3;

	@TableField("ATTRIBUTE4")
	@ModelProperty(comment = "拓展字段4")
	private String attribute4;

	@TableField("BASE_FINANCIAL_REPORTNAME")
	@ModelProperty(comment = "财务报表名称")
	private String baseFinancialReportname;

	@TableField("BASE_SET_BOOKSID")
	@ModelProperty(comment = "账套标识")
	private String baseSetBooksid;

	@TableField("BATCH_ID")
	@ModelProperty(comment = "接口状态监控标识")
	private String batchId;

	@TableField("BATCH_NO")
	@ModelProperty(comment = "批次号")
	private String batchNo;

	@TableField("BEGIN_AMOUNT")
	@ModelProperty(comment = "期初数")
	private Double beginAmount;

	@TableField("BOOKCODE")
	@ModelProperty(comment = "账簿")
	private String bookcode;

	@TableField("CUR_AMOUNT")
	@ModelProperty(comment = "本期金额")
	private Double curAmount;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("END_AMOUNT")
	@ModelProperty(comment = "期末数")
	private Double endAmount;

	@TableField("IS_COMBINED")
	@ModelProperty(comment = "是否合并")
	private Integer isCombined;

	@TableField("IS_LOCKED")
	@ModelProperty(comment = "是否锁定")
	private Integer isLocked;

	@TableField("LAST_AMOUNT")
	@ModelProperty(comment = "上期金额")
	private Double lastAmount;

	@TableField("LINENUM")
	@ModelProperty(comment = "行号")
	private String linenum;

	@TableField("PERIOD_DESC")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("PERIOD_TYPE")
	@ModelProperty(comment = "期间类型")
	private String periodType;

	@TableField("REPORT_PRO")
	@ModelProperty(comment = "报表项目")
	private String reportPro;

	@TableField("REPORT_TYPE")
	@ModelProperty(comment = "报表类别")
	private String reportType;

	@TableField("RULE_PERIOD")
	@ModelProperty(comment = "申报期间管理标识")
	private String rulePeriod;

	@TableField("SETBOOKCODE")
	@ModelProperty(comment = "账套编码")
	private String setbookcode;

	@TableField("SETBOOKNAME")
	@ModelProperty(comment = "账套名称")
	private String setbookname;

	@TableField("TAX_PAYER_CODE")
	@ModelProperty(comment = "纳税人识别号")
	private String taxPayerCode;

	@TableField("TAX_PAYER_ID")
	@ModelProperty(comment = "纳税主体ID")
	private String taxPayerId;

	@TableField("TAX_PAYER_NAME")
	@ModelProperty(comment = "纳税主体名称")
	private String taxPayerName;

	@TableField("TMS_BAS_FILE_IMP_INFID")
	@ModelProperty(comment = "外围系统集成数据文件同步接口头表标识")
	private String tmsBasFileImpInfid;

	/*** 获取Id的值
 * @return 返回字符串结果
 */
	public String getId() {
		return id;
	}

	/*** 设置Id的值
 * @param id 唯一标识符字符串
 */
	public void setId(String id) {
		this.id = id;
	}

	/*** 获取AccountingClosed的值
 * @return 返回整数结果
 */
	public Integer getAccountingClosed() {
		return accountingClosed;
	}

	/*** 设置AccountingClosed的值
 * @param accountingClosed 数量
 */
	public void setAccountingClosed(Integer accountingClosed) {
		this.accountingClosed = accountingClosed;
	}

	/*** 获取AccumAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumAmount() {
		return accumAmount;
	}

	/*** 设置AccumAmount的值
 * @param accumAmount 双精度浮点数参数
 */
	public void setAccumAmount(Double accumAmount) {
		this.accumAmount = accumAmount;
	}

	/*** 获取AdjAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getAdjAmount() {
		return adjAmount;
	}

	/*** 设置AdjAmount的值
 * @param adjAmount 双精度浮点数参数
 */
	public void setAdjAmount(Double adjAmount) {
		this.adjAmount = adjAmount;
	}

	/*** 获取Attribute1的值
 * @return 返回字符串结果
 */
	public String getAttribute1() {
		return attribute1;
	}

	/*** 设置Attribute1的值
 * @param attribute1 字符串参数
 */
	public void setAttribute1(String attribute1) {
		this.attribute1 = attribute1;
	}

	/*** 获取Attribute2的值
 * @return 返回字符串结果
 */
	public String getAttribute2() {
		return attribute2;
	}

	/*** 设置Attribute2的值
 * @param attribute2 字符串参数
 */
	public void setAttribute2(String attribute2) {
		this.attribute2 = attribute2;
	}

	/*** 获取Attribute3的值
 * @return 返回字符串结果
 */
	public String getAttribute3() {
		return attribute3;
	}

	/*** 设置Attribute3的值
 * @param attribute3 字符串参数
 */
	public void setAttribute3(String attribute3) {
		this.attribute3 = attribute3;
	}

	/*** 获取Attribute4的值
 * @return 返回字符串结果
 */
	public String getAttribute4() {
		return attribute4;
	}

	/*** 设置Attribute4的值
 * @param attribute4 字符串参数
 */
	public void setAttribute4(String attribute4) {
		this.attribute4 = attribute4;
	}

	/*** 获取BaseFinancialReportname的值
 * @return 返回字符串结果
 */
	public String getBaseFinancialReportname() {
		return baseFinancialReportname;
	}

	/*** 设置BaseFinancialReportname的值
 * @param baseFinancialReportname 名称
 */
	public void setBaseFinancialReportname(String baseFinancialReportname) {
		this.baseFinancialReportname = baseFinancialReportname;
	}

	/*** 获取BaseSetBooksid的值
 * @return 返回字符串结果
 */
	public String getBaseSetBooksid() {
		return baseSetBooksid;
	}

	/*** 设置BaseSetBooksid的值
 * @param baseSetBooksid 唯一标识符字符串
 */
	public void setBaseSetBooksid(String baseSetBooksid) {
		this.baseSetBooksid = baseSetBooksid;
	}

	/*** 获取BatchId的值
 * @return 返回字符串结果
 */
	public String getBatchId() {
		return batchId;
	}

	/*** 设置BatchId的值
 * @param batchId 唯一标识符字符串
 */
	public void setBatchId(String batchId) {
		this.batchId = batchId;
	}

	/*** 获取BatchNo的值
 * @return 返回字符串结果
 */
	public String getBatchNo() {
		return batchNo;
	}

	/*** 设置BatchNo的值
 * @param batchNo 字符串参数
 */
	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}

	/*** 获取BeginAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getBeginAmount() {
		return beginAmount;
	}

	/*** 设置BeginAmount的值
 * @param beginAmount 双精度浮点数参数
 */
	public void setBeginAmount(Double beginAmount) {
		this.beginAmount = beginAmount;
	}

	/*** 获取Bookcode的值
 * @return 返回字符串结果
 */
	public String getBookcode() {
		return bookcode;
	}

	/*** 设置Bookcode的值
 * @param bookcode 代码
 */
	public void setBookcode(String bookcode) {
		this.bookcode = bookcode;
	}

	/*** 获取CurAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getCurAmount() {
		return curAmount;
	}

	/*** 设置CurAmount的值
 * @param curAmount 双精度浮点数参数
 */
	public void setCurAmount(Double curAmount) {
		this.curAmount = curAmount;
	}

	/*** 获取DeletedFlag的值
 * @return 返回字符串结果
 */
	public String getDeletedFlag() {
		return deletedFlag;
	}

	/*** 设置DeletedFlag的值
 * @param deletedFlag 标志位
 */
	public void setDeletedFlag(String deletedFlag) {
		this.deletedFlag = deletedFlag;
	}

	/*** 获取Deletedtime的值
 * @return 返回Date类型的对象
 */
	public Date getDeletedtime() {
		return deletedtime;
	}

	/*** 设置Deletedtime的值
 * @param deletedtime 时间戳
 */
	public void setDeletedtime(Date deletedtime) {
		this.deletedtime = deletedtime;
	}

	/*** 获取Deleteman的值
 * @return 返回字符串结果
 */
	public String getDeleteman() {
		return deleteman;
	}

	/*** 设置Deleteman的值
 * @param deleteman 字符串参数
 */
	public void setDeleteman(String deleteman) {
		this.deleteman = deleteman;
	}

	/*** 获取EndAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getEndAmount() {
		return endAmount;
	}

	/*** 设置EndAmount的值
 * @param endAmount 双精度浮点数参数
 */
	public void setEndAmount(Double endAmount) {
		this.endAmount = endAmount;
	}

	/*** 获取IsCombined的值
 * @return 返回整数结果
 */
	public Integer getIsCombined() {
		return isCombined;
	}

	/*** 设置IsCombined的值
 * @param isCombined 整数参数
 */
	public void setIsCombined(Integer isCombined) {
		this.isCombined = isCombined;
	}

	/*** 获取IsLocked的值
 * @return 返回整数结果
 */
	public Integer getIsLocked() {
		return isLocked;
	}

	/*** 设置IsLocked的值
 * @param isLocked 锁
 */
	public void setIsLocked(Integer isLocked) {
		this.isLocked = isLocked;
	}

	/*** 获取LastAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getLastAmount() {
		return lastAmount;
	}

	/*** 设置LastAmount的值
 * @param lastAmount 双精度浮点数参数
 */
	public void setLastAmount(Double lastAmount) {
		this.lastAmount = lastAmount;
	}

	/*** 获取Linenum的值
 * @return 返回字符串结果
 */
	public String getLinenum() {
		return linenum;
	}

	/*** 设置Linenum的值
 * @param linenum 字符串参数
 */
	public void setLinenum(String linenum) {
		this.linenum = linenum;
	}

	/*** 获取Period的值
 * @return 返回字符串结果
 */
	public String getPeriod() {
		return period;
	}

	/*** 设置Period的值
 * @param period 字符串参数
 */
	public void setPeriod(String period) {
		this.period = period;
	}

	/*** 获取PeriodType的值
 * @return 返回字符串结果
 */
	public String getPeriodType() {
		return periodType;
	}

	/*** 设置PeriodType的值
 * @param periodType 类型
 */
	public void setPeriodType(String periodType) {
		this.periodType = periodType;
	}

	/*** 获取ReportPro的值
 * @return 返回字符串结果
 */
	public String getReportPro() {
		return reportPro;
	}

	/*** 设置ReportPro的值
 * @param reportPro 仓库对象
 */
	public void setReportPro(String reportPro) {
		this.reportPro = reportPro;
	}

	/*** 获取ReportType的值
 * @return 返回字符串结果
 */
	public String getReportType() {
		return reportType;
	}

	/*** 设置ReportType的值
 * @param reportType 仓库对象
 */
	public void setReportType(String reportType) {
		this.reportType = reportType;
	}

	/*** 获取RulePeriod的值
 * @return 返回字符串结果
 */
	public String getRulePeriod() {
		return rulePeriod;
	}

	/*** 设置RulePeriod的值
 * @param rulePeriod 字符串参数
 */
	public void setRulePeriod(String rulePeriod) {
		this.rulePeriod = rulePeriod;
	}

	/*** 获取Setbookcode的值
 * @return 返回字符串结果
 */
	public String getSetbookcode() {
		return setbookcode;
	}

	/*** 设置Setbookcode的值
 * @param setbookcode 集合数据
 */
	public void setSetbookcode(String setbookcode) {
		this.setbookcode = setbookcode;
	}

	/*** 获取Setbookname的值
 * @return 返回字符串结果
 */
	public String getSetbookname() {
		return setbookname;
	}

	/*** 设置Setbookname的值
 * @param setbookname 名称
 */
	public void setSetbookname(String setbookname) {
		this.setbookname = setbookname;
	}

	/*** 获取TaxPayerCode的值
 * @return 返回字符串结果
 */
	public String getTaxPayerCode() {
		return taxPayerCode;
	}

	/*** 设置TaxPayerCode的值
 * @param taxPayerCode 代码
 */
	public void setTaxPayerCode(String taxPayerCode) {
		this.taxPayerCode = taxPayerCode;
	}

	/*** 获取TaxPayerId的值
 * @return 返回字符串结果
 */
	public String getTaxPayerId() {
		return taxPayerId;
	}

	/*** 设置TaxPayerId的值
 * @param taxPayerId 唯一标识符字符串
 */
	public void setTaxPayerId(String taxPayerId) {
		this.taxPayerId = taxPayerId;
	}

	/*** 获取TaxPayerName的值
 * @return 返回字符串结果
 */
	public String getTaxPayerName() {
		return taxPayerName;
	}

	/*** 设置TaxPayerName的值
 * @param taxPayerName 名称
 */
	public void setTaxPayerName(String taxPayerName) {
		this.taxPayerName = taxPayerName;
	}

	/*** 获取TmsBasFileImpInfid的值
 * @return 返回字符串结果
 */
	public String getTmsBasFileImpInfid() {
		return tmsBasFileImpInfid;
	}

	/*** 设置TmsBasFileImpInfid的值
 * @param tmsBasFileImpInfid 唯一标识符字符串
 */
	public void setTmsBasFileImpInfid(String tmsBasFileImpInfid) {
		this.tmsBasFileImpInfid = tmsBasFileImpInfid;
	}

}
