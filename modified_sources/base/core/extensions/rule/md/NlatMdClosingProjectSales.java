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
@TableName(NlatMdClosingProjectSales.TABLE)


@ModelProperty(comment = "已清算项目销售信息")
public class NlatMdClosingProjectSales extends BaseExternalMDEntity {
	public static final String TABLE = "T_CLOSING_PROJECT_SALES";
	public static final String SEQ = TABLE;
	@TableId(value ="CLOSING_PROJECT_SALESID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "清算项目基本信息标识")
	private String id;

	@TableField("ACC_SALE_AREA")
	@ModelProperty(comment = "累计销售面积")
	private Double accSaleArea;

	@TableField("ACT_PROPERTY_AREA")
	@ModelProperty(comment = "实测建筑面积")
	private Double actPropertyArea;

	@TableField("BASE_BUILDINGNAME")
	@ModelProperty(comment = "楼栋名称")
	private String baseBuildingname;

	@TableField("BASE_PROJECT_CODE")
	@ModelProperty(comment = "项目代码")
	private String baseProjectCode;

	@TableField("BASE_PROJECT_HNAME")
	@ModelProperty(comment = "项目名称")
	private String baseProjectHname;

	@TableField("BASE_PROJECT_REPORTID")
	@ModelProperty(comment = "申报项目ID")
	private String baseProjectReportid;

	@TableField("BASE_PROJECTCODE")
	@ModelProperty(comment = "申报项目代码")
	private String baseProjectcode;

	@TableField("BASE_PROJECTID")
	@ModelProperty(comment = "申报项目标识")
	private String baseProjectid;

	@TableField("BASE_PROJECTNAME")
	@ModelProperty(comment = "项目名称")
	private String baseProjectname;

	@TableField("BASE_STAGE_CODE")
	@ModelProperty(comment = "分期代码")
	private String baseStageCode;

	@TableField("BASE_STAGEID")
	@ModelProperty(comment = "分期ID")
	private String baseStageid;

	@TableField("BASE_STAGENAME")
	@ModelProperty(comment = "分期名称")
	private String baseStagename;

	@TableField("BASE_TAX_PAYERID")
	@ModelProperty(comment = "纳税主体标识")
	private String baseTaxPayerid;

	@TableField("BASE_TAX_PAYERNAME")
	@ModelProperty(comment = "纳税主体名称")
	private String baseTaxPayername;

	@TableField("BASEORGID")
	@ModelProperty(comment = "组织标识")
	private String baseorgid;

	@TableField("BASEORGNAME")
	@ModelProperty(comment = "组织名称")
	private String baseorgname;

	@TableField("BATCH_NO")
	@ModelProperty(comment = "批次号")
	private String batchNo;

	@TableField("BLD_CODE")
	@ModelProperty(comment = "楼栋代码")
	private String bldCode;

	@TableField("BLDNAME")
	@ModelProperty(comment = "楼栋名称")
	private String bldname;

	@TableField("CLOSING_PROJECT_SALESNAME")
	@ModelProperty(comment = "清算项目基本信息名称")
	private String closingProjectSalesname;

	@TableField("COLLECTION_METHOD")
	@ModelProperty(comment = "征收方式")
	private String collectionMethod;

	@TableField("COLLECTION_RATE")
	@ModelProperty(comment = "适用预征率")
	private Double collectionRate;

	@TableField("CURRENT_INCOME")
	@ModelProperty(comment = "当期发生收入（不含税）")
	private Double currentIncome;

	@TableField("CURRENT_SALE_AREA")
	@ModelProperty(comment = "当期销售面积")
	private Double currentSaleArea;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("FILING_FORMAT_SUBTYPE")
	@ModelProperty(comment = "申报业态小类")
	private String filingFormatSubtype;

	@TableField("FILING_FORMAT_TYPE")
	@ModelProperty(comment = "申报业态大类")
	private String filingFormatType;

	@TableField("FORMAT_DETAILNAME")
	@ModelProperty(comment = "明细业态")
	private String formatDetailname;

	@TableField("GROSS_PRESALE_INCOME")
	@ModelProperty(comment = "实际成交金额")
	private Double grossPresaleIncome;

	@TableField("IS_CURRENT_SETTLED")
	@ModelProperty(comment = "是否当期清算")
	private Integer isCurrentSettled;

	@TableField("IS_FINISHED")
	@ModelProperty(comment = "申报完毕状态")
	private Integer isFinished;

	@TableField("IS_LOCKED")
	@ModelProperty(comment = "是否锁定")
	private Integer isLocked;

	@TableField("IS_MATCHED")
	@ModelProperty(comment = "是否匹配")
	private Integer isMatched;

	@TableField("LVAT_FORMATNAME")
	@ModelProperty(comment = "业态分类")
	private String lvatFormatname;

	@TableField("ORG_CODE")
	@ModelProperty(comment = "组织代码")
	private String orgCode;

	@TableField("PERIOD_DESC")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("PERIOD_TYPE")
	@ModelProperty(comment = "期间类型")
	private String periodType;

	@TableField("RELATION_MSG")
	@ModelProperty(comment = "匹配信息")
	private String relationMsg;

	@TableField("ROOM_NAME")
	@ModelProperty(comment = "房间名称")
	private String roomName;

	@TableField("ROOM_STATUS")
	@ModelProperty(comment = "房间状态")
	private String roomStatus;

	@TableField("RULE_PERIODID")
	@ModelProperty(comment = "申报期间管理标识")
	private String rulePeriodid;

	@TableField("SIGN_DATE")
	@ModelProperty(comment = "签约日期")
	private Date signDate;

	@TableField("TAX_BASE_PROJECTNAME")
	@ModelProperty(comment = "税局申报项目名称")
	private String taxBaseProjectname;

	@TableField("TAX_PAYER_CODE")
	@ModelProperty(comment = "纳税人识别号")
	private String taxPayerCode;

	@TableField("TMS_BAS_FILE_IMP_INFID")
	@ModelProperty(comment = "外围系统集成数据文件同步接口头表标识")
	private String tmsBasFileImpInfid;

	@TableField("UNILATERAL_COST")
	@ModelProperty(comment = "单方成本")
	private Double unilateralCost;

	@TableField("UNIT_PRICE")
	@ModelProperty(comment = "单价")
	private Double unitPrice;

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

	/*** 获取AccSaleArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccSaleArea() {
		return accSaleArea;
	}

	/*** 设置AccSaleArea的值
 * @param accSaleArea 双精度浮点数参数
 */
	public void setAccSaleArea(Double accSaleArea) {
		this.accSaleArea = accSaleArea;
	}

	/*** 获取ActPropertyArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getActPropertyArea() {
		return actPropertyArea;
	}

	/*** 设置ActPropertyArea的值
 * @param actPropertyArea 双精度浮点数参数
 */
	public void setActPropertyArea(Double actPropertyArea) {
		this.actPropertyArea = actPropertyArea;
	}

	/*** 获取BaseBuildingname的值
 * @return 返回字符串结果
 */
	public String getBaseBuildingname() {
		return baseBuildingname;
	}

	/*** 设置BaseBuildingname的值
 * @param baseBuildingname 名称
 */
	public void setBaseBuildingname(String baseBuildingname) {
		this.baseBuildingname = baseBuildingname;
	}

	/*** 获取BaseProjectCode的值
 * @return 返回字符串结果
 */
	public String getBaseProjectCode() {
		return baseProjectCode;
	}

	/*** 设置BaseProjectCode的值
 * @param baseProjectCode 代码
 */
	public void setBaseProjectCode(String baseProjectCode) {
		this.baseProjectCode = baseProjectCode;
	}

	/*** 获取BaseProjectHname的值
 * @return 返回字符串结果
 */
	public String getBaseProjectHname() {
		return baseProjectHname;
	}

	/*** 设置BaseProjectHname的值
 * @param baseProjectHname 名称
 */
	public void setBaseProjectHname(String baseProjectHname) {
		this.baseProjectHname = baseProjectHname;
	}

	/*** 获取BaseProjectReportid的值
 * @return 返回字符串结果
 */
	public String getBaseProjectReportid() {
		return baseProjectReportid;
	}

	/*** 设置BaseProjectReportid的值
 * @param baseProjectReportid 唯一标识符字符串
 */
	public void setBaseProjectReportid(String baseProjectReportid) {
		this.baseProjectReportid = baseProjectReportid;
	}

	/*** 获取BaseProjectcode的值
 * @return 返回字符串结果
 */
	public String getBaseProjectcode() {
		return baseProjectcode;
	}

	/*** 设置BaseProjectcode的值
 * @param baseProjectcode 代码
 */
	public void setBaseProjectcode(String baseProjectcode) {
		this.baseProjectcode = baseProjectcode;
	}

	/*** 获取BaseProjectid的值
 * @return 返回字符串结果
 */
	public String getBaseProjectid() {
		return baseProjectid;
	}

	/*** 设置BaseProjectid的值
 * @param baseProjectid 唯一标识符字符串
 */
	public void setBaseProjectid(String baseProjectid) {
		this.baseProjectid = baseProjectid;
	}

	/*** 获取BaseProjectname的值
 * @return 返回字符串结果
 */
	public String getBaseProjectname() {
		return baseProjectname;
	}

	/*** 设置BaseProjectname的值
 * @param baseProjectname 名称
 */
	public void setBaseProjectname(String baseProjectname) {
		this.baseProjectname = baseProjectname;
	}

	/*** 获取BaseStageCode的值
 * @return 返回字符串结果
 */
	public String getBaseStageCode() {
		return baseStageCode;
	}

	/*** 设置BaseStageCode的值
 * @param baseStageCode 代码
 */
	public void setBaseStageCode(String baseStageCode) {
		this.baseStageCode = baseStageCode;
	}

	/*** 获取BaseStageid的值
 * @return 返回字符串结果
 */
	public String getBaseStageid() {
		return baseStageid;
	}

	/*** 设置BaseStageid的值
 * @param baseStageid 唯一标识符字符串
 */
	public void setBaseStageid(String baseStageid) {
		this.baseStageid = baseStageid;
	}

	/*** 获取BaseStagename的值
 * @return 返回字符串结果
 */
	public String getBaseStagename() {
		return baseStagename;
	}

	/*** 设置BaseStagename的值
 * @param baseStagename 名称
 */
	public void setBaseStagename(String baseStagename) {
		this.baseStagename = baseStagename;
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

	/*** 获取BldCode的值
 * @return 返回字符串结果
 */
	public String getBldCode() {
		return bldCode;
	}

	/*** 设置BldCode的值
 * @param bldCode 代码
 */
	public void setBldCode(String bldCode) {
		this.bldCode = bldCode;
	}

	/*** 获取Bldname的值
 * @return 返回字符串结果
 */
	public String getBldname() {
		return bldname;
	}

	/*** 设置Bldname的值
 * @param bldname 名称
 */
	public void setBldname(String bldname) {
		this.bldname = bldname;
	}

	/*** 获取ClosingProjectSalesname的值
 * @return 返回字符串结果
 */
	public String getClosingProjectSalesname() {
		return closingProjectSalesname;
	}

	/*** 设置ClosingProjectSalesname的值
 * @param closingProjectSalesname 名称
 */
	public void setClosingProjectSalesname(String closingProjectSalesname) {
		this.closingProjectSalesname = closingProjectSalesname;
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

	/*** 获取CollectionRate的值
 * @return 返回双精度浮点数结果
 */
	public Double getCollectionRate() {
		return collectionRate;
	}

	/*** 设置CollectionRate的值
 * @param collectionRate 双精度浮点数参数
 */
	public void setCollectionRate(Double collectionRate) {
		this.collectionRate = collectionRate;
	}

	/*** 获取CurrentIncome的值
 * @return 返回双精度浮点数结果
 */
	public Double getCurrentIncome() {
		return currentIncome;
	}

	/*** 设置CurrentIncome的值
 * @param currentIncome 双精度浮点数参数
 */
	public void setCurrentIncome(Double currentIncome) {
		this.currentIncome = currentIncome;
	}

	/*** 获取CurrentSaleArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getCurrentSaleArea() {
		return currentSaleArea;
	}

	/*** 设置CurrentSaleArea的值
 * @param currentSaleArea 双精度浮点数参数
 */
	public void setCurrentSaleArea(Double currentSaleArea) {
		this.currentSaleArea = currentSaleArea;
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

	/*** 获取FilingFormatSubtype的值
 * @return 返回字符串结果
 */
	public String getFilingFormatSubtype() {
		return filingFormatSubtype;
	}

	/*** 设置FilingFormatSubtype的值
 * @param filingFormatSubtype 类型
 */
	public void setFilingFormatSubtype(String filingFormatSubtype) {
		this.filingFormatSubtype = filingFormatSubtype;
	}

	/*** 获取FilingFormatType的值
 * @return 返回字符串结果
 */
	public String getFilingFormatType() {
		return filingFormatType;
	}

	/*** 设置FilingFormatType的值
 * @param filingFormatType 类型
 */
	public void setFilingFormatType(String filingFormatType) {
		this.filingFormatType = filingFormatType;
	}

	/*** 获取FormatDetailname的值
 * @return 返回字符串结果
 */
	public String getFormatDetailname() {
		return formatDetailname;
	}

	/*** 设置FormatDetailname的值
 * @param formatDetailname 名称
 */
	public void setFormatDetailname(String formatDetailname) {
		this.formatDetailname = formatDetailname;
	}

	/*** 获取GrossPresaleIncome的值
 * @return 返回双精度浮点数结果
 */
	public Double getGrossPresaleIncome() {
		return grossPresaleIncome;
	}

	/*** 设置GrossPresaleIncome的值
 * @param grossPresaleIncome 双精度浮点数参数
 */
	public void setGrossPresaleIncome(Double grossPresaleIncome) {
		this.grossPresaleIncome = grossPresaleIncome;
	}

	/*** 获取IsCurrentSettled的值
 * @return 返回整数结果
 */
	public Integer getIsCurrentSettled() {
		return isCurrentSettled;
	}

	/*** 设置IsCurrentSettled的值
 * @param isCurrentSettled 集合数据
 */
	public void setIsCurrentSettled(Integer isCurrentSettled) {
		this.isCurrentSettled = isCurrentSettled;
	}

	/*** 获取IsFinished的值
 * @return 返回整数结果
 */
	public Integer getIsFinished() {
		return isFinished;
	}

	/*** 设置IsFinished的值
 * @param isFinished 整数参数
 */
	public void setIsFinished(Integer isFinished) {
		this.isFinished = isFinished;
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

	/*** 获取LvatFormatname的值
 * @return 返回字符串结果
 */
	public String getLvatFormatname() {
		return lvatFormatname;
	}

	/*** 设置LvatFormatname的值
 * @param lvatFormatname 名称
 */
	public void setLvatFormatname(String lvatFormatname) {
		this.lvatFormatname = lvatFormatname;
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

	/*** 获取RoomName的值
 * @return 返回字符串结果
 */
	public String getRoomName() {
		return roomName;
	}

	/*** 设置RoomName的值
 * @param roomName 名称
 */
	public void setRoomName(String roomName) {
		this.roomName = roomName;
	}

	/*** 获取RoomStatus的值
 * @return 返回字符串结果
 */
	public String getRoomStatus() {
		return roomStatus;
	}

	/*** 设置RoomStatus的值
 * @param roomStatus 状态
 */
	public void setRoomStatus(String roomStatus) {
		this.roomStatus = roomStatus;
	}

	/*** 获取RulePeriodid的值
 * @return 返回字符串结果
 */
	public String getRulePeriodid() {
		return rulePeriodid;
	}

	/*** 设置RulePeriodid的值
 * @param rulePeriodid 唯一标识符字符串
 */
	public void setRulePeriodid(String rulePeriodid) {
		this.rulePeriodid = rulePeriodid;
	}

	/*** 获取SignDate的值
 * @return 返回Date类型的对象
 */
	public Date getSignDate() {
		return signDate;
	}

	/*** 设置SignDate的值
 * @param signDate 日期时间
 */
	public void setSignDate(Date signDate) {
		this.signDate = signDate;
	}

	/*** 获取TaxBaseProjectname的值
 * @return 返回字符串结果
 */
	public String getTaxBaseProjectname() {
		return taxBaseProjectname;
	}

	/*** 设置TaxBaseProjectname的值
 * @param taxBaseProjectname 名称
 */
	public void setTaxBaseProjectname(String taxBaseProjectname) {
		this.taxBaseProjectname = taxBaseProjectname;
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

	/*** 获取UnilateralCost的值
 * @return 返回双精度浮点数结果
 */
	public Double getUnilateralCost() {
		return unilateralCost;
	}

	/*** 设置UnilateralCost的值
 * @param unilateralCost 双精度浮点数参数
 */
	public void setUnilateralCost(Double unilateralCost) {
		this.unilateralCost = unilateralCost;
	}

	/*** 获取UnitPrice的值
 * @return 返回双精度浮点数结果
 */
	public Double getUnitPrice() {
		return unitPrice;
	}

	/*** 设置UnitPrice的值
 * @param unitPrice 双精度浮点数参数
 */
	public void setUnitPrice(Double unitPrice) {
		this.unitPrice = unitPrice;
	}

}
