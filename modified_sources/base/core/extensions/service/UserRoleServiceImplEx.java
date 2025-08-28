package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.common.dto.*;
import com.deloitte.tms.base.core.common.service.ISystemService;
import com.deloitte.tms.base.core.common.service.IUserRoleDEFieldsService;
import com.deloitte.tms.base.core.common.service.IUserRoleDatasService;
import com.deloitte.tms.base.core.common.service.IUserRoleResService;
import com.deloitte.tms.base.core.common.service.impl.UserRoleServiceImpl;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.util.string.UuidGenerator;
import net.ibizsys.central.util.SearchContextDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.List;
import java.util.Objects;

@Priority(100)
@Service
public class UserRoleServiceImplEx extends UserRoleServiceImpl {

    @Autowired
    CacheManager cacheManager;
    @Autowired
    ISystemService systemService;

    /*** 更新相关数据
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void update(UserRoleDTO dto) throws Throwable {
        super.update(dto);
        List<SystemDTO> systems = systemService.selectDefault(new SearchContextDTO());
        for (SystemDTO system : systems) {
            Objects.requireNonNull(cacheManager.getCache("r8userrole")).evict(String.format("%s:%s", system.getSystemId(), dto.getUserRoleId()));
        }
        Objects.requireNonNull(cacheManager.getCache("r8userrole")).evict(String.format("%s:%s", null, dto.getUserRoleId()));
    }

    /*** 移除
 * @param keys 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void remove(List<String> keys) throws Throwable {
        super.remove(keys);
        List<SystemDTO> systems = systemService.selectDefault(new SearchContextDTO());
        for (SystemDTO system : systems) {
            for (String key : keys) {
                Objects.requireNonNull(cacheManager.getCache("r8userrole")).evict(String.format("%s:%s", system.getSystemId(), key));
            }
        }
        for (String key : keys) {
            Objects.requireNonNull(cacheManager.getCache("r8userrole")).evict(String.format("%s:%s", null, key));
        }
    }

    @Override
    protected void onCopyRole(UserRoleDTO dto) throws Throwable {
        //获取角色
        SearchContextDTO cond = new SearchContextDTO();
        cond.eq(UserRoleServiceImpl.FIELD_USERROLEID, dto.getUserRoleId());
        List<UserRoleDTO> userRoleList = this.selectDefault(cond);
        String userRoleId = null;
        UserRoleDTO userRole = new UserRoleDTO();
        if (!userRoleList.isEmpty()) {
            userRole = userRoleList.get(0);
            userRoleId = userRole.getUserRoleId();
            userRole.setUserRoleName(userRole.getUserRoleName() + "-Copy");
            userRole.setUserRoleId(UuidGenerator.getUUID());
            this.create(userRole);
        }
        //根据角色ID获取角色统一访问资源
        IUserRoleResService roleResService = ServiceFactory.getService(IUserRoleResService.class);
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(roleResService.FIELD_USERROLEID, userRoleId);
        List<UserRoleResDTO> UserRoleResList = roleResService.selectDEFAULT(searchContextDTO);
        if (!UserRoleResList.isEmpty()) {
            for (UserRoleResDTO res : UserRoleResList) {
                res.setUserRoleResId(UuidGenerator.getUUID());
                res.setUserRoleId(userRole.getUserRoleId());
            }
            roleResService.rawCreate(UserRoleResList);
        }
        //根据角色ID获取角色实体数据访问
        IUserRoleDatasService userRoleDatasService = ServiceFactory.getService(IUserRoleDatasService.class);
        searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(userRoleDatasService.FIELD_USERROLEID, userRoleId);
        List<UserRoleDatasDTO> UserRoleDatasList = userRoleDatasService.selectDefault(searchContextDTO);
        if (!UserRoleDatasList.isEmpty()) {
            for (UserRoleDatasDTO datas : UserRoleDatasList) {
                datas.setUserRoleDatasId(UuidGenerator.getUUID());
                datas.setUserRoleId(userRole.getUserRoleId());
            }
            userRoleDatasService.rawCreate(UserRoleDatasList);
        }
        //根据角色ID获取角色实体数据访问
        IUserRoleDEFieldsService userRoleDEFieldsService = ServiceFactory.getService(IUserRoleDEFieldsService.class);
        searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(userRoleDEFieldsService.FIELD_USERROLEID, userRoleId);
        List<UserRoleDEFieldsDTO> UserRoleDEFieldList = userRoleDEFieldsService.selectDefault(searchContextDTO);
        if (!UserRoleDEFieldList.isEmpty()) {
            for (UserRoleDEFieldsDTO dEFields : UserRoleDEFieldList) {
                dEFields.setUserRoleDEFieldsId(UuidGenerator.getUUID());
                dEFields.setUserRoleId(userRole.getUserRoleId());
            }
            userRoleDEFieldsService.rawCreate(UserRoleDEFieldList);
        }
    }
}