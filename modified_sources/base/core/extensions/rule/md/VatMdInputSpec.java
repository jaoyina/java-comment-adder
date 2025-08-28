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
@TableName(VatMdInputSpec.TABLE)


@ModelProperty(comment = "进项转出发票台账")
public class VatMdInputSpec extends BaseExternalMDEntity {
	public static final String TABLE = "T_TMS_VAT_INPUT_SPEC_INV_L";
	public static final String SEQ = TABLE;
	@TableId(value="TMS_VAT_INPUT_SPEC_INV_LID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "进项转出发票台账标识")
	private String id;

	@TableField("CERTIFICATE_NUMBER")
	@ModelProperty(comment = "凭证号")
	private String certificateNumber;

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

	@TableField("PERIOD")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("POSTING_DATE")
	@ModelProperty(comment = "凭证日期")
	private Date postingDate;

	@TableField("PROFIT_CENTER")
	@ModelProperty(comment = "利润中心")
	private String profitCenter;

	@TableField("REMARK")
	@ModelProperty(comment = "文本")
	private String remark;

	@TableField("RPT_LINE_CODE")
	@ModelProperty(comment = "税务科目编码")
	private String rptLineCode;

	@TableField("TAX_AMOUNT")
	@ModelProperty(comment = "税额")
	private Double taxAmount;

	@TableField("TAX_RETURN_AMOUNT")
	@ModelProperty(comment = "本期转出税额")
	private Double taxReturnAmount;

	@TableField("TMS_BAS_FILE_IMP_INFID")
	@ModelProperty(comment = "外围系统集成数据文件同步接口头表标识")
	private String tmsBasFileImpInfid;

	@TableField("TMS_VAT_INPUT_SPEC_INV_LNAME")
	@ModelProperty(comment = "进项转出发票台账名称")
	private String tmsVatInputSpecInvLname;

	@TableField("TURN_OUT_NATURE")
	@ModelProperty(comment = "转出性质")
	private String turnOutNature;

	@TableField("TURN_OUT_TYPE")
	@ModelProperty(comment = "转出类型")
	private String turnOutType;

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

	/*** 获取CertificateNumber的值
 * @return 返回字符串结果
 */
	public String getCertificateNumber() {
		return certificateNumber;
	}

	/*** 设置CertificateNumber的值
 * @param certificateNumber 字符串参数
 */
	public void setCertificateNumber(String certificateNumber) {
		this.certificateNumber = certificateNumber;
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

	/*** 获取TaxReturnAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getTaxReturnAmount() {
		return taxReturnAmount;
	}

	/*** 设置TaxReturnAmount的值
 * @param taxReturnAmount 双精度浮点数参数
 */
	public void setTaxReturnAmount(Double taxReturnAmount) {
		this.taxReturnAmount = taxReturnAmount;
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

	/*** 获取TmsVatInputSpecInvLname的值
 * @return 返回字符串结果
 */
	public String getTmsVatInputSpecInvLname() {
		return tmsVatInputSpecInvLname;
	}

	/*** 设置TmsVatInputSpecInvLname的值
 * @param tmsVatInputSpecInvLname 名称
 */
	public void setTmsVatInputSpecInvLname(String tmsVatInputSpecInvLname) {
		this.tmsVatInputSpecInvLname = tmsVatInputSpecInvLname;
	}

	/*** 获取TurnOutNature的值
 * @return 返回字符串结果
 */
	public String getTurnOutNature() {
		return turnOutNature;
	}

	/*** 设置TurnOutNature的值
 * @param turnOutNature 字符串参数
 */
	public void setTurnOutNature(String turnOutNature) {
		this.turnOutNature = turnOutNature;
	}

	/*** 获取TurnOutType的值
 * @return 返回字符串结果
 */
	public String getTurnOutType() {
		return turnOutType;
	}

	/*** 设置TurnOutType的值
 * @param turnOutType 类型
 */
	public void setTurnOutType(String turnOutType) {
		this.turnOutType = turnOutType;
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
