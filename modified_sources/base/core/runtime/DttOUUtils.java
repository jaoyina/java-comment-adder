package com.deloitte.tms.base.core.runtime;

import com.deloitte.tms.base.core.common.dto.OrgDTO;
import com.deloitte.tms.base.core.common.dto.OrgSectorDTO;
import com.deloitte.tms.base.core.common.service.IOrgSectorService;
import com.deloitte.tms.base.core.common.service.IOrgService;
import net.ibizsys.runtime.SystemRuntimeException;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.HashSetValuedHashMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.*;

//@Component
public class DttOUUtils implements ApplicationRunner {

    /**
     * 父组织
     */
    private MultiValuedMap<String, String> parentOrg = new HashSetValuedHashMap<>();

    /**
     * 父组织递归
     */
    private MultiValuedMap<String, String> parentRecursionOrg = new HashSetValuedHashMap();

    /**
     * 子组织
     */
    private MultiValuedMap<String, String> childrenOrg = new HashSetValuedHashMap();

    /**
     * 子组织（递归）
     */
    private MultiValuedMap<String, String> childrenRecursionOrg = new HashSetValuedHashMap();

    /**
     * 父部门
     */
    private MultiValuedMap<String, String> parentDept = new HashSetValuedHashMap<>();

    /**
     * 父部门（递归）
     */
    private MultiValuedMap<String, String> parentRecursionDept = new HashSetValuedHashMap();

    /**
     * 子部门
     */
    private MultiValuedMap<String, String> childrenDept = new HashSetValuedHashMap();

    /**
     * 子部门（递归）
     */
    private MultiValuedMap<String, String> childrenRecursionDept = new HashSetValuedHashMap();

    @Autowired
    IOrgService orgService;

    @Autowired
    IOrgSectorService orgSectorService;

    /*** 执行refresh操作
 */
    public void refresh() {
        refreshOrg();
        refreshDept();
    }

    /*** 执行refreshOrg操作
 */
    public void refreshOrg() {
        try {
            parentOrg.clear();
            parentRecursionOrg.clear();
            childrenOrg.clear();
            childrenRecursionOrg.clear();
            String sql = "SELECT ORGID,PORGID FROM T_SRFORG";
            List<OrgDTO> orgs = orgService.executeSelectSQL(sql, null);
            for (OrgDTO org : orgs) {
                if (StringUtils.isNotBlank(org.getPOrgId()) && !org.getOrgId().equals(org.getPOrgId())) {
                    parentOrg.put(org.getOrgId(), org.getPOrgId());
                    childrenOrg.put(org.getPOrgId(), org.getOrgId());
                    //递归
                    recursion(parentRecursionOrg, org.getOrgId(), org.getPOrgId());
                    recursion(childrenRecursionOrg, org.getPOrgId(), org.getOrgId());
                }
            }
        } catch (Throwable e) {
            throw new SystemRuntimeException(null, "查询组织发送错误：" + e.getMessage());
        }
    }

    /*** 执行refreshDept操作
 */
    public void refreshDept() {
        try {
            parentDept.clear();
            parentRecursionDept.clear();
            childrenDept.clear();
            childrenRecursionDept.clear();
            String sql = "SELECT ORGSECTORID,PORGSECTORID FROM T_SRFORGSECTOR";
            List<OrgSectorDTO> depts = orgSectorService.executeSelectSQL(sql, null);
            for (OrgSectorDTO dept : depts) {
                if (StringUtils.isNotBlank(dept.getPOrgSectorId()) && !dept.getOrgSectorId().equals(dept.getPOrgSectorId())) {
                    parentDept.put(dept.getOrgSectorId(), dept.getPOrgSectorId());
                    childrenDept.put(dept.getPOrgSectorId(), dept.getOrgSectorId());
                    //递归
                    recursion(parentRecursionDept, dept.getOrgSectorId(), dept.getPOrgSectorId());
                    recursion(childrenRecursionDept, dept.getPOrgSectorId(), dept.getOrgSectorId());
                }
            }
        } catch (Throwable e) {
            throw new SystemRuntimeException(null, "查询部门发生错误：" + e.getMessage());
        }
    }

    /**
     * 递归处理
     *
     * @param recursion
     * @param id
     * @param rid
     */
    private void recursion(MultiValuedMap<String, String> recursion, String id, String rid) {
        recursion.put(id, rid);
        //递归
        if (recursion.containsKey(rid)) {
            for (String tem : recursion.get(rid)) {
                recursion(recursion, id, tem);
            }
        }
        //包含 补充
        for (String key : recursion.keys()) {
            if (recursion.get(key).contains(id)) {
                recursion.put(key, rid);
            }
        }
    }

    /*** 执行getParentOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getParentOrg(String orgId) {
        if (parentOrg.containsKey(orgId))
            return parentOrg.get(orgId);
        return null;
    }

    /*** 执行getChildrenOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getChildrenOrg(String orgId) {
        if (childrenOrg.containsKey(orgId))
            return childrenOrg.get(orgId);
        return null;
    }

    /*** 执行getRecursionParentOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getRecursionParentOrg(String orgId) {
        if (parentRecursionOrg.containsKey(orgId))
            return parentRecursionOrg.get(orgId);
        return null;
    }

    /*** 执行getRecursionChildrenOrg操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getRecursionChildrenOrg(String orgId) {
        if (childrenRecursionOrg.containsKey(orgId))
            return childrenRecursionOrg.get(orgId);
        return null;
    }

    /*** 执行getParentDept操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getParentDept(String orgId) {
        if (parentOrg.containsKey(orgId))
            return parentOrg.get(orgId);
        return null;
    }

    /*** 执行getChildrenDept操作
 * @param orgId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getChildrenDept(String orgId) {
        if (childrenOrg.containsKey(orgId))
            return childrenOrg.get(orgId);
        return null;
    }

    /*** 执行getRecursionParentDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getRecursionParentDept(String deptId) {
        if (parentRecursionDept.containsKey(deptId))
            return parentRecursionDept.get(deptId);
        return null;
    }

    /*** 执行getRecursionChildrenDept操作
 * @param deptId 唯一标识符字符串
 * @return 返回Collection<String>类型的集合
 */
    public Collection<String> getRecursionChildrenDept(String deptId) {
        if (childrenRecursionDept.containsKey(deptId))
            return childrenRecursionDept.get(deptId);
        return null;
    }

    /*** 执行run操作
 * @param args 参数
 * @throws Exception 当发生相关错误时抛出
 */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        refresh();
    }
}
