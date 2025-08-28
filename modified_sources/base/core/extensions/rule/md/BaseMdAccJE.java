package com.deloitte.tms.base.core.extensions.rule.md;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deloitte.tms.base.core.extensions.rule.core.BaseExternalMDEntity;
import com.deloitte.tms.base.core.extensions.rule.core.ModelProperty;

import javax.persistence.Entity;
import java.util.Date;

@Entity
@TableName(BaseMdAccJE.TABLE)


@ModelProperty(comment = "科目明细账")
public class BaseMdAccJE extends BaseExternalMDEntity {
	public static final String TABLE = "T_BASE_ACC_JE";
	public static final String SEQ = TABLE;
	@TableId("BASE_ACC_JEID")
	@ModelProperty(comment = "科目明细账标识")
	private String id;

	@TableField("ACC_CODE")
	@ModelProperty(comment = "会计科目代码")
	private String accCode;

	@TableField("ACC_NAME")
	@ModelProperty(comment = "会计科目名称")
	private String accName;

	@TableField("ACCOUNTING_CLOSED")
	@ModelProperty(comment = "是否结账")
	private Integer accountingClosed;

	@TableField("ATTRIBUTE1")
	@ModelProperty(comment = "借贷方")
	private String attribute1;

	@TableField("ATTRIBUTE2")
	@ModelProperty(comment = "冲销关于")
	private String attribute2;

	@TableField("ATTRIBUTE3")
	@ModelProperty(comment = "利润中心")
	private String attribute3;

	@TableField("ATTRIBUTE4")
	@ModelProperty(comment = "合同号1")
	private String attribute4;

	@TableField("ATTRIBUTE5")
	@ModelProperty(comment = "合同号2")
	private String attribute5;

	@TableField("BASE_ACC_JENAME")
	@ModelProperty(comment = "科目明细账名称")
	private String baseAccJename;

	@TableField("BASEORGID")
	@ModelProperty(comment = "组织标识")
	private String baseorgid;

	@TableField("BASEORGNAME")
	@ModelProperty(comment = "公司名称")
	private String baseorgname;

	@TableField("BATCH_NO")
	@ModelProperty(comment = "批次号")
	private String batchNo;

	@TableField("BATCH_STATUS")
	@ModelProperty(comment = "批次状态")
	private String batchStatus;

	@TableField("CLINENT_CODE")
	@ModelProperty(comment = "客户代码")
	private String clinentCode;

	@TableField("CLINENT_NAME")
	@ModelProperty(comment = "客户名称")
	private String clinentName;

	@TableField("COLLECTION_METHOD")
	@ModelProperty(comment = "征收方式")
	private String collectionMethod;

	@TableField("CONTRACT_NUMBER")
	@ModelProperty(comment = "合同号（分配）")
	private String contractNumber;

	@TableField("CREDIT_AMOUNT")
	@ModelProperty(comment = "贷方金额")
	private Double creditAmount;

	@TableField("DEBIT_AMOUNT")
	@ModelProperty(comment = "借方金额")
	private Double debitAmount;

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
	@ModelProperty(comment = "凭证摘要")
	private String description;

	@TableField("DESCRIPTION_L")
	@ModelProperty(comment = "凭证行摘要")
	private String descriptionL;

	@TableField("DOCUMENT_CATEGORY")
	@ModelProperty(comment = "凭证类别")
	private String documentCategory;

	@TableField("DOCUMENT_CODE")
	@ModelProperty(comment = "凭证编号")
	private String documentCode;

	@TableField("DOCUMENT_DATE")
	@ModelProperty(comment = "凭证日期")
	private Date documentDate;

	@TableField("DOCUMENT_LINE_NO")
	@ModelProperty(comment = "凭证行号")
	private String documentLineNo;

	@TableField("INVOICE_NUMBER")
	@ModelProperty(comment = "发票号码")
	private String invoiceNumber;

	@TableField("IS_LOCKED")
	@ModelProperty(comment = "是否锁定")
	private Integer isLocked;

	@TableField("IS_RELATED")
	@ModelProperty(comment = "是否关联方")
	private Integer isRelated;

	@TableField("ORG_CODE")
	@ModelProperty(comment = "公司编码")
	private String orgCode;

	@TableField("PERIOD_DESC")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("PERIOD_TYPE")
	@ModelProperty(comment = "期间类型")
	private String periodType;

	@TableField("POSTING_DATE")
	@ModelProperty(comment = "记账日期")
	private Date postingDate;

	@TableField("PROFIT_CENTER")
	@ModelProperty(comment = "利润中心")
	private String profitCenter;

	@TableField("RULE_PERIOD")
	@ModelProperty(comment = "申报期间管理标识")
	private String rulePeriod;

