package com.deloitte.tms.base.core.service;

import net.ibizsys.central.r8.IR8SystemGateway;
import net.ibizsys.central.r8.service.R8OUResourceBase;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户认证接口
 */
@RestController()
public class BaseOUResource extends R8OUResourceBase {

    private static final Log log = LogFactory.getLog(BaseOUResource.class);

    @Autowired
    IR8SystemGateway ir8SystemGateway;

    @Override
    protected Object onRefresh() {
        ir8SystemGateway.getSystemGatewayOUUtils().refresh();
        return null;
    }

    @Override
    protected Object onGetChildrenOrg(String orgId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getChildrenOrg(orgId);
    }

    @Override
    protected Object onGetRecursionChildrenOrg(String orgId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getRecursionChildrenOrg(orgId);
    }

    @Override
    protected Object onGetParentOrg(String orgId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getParentOrg(orgId);
    }

    @Override
    protected Object onGetRecursionParentOrg(String orgId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getRecursionParentOrg(orgId);
    }

    @Override
    protected Object onGetChildrenDept(String deptId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getChildrenDept(deptId);
    }

    @Override
    protected Object onGetRecursionChildrenDept(String deptId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getRecursionChildrenDept(deptId);
    }

    /*** 执行onGetParentDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Object类型的对象
 */
    @Override
    public Object onGetParentDept(String deptId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getParentDept(deptId);
    }

    /*** 执行onGetRecursionParentDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Object类型的对象
 */
    @Override
    public Object onGetRecursionParentDept(String deptId) {
        return ir8SystemGateway.getSystemGatewayOUUtils().getRecursionParentDept(deptId);
    }

}
