package com.deloitte.tms.base.core.extensions.portal.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

import java.io.Serializable;

public class PortalMenuExcelDto implements Serializable {
    @ExcelProperty("菜单编号")
    private String menuNo;
    @ExcelProperty("自定义菜单名称")
    private String menuName;
    @ExcelProperty("自定义菜单英文名称")
    private String menuNameEn;
    @ExcelProperty("统一资源编码")
    private String resourceId;
    @ExcelProperty("上级菜单编号")
    private String parentMenuNo;
    @ExcelProperty("排序值")
    private Integer orderValue;
    @ExcelProperty("自定义菜单图标")
    private String iconClass;
    @ExcelProperty("外链地址")
    private String externalLink;
    @ExcelProperty("基座标识")
    private String portalSign;
    @ExcelIgnore
    private Integer rowNum;

    /*** 获取MenuName的值
 * @return 返回字符串结果
 */
    public String getMenuName() {
        return menuName;
    }

    /*** 设置MenuName的值
 * @param menuName 名称
 */
    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    /*** 获取ResourceId的值
 * @return 返回字符串结果
 */
    public String getResourceId() {
        return resourceId;
    }

    /*** 设置ResourceId的值
 * @param resourceId 唯一标识符字符串
 */
    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    /*** 获取OrderValue的值
 * @return 返回整数结果
 */
    public Integer getOrderValue() {
        return orderValue;
    }

    /*** 设置OrderValue的值
 * @param orderValue 排序方式
 */
    public void setOrderValue(Integer orderValue) {
        this.orderValue = orderValue;
    }

    /*** 获取RowNum的值
 * @return 返回整数结果
 */
    public Integer getRowNum() {
        return rowNum;
    }

    /*** 设置RowNum的值
 * @param rowNum 整数参数
 */
    public void setRowNum(Integer rowNum) {
        this.rowNum = rowNum;
    }

    /*** 获取MenuNameEn的值
 * @return 返回字符串结果
 */
    public String getMenuNameEn() {
        return menuNameEn;
    }

    /*** 设置MenuNameEn的值
 * @param menuNameEn 名称
 */
    public void setMenuNameEn(String menuNameEn) {
        this.menuNameEn = menuNameEn;
    }

    /*** 获取MenuNo的值
 * @return 返回字符串结果
 */
    public String getMenuNo() {
        return menuNo;
    }

    /*** 设置MenuNo的值
 * @param menuNo 字符串参数
 */
    public void setMenuNo(String menuNo) {
        this.menuNo = menuNo;
    }

    /*** 获取ParentMenuNo的值
 * @return 返回字符串结果
 */
    public String getParentMenuNo() {
        return parentMenuNo;
    }

    /*** 设置ParentMenuNo的值
 * @param parentMenuNo 字符串参数
 */
    public void setParentMenuNo(String parentMenuNo) {
        this.parentMenuNo = parentMenuNo;
    }

    /*** 获取IconClass的值
 * @return 返回字符串结果
 */
    public String getIconClass() {
        return iconClass;
    }

    /*** 设置IconClass的值
 * @param iconClass 字符串参数
 */
    public void setIconClass(String iconClass) {
        this.iconClass = iconClass;
    }

    /*** 获取ExternalLink的值
 * @return 返回字符串结果
 */
    public String getExternalLink() {
        return externalLink;
    }

    /*** 设置ExternalLink的值
 * @param externalLink 字符串参数
 */
    public void setExternalLink(String externalLink) {
        this.externalLink = externalLink;
    }

    /*** 获取PortalSign的值
 * @return 返回字符串结果
 */
    public String getPortalSign() {
        return portalSign;
    }

    /*** 设置PortalSign的值
 * @param portalSign 字符串参数
 */
    public void setPortalSign(String portalSign) {
        this.portalSign = portalSign;
    }
}