	@TableField("SET_BOOKCODE")
	@ModelProperty(comment = "账套编码")
	private String setBookcode;

	@TableField("SET_BOOKID")
	@ModelProperty(comment = "账套ID")
	private String setBookid;

	@TableField("SET_BOOKNAME")
	@ModelProperty(comment = "账套名称")
	private String setBookname;

	@TableField("STAGE_NAME")
	@ModelProperty(comment = "分期名称")
	private String stageName;

	@TableField("STAGEID")
	@ModelProperty(comment = "分期ID")
	private String stageid;

	@TableField("TAX_CODE")
	@ModelProperty(comment = "税码")
	private String taxCode;

	@TableField("TAX_RATE_NAME")
	@ModelProperty(comment = "税率项目名称")
	private String taxRateName;

	@TableField("TAX_RATEID")
	@ModelProperty(comment = "税率项目ID")
	private String taxRateid;

	@TableField("TMS_BAS_FILE_IMP_INFID")
	@ModelProperty(comment = "外围系统集成数据文件同步接口头表标识")
	private String tmsBasFileImpInfid;

	@TableField("TRANSACTION_DATE")
	@ModelProperty(comment = "交易日期")
	private Date transactionDate;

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

	/*** 获取AccCode的值
 * @return 返回字符串结果
 */
	public String getAccCode() {
		return accCode;
	}

	/*** 设置AccCode的值
 * @param accCode 代码
 */
	public void setAccCode(String accCode) {
		this.accCode = accCode;
	}

	/*** 获取AccName的值
 * @return 返回字符串结果
 */
	public String getAccName() {
		return accName;
	}

