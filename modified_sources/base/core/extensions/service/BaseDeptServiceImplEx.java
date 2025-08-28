package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.base.dto.BaseDeptDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseDeptServiceImpl;
import com.deloitte.tms.base.core.common.dto.OrgSectorDTO;
import com.deloitte.tms.base.core.common.service.IOrgSectorService;
import com.deloitte.tms.base.core.security.dto.BaseOrgDeptDTO;
import com.deloitte.tms.base.core.security.service.IBaseOrgDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;

@Priority(100)
@Service
@Slf4j
public class BaseDeptServiceImplEx extends BaseDeptServiceImpl {

    @Autowired
    IOrgSectorService orgSectorService;

    @Autowired
    IBaseOrgDeptService baseOrgDeptService;

    /**
     * 同步部门数据到ibz的部门表
     */
    @Override
    public void onSyncDept(BaseDeptDTO baseDept) throws Throwable {
        OrgSectorDTO orgSector = baseDeptToSector(baseDept);
        BaseOrgDeptDTO baseDeptToOrgDept = baseDeptToOrgDept(baseDept);
        orgSectorService.save(orgSector);
        baseOrgDeptService.save(baseDeptToOrgDept);
    }

    /*** 执行baseDeptToSector操作
 * @param baseDept 参数
 * @return 返回OrgSectorDTO类型的对象
 */
    public OrgSectorDTO baseDeptToSector(BaseDeptDTO baseDept) {
        OrgSectorDTO orgSector = new OrgSectorDTO();
        orgSector.setOrgSectorId(baseDept.getBase_deptid());
        orgSector.setOrgSectorName(baseDept.getBase_deptname());
        orgSector.setOrgCode(baseDept.getDeptCode());
        orgSector.setOrgId(baseDept.getBaseorgid());
        orgSector.setOrgName(baseDept.getOrgName());
        orgSector.setVirtualFlag(0);
        orgSector.setValidFlag(1);
        return orgSector;
    }

    /*** 执行baseDeptToOrgDept操作
 * @param baseDept 参数
 * @return 返回BaseOrgDeptDTO类型的对象
 */
    public BaseOrgDeptDTO baseDeptToOrgDept(BaseDeptDTO baseDept) {
        BaseOrgDeptDTO baseOrgDept = new BaseOrgDeptDTO();
        baseDept.copyTo(baseOrgDept);
        baseOrgDept.setOrgCode(baseDept.getOrgCode());
        baseOrgDept.setBaseorgid(baseDept.getBaseorgid());
        baseOrgDept.setBaseOrgName(baseDept.getOrgName());
        baseOrgDept.setBaseDeptId(baseDept.getBase_deptid());
        baseOrgDept.setBaseDeptName(baseDept.getBase_deptname());
        baseOrgDept.setOrgCode4Data(baseDept.getOrgCode4Data());
        baseOrgDept.setBaseOrgDeptId(baseDept.getBase_deptid());
        return baseOrgDept;
    }

    @Override
    protected void onAfterRemove(String id) throws Throwable {
        OrgSectorDTO orgSector = new OrgSectorDTO();
        orgSector.setOrgSectorId(id);
        //orgSector.setValidFlag(0);
        orgSectorService.remove(orgSector);
    }
}