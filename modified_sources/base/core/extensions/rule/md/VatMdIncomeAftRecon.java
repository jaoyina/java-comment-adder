package com.deloitte.tms.base.core.extensions.rule.md;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deloitte.tms.base.core.extensions.rule.core.BaseExternalMDEntity;
import com.deloitte.tms.base.core.extensions.rule.core.ModelProperty;

import javax.persistence.Entity;
import java.util.Date;

@Entity
@TableName(VatMdIncomeAftRecon.TABLE)


@ModelProperty(comment = "结账后收入")
public class VatMdIncomeAftRecon extends BaseExternalMDEntity {
	public static final String TABLE = "T_INCOME_AFTER_RECON";
	public static final String SEQ = TABLE;
	@TableId(value="INCOME_AFTER_RECONID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "结账后收入标识")
	private String id;

	@TableField("CONTRACT_NUM")
	@ModelProperty(comment = "合同号")
	private String contractNum;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("DESCRIPTION")
	@ModelProperty(comment = "文本")
	private String description;

	@TableField("DOCUMENT_CODE")
	@ModelProperty(comment = "凭证编号")
	private String documentCode;

	@TableField("DOCUMENT_CURRENCY")
	@ModelProperty(comment = "金额")
	private Double documentCurrency;

	@TableField("INCOME_AFTER_RECONNAME")
	@ModelProperty(comment = "结账后收入名称")
	private String incomeAfterReconname;

	@TableField("NET_AMOUNT")
	@ModelProperty(comment = "不含税金额")
	private Double netAmount;

	@TableField("PERIOD")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("POSTING_DATE")
	@ModelProperty(comment = "过账日期")
	private Date postingDate;

	@TableField("PROFIT_CENTER")
	@ModelProperty(comment = "利润中心")
	private String profitCenter;

	@TableField("SOURCE_ACCOUNT_CODE")
	@ModelProperty(comment = "科目代码")
	private String sourceAccountCode;

	@TableField("SOURCE_ACCOUNT_NAME")
	@ModelProperty(comment = "科目名称")
	private String sourceAccountName;

	@TableField("TAX_CODE")
	@ModelProperty(comment = "税码")
	private String taxCode;

	@TableField("TRANSACTION_DATE")
	@ModelProperty(comment = "凭证日期")
	private Date transactionDate;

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

	/*** 获取ContractNum的值
 * @return 返回字符串结果
 */
	public String getContractNum() {
		return contractNum;
	}

	/*** 设置ContractNum的值
 * @param contractNum 字符串参数
 */
	public void setContractNum(String contractNum) {
		this.contractNum = contractNum;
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

	/*** 获取Description的值
 * @return 返回字符串结果
 */
	public String getDescription() {
		return description;
	}

	/*** 设置Description的值
 * @param description 描述信息
 */
	public void setDescription(String description) {
		this.description = description;
	}

	/*** 获取DocumentCode的值
 * @return 返回字符串结果
 */
	public String getDocumentCode() {
		return documentCode;
	}

	/*** 设置DocumentCode的值
 * @param documentCode 代码
 */
	public void setDocumentCode(String documentCode) {
		this.documentCode = documentCode;
	}

	/*** 获取DocumentCurrency的值
 * @return 返回双精度浮点数结果
 */
	public Double getDocumentCurrency() {
		return documentCurrency;
	}

	/*** 设置DocumentCurrency的值
 * @param documentCurrency 双精度浮点数参数
 */
	public void setDocumentCurrency(Double documentCurrency) {
		this.documentCurrency = documentCurrency;
	}

	/*** 获取IncomeAfterReconname的值
 * @return 返回字符串结果
 */
	public String getIncomeAfterReconname() {
		return incomeAfterReconname;
	}

	/*** 设置IncomeAfterReconname的值
 * @param incomeAfterReconname 名称
 */
	public void setIncomeAfterReconname(String incomeAfterReconname) {
		this.incomeAfterReconname = incomeAfterReconname;
	}

	/*** 获取NetAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getNetAmount() {
		return netAmount;
	}

	/*** 设置NetAmount的值
 * @param netAmount 双精度浮点数参数
 */
	public void setNetAmount(Double netAmount) {
		this.netAmount = netAmount;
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

	/*** 获取ProfitCenter的值
 * @return 返回字符串结果
 */
	public String getProfitCenter() {
		return profitCenter;
	}

	/*** 设置ProfitCenter的值
 * @param profitCenter 字符串参数
 */
	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}

	/*** 获取SourceAccountCode的值
 * @return 返回字符串结果
 */
	public String getSourceAccountCode() {
		return sourceAccountCode;
	}

	/*** 设置SourceAccountCode的值
 * @param sourceAccountCode 数量
 */
	public void setSourceAccountCode(String sourceAccountCode) {
		this.sourceAccountCode = sourceAccountCode;
	}

	/*** 获取SourceAccountName的值
 * @return 返回字符串结果
 */
	public String getSourceAccountName() {
		return sourceAccountName;
	}

	/*** 设置SourceAccountName的值
 * @param sourceAccountName 名称
 */
	public void setSourceAccountName(String sourceAccountName) {
		this.sourceAccountName = sourceAccountName;
	}

	/*** 获取TaxCode的值
 * @return 返回字符串结果
 */
	public String getTaxCode() {
		return taxCode;
	}

	/*** 设置TaxCode的值
 * @param taxCode 代码
 */
	public void setTaxCode(String taxCode) {
		this.taxCode = taxCode;
	}

	/*** 获取TransactionDate的值
 * @return 返回Date类型的对象
 */
	public Date getTransactionDate() {
		return transactionDate;
	}

	/*** 设置TransactionDate的值
 * @param transactionDate 日期时间
 */
	public void setTransactionDate(Date transactionDate) {
		this.transactionDate = transactionDate;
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
