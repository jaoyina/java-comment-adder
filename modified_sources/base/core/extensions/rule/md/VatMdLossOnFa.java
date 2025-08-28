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
@TableName(VatMdLossOnFa.TABLE)


@ModelProperty(comment = "资产处置台账行表")
public class VatMdLossOnFa extends BaseExternalMDEntity {
	public static final String TABLE = "T_VAT_MD_LOSS_ON_FA";
	public static final String SEQ = TABLE;
	@TableId(value="VAT_MD_LOSS_ON_FAID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "资产处置台账行表标识")
	private String id;

	@TableField("ACCOUNT_CODE")
	@ModelProperty(comment = "科目编码")
	private String accountCode;

	@TableField("ACCU_DEP")
	@ModelProperty(comment = "资产累计折旧")
	private Double accuDep;

	@TableField("ASSET_DISPOST_INCOME")
	@ModelProperty(comment = "不含税销售额")
	private Double assetDispostIncome;

	@TableField("BASE_TAX_PAYERID")
	@ModelProperty(comment = "纳税人ID")
	private String baseTaxPayerid;

	@TableField("BASE_TAX_PAYERNAME")
	@ModelProperty(comment = "纳税人名称")
	private String baseTaxPayername;

	@TableField("COMBINE_TMPID")
	@ModelProperty(comment = "汇总申报资产处置中间表ID")
	private String combineTmpid;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("DIS_METHOD")
	@ModelProperty(comment = "资产处置计税方式")
	private String disMethod;

	@TableField("DISPOST_DATE")
	@ModelProperty(comment = "处置日期")
	private Date dispostDate;

	@TableField("DM_BATCH_FILE_IMPORTID")
	@ModelProperty(comment = "DM批量导入标识")
	private String dmBatchFileImportid;

	@TableField("DOC_NO")
	@ModelProperty(comment = "凭证编号")
	private String docNo;

	@TableField("FA_NAME_ATT1")
	@ModelProperty(comment = "资产名称")
	private String faNameAtt1;

	@TableField("FA_NUM_ATT1")
	@ModelProperty(comment = "资产编号")
	private String faNumAtt1;

	@TableField("IMP_PRO")
	@ModelProperty(comment = "资产减值准备")
	private Double impPro;

	@TableField("INDEPEND_TMPID")
	@ModelProperty(comment = "单公司资产处置中间表ID")
	private String independTmpid;

	@TableField("IS_MATCHED")
	@ModelProperty(comment = "是否匹配")
	private Integer isMatched;

	@TableField("IS_OLD_ESTATE")
	@ModelProperty(comment = "是否属于不动产老项目")
	private String isOldEstate;

	@TableField("ORI_VALUE")
	@ModelProperty(comment = "资产原值")
	private Double oriValue;

	@TableField("PERIOD")
	@ModelProperty(comment = "申报期间")
	private String period;

	@TableField("PROPERTY_NATURE")
	@ModelProperty(comment = "资产性质")
	private String propertyNature;

	@TableField("PROPERTY_TYPE")
	@ModelProperty(comment = "资产类型")
	private String propertyType;

	@TableField("RELATION_MSG")
	@ModelProperty(comment = "匹配信息")
	private String relationMsg;

	@TableField("RPT_LINE_CODE")
	@ModelProperty(comment = "税务科目")
	private String rptLineCode;

	@TableField("TAX_AMOUNT")
	@ModelProperty(comment = "税额")
	private Double taxAmount;

	@TableField("TAX_RATE")
	@ModelProperty(comment = "税率（%）")
	private Integer taxRate;

	@TableField("VAT_MD_LOSS_ON_FA_HID")
	@ModelProperty(comment = "资产处置台账头表标识")
	private String vatMdLossOnFaHid;

	@TableField("VAT_MD_LOSS_ON_FANAME")
	@ModelProperty(comment = "资产处置台账行表名称")
	private String vatMdLossOnFaname;

	@TableField("WORK_ORDER_NUMBER")
	@ModelProperty(comment = "共享工单号")
	private String workOrderNumber;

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

	/*** 获取AccountCode的值
 * @return 返回字符串结果
 */
	public String getAccountCode() {
		return accountCode;
	}

	/*** 设置AccountCode的值
 * @param accountCode 数量
 */
	public void setAccountCode(String accountCode) {
		this.accountCode = accountCode;
	}

	/*** 获取AccuDep的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccuDep() {
		return accuDep;
	}

	/*** 设置AccuDep的值
 * @param accuDep 双精度浮点数参数
 */
	public void setAccuDep(Double accuDep) {
		this.accuDep = accuDep;
	}

	/*** 获取AssetDispostIncome的值
 * @return 返回双精度浮点数结果
 */
	public Double getAssetDispostIncome() {
		return assetDispostIncome;
	}

	/*** 设置AssetDispostIncome的值
 * @param assetDispostIncome 集合数据
 */
	public void setAssetDispostIncome(Double assetDispostIncome) {
		this.assetDispostIncome = assetDispostIncome;
	}

	/*** 获取BaseTaxPayerid的值
 * @return 返回字符串结果
 */
	public String getBaseTaxPayerid() {
		return baseTaxPayerid;
	}

	/*** 设置BaseTaxPayerid的值
 * @param baseTaxPayerid 唯一标识符字符串
 */
	public void setBaseTaxPayerid(String baseTaxPayerid) {
		this.baseTaxPayerid = baseTaxPayerid;
	}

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

	/*** 获取CombineTmpid的值
 * @return 返回字符串结果
 */
	public String getCombineTmpid() {
		return combineTmpid;
	}

	/*** 设置CombineTmpid的值
 * @param combineTmpid 唯一标识符字符串
 */
	public void setCombineTmpid(String combineTmpid) {
		this.combineTmpid = combineTmpid;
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

	/*** 获取DisMethod的值
 * @return 返回字符串结果
 */
	public String getDisMethod() {
		return disMethod;
	}

	/*** 设置DisMethod的值
 * @param disMethod 字符串参数
 */
	public void setDisMethod(String disMethod) {
		this.disMethod = disMethod;
	}

	/*** 获取DispostDate的值
 * @return 返回Date类型的对象
 */
	public Date getDispostDate() {
		return dispostDate;
	}

	/*** 设置DispostDate的值
 * @param dispostDate 日期时间
 */
	public void setDispostDate(Date dispostDate) {
		this.dispostDate = dispostDate;
	}

	/*** 获取DmBatchFileImportid的值
 * @return 返回字符串结果
 */
	public String getDmBatchFileImportid() {
		return dmBatchFileImportid;
	}

	/*** 设置DmBatchFileImportid的值
 * @param dmBatchFileImportid 唯一标识符字符串
 */
	public void setDmBatchFileImportid(String dmBatchFileImportid) {
		this.dmBatchFileImportid = dmBatchFileImportid;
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

	/*** 获取FaNameAtt1的值
 * @return 返回字符串结果
 */
	public String getFaNameAtt1() {
		return faNameAtt1;
	}

	/*** 设置FaNameAtt1的值
 * @param faNameAtt1 名称
 */
	public void setFaNameAtt1(String faNameAtt1) {
		this.faNameAtt1 = faNameAtt1;
	}

	/*** 获取FaNumAtt1的值
 * @return 返回字符串结果
 */
	public String getFaNumAtt1() {
		return faNumAtt1;
	}

	/*** 设置FaNumAtt1的值
 * @param faNumAtt1 字符串参数
 */
	public void setFaNumAtt1(String faNumAtt1) {
		this.faNumAtt1 = faNumAtt1;
	}

	/*** 获取ImpPro的值
 * @return 返回双精度浮点数结果
 */
	public Double getImpPro() {
		return impPro;
	}

	/*** 设置ImpPro的值
 * @param impPro 双精度浮点数参数
 */
	public void setImpPro(Double impPro) {
		this.impPro = impPro;
	}

	/*** 获取IndependTmpid的值
 * @return 返回字符串结果
 */
	public String getIndependTmpid() {
		return independTmpid;
	}

	/*** 设置IndependTmpid的值
 * @param independTmpid 唯一标识符字符串
 */
	public void setIndependTmpid(String independTmpid) {
		this.independTmpid = independTmpid;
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

	/*** 获取IsOldEstate的值
 * @return 返回字符串结果
 */
	public String getIsOldEstate() {
		return isOldEstate;
	}

	/*** 设置IsOldEstate的值
 * @param isOldEstate 字符串参数
 */
	public void setIsOldEstate(String isOldEstate) {
		this.isOldEstate = isOldEstate;
	}

	/*** 获取OriValue的值
 * @return 返回双精度浮点数结果
 */
	public Double getOriValue() {
		return oriValue;
	}

	/*** 设置OriValue的值
 * @param oriValue 双精度浮点数参数
 */
	public void setOriValue(Double oriValue) {
		this.oriValue = oriValue;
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

	/*** 获取PropertyNature的值
 * @return 返回字符串结果
 */
	public String getPropertyNature() {
		return propertyNature;
	}

	/*** 设置PropertyNature的值
 * @param propertyNature 字符串参数
 */
	public void setPropertyNature(String propertyNature) {
		this.propertyNature = propertyNature;
	}

	/*** 获取PropertyType的值
 * @return 返回字符串结果
 */
	public String getPropertyType() {
		return propertyType;
	}

	/*** 设置PropertyType的值
 * @param propertyType 类型
 */
	public void setPropertyType(String propertyType) {
		this.propertyType = propertyType;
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

	/*** 获取TaxAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getTaxAmount() {
		return taxAmount;
	}

	/*** 设置TaxAmount的值
 * @param taxAmount 双精度浮点数参数
 */
	public void setTaxAmount(Double taxAmount) {
		this.taxAmount = taxAmount;
	}

	/*** 获取TaxRate的值
 * @return 返回整数结果
 */
	public Integer getTaxRate() {
		return taxRate;
	}

	/*** 设置TaxRate的值
 * @param taxRate 整数参数
 */
	public void setTaxRate(Integer taxRate) {
		this.taxRate = taxRate;
	}

	/*** 获取VatMdLossOnFaHid的值
 * @return 返回字符串结果
 */
	public String getVatMdLossOnFaHid() {
		return vatMdLossOnFaHid;
	}

	/*** 设置VatMdLossOnFaHid的值
 * @param vatMdLossOnFaHid 唯一标识符字符串
 */
	public void setVatMdLossOnFaHid(String vatMdLossOnFaHid) {
		this.vatMdLossOnFaHid = vatMdLossOnFaHid;
	}

	/*** 获取VatMdLossOnFaname的值
 * @return 返回字符串结果
 */
	public String getVatMdLossOnFaname() {
		return vatMdLossOnFaname;
	}

	/*** 设置VatMdLossOnFaname的值
 * @param vatMdLossOnFaname 名称
 */
	public void setVatMdLossOnFaname(String vatMdLossOnFaname) {
		this.vatMdLossOnFaname = vatMdLossOnFaname;
	}

	/*** 获取WorkOrderNumber的值
 * @return 返回字符串结果
 */
	public String getWorkOrderNumber() {
		return workOrderNumber;
	}

	/*** 设置WorkOrderNumber的值
 * @param workOrderNumber 排序方式
 */
	public void setWorkOrderNumber(String workOrderNumber) {
		this.workOrderNumber = workOrderNumber;
	}

}
