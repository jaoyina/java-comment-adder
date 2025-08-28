package com.deloitte.tms.base.core.extensions.rule.md;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deloitte.tms.base.core.extensions.rule.core.BaseExternalMDEntity;
import com.deloitte.tms.base.core.extensions.rule.core.ModelProperty;

import javax.persistence.Entity;
import java.util.Date;

@Entity
@TableName(VatMdSalesLedger.TABLE)


@ModelProperty(comment = "视同销售台账")
public class VatMdSalesLedger extends BaseExternalMDEntity {
	public static final String TABLE = "T_TMS_VAT_SALES_LEDGER";
	public static final String SEQ = TABLE;
	@TableId("TMS_VAT_SALES_LEDGERID")
	@ModelProperty(comment = "视同销售台账标识")
	private String id;

	@TableField("ACCOUNT_NAME")
	@ModelProperty(comment = "科目名称")
	private String accountName;

	@TableField("AMOUNT_VAT_PAYABLE")
	@ModelProperty(comment = "销售税额")
	private Double amountVatPayable;

	@TableField("ATTACHMENT")
	@ModelProperty(comment = "附件")
	private String attachment;

	@TableField("COURSE_NAME")
	@ModelProperty(comment = "税务科目名称")
	private String courseName;

	@TableField("CREDIT_AMOUNT")
	@ModelProperty(comment = "收入金额")
	private Double creditAmount;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("DOC_NO")
	@ModelProperty(comment = "凭证号")
	private String docNo;

	@TableField("PERIOD")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("POSTING_DATE")
	@ModelProperty(comment = "入账日期")
	private Date postingDate;

	@TableField("RPT_LINE_CODE")
	@ModelProperty(comment = "税务科目编码")
	private String rptLineCode;

	@TableField("SALES_TYPE")
	@ModelProperty(comment = "视同销售类型")
	private String salesType;

	@TableField("SALES_VAT_RATE")
	@ModelProperty(comment = "税率")
	private String salesVatRate;

	@TableField("TMS_VAT_SALES_LEDGERNAME")
	@ModelProperty(comment = "视同销售台账名称")
	private String tmsVatSalesLedgername;

	@TableField("IS_MATCHED")
	@ModelProperty(comment = "是否匹配")
	private Integer isMatched;

	@TableField("RELATION_MSG")
	@ModelProperty(comment = "匹配信息")
	private String relationMsg;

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

	/*** 获取AccountName的值
 * @return 返回字符串结果
 */
	public String getAccountName() {
		return accountName;
	}

	/*** 设置AccountName的值
 * @param accountName 名称
 */
	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}

	/*** 获取AmountVatPayable的值
 * @return 返回双精度浮点数结果
 */
	public Double getAmountVatPayable() {
		return amountVatPayable;
	}

	/*** 设置AmountVatPayable的值
 * @param amountVatPayable 双精度浮点数参数
 */
	public void setAmountVatPayable(Double amountVatPayable) {
		this.amountVatPayable = amountVatPayable;
	}

	/*** 获取Attachment的值
 * @return 返回字符串结果
 */
	public String getAttachment() {
		return attachment;
	}

	/*** 设置Attachment的值
 * @param attachment 字符串参数
 */
	public void setAttachment(String attachment) {
		this.attachment = attachment;
	}

	/*** 获取CourseName的值
 * @return 返回字符串结果
 */
	public String getCourseName() {
		return courseName;
	}

	/*** 设置CourseName的值
 * @param courseName 名称
 */
	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

	/*** 获取CreditAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getCreditAmount() {
		return creditAmount;
	}

	/*** 设置CreditAmount的值
 * @param creditAmount 双精度浮点数参数
 */
	public void setCreditAmount(Double creditAmount) {
		this.creditAmount = creditAmount;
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

	/*** 获取DocNo的值
 * @return 返回字符串结果
 */
	public String getDocNo() {
		return docNo;
	}

	/*** 设置DocNo的值
 * @param docNo 字符串参数
 */
	public void setDocNo(String docNo) {
		this.docNo = docNo;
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

	/*** 获取PostingDate的值
 * @return 返回Date类型的对象
 */
	public Date getPostingDate() {
		return postingDate;
	}

	/*** 设置PostingDate的值
 * @param postingDate 日期时间
 */
	public void setPostingDate(Date postingDate) {
		this.postingDate = postingDate;
	}

	/*** 获取RptLineCode的值
 * @return 返回字符串结果
 */
	public String getRptLineCode() {
		return rptLineCode;
	}

	/*** 设置RptLineCode的值
 * @param rptLineCode 代码
 */
	public void setRptLineCode(String rptLineCode) {
		this.rptLineCode = rptLineCode;
	}

	/*** 获取SalesType的值
 * @return 返回字符串结果
 */
	public String getSalesType() {
		return salesType;
	}

	/*** 设置SalesType的值
 * @param salesType 类型
 */
	public void setSalesType(String salesType) {
		this.salesType = salesType;
	}

	/*** 获取SalesVatRate的值
 * @return 返回字符串结果
 */
	public String getSalesVatRate() {
		return salesVatRate;
	}

	/*** 设置SalesVatRate的值
 * @param salesVatRate 字符串参数
 */
	public void setSalesVatRate(String salesVatRate) {
		this.salesVatRate = salesVatRate;
	}

	/*** 获取TmsVatSalesLedgername的值
 * @return 返回字符串结果
 */
	public String getTmsVatSalesLedgername() {
		return tmsVatSalesLedgername;
	}

	/*** 设置TmsVatSalesLedgername的值
 * @param tmsVatSalesLedgername 名称
 */
	public void setTmsVatSalesLedgername(String tmsVatSalesLedgername) {
		this.tmsVatSalesLedgername = tmsVatSalesLedgername;
	}

	/*** 获取IsMatched的值
 * @return 返回整数结果
 */
	public Integer getIsMatched() {
		return isMatched;
	}

	/*** 设置IsMatched的值
 * @param isMatched 整数参数
 */
	public void setIsMatched(Integer isMatched) {
		this.isMatched = isMatched;
	}

	/*** 获取RelationMsg的值
 * @return 返回字符串结果
 */
	public String getRelationMsg() {
		return relationMsg;
	}

	/*** 设置RelationMsg的值
 * @param relationMsg 字符串参数
 */
	public void setRelationMsg(String relationMsg) {
		this.relationMsg = relationMsg;
	}
}