	/*** 设置AccName的值
 * @param accName 名称
 */
	public void setAccName(String accName) {
		this.accName = accName;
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

	/*** 获取Attribute5的值
 * @return 返回字符串结果
 */
	public String getAttribute5() {
		return attribute5;
	}

	/*** 设置Attribute5的值
 * @param attribute5 字符串参数
 */
	public void setAttribute5(String attribute5) {
		this.attribute5 = attribute5;
	}

	/*** 获取BaseAccJename的值
 * @return 返回字符串结果
 */
	public String getBaseAccJename() {
		return baseAccJename;
	}

	/*** 设置BaseAccJename的值
 * @param baseAccJename 名称
 */
	public void setBaseAccJename(String baseAccJename) {
		this.baseAccJename = baseAccJename;
	}

	/*** 获取Baseorgid的值
 * @return 返回字符串结果
 */
	public String getBaseorgid() {
		return baseorgid;
	}

	/*** 设置Baseorgid的值
 * @param baseorgid 唯一标识符字符串
 */
	public void setBaseorgid(String baseorgid) {
		this.baseorgid = baseorgid;
	}

	/*** 获取Baseorgname的值
 * @return 返回字符串结果
 */
	public String getBaseorgname() {
		return baseorgname;
	}

	/*** 设置Baseorgname的值
 * @param baseorgname 名称
 */
	public void setBaseorgname(String baseorgname) {
		this.baseorgname = baseorgname;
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

	/*** 获取BatchStatus的值
 * @return 返回字符串结果
 */
	public String getBatchStatus() {
		return batchStatus;
	}

	/*** 设置BatchStatus的值
 * @param batchStatus 状态
 */
	public void setBatchStatus(String batchStatus) {
		this.batchStatus = batchStatus;
	}

	/*** 获取ClinentCode的值
 * @return 返回字符串结果
 */
	public String getClinentCode() {
		return clinentCode;
	}

	/*** 设置ClinentCode的值
 * @param clinentCode 代码
 */
	public void setClinentCode(String clinentCode) {
		this.clinentCode = clinentCode;
	}

	/*** 获取ClinentName的值
 * @return 返回字符串结果
 */
	public String getClinentName() {
		return clinentName;
	}

	/*** 设置ClinentName的值
 * @param clinentName 名称
 */
	public void setClinentName(String clinentName) {
		this.clinentName = clinentName;
	}

	/*** 获取CollectionMethod的值
 * @return 返回字符串结果
 */
	public String getCollectionMethod() {
		return collectionMethod;
	}

	/*** 设置CollectionMethod的值
 * @param collectionMethod 字符串参数
 */
	public void setCollectionMethod(String collectionMethod) {
		this.collectionMethod = collectionMethod;
	}

	/*** 获取ContractNumber的值
 * @return 返回字符串结果
 */
	public String getContractNumber() {
		return contractNumber;
	}

	/*** 设置ContractNumber的值
 * @param contractNumber 字符串参数
 */
	public void setContractNumber(String contractNumber) {
		this.contractNumber = contractNumber;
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

	/*** 获取DebitAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getDebitAmount() {
		return debitAmount;
	}

	/*** 设置DebitAmount的值
 * @param debitAmount 双精度浮点数参数
 */
	public void setDebitAmount(Double debitAmount) {
		this.debitAmount = debitAmount;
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

	/*** 获取DescriptionL的值
 * @return 返回字符串结果
 */
	public String getDescriptionL() {
		return descriptionL;
	}

	/*** 设置DescriptionL的值
 * @param descriptionL 描述信息
 */
	public void setDescriptionL(String descriptionL) {
		this.descriptionL = descriptionL;
	}

	/*** 获取DocumentCategory的值
 * @return 返回字符串结果
 */
	public String getDocumentCategory() {
		return documentCategory;
	}

	/*** 设置DocumentCategory的值
 * @param documentCategory 分类
 */
	public void setDocumentCategory(String documentCategory) {
		this.documentCategory = documentCategory;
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

	/*** 获取DocumentDate的值
 * @return 返回Date类型的对象
 */
	public Date getDocumentDate() {
		return documentDate;
	}

	/*** 设置DocumentDate的值
 * @param documentDate 日期时间
 */
	public void setDocumentDate(Date documentDate) {
		this.documentDate = documentDate;
	}

	/*** 获取DocumentLineNo的值
 * @return 返回字符串结果
 */
	public String getDocumentLineNo() {
		return documentLineNo;
	}

	/*** 设置DocumentLineNo的值
 * @param documentLineNo 字符串参数
 */
	public void setDocumentLineNo(String documentLineNo) {
		this.documentLineNo = documentLineNo;
	}

	/*** 获取InvoiceNumber的值
 * @return 返回字符串结果
 */
	public String getInvoiceNumber() {
		return invoiceNumber;
	}

	/*** 设置InvoiceNumber的值
 * @param invoiceNumber 视图对象
 */
	public void setInvoiceNumber(String invoiceNumber) {
		this.invoiceNumber = invoiceNumber;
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

	/*** 获取IsRelated的值
 * @return 返回整数结果
 */
	public Integer getIsRelated() {
		return isRelated;
	}

	/*** 设置IsRelated的值
 * @param isRelated 整数参数
 */
	public void setIsRelated(Integer isRelated) {
		this.isRelated = isRelated;
	}

	/*** 获取OrgCode的值
 * @return 返回字符串结果
 */
	public String getOrgCode() {
		return orgCode;
	}

	/*** 设置OrgCode的值
 * @param orgCode 代码
 */
	public void setOrgCode(String orgCode) {
		this.orgCode = orgCode;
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

	/*** 获取SetBookcode的值
 * @return 返回字符串结果
 */
	public String getSetBookcode() {
		return setBookcode;
	}

	/*** 设置SetBookcode的值
 * @param setBookcode 集合数据
 */
	public void setSetBookcode(String setBookcode) {
		this.setBookcode = setBookcode;
	}

	/*** 获取SetBookid的值
 * @return 返回字符串结果
 */
	public String getSetBookid() {
		return setBookid;
	}

	/*** 设置SetBookid的值
 * @param setBookid 唯一标识符字符串
 */
	public void setSetBookid(String setBookid) {
		this.setBookid = setBookid;
	}

	/*** 获取SetBookname的值
 * @return 返回字符串结果
 */
	public String getSetBookname() {
		return setBookname;
	}

	/*** 设置SetBookname的值
 * @param setBookname 名称
 */
	public void setSetBookname(String setBookname) {
		this.setBookname = setBookname;
	}

	/*** 获取StageName的值
 * @return 返回字符串结果
 */
	public String getStageName() {
		return stageName;
	}

	/*** 设置StageName的值
 * @param stageName 名称
 */
	public void setStageName(String stageName) {
		this.stageName = stageName;
	}

	/*** 获取Stageid的值
 * @return 返回字符串结果
 */
	public String getStageid() {
		return stageid;
	}

	/*** 设置Stageid的值
 * @param stageid 唯一标识符字符串
 */
	public void setStageid(String stageid) {
		this.stageid = stageid;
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

	/*** 获取TaxRateName的值
 * @return 返回字符串结果
 */
	public String getTaxRateName() {
		return taxRateName;
	}

	/*** 设置TaxRateName的值
 * @param taxRateName 名称
 */
	public void setTaxRateName(String taxRateName) {
		this.taxRateName = taxRateName;
	}

	/*** 获取TaxRateid的值
 * @return 返回字符串结果
 */
	public String getTaxRateid() {
		return taxRateid;
	}

	/*** 设置TaxRateid的值
 * @param taxRateid 唯一标识符字符串
 */
	public void setTaxRateid(String taxRateid) {
		this.taxRateid = taxRateid;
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

}
