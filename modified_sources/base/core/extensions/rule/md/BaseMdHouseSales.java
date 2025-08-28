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
@TableName(BaseMdHouseSales.TABLE)
@ModelProperty(comment = "房间销售明细")
public class BaseMdHouseSales extends BaseExternalMDEntity {
	public static final String TABLE = "T_BASE_HOUSE_SALES_DETAILS";
	public static final String SEQ = TABLE;
	@TableId(value="BASE_HOUSE_SALES_DETAILSID",type = IdType.ASSIGN_ID)
	@ModelProperty(comment = "房间销售明细标识")
	private String id;

	@TableField("ACT_PROPERTY_AREA")
	@ModelProperty(comment = "实测建筑面积")
	private Double actPropertyArea;

	@TableField("ACT_UNIT_CONSTRA_AREA")
	@ModelProperty(comment = "实测套内面积")
	private Double actUnitConstraArea;

	@TableField("AMOUNT_TYPE")
	@ModelProperty(comment = "款项类型")
	private String amountType;

	@TableField("BASE_BUILDINGCODE")
	@ModelProperty(comment = "楼栋编码")
	private String baseBuildingcode;

	@TableField("BASE_BUILDINGID")
	@ModelProperty(comment = "楼栋ID")
	private String baseBuildingid;

	@TableField("BASE_BUILDINGNAME")
	@ModelProperty(comment = "楼栋名称")
	private String baseBuildingname;

	@TableField("BASE_HOUSE_SALES_DETAILSNAME")
	@ModelProperty(comment = "房间收款明细名称")
	private String baseHouseSalesDetailsname;

	@TableField("BASE_HOUSEID")
	@ModelProperty(comment = "房间基础表标识")
	private String baseHouseid;

	@TableField("BASE_PROJECT_REPORTID")
	@ModelProperty(comment = "申报项目ID")
	private String baseProjectReportid;

	@TableField("BASE_PROJECT_REPORTNAME")
	@ModelProperty(comment = "税局申报项目名称")
	private String baseProjectReportname;

	@TableField("BASE_PROJECTCODE")
	@ModelProperty(comment = "项目编码")
	private String baseProjectcode;

	@TableField("BASE_PROJECTID")
	@ModelProperty(comment = "项目标识")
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

	@TableField("BASEORGID")
	@ModelProperty(comment = "组织标识")
	private String baseorgid;

	@TableField("BASEORGNAME")
	@ModelProperty(comment = "组织名称")
	private String baseorgname;

	@TableField("CARRIED_PERIOD")
	@ModelProperty(comment = "增值税计税期间")
	private String carriedPeriod;

	@TableField("CLIENT_NAME")
	@ModelProperty(comment = "客户名称")
	private String clientName;

	@TableField("COLLECTION_METHOD")
	@ModelProperty(comment = "征收方式")
	private String collectionMethod;

	@TableField("COLLECTION_RATE")
	@ModelProperty(comment = "实测版预征率")
	private Double collectionRate;

	@TableField("CUR_RECOUP_AMOUNT")
	@ModelProperty(comment = "本期收款金额（含税）")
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

	@TableField("FILING_FORMAT_SUBTYPE")
	@ModelProperty(comment = "实测版申报业态小类")
	private String filingFormatSubtype;

	@TableField("FILING_FORMAT_TYPE")
	@ModelProperty(comment = "实测版申报业态大类")
	private String filingFormatType;

	@TableField("FORMAT_DETAIL_CODE")
	@ModelProperty(comment = "明细业态编码")
	private String formatDetailCode;

	@TableField("FORMAT_DETAILNAME")
	@ModelProperty(comment = "明细业态名称")
	private String formatDetailname;

	@TableField("HIS_REC_DATE")
	@ModelProperty(comment = "历史收款日期")
	private Date hisRecDate;

	@TableField("HOUSE_TYPE")
	@ModelProperty(comment = "房间类型")
	private String houseType;

	@TableField("IS_PRE_NLAT_BASE")
	@ModelProperty(comment = "本期是否预缴土增税")
	private Integer isPreNlatBase;

	@TableField("IS_PREEIT_BASE")
	@ModelProperty(comment = "本期是否预缴所得税")
	private Integer isPreeitBase;

	@TableField("IS_PREVAT_BASE")
	@ModelProperty(comment = "本期是否预缴增值税")
	private Integer isPrevatBase;

	@TableField("PERIOD_DESC")
	@ModelProperty(comment = "收款期间")
	private String period;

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

	@TableField("PROFIT_RATE")
	@ModelProperty(comment = "计税利润率")
	private Double profitRate;

	@TableField("ROOM_CODE")
	@ModelProperty(comment = "房间编码")
	private String roomCode;

	@TableField("ROOM_NAME")
	@ModelProperty(comment = "房间名称")
	private String roomName;

	@TableField("TAX_BASE")
	@ModelProperty(comment = "预缴土增税计算方法")
	private String taxBase;

	@TableField("UNIT_PRICE")
	@ModelProperty(comment = "单价")
	private Double unitPrice;

	@TableField("VAT_TAX_RATE")
	@ModelProperty(comment = "款项税率")
	private Double vatTaxRate;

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

	/*** 获取BaseHouseSalesDetailsname的值
 * @return 返回字符串结果
 */
	public String getBaseHouseSalesDetailsname() {
		return baseHouseSalesDetailsname;
	}

	/*** 设置BaseHouseSalesDetailsname的值
 * @param baseHouseSalesDetailsname 名称
 */
	public void setBaseHouseSalesDetailsname(String baseHouseSalesDetailsname) {
		this.baseHouseSalesDetailsname = baseHouseSalesDetailsname;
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

	/*** 获取CarriedPeriod的值
 * @return 返回字符串结果
 */
	public String getCarriedPeriod() {
		return carriedPeriod;
	}

	/*** 设置CarriedPeriod的值
 * @param carriedPeriod 字符串参数
 */
	public void setCarriedPeriod(String carriedPeriod) {
		this.carriedPeriod = carriedPeriod;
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
