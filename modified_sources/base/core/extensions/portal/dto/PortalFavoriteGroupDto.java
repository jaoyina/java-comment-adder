package com.deloitte.tms.base.core.extensions.portal.dto;

import java.io.Serializable;
import java.util.List;

public class PortalFavoriteGroupDto implements Serializable {
    private String groupMenuId;
    private String groupMenuNameLocale;
    private String groupMenuName;
    private String groupMenuNameEn;
    private Integer orderValue;
    private String userId;
    private String parentGroupId;
    private String iconClass;
    private List<PortalFavoriteGroupDto> childrenGroups;
    private List<PortalFavoriteMenuDto> menus;

    /*** 获取GroupMenuId的值
 * @return 返回字符串结果
 */
    public String getGroupMenuId() {
        return groupMenuId;
    }

    /*** 设置GroupMenuId的值
 * @param groupMenuId 唯一标识符字符串
 */
    public void setGroupMenuId(String groupMenuId) {
        this.groupMenuId = groupMenuId;
    }

    /*** 获取GroupMenuName的值
 * @return 返回字符串结果
 */
    public String getGroupMenuName() {
        return groupMenuName;
    }

    /*** 设置GroupMenuName的值
 * @param groupMenuName 名称
 */
    public void setGroupMenuName(String groupMenuName) {
        this.groupMenuName = groupMenuName;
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

    /*** 获取UserId的值
 * @return 返回字符串结果
 */
    public String getUserId() {
        return userId;
    }

    /*** 设置UserId的值
 * @param userId 唯一标识符字符串
 */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /*** 获取Menus的值
 * @return 返回List<PortalFavoriteMenuDto>类型的列表
 */
    public List<PortalFavoriteMenuDto> getMenus() {
        return menus;
    }

    /*** 设置Menus的值
 * @param menus 参数
 */
    public void setMenus(List<PortalFavoriteMenuDto> menus) {
        this.menus = menus;
    }

    /*** 获取ChildrenGroups的值
 * @return 返回List<PortalFavoriteGroupDto>类型的列表
 */
    public List<PortalFavoriteGroupDto> getChildrenGroups() {
        return childrenGroups;
    }

    /*** 设置ChildrenGroups的值
 * @param childrenGroups 组
 */
    public void setChildrenGroups(List<PortalFavoriteGroupDto> childrenGroups) {
        this.childrenGroups = childrenGroups;
    }

    /*** 获取ParentGroupId的值
 * @return 返回字符串结果
 */
    public String getParentGroupId() {
        return parentGroupId;
    }

    /*** 设置ParentGroupId的值
 * @param parentGroupId 唯一标识符字符串
 */
    public void setParentGroupId(String parentGroupId) {
        this.parentGroupId = parentGroupId;
    }

    /*** 获取Iconclass的值
 * @return 返回字符串结果
 */
    public String getIconclass() {
        return iconClass;
    }

    /*** 设置Iconclass的值
 * @param iconClass 字符串参数
 */
    public void setIconclass(String iconClass) {
        this.iconClass = iconClass;
    }

    /*** 获取GroupMenuNameEn的值
 * @return 返回字符串结果
 */
    public String getGroupMenuNameEn() {
        return groupMenuNameEn;
    }

    /*** 设置GroupMenuNameEn的值
 * @param groupMenuNameEn 名称
 */
    public void setGroupMenuNameEn(String groupMenuNameEn) {
        this.groupMenuNameEn = groupMenuNameEn;
    }

    /*** 获取GroupMenuNameLocale的值
 * @return 返回字符串结果
 */
    public String getGroupMenuNameLocale() {
        return groupMenuNameLocale;
    }

    /*** 设置GroupMenuNameLocale的值
 * @param groupMenuNameLocale 名称
 */
    public void setGroupMenuNameLocale(String groupMenuNameLocale) {
        this.groupMenuNameLocale = groupMenuNameLocale;
    }
}
