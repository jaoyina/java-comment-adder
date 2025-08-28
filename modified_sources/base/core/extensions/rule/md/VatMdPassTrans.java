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
@TableName(VatMdPassTrans.TABLE)


@ModelProperty(comment = "旅客运输发票台账")
public class VatMdPassTrans extends BaseExternalMDEntity {
	public static final String TABLE = "T_TMS_VAT_PASS_TRANSPORT_L";
	public static final String SEQ = TABLE;
	@TableId(value="TMS_VAT_PASS_TRANSPORT_LID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "旅客运输发票台账标识")
	private String id;

	@TableField("AMOUNT")
	@ModelProperty(comment = "净额")
	private Double amount;

	@TableField("COURSE_NAME")
	@ModelProperty(comment = "税务科目名称")
	private String courseName;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("DOCUMENT_NUMBER")
	@ModelProperty(comment = "凭证号")
	private String documentNumber;

	@TableField("PERIOD")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("REMARK")
	@ModelProperty(comment = "文本")
	private String remark;

	@TableField("RPT_LINE_CODE")
	@ModelProperty(comment = "税务科目编码")
	private String rptLineCode;

	@TableField("TAX_AMOUNT")
	@ModelProperty(comment = "税额")
	private Double taxAmount;

	@TableField("TAX_CODE")
	@ModelProperty(comment = "税码")
	private String taxCode;

	@TableField("TMS_VAT_PASS_TRANSPORT_LNAME")
	@ModelProperty(comment = "旅客运输发票台账名称")
	private String tmsVatPassTransportLname;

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

	/*** 获取Amount的值
 * @return 返回双精度浮点数结果
 */
	public Double getAmount() {
		return amount;
	}

	/*** 设置Amount的值
 * @param amount 双精度浮点数参数
 */
	public void setAmount(Double amount) {
		this.amount = amount;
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

	/*** 获取DocumentNumber的值
 * @return 返回字符串结果
 */
	public String getDocumentNumber() {
		return documentNumber;
	}

	/*** 设置DocumentNumber的值
 * @param documentNumber 字符串参数
 */
	public void setDocumentNumber(String documentNumber) {
		this.documentNumber = documentNumber;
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

	/*** 获取Remark的值
 * @return 返回字符串结果
 */
	public String getRemark() {
		return remark;
	}

	/*** 设置Remark的值
 * @param remark 字符串参数
 */
	public void setRemark(String remark) {
		this.remark = remark;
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

	/*** 获取TmsVatPassTransportLname的值
 * @return 返回字符串结果
 */
	public String getTmsVatPassTransportLname() {
		return tmsVatPassTransportLname;
	}

	/*** 设置TmsVatPassTransportLname的值
 * @param tmsVatPassTransportLname 名称
 */
	public void setTmsVatPassTransportLname(String tmsVatPassTransportLname) {
		this.tmsVatPassTransportLname = tmsVatPassTransportLname;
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
