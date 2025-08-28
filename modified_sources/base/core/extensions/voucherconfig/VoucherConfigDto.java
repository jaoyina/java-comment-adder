package com.deloitte.tms.base.core.extensions.voucherconfig;

import com.alibaba.excel.annotation.ExcelProperty;

import java.io.Serializable;
import java.util.Date;

public class VoucherConfigDto implements Serializable {
    @ExcelProperty("组织编码")
    private String orgCode;
    @ExcelProperty("组织名称")
    private String orgName;
    @ExcelProperty("账套编码")
    private String acctBookCode;
    @ExcelProperty("账套名称")
    private String acctBookName;
    @ExcelProperty("*业务类别")
    private String transCategory;
    @ExcelProperty("业务类型1")
    private String attribute1;
    @ExcelProperty("业务类型2")
    private String attribute2;
    @ExcelProperty("业务类型3")
    private String attribute3;
    @ExcelProperty("业务类型4")
    private String attribute4;
    @ExcelProperty("*有效期起")
    private Date validFrom;
    @ExcelProperty("有效期止")
    private Date validTo;

    @ExcelProperty("*序号")
    private Integer lineNum;
    @ExcelProperty("*明细业务编码")
    private String transTypeCode;
    @ExcelProperty("明细业务类型")
    private String transType;
    @ExcelProperty("*会计科目编码")
    private String accountCode;
    @ExcelProperty("会计科目名称")
    private String accountName;
    @ExcelProperty("*对方科目编码")
    private String oppositeAccountCode;
    @ExcelProperty("对方科目名称")
    private String oppositeAccountName;
    @ExcelProperty("结转标识")
    private String isTransfer;
    @ExcelProperty("*入账方向")
    private String directionDirection;

    @ExcelProperty("项名称")
    private String itemKey;
    @ExcelProperty("项值")
    private String itemValue;
    @ExcelProperty("对方项值")
    private String oppositeItemValue;

    @ExcelProperty("错误信息")
    private String errMsg;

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

    /*** 获取OrgName的值
 * @return 返回字符串结果
 */
    public String getOrgName() {
        return orgName;
    }

    /*** 设置OrgName的值
 * @param orgName 名称
 */
    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    /*** 获取AcctBookCode的值
 * @return 返回字符串结果
 */
    public String getAcctBookCode() {
        return acctBookCode;
    }

    /*** 设置AcctBookCode的值
 * @param acctBookCode 代码
 */
    public void setAcctBookCode(String acctBookCode) {
        this.acctBookCode = acctBookCode;
    }

    /*** 获取AcctBookName的值
 * @return 返回字符串结果
 */
    public String getAcctBookName() {
        return acctBookName;
    }

    /*** 设置AcctBookName的值
 * @param acctBookName 名称
 */
    public void setAcctBookName(String acctBookName) {
        this.acctBookName = acctBookName;
    }

    /*** 获取TransCategory的值
 * @return 返回字符串结果
 */
    public String getTransCategory() {
        return transCategory;
    }

    /*** 设置TransCategory的值
 * @param transCategory 分类
 */
    public void setTransCategory(String transCategory) {
        this.transCategory = transCategory;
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

    /*** 获取ValidFrom的值
 * @return 返回Date类型的对象
 */
    public Date getValidFrom() {
        return validFrom;
    }

    /*** 设置ValidFrom的值
 * @param validFrom 参数
 */
    public void setValidFrom(Date validFrom) {
        this.validFrom = validFrom;
    }

    /*** 获取ValidTo的值
 * @return 返回Date类型的对象
 */
    public Date getValidTo() {
        return validTo;
    }

    /*** 设置ValidTo的值
 * @param validTo 参数
 */
    public void setValidTo(Date validTo) {
        this.validTo = validTo;
    }

    /*** 获取LineNum的值
 * @return 返回整数结果
 */
    public Integer getLineNum() {
        return lineNum;
    }

    /*** 设置LineNum的值
 * @param lineNum 整数参数
 */
    public void setLineNum(Integer lineNum) {
        this.lineNum = lineNum;
    }

    /*** 获取TransTypeCode的值
 * @return 返回字符串结果
 */
    public String getTransTypeCode() {
        return transTypeCode;
    }

    /*** 设置TransTypeCode的值
 * @param transTypeCode 类型
 */
    public void setTransTypeCode(String transTypeCode) {
        this.transTypeCode = transTypeCode;
    }

    /*** 获取TransType的值
 * @return 返回字符串结果
 */
    public String getTransType() {
        return transType;
    }

    /*** 设置TransType的值
 * @param transType 类型
 */
    public void setTransType(String transType) {
        this.transType = transType;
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

    /*** 获取OppositeAccountCode的值
 * @return 返回字符串结果
 */
    public String getOppositeAccountCode() {
        return oppositeAccountCode;
    }

    /*** 设置OppositeAccountCode的值
 * @param oppositeAccountCode 数量
 */
    public void setOppositeAccountCode(String oppositeAccountCode) {
        this.oppositeAccountCode = oppositeAccountCode;
    }

    /*** 获取OppositeAccountName的值
 * @return 返回字符串结果
 */
    public String getOppositeAccountName() {
        return oppositeAccountName;
    }

    /*** 设置OppositeAccountName的值
 * @param oppositeAccountName 名称
 */
    public void setOppositeAccountName(String oppositeAccountName) {
        this.oppositeAccountName = oppositeAccountName;
    }

    /*** 获取IsTransfer的值
 * @return 返回字符串结果
 */
    public String getIsTransfer() {
        return isTransfer;
    }

    /*** 设置IsTransfer的值
 * @param isTransfer 字符串参数
 */
    public void setIsTransfer(String isTransfer) {
        this.isTransfer = isTransfer;
    }

    /*** 获取DirectionDirection的值
 * @return 返回字符串结果
 */
    public String getDirectionDirection() {
        return directionDirection;
    }

    /*** 设置DirectionDirection的值
 * @param directionDirection 字符串参数
 */
    public void setDirectionDirection(String directionDirection) {
        this.directionDirection = directionDirection;
    }

    /*** 获取ItemKey的值
 * @return 返回字符串结果
 */
    public String getItemKey() {
        return itemKey;
    }

    /*** 设置ItemKey的值
 * @param itemKey 字符串参数
 */
    public void setItemKey(String itemKey) {
        this.itemKey = itemKey;
    }

    /*** 获取ItemValue的值
 * @return 返回字符串结果
 */
    public String getItemValue() {
        return itemValue;
    }

    /*** 设置ItemValue的值
 * @param itemValue 字符串参数
 */
    public void setItemValue(String itemValue) {
        this.itemValue = itemValue;
    }

    /*** 获取OppositeItemValue的值
 * @return 返回字符串结果
 */
    public String getOppositeItemValue() {
        return oppositeItemValue;
    }

    /*** 设置OppositeItemValue的值
 * @param oppositeItemValue 字符串参数
 */
    public void setOppositeItemValue(String oppositeItemValue) {
        this.oppositeItemValue = oppositeItemValue;
    }

    /*** 获取ErrMsg的值
 * @return 返回字符串结果
 */
    public String getErrMsg() {
        return errMsg;
    }

    /*** 设置ErrMsg的值
 * @param errMsg 字符串参数
 */
    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }
}
