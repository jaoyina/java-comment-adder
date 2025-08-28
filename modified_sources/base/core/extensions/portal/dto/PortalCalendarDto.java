package com.deloitte.tms.base.core.extensions.portal.dto;

import java.io.Serializable;
import java.util.List;

public class PortalCalendarDto implements Serializable {
    private List<PortalCalendarDetailDto> portalCalendarDetails;

    /*** 获取PortalCalendarDetails的值
 * @return 返回List<PortalCalendarDetailDto>类型的列表
 */
    public List<PortalCalendarDetailDto> getPortalCalendarDetails() {
        return portalCalendarDetails;
    }

    /*** 设置PortalCalendarDetails的值
 * @param portalCalendarDetails 详细信息
 */
    public void setPortalCalendarDetails(List<PortalCalendarDetailDto> portalCalendarDetails) {
        this.portalCalendarDetails = portalCalendarDetails;
    }
}
