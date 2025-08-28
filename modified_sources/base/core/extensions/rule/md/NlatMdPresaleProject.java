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
@TableName(NlatMdPresaleProject.TABLE)
@ModelProperty(comment = "收款明细表基本信息")
public class NlatMdPresaleProject extends BaseExternalMDEntity {
	public static final String TABLE = "T_PRESALE_PROJECT";
	public static final String SEQ = TABLE;
	@TableId(value="PRESALE_PROJECTID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "项目预售基本信息台账标识")
	private String id;

	@TableField("ACCUM_ADJAREA_AMOUNT_D")
	@ModelProperty(comment = "本期累计已补退面积差款")
	private Double accumAdjareaAmountD;

	@TableField("ACCUM_ADJAREA_AMOUNT_DL")
	@ModelProperty(comment = "上期累计已补退面积差款")
	private Double accumAdjareaAmountDl;

	@TableField("ACCUM_ADJAREA_AMOUNT_S")
	@ModelProperty(comment = "本期累计应补退面积差款")
	private Double accumAdjareaAmountS;

	@TableField("ACCUM_ADJAREA_AMOUNT_SL")
	@ModelProperty(comment = "上期累计应补退面积差款")
	private Double accumAdjareaAmountSl;

	@TableField("ACCUM_RECEIVE_INCOME")
	@ModelProperty(comment = "本期累计收款金额")
	private Double accumReceiveIncome;

	@TableField("ACCUM_RECEIVE_INCOME_L")
	@ModelProperty(comment = "上期累计收款金额")
	private Double accumReceiveIncomeL;

	@TableField("ACCUM_RECEIVED_INCOME")
	@ModelProperty(comment = "本期累计收款金额")
	private Double accumReceivedIncome;

	@TableField("ACT_PROPERTY_AREA")
	@ModelProperty(comment = "实测建筑面积")
	private Double actPropertyArea;

	@TableField("ACT_UNIT_CONSTRA_AREA")
	@ModelProperty(comment = "实测套内面积")
	private Double actUnitConstraArea;

	@TableField("ADJAREA_AMOUNT_D")
	@ModelProperty(comment = "本期已补退面积差款")
	private Double adjareaAmountD;

	@TableField("ADJAREA_AMOUNT_S")
	@ModelProperty(comment = "本期应补退面积差款")
	private Double adjareaAmountS;

	@TableField("AMOUNT_TYPE")
	@ModelProperty(comment = "款项类型")
	private String amountType;

	@TableField("ATTRIBUTE1")
	@ModelProperty(comment = "非单元收款-本期累计待退款")
	private Double attribute1;

	@TableField("ATTRIBUTE2")
	@ModelProperty(comment = "非单元收款-本期累计违约金")
	private Double attribute2;

	@TableField("ATTRIBUTE3")
	@ModelProperty(comment = "非单元收款-本期累计无头款")
	private Double attribute3;

	@TableField("ATTRIBUTE4")
	@ModelProperty(comment = "非单元收款-上期累计待退款")
	private Double attribute4;

	@TableField("ATTRIBUTE5")
	@ModelProperty(comment = "非单元收款-上期累计违约金")
	private Double attribute5;

	@TableField("ATTRIBUTE6")
	@ModelProperty(comment = "非单元收款-上期累计无头款")
	private Double attribute6;

	@TableField("ATTRIBUTE7")
	@ModelProperty(comment = "拓展字段7")
	private String attribute7;

	@TableField("ATTRIBUTE8")
	@ModelProperty(comment = "拓展字段8")
	private String attribute8;

	@TableField("ATTRIBUTE9")
	@ModelProperty(comment = "拓展字段9")
	private String attribute9;

	@TableField("AVAILABLE_PROPERTY_AREA")
	@ModelProperty(comment = "签约面积")
	private Double availablePropertyArea;

	@TableField("BASE_BUILDINGCODE")
	@ModelProperty(comment = "楼栋编码")
	private String baseBuildingcode;

	@TableField("BASE_BUILDINGID")
	@ModelProperty(comment = "楼栋ID")
	private String baseBuildingid;

	@TableField("BASE_BUILDINGNAME")
	@ModelProperty(comment = "楼栋名称")
	private String baseBuildingname;

	@TableField("BASE_HOUSEID")
	@ModelProperty(comment = "房间基础表标识")
	private String baseHouseid;

	@TableField("BASE_PROJECT_CODE")
	@ModelProperty(comment = "项目编码")
	private String baseProjectCode;

	@TableField("BASE_PROJECT_HCODE")
	@ModelProperty(comment = "项目编码")
	private String baseProjectHcode;

	@TableField("BASE_PROJECT_HNAME")
	@ModelProperty(comment = "项目名称")
	private String baseProjectHname;

	@TableField("BASE_PROJECT_REPORTID")
	@ModelProperty(comment = "申报项目标识")
	private String baseProjectReportid;

	@TableField("BASE_PROJECT_REPORTNAME")
	@ModelProperty(comment = "税局申报项目名称")
	private String baseProjectReportname;

	@TableField("BASE_PROJECTCODE")
	@ModelProperty(comment = "项目编码")
	private String baseProjectcode;

	@TableField("BASE_PROJECTID")
	@ModelProperty(comment = "申报项目标识")
	private String baseProjectid;

	@TableField("BASE_PROJECTNAME")
	@ModelProperty(comment = "项目名称")
	private String baseProjectname;

	@TableField("BASE_STAGE_CODE")
	@ModelProperty(comment = "分期编码")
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

	@TableField("BLDCODE")
	@ModelProperty(comment = "楼栋编码")
	private String bldcode;

	@TableField("BLDFULLNAME")
	@ModelProperty(comment = "楼栋描述")
	private String bldfullname;

	@TableField("BLDGUID")
	@ModelProperty(comment = "楼栋ID")
	private String bldguid;

	@TableField("BLDNAME")
	@ModelProperty(comment = "楼栋名称")
	private String bldname;

	@TableField("BRIGHT_SOURCE_PROJECT")
	@ModelProperty(comment = "项目名称")
	private String brightSourceProject;

	@TableField("CARRIED_OVER_AMOUNT")
	@ModelProperty(comment = "本期结转收入")
	private Double carriedOverAmount;

	@TableField("CLIENT_NAME")
	@ModelProperty(comment = "客户名称")
	private String clientName;

	@TableField("COLLECTION_METHOD")
	@ModelProperty(comment = "征收方式")
	private String collectionMethod;

	@TableField("COLLECTION_RATE")
	@ModelProperty(comment = "实测版预征率")
	private Double collectionRate;

	@TableField("COLLECTION_TAX_RATE")
	@ModelProperty(comment = "征收税率")
	private String collectionTaxRate;

	@TableField("COMPANY_NAME")
	@ModelProperty(comment = "公司名称")
	private String companyName;

	@TableField("CUR_RECOUP_AMOUNT")
	@ModelProperty(comment = "本期收款金额")
	private Double curRecoupAmount;

	@TableField("CUR_RECOUP_AMOUNT_EXCLUDE_TAX")
	@ModelProperty(comment = "本期收款金额（不含税）")
	private Double curRecoupAmountExcludeTax;

	@TableField("DELETED_FLAG")
	@ModelProperty(comment = "删除标记(0: NON-DELETED, 1: DELETED)")
	private String deletedFlag;

	@TableField("DELETEDTIME")
	@ModelProperty(comment = "删除时间")
	private Date deletedtime;

	@TableField("DELETEMAN")
	@ModelProperty(comment = "删除人")
	private String deleteman;

	@TableField("DELIVERY_DATE")
	@ModelProperty(comment = "交付日期")
	private Date deliveryDate;

	@TableField("FILING_FORMAT_SUBTYPE")
	@ModelProperty(comment = "实测版申报业态小类")
	private String filingFormatSubtype;

	@TableField("FILING_FORMAT_TYPE")
	@ModelProperty(comment = "实测版申报业态大类")
	private String filingFormatType;

	@TableField("FILING_FORMATID")
	@ModelProperty(comment = "明细业态ID")
	private String filingFormatid;

	@TableField("FLOOR_AREA")
	@ModelProperty(comment = "地上建筑面积")
	private Double floorArea;

	@TableField("FLOOR_NUM")
	@ModelProperty(comment = "楼层")
	private String floorNum;

	@TableField("FORMAT_DETAIL_CODE")
	@ModelProperty(comment = "明细业态编码")
	private String formatDetailCode;

	@TableField("FORMAT_DETAIL_TYPE")
	@ModelProperty(comment = "业态类别")
	private String formatDetailType;

	@TableField("FORMAT_DETAILNAME")
	@ModelProperty(comment = "明细业态名称")
	private String formatDetailname;

	@TableField("GROSS_PRESALE_INCOME")
	@ModelProperty(comment = "合同结算金额（含税）")
	private Double grossPresaleIncome;

	@TableField("HEADLESS_AMOUNT")
	@ModelProperty(comment = "非单元收款-本期无头款")
	private Double headlessAmount;

	@TableField("HIS_REC_DATE")
	@ModelProperty(comment = "历史收款日期")
	private Date hisRecDate;

	@TableField("INCOME_CARRIED_AMOUNT")
	@ModelProperty(comment = "本期累计结转收入")
	private Double incomeCarriedAmount;

	@TableField("INCOME_CARRIED_AMOUNT_L")
	@ModelProperty(comment = "上期累计结转收入")
	private Double incomeCarriedAmountL;

	@TableField("INCOME_CARRIED_DATE")
	@ModelProperty(comment = "收入结转日期")
	private Date incomeCarriedDate;

	@TableField("INVOICE_AMOUNT")
	@ModelProperty(comment = "发票金额")
	private String invoiceAmount;

	@TableField("INVOICE_DATE")
	@ModelProperty(comment = "发票日期")
	private String invoiceDate;

	@TableField("INVOICE_NUMBER")
	@ModelProperty(comment = "发票号码")
	private String invoiceNumber;

	@TableField("IS_ADVANCE_FAPIAO")
	@ModelProperty(comment = "本期是否提前开票")
	private Integer isAdvanceFapiao;

	@TableField("IS_CURRENT_DELIVERED")
	@ModelProperty(comment = "是否当期结转")
	private Integer isCurrentDelivered;

	@TableField("IS_CURRENT_SETTLED")
	@ModelProperty(comment = "是否当期清算")
	private Integer isCurrentSettled;

	@TableField("IS_FIRST_CHANGE")
	@ModelProperty(comment = "业态是否第一次变更")
	private Integer isFirstChange;

	@TableField("IS_LOCKED")
	@ModelProperty(comment = "是否锁定")
	private Integer isLocked;

	@TableField("IS_MATCHED")
	@ModelProperty(comment = "是否匹配")
	private Integer isMatched;

	@TableField("IS_PRE_NLAT_BASE")
	@ModelProperty(comment = "本期是否预缴土地增值税")
	private Integer isPreNlatBase;

	@TableField("IS_PREEIT_BASE")
	@ModelProperty(comment = "本期是否预缴所得税")
	private Integer isPreeitBase;

	@TableField("IS_PRENLAT_BASE")
	@ModelProperty(comment = "本期是否预缴土地增值税")
	private Integer isPrenlatBase;

	@TableField("IS_PREVAT_BASE")
	@ModelProperty(comment = "本期是否预缴增值税")
	private Integer isPrevatBase;

	@TableField("LATE_FEE_AMOUNT")
	@ModelProperty(comment = "非单元收款-本期违约金")
	private Double lateFeeAmount;

	@TableField("LVAT_FILINGID")
	@ModelProperty(comment = "土地增值税申报标识")
	private String lvatFilingId;

	@TableField("NON_MORTGAGE")
	@ModelProperty(comment = "本期应收款非按揭部分")
	private Double nonMortgage;

	@TableField("ORG_CODE")
	@ModelProperty(comment = "组织代码")
	private String orgCode;

	@TableField("PERIOD_DESC")
	@ModelProperty(comment = "期间")
	private String period;

	@TableField("PERIOD_TYPE")
	@ModelProperty(comment = "期间类型")
	private String periodType;

	@TableField("PRE_COLLECTION_RATE")
	@ModelProperty(comment = "预测版预征率")
	private Double preCollectionRate;

	@TableField("PRE_FILING_FORMAT_SUBTYPE")
	@ModelProperty(comment = "预测版申报业态小类")
	private String preFilingFormatSubtype;

	@TableField("PRE_FILING_FORMAT_TYPE")
	@ModelProperty(comment = "预测版申报业态大类")
	private String preFilingFormatType;

	@TableField("PRE_PROPERTY_AREA")
	@ModelProperty(comment = "预测建筑面积")
	private Double prePropertyArea;

	@TableField("PRE_UNIT_CONSTRA_AREA")
	@ModelProperty(comment = "预测套内面积")
	private Double preUnitConstraArea;

	@TableField("PRESALE_PROJECTNAME")
	@ModelProperty(comment = "项目预售基本信息台账名称")
	private String presaleProjectname;

	@TableField("PROFIT_RATE")
	@ModelProperty(comment = "计税利润率")
	private Double profitRate;

	@TableField("PROJECT_STAGE")
	@ModelProperty(comment = "分期名称")
	private String projectStage;

	@TableField("RECORD_DATE")
	@ModelProperty(comment = "竣工备案日期")
	private Date recordDate;

	@TableField("REFUNDED_AMOUNT")
	@ModelProperty(comment = "非单元收款-本期待退款")
	private Double refundedAmount;

	@TableField("RELATION_MSG")
	@ModelProperty(comment = "匹配信息")
	private String relationMsg;

	@TableField("ROOM_CODE")
	@ModelProperty(comment = "房间编码")
	private String roomCode;

	@TableField("ROOM_NAME")
	@ModelProperty(comment = "房间名称")
	private String roomName;

	@TableField("ROOM_NUM")
	@ModelProperty(comment = "房间序号（删）")
	private String roomNum;

	@TableField("ROOM_STATUS")
	@ModelProperty(comment = "房间状态")
	private String roomStatus;

	@TableField("RULE_PERIODID")
	@ModelProperty(comment = "申报期间管理标识")
	private String rulePeriodid;

	@TableField("SIGN_DATE")
	@ModelProperty(comment = "签约日期")
	private Date signDate;

	@TableField("TAX_BASE")
	@ModelProperty(comment = "预缴土增税税基")
	private String taxBase;

	@TableField("TAX_BASE_PROJECTNAME")
	@ModelProperty(comment = "税局申报项目名称")
	private String taxBaseProjectname;

	@TableField("TAX_PAYER_CODE")
	@ModelProperty(comment = "纳税人识别号")
	private String taxPayerCode;

	@TableField("TMS_BAS_FILE_IMP_INFID")
	@ModelProperty(comment = "外围系统集成数据文件同步接口头表标识")
	private String tmsBasFileImpInfid;

	@TableField("UNIT_PRICE")
	@ModelProperty(comment = "单价")
	private Double unitPrice;

	@TableField("VAT_TAX_RATE")
	@ModelProperty(comment = "款项税率")
	private Double vatTaxRate;

	@TableField("VAT_FILING_ID")
	@ModelProperty(comment = "增值税纳税申报表头ID")
	private String vatFilingId;

	@TableField("FILING_ID")
	@ModelProperty(comment = "EIT_FILING标识")
	private String filingId;

	@TableField("HOUSE_TYPE")
	@ModelProperty(comment = "房间类型")
	private String houseType;

	@TableField("DELIVERY_PERIOD")
	@ModelProperty(comment = "所得税计税期间")
	private String deliveryPeriod;
	
	@TableField("S_DELIVERY_PERIOD")
	@ModelProperty(comment = "所得税汇缴计税期间")
	private String sDeliveryPeriod;
	
	
	
	
	@TableField("COLLECTION_RATE_D")
	@ModelProperty(comment = "实测版预征率")
	private Double collectionRateD;
	
	
	@TableField("FILING_FORMAT_SUBTYPE_D")
	@ModelProperty(comment = "实测版申报业态小类")
	private String filingFormatSubtypeD;
	
	
	@TableField("FILING_FORMAT_TYPE_D")
	@ModelProperty(comment = "实测版申报业态大类")
	private String filingFormatTypeD;

	/*** 获取CollectionRateD的值
 * @return 返回双精度浮点数结果
 */
	public Double getCollectionRateD() {
		return collectionRateD;
	}

	/*** 设置CollectionRateD的值
 * @param collectionRateD 双精度浮点数参数
 */
	public void setCollectionRateD(Double collectionRateD) {
		this.collectionRateD = collectionRateD;
	}

	/*** 获取FilingFormatSubtypeD的值
 * @return 返回字符串结果
 */
	public String getFilingFormatSubtypeD() {
		return filingFormatSubtypeD;
	}

	/*** 设置FilingFormatSubtypeD的值
 * @param filingFormatSubtypeD 类型
 */
	public void setFilingFormatSubtypeD(String filingFormatSubtypeD) {
		this.filingFormatSubtypeD = filingFormatSubtypeD;
	}

	/*** 获取FilingFormatTypeD的值
 * @return 返回字符串结果
 */
	public String getFilingFormatTypeD() {
		return filingFormatTypeD;
	}

	/*** 设置FilingFormatTypeD的值
 * @param filingFormatTypeD 类型
 */
	public void setFilingFormatTypeD(String filingFormatTypeD) {
		this.filingFormatTypeD = filingFormatTypeD;
	}

	/*** 获取sDeliveryPeriod的值
 * @return 返回字符串结果
 */
	public String getsDeliveryPeriod() {
		return sDeliveryPeriod;
	}

	/*** 设置sDeliveryPeriod的值
 * @param sDeliveryPeriod 字符串参数
 */
	public void setsDeliveryPeriod(String sDeliveryPeriod) {
		this.sDeliveryPeriod = sDeliveryPeriod;
	}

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

	/*** 获取AccumAdjareaAmountD的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumAdjareaAmountD() {
		return accumAdjareaAmountD;
	}

	/*** 设置AccumAdjareaAmountD的值
 * @param accumAdjareaAmountD 双精度浮点数参数
 */
	public void setAccumAdjareaAmountD(Double accumAdjareaAmountD) {
		this.accumAdjareaAmountD = accumAdjareaAmountD;
	}

	/*** 获取AccumAdjareaAmountDl的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumAdjareaAmountDl() {
		return accumAdjareaAmountDl;
	}

	/*** 设置AccumAdjareaAmountDl的值
 * @param accumAdjareaAmountDl 双精度浮点数参数
 */
	public void setAccumAdjareaAmountDl(Double accumAdjareaAmountDl) {
		this.accumAdjareaAmountDl = accumAdjareaAmountDl;
	}

	/*** 获取AccumAdjareaAmountS的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumAdjareaAmountS() {
		return accumAdjareaAmountS;
	}

	/*** 设置AccumAdjareaAmountS的值
 * @param accumAdjareaAmountS 双精度浮点数参数
 */
	public void setAccumAdjareaAmountS(Double accumAdjareaAmountS) {
		this.accumAdjareaAmountS = accumAdjareaAmountS;
	}

	/*** 获取AccumAdjareaAmountSl的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumAdjareaAmountSl() {
		return accumAdjareaAmountSl;
	}

	/*** 设置AccumAdjareaAmountSl的值
 * @param accumAdjareaAmountSl 双精度浮点数参数
 */
	public void setAccumAdjareaAmountSl(Double accumAdjareaAmountSl) {
		this.accumAdjareaAmountSl = accumAdjareaAmountSl;
	}

	/*** 获取AccumReceiveIncome的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumReceiveIncome() {
		return accumReceiveIncome;
	}

	/*** 设置AccumReceiveIncome的值
 * @param accumReceiveIncome 双精度浮点数参数
 */
	public void setAccumReceiveIncome(Double accumReceiveIncome) {
		this.accumReceiveIncome = accumReceiveIncome;
	}

	/*** 获取AccumReceiveIncomeL的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumReceiveIncomeL() {
		return accumReceiveIncomeL;
	}

	/*** 设置AccumReceiveIncomeL的值
 * @param accumReceiveIncomeL 双精度浮点数参数
 */
	public void setAccumReceiveIncomeL(Double accumReceiveIncomeL) {
		this.accumReceiveIncomeL = accumReceiveIncomeL;
	}

	/*** 获取AccumReceivedIncome的值
 * @return 返回双精度浮点数结果
 */
	public Double getAccumReceivedIncome() {
		return accumReceivedIncome;
	}

	/*** 设置AccumReceivedIncome的值
 * @param accumReceivedIncome 双精度浮点数参数
 */
	public void setAccumReceivedIncome(Double accumReceivedIncome) {
		this.accumReceivedIncome = accumReceivedIncome;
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

	/*** 获取ActUnitConstraArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getActUnitConstraArea() {
		return actUnitConstraArea;
	}

	/*** 设置ActUnitConstraArea的值
 * @param actUnitConstraArea 双精度浮点数参数
 */
	public void setActUnitConstraArea(Double actUnitConstraArea) {
		this.actUnitConstraArea = actUnitConstraArea;
	}

	/*** 获取AdjareaAmountD的值
 * @return 返回双精度浮点数结果
 */
	public Double getAdjareaAmountD() {
		return adjareaAmountD;
	}

	/*** 设置AdjareaAmountD的值
 * @param adjareaAmountD 双精度浮点数参数
 */
	public void setAdjareaAmountD(Double adjareaAmountD) {
		this.adjareaAmountD = adjareaAmountD;
	}

	/*** 获取AdjareaAmountS的值
 * @return 返回双精度浮点数结果
 */
	public Double getAdjareaAmountS() {
		return adjareaAmountS;
	}

	/*** 设置AdjareaAmountS的值
 * @param adjareaAmountS 双精度浮点数参数
 */
	public void setAdjareaAmountS(Double adjareaAmountS) {
		this.adjareaAmountS = adjareaAmountS;
	}

	/*** 获取AmountType的值
 * @return 返回字符串结果
 */
	public String getAmountType() {
		return amountType;
	}

	/*** 设置AmountType的值
 * @param amountType 类型
 */
	public void setAmountType(String amountType) {
		this.amountType = amountType;
	}

	/*** 获取Attribute1的值
 * @return 返回双精度浮点数结果
 */
	public Double getAttribute1() {
		return attribute1;
	}

	/*** 设置Attribute1的值
 * @param attribute1 双精度浮点数参数
 */
	public void setAttribute1(Double attribute1) {
		this.attribute1 = attribute1;
	}

	/*** 获取Attribute2的值
 * @return 返回双精度浮点数结果
 */
	public Double getAttribute2() {
		return attribute2;
	}

	/*** 设置Attribute2的值
 * @param attribute2 双精度浮点数参数
 */
	public void setAttribute2(Double attribute2) {
		this.attribute2 = attribute2;
	}

	/*** 获取Attribute3的值
 * @return 返回双精度浮点数结果
 */
	public Double getAttribute3() {
		return attribute3;
	}

	/*** 设置Attribute3的值
 * @param attribute3 双精度浮点数参数
 */
	public void setAttribute3(Double attribute3) {
		this.attribute3 = attribute3;
	}

	/*** 获取Attribute4的值
 * @return 返回双精度浮点数结果
 */
	public Double getAttribute4() {
		return attribute4;
	}

	/*** 设置Attribute4的值
 * @param attribute4 双精度浮点数参数
 */
	public void setAttribute4(Double attribute4) {
		this.attribute4 = attribute4;
	}

	/*** 获取Attribute5的值
 * @return 返回双精度浮点数结果
 */
	public Double getAttribute5() {
		return attribute5;
	}

	/*** 设置Attribute5的值
 * @param attribute5 双精度浮点数参数
 */
	public void setAttribute5(Double attribute5) {
		this.attribute5 = attribute5;
	}

	/*** 获取Attribute6的值
 * @return 返回双精度浮点数结果
 */
	public Double getAttribute6() {
		return attribute6;
	}

	/*** 设置Attribute6的值
 * @param attribute6 双精度浮点数参数
 */
	public void setAttribute6(Double attribute6) {
		this.attribute6 = attribute6;
	}

	/*** 获取Attribute7的值
 * @return 返回字符串结果
 */
	public String getAttribute7() {
		return attribute7;
	}

	/*** 设置Attribute7的值
 * @param attribute7 字符串参数
 */
	public void setAttribute7(String attribute7) {
		this.attribute7 = attribute7;
	}

	/*** 获取Attribute8的值
 * @return 返回字符串结果
 */
	public String getAttribute8() {
		return attribute8;
	}

	/*** 设置Attribute8的值
 * @param attribute8 字符串参数
 */
	public void setAttribute8(String attribute8) {
		this.attribute8 = attribute8;
	}

	/*** 获取Attribute9的值
 * @return 返回字符串结果
 */
	public String getAttribute9() {
		return attribute9;
	}

	/*** 设置Attribute9的值
 * @param attribute9 字符串参数
 */
	public void setAttribute9(String attribute9) {
		this.attribute9 = attribute9;
	}

	/*** 获取AvailablePropertyArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getAvailablePropertyArea() {
		return availablePropertyArea;
	}

	/*** 设置AvailablePropertyArea的值
 * @param availablePropertyArea 双精度浮点数参数
 */
	public void setAvailablePropertyArea(Double availablePropertyArea) {
		this.availablePropertyArea = availablePropertyArea;
	}

	/*** 获取BaseBuildingcode的值
 * @return 返回字符串结果
 */
	public String getBaseBuildingcode() {
		return baseBuildingcode;
	}

	/*** 设置BaseBuildingcode的值
 * @param baseBuildingcode 代码
 */
	public void setBaseBuildingcode(String baseBuildingcode) {
		this.baseBuildingcode = baseBuildingcode;
	}

	/*** 获取BaseBuildingid的值
 * @return 返回字符串结果
 */
	public String getBaseBuildingid() {
		return baseBuildingid;
	}

	/*** 设置BaseBuildingid的值
 * @param baseBuildingid 唯一标识符字符串
 */
	public void setBaseBuildingid(String baseBuildingid) {
		this.baseBuildingid = baseBuildingid;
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

	/*** 获取BaseHouseid的值
 * @return 返回字符串结果
 */
	public String getBaseHouseid() {
		return baseHouseid;
	}

	/*** 设置BaseHouseid的值
 * @param baseHouseid 唯一标识符字符串
 */
	public void setBaseHouseid(String baseHouseid) {
		this.baseHouseid = baseHouseid;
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

	/*** 获取BaseProjectHcode的值
 * @return 返回字符串结果
 */
	public String getBaseProjectHcode() {
		return baseProjectHcode;
	}

	/*** 设置BaseProjectHcode的值
 * @param baseProjectHcode 代码
 */
	public void setBaseProjectHcode(String baseProjectHcode) {
		this.baseProjectHcode = baseProjectHcode;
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

	/*** 获取BaseProjectReportname的值
 * @return 返回字符串结果
 */
	public String getBaseProjectReportname() {
		return baseProjectReportname;
	}

	/*** 设置BaseProjectReportname的值
 * @param baseProjectReportname 名称
 */
	public void setBaseProjectReportname(String baseProjectReportname) {
		this.baseProjectReportname = baseProjectReportname;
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

	/*** 获取Bldcode的值
 * @return 返回字符串结果
 */
	public String getBldcode() {
		return bldcode;
	}

	/*** 设置Bldcode的值
 * @param bldcode 代码
 */
	public void setBldcode(String bldcode) {
		this.bldcode = bldcode;
	}

	/*** 获取Bldfullname的值
 * @return 返回字符串结果
 */
	public String getBldfullname() {
		return bldfullname;
	}

	/*** 设置Bldfullname的值
 * @param bldfullname 名称
 */
	public void setBldfullname(String bldfullname) {
		this.bldfullname = bldfullname;
	}

	/*** 获取Bldguid的值
 * @return 返回字符串结果
 */
	public String getBldguid() {
		return bldguid;
	}

	/*** 设置Bldguid的值
 * @param bldguid 唯一标识符字符串
 */
	public void setBldguid(String bldguid) {
		this.bldguid = bldguid;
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

	/*** 获取BrightSourceProject的值
 * @return 返回字符串结果
 */
	public String getBrightSourceProject() {
		return brightSourceProject;
	}

	/*** 设置BrightSourceProject的值
 * @param brightSourceProject 字符串参数
 */
	public void setBrightSourceProject(String brightSourceProject) {
		this.brightSourceProject = brightSourceProject;
	}

	/*** 获取CarriedOverAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getCarriedOverAmount() {
		return carriedOverAmount;
	}

	/*** 设置CarriedOverAmount的值
 * @param carriedOverAmount 双精度浮点数参数
 */
	public void setCarriedOverAmount(Double carriedOverAmount) {
		this.carriedOverAmount = carriedOverAmount;
	}

	/*** 获取ClientName的值
 * @return 返回字符串结果
 */
	public String getClientName() {
		return clientName;
	}

	/*** 设置ClientName的值
 * @param clientName 名称
 */
	public void setClientName(String clientName) {
		this.clientName = clientName;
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

	/*** 获取CollectionTaxRate的值
 * @return 返回字符串结果
 */
	public String getCollectionTaxRate() {
		return collectionTaxRate;
	}

	/*** 设置CollectionTaxRate的值
 * @param collectionTaxRate 字符串参数
 */
	public void setCollectionTaxRate(String collectionTaxRate) {
		this.collectionTaxRate = collectionTaxRate;
	}

	/*** 获取CompanyName的值
 * @return 返回字符串结果
 */
	public String getCompanyName() {
		return companyName;
	}

	/*** 设置CompanyName的值
 * @param companyName 名称
 */
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	/*** 获取CurRecoupAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getCurRecoupAmount() {
		return curRecoupAmount;
	}

	/*** 设置CurRecoupAmount的值
 * @param curRecoupAmount 双精度浮点数参数
 */
	public void setCurRecoupAmount(Double curRecoupAmount) {
		this.curRecoupAmount = curRecoupAmount;
	}

	/*** 获取CurRecoupAmountExcludeTax的值
 * @return 返回双精度浮点数结果
 */
	public Double getCurRecoupAmountExcludeTax() {
		return curRecoupAmountExcludeTax;
	}

	/*** 设置CurRecoupAmountExcludeTax的值
 * @param curRecoupAmountExcludeTax 双精度浮点数参数
 */
	public void setCurRecoupAmountExcludeTax(Double curRecoupAmountExcludeTax) {
		this.curRecoupAmountExcludeTax = curRecoupAmountExcludeTax;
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

	/*** 获取DeliveryDate的值
 * @return 返回Date类型的对象
 */
	public Date getDeliveryDate() {
		return deliveryDate;
	}

	/*** 设置DeliveryDate的值
 * @param deliveryDate 日期时间
 */
	public void setDeliveryDate(Date deliveryDate) {
		this.deliveryDate = deliveryDate;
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

	/*** 获取FilingFormatid的值
 * @return 返回字符串结果
 */
	public String getFilingFormatid() {
		return filingFormatid;
	}

	/*** 设置FilingFormatid的值
 * @param filingFormatid 唯一标识符字符串
 */
	public void setFilingFormatid(String filingFormatid) {
		this.filingFormatid = filingFormatid;
	}

	/*** 获取FloorArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getFloorArea() {
		return floorArea;
	}

	/*** 设置FloorArea的值
 * @param floorArea 双精度浮点数参数
 */
	public void setFloorArea(Double floorArea) {
		this.floorArea = floorArea;
	}

	/*** 获取FloorNum的值
 * @return 返回字符串结果
 */
	public String getFloorNum() {
		return floorNum;
	}

	/*** 设置FloorNum的值
 * @param floorNum 字符串参数
 */
	public void setFloorNum(String floorNum) {
		this.floorNum = floorNum;
	}

	/*** 获取FormatDetailCode的值
 * @return 返回字符串结果
 */
	public String getFormatDetailCode() {
		return formatDetailCode;
	}

	/*** 设置FormatDetailCode的值
 * @param formatDetailCode 代码
 */
	public void setFormatDetailCode(String formatDetailCode) {
		this.formatDetailCode = formatDetailCode;
	}

	/*** 获取FormatDetailType的值
 * @return 返回字符串结果
 */
	public String getFormatDetailType() {
		return formatDetailType;
	}

	/*** 设置FormatDetailType的值
 * @param formatDetailType 类型
 */
	public void setFormatDetailType(String formatDetailType) {
		this.formatDetailType = formatDetailType;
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

	/*** 获取HeadlessAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getHeadlessAmount() {
		return headlessAmount;
	}

	/*** 设置HeadlessAmount的值
 * @param headlessAmount 双精度浮点数参数
 */
	public void setHeadlessAmount(Double headlessAmount) {
		this.headlessAmount = headlessAmount;
	}

	/*** 获取HisRecDate的值
 * @return 返回Date类型的对象
 */
	public Date getHisRecDate() {
		return hisRecDate;
	}

	/*** 设置HisRecDate的值
 * @param hisRecDate 日期时间
 */
	public void setHisRecDate(Date hisRecDate) {
		this.hisRecDate = hisRecDate;
	}

	/*** 获取IncomeCarriedAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getIncomeCarriedAmount() {
		return incomeCarriedAmount;
	}

	/*** 设置IncomeCarriedAmount的值
 * @param incomeCarriedAmount 双精度浮点数参数
 */
	public void setIncomeCarriedAmount(Double incomeCarriedAmount) {
		this.incomeCarriedAmount = incomeCarriedAmount;
	}

	/*** 获取IncomeCarriedAmountL的值
 * @return 返回双精度浮点数结果
 */
	public Double getIncomeCarriedAmountL() {
		return incomeCarriedAmountL;
	}

	/*** 设置IncomeCarriedAmountL的值
 * @param incomeCarriedAmountL 双精度浮点数参数
 */
	public void setIncomeCarriedAmountL(Double incomeCarriedAmountL) {
		this.incomeCarriedAmountL = incomeCarriedAmountL;
	}

	/*** 获取IncomeCarriedDate的值
 * @return 返回Date类型的对象
 */
	public Date getIncomeCarriedDate() {
		return incomeCarriedDate;
	}

	/*** 设置IncomeCarriedDate的值
 * @param incomeCarriedDate 日期时间
 */
	public void setIncomeCarriedDate(Date incomeCarriedDate) {
		this.incomeCarriedDate = incomeCarriedDate;
	}

	/*** 获取InvoiceAmount的值
 * @return 返回字符串结果
 */
	public String getInvoiceAmount() {
		return invoiceAmount;
	}

	/*** 设置InvoiceAmount的值
 * @param invoiceAmount 视图对象
 */
	public void setInvoiceAmount(String invoiceAmount) {
		this.invoiceAmount = invoiceAmount;
	}

	/*** 获取InvoiceDate的值
 * @return 返回字符串结果
 */
	public String getInvoiceDate() {
		return invoiceDate;
	}

	/*** 设置InvoiceDate的值
 * @param invoiceDate 日期时间
 */
	public void setInvoiceDate(String invoiceDate) {
		this.invoiceDate = invoiceDate;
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

	/*** 获取IsAdvanceFapiao的值
 * @return 返回整数结果
 */
	public Integer getIsAdvanceFapiao() {
		return isAdvanceFapiao;
	}

	/*** 设置IsAdvanceFapiao的值
 * @param isAdvanceFapiao 整数参数
 */
	public void setIsAdvanceFapiao(Integer isAdvanceFapiao) {
		this.isAdvanceFapiao = isAdvanceFapiao;
	}

	/*** 获取IsCurrentDelivered的值
 * @return 返回整数结果
 */
	public Integer getIsCurrentDelivered() {
		return isCurrentDelivered;
	}

	/*** 设置IsCurrentDelivered的值
 * @param isCurrentDelivered 整数参数
 */
	public void setIsCurrentDelivered(Integer isCurrentDelivered) {
		this.isCurrentDelivered = isCurrentDelivered;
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

	/*** 获取IsFirstChange的值
 * @return 返回整数结果
 */
	public Integer getIsFirstChange() {
		return isFirstChange;
	}

	/*** 设置IsFirstChange的值
 * @param isFirstChange 整数参数
 */
	public void setIsFirstChange(Integer isFirstChange) {
		this.isFirstChange = isFirstChange;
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

	/*** 获取IsPreNlatBase的值
 * @return 返回整数结果
 */
	public Integer getIsPreNlatBase() {
		return isPreNlatBase;
	}

	/*** 设置IsPreNlatBase的值
 * @param isPreNlatBase 整数参数
 */
	public void setIsPreNlatBase(Integer isPreNlatBase) {
		this.isPreNlatBase = isPreNlatBase;
	}

	/*** 获取IsPreeitBase的值
 * @return 返回整数结果
 */
	public Integer getIsPreeitBase() {
		return isPreeitBase;
	}

	/*** 设置IsPreeitBase的值
 * @param isPreeitBase 整数参数
 */
	public void setIsPreeitBase(Integer isPreeitBase) {
		this.isPreeitBase = isPreeitBase;
	}

	/*** 获取IsPrenlatBase的值
 * @return 返回整数结果
 */
	public Integer getIsPrenlatBase() {
		return isPrenlatBase;
	}

	/*** 设置IsPrenlatBase的值
 * @param isPrenlatBase 整数参数
 */
	public void setIsPrenlatBase(Integer isPrenlatBase) {
		this.isPrenlatBase = isPrenlatBase;
	}

	/*** 获取IsPrevatBase的值
 * @return 返回整数结果
 */
	public Integer getIsPrevatBase() {
		return isPrevatBase;
	}

	/*** 设置IsPrevatBase的值
 * @param isPrevatBase 整数参数
 */
	public void setIsPrevatBase(Integer isPrevatBase) {
		this.isPrevatBase = isPrevatBase;
	}

	/*** 获取LateFeeAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getLateFeeAmount() {
		return lateFeeAmount;
	}

	/*** 设置LateFeeAmount的值
 * @param lateFeeAmount 双精度浮点数参数
 */
	public void setLateFeeAmount(Double lateFeeAmount) {
		this.lateFeeAmount = lateFeeAmount;
	}

	/*** 获取LvatFilingId的值
 * @return 返回字符串结果
 */
	public String getLvatFilingId() {
		return lvatFilingId;
	}

	/*** 设置LvatFilingId的值
 * @param lvatFilingId 唯一标识符字符串
 */
	public void setLvatFilingId(String lvatFilingId) {
		this.lvatFilingId = lvatFilingId;
	}

	/*** 获取NonMortgage的值
 * @return 返回双精度浮点数结果
 */
	public Double getNonMortgage() {
		return nonMortgage;
	}

	/*** 设置NonMortgage的值
 * @param nonMortgage 双精度浮点数参数
 */
	public void setNonMortgage(Double nonMortgage) {
		this.nonMortgage = nonMortgage;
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

	/*** 获取PreCollectionRate的值
 * @return 返回双精度浮点数结果
 */
	public Double getPreCollectionRate() {
		return preCollectionRate;
	}

	/*** 设置PreCollectionRate的值
 * @param preCollectionRate 双精度浮点数参数
 */
	public void setPreCollectionRate(Double preCollectionRate) {
		this.preCollectionRate = preCollectionRate;
	}

	/*** 获取PreFilingFormatSubtype的值
 * @return 返回字符串结果
 */
	public String getPreFilingFormatSubtype() {
		return preFilingFormatSubtype;
	}

	/*** 设置PreFilingFormatSubtype的值
 * @param preFilingFormatSubtype 类型
 */
	public void setPreFilingFormatSubtype(String preFilingFormatSubtype) {
		this.preFilingFormatSubtype = preFilingFormatSubtype;
	}

	/*** 获取PreFilingFormatType的值
 * @return 返回字符串结果
 */
	public String getPreFilingFormatType() {
		return preFilingFormatType;
	}

	/*** 设置PreFilingFormatType的值
 * @param preFilingFormatType 类型
 */
	public void setPreFilingFormatType(String preFilingFormatType) {
		this.preFilingFormatType = preFilingFormatType;
	}

	/*** 获取PrePropertyArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getPrePropertyArea() {
		return prePropertyArea;
	}

	/*** 设置PrePropertyArea的值
 * @param prePropertyArea 双精度浮点数参数
 */
	public void setPrePropertyArea(Double prePropertyArea) {
		this.prePropertyArea = prePropertyArea;
	}

	/*** 获取PreUnitConstraArea的值
 * @return 返回双精度浮点数结果
 */
	public Double getPreUnitConstraArea() {
		return preUnitConstraArea;
	}

	/*** 设置PreUnitConstraArea的值
 * @param preUnitConstraArea 双精度浮点数参数
 */
	public void setPreUnitConstraArea(Double preUnitConstraArea) {
		this.preUnitConstraArea = preUnitConstraArea;
	}

	/*** 获取PresaleProjectname的值
 * @return 返回字符串结果
 */
	public String getPresaleProjectname() {
		return presaleProjectname;
	}

	/*** 设置PresaleProjectname的值
 * @param presaleProjectname 名称
 */
	public void setPresaleProjectname(String presaleProjectname) {
		this.presaleProjectname = presaleProjectname;
	}

	/*** 获取ProfitRate的值
 * @return 返回双精度浮点数结果
 */
	public Double getProfitRate() {
		return profitRate;
	}

	/*** 设置ProfitRate的值
 * @param profitRate 双精度浮点数参数
 */
	public void setProfitRate(Double profitRate) {
		this.profitRate = profitRate;
	}

	/*** 获取ProjectStage的值
 * @return 返回字符串结果
 */
	public String getProjectStage() {
		return projectStage;
	}

	/*** 设置ProjectStage的值
 * @param projectStage 标签
 */
	public void setProjectStage(String projectStage) {
		this.projectStage = projectStage;
	}

	/*** 获取RecordDate的值
 * @return 返回Date类型的对象
 */
	public Date getRecordDate() {
		return recordDate;
	}

	/*** 设置RecordDate的值
 * @param recordDate 日期时间
 */
	public void setRecordDate(Date recordDate) {
		this.recordDate = recordDate;
	}

	/*** 获取RefundedAmount的值
 * @return 返回双精度浮点数结果
 */
	public Double getRefundedAmount() {
		return refundedAmount;
	}

	/*** 设置RefundedAmount的值
 * @param refundedAmount 双精度浮点数参数
 */
	public void setRefundedAmount(Double refundedAmount) {
		this.refundedAmount = refundedAmount;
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

	/*** 获取RoomCode的值
 * @return 返回字符串结果
 */
	public String getRoomCode() {
		return roomCode;
	}

	/*** 设置RoomCode的值
 * @param roomCode 代码
 */
	public void setRoomCode(String roomCode) {
		this.roomCode = roomCode;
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

	/*** 获取RoomNum的值
 * @return 返回字符串结果
 */
	public String getRoomNum() {
		return roomNum;
	}

	/*** 设置RoomNum的值
 * @param roomNum 字符串参数
 */
	public void setRoomNum(String roomNum) {
		this.roomNum = roomNum;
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

	/*** 获取TaxBase的值
 * @return 返回字符串结果
 */
	public String getTaxBase() {
		return taxBase;
	}

	/*** 设置TaxBase的值
 * @param taxBase 字符串参数
 */
	public void setTaxBase(String taxBase) {
		this.taxBase = taxBase;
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

	/*** 获取VatTaxRate的值
 * @return 返回双精度浮点数结果
 */
	public Double getVatTaxRate() {
		return vatTaxRate;
	}

	/*** 设置VatTaxRate的值
 * @param vatTaxRate 双精度浮点数参数
 */
	public void setVatTaxRate(Double vatTaxRate) {
		this.vatTaxRate = vatTaxRate;
	}

	/*** 获取VatFilingId的值
 * @return 返回字符串结果
 */
	public String getVatFilingId() {
		return vatFilingId;
	}

	/*** 设置VatFilingId的值
 * @param vatFilingId 唯一标识符字符串
 */
	public void setVatFilingId(String vatFilingId) {
		this.vatFilingId = vatFilingId;
	}

	/*** 获取FilingId的值
 * @return 返回字符串结果
 */
	public String getFilingId() {
		return filingId;
	}

	/*** 设置FilingId的值
 * @param filingId 唯一标识符字符串
 */
	public void setFilingId(String filingId) {
		this.filingId = filingId;
	}

	/*** 获取HouseType的值
 * @return 返回字符串结果
 */
	public String getHouseType() {
		return houseType;
	}

	/*** 设置HouseType的值
 * @param houseType 类型
 */
	public void setHouseType(String houseType) {
		this.houseType = houseType;
	}

	/*** 获取DeliveryPeriod的值
 * @return 返回字符串结果
 */
	public String getDeliveryPeriod() {
		return deliveryPeriod;
	}

	/*** 设置DeliveryPeriod的值
 * @param deliveryPeriod 字符串参数
 */
	public void setDeliveryPeriod(String deliveryPeriod) {
		this.deliveryPeriod = deliveryPeriod;
	}
}
