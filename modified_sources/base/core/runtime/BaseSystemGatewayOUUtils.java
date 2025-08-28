package com.deloitte.tms.base.core.runtime;

import com.deloitte.tms.core.service.base.BaseOrgService;
import com.deloitte.tms.core.vo.OrgVo;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGatewayOUUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Priority;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
@Priority(100)
@Slf4j
public class BaseSystemGatewayOUUtils implements IR8SystemGatewayOUUtils {

    @Autowired
    BaseOrgService baseOrgService;

    /*** 执行refresh操作
 */
    @Override
    public void refresh() {

    }

    /*** 执行getParentOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getParentOrg(String orgId) {
        return Arrays.asList(baseOrgService.getOrgVoByOrgId(orgId).getParentOrgId());
    }

    /*** 执行getChildrenOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getChildrenOrg(String orgId) {
        return baseOrgService.getOrgVoByOrgId(orgId).getChildOrgSet().stream().map(child->child.getOrgId()).collect(Collectors.toList());
    }

    /*** 执行getRecursionParentOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getRecursionParentOrg(String orgId) {
        return OrgVo.getAllParentOrgIdSet(baseOrgService.getOrgVoByOrgId(orgId));
    }

    /*** 执行getRecursionChildrenOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getRecursionChildrenOrg(String orgId) {
        return OrgVo.getAllChildOrgIdSet(baseOrgService.getOrgVoByOrgId(orgId));
    }

    /*** 执行getParentDept操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getParentDept(String orgId) {
        return CollectionUtils.emptyCollection();
    }

    /*** 执行getChildrenDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getChildrenDept(String deptId) {
        return CollectionUtils.emptyCollection();
    }

    /*** 执行getRecursionParentDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getRecursionParentDept(String deptId) {
        return CollectionUtils.emptyCollection();
    }

    /*** 执行getRecursionChildrenDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    @Override
    public Collection<String> getRecursionChildrenDept(String deptId) {
        return CollectionUtils.emptyCollection();
    }
}
