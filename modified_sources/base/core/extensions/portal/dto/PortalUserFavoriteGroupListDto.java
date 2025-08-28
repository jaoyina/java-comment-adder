package com.deloitte.tms.base.core.extensions.portal.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class PortalUserFavoriteGroupListDto implements Serializable {
    private List<PortalFavoriteGroupDto> groups;
    private List<PortalFavoriteMenuDto> menus;
    private Map<Integer, List<String>> errMsgMap;

    /*** 获取Groups的值
 * @return 返回List<PortalFavoriteGroupDto>类型的列表
 */
    public List<PortalFavoriteGroupDto> getGroups() {
        return groups;
    }

    /*** 设置Groups的值
 * @param groups 组
 */
    public void setGroups(List<PortalFavoriteGroupDto> groups) {
        this.groups = groups;
    }

    /*** 获取ErrMsgMap的值
 * @return 返回Map<Integer,List<String>>类型的映射
 */
    public Map<Integer, List<String>> getErrMsgMap() {
        return errMsgMap;
    }

    /*** 设置ErrMsgMap的值
 * @param errMsgMap 映射数据
 */
    public void setErrMsgMap(Map<Integer, List<String>> errMsgMap) {
        this.errMsgMap = errMsgMap;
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
}
