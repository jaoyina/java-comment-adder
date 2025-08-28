package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.common.dto.UserRoleDetailDTO;
import com.deloitte.tms.base.core.common.service.IUserRoleDetailService;
import com.deloitte.tms.base.core.security.dto.RoleMemberDTO;
import com.deloitte.tms.base.core.security.service.impl.RoleMemberServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.util.ActionSession;
import net.ibizsys.runtime.util.ActionSessionManager;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.List;

@Priority(100)
@Service
@Slf4j
public class RoleMemberServiceImplEx extends RoleMemberServiceImpl {

    @Autowired
    IUserRoleDetailService userRoleDetailService;


    /*** 执行onBeforeCreate操作
 * @param et 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onBeforeCreate(RoleMemberDTO et) throws Throwable{
        try {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(this.FIELD_USER_ID, et.getUser_id());
            searchContextDTO.eq(this.FIELD_ROLE_ID, et.getRole_id());
            if (ObjectUtils.isEmpty(selectOne(searchContextDTO, true)))
                super.onBeforeCreate(et);
            syncData(et, false);
        } catch (Throwable e) {
            log.error("新增失败：" + e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(),"新增失败");
        }
    }

    /*** 执行onBeforeUpdate操作
 * @param et 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onBeforeUpdate(RoleMemberDTO et) throws Throwable {
        try {
            super.onBeforeUpdate(et);
            syncData(et, false);
        } catch (Throwable e) {
            log.error("修改失败：" + e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(),"修改失败");
        }
    }

    /*** 执行onBeforeRemove操作
 * @param baseRoleMemberId 唯一标识符字符串
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onBeforeRemove(String baseRoleMemberId) throws Throwable {
        try {
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(this.FIELD_BASE_ROLE_MEMBERID, baseRoleMemberId);
            RoleMemberDTO roleMemberDTO = selectOne(searchContextDTO, true);
            if (ObjectUtils.isNotEmpty(roleMemberDTO))
                syncData(roleMemberDTO, true);
            super.onBeforeRemove(baseRoleMemberId);
        } catch (Throwable e) {
            log.error("删除失败：" + e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(),"删除失败" + e.getMessage());
        }
    }

    private void syncData(RoleMemberDTO et, boolean isDel) throws Throwable {
        //与USERROLEDETAIL处理存在递归 设置递归条件  避免递归操作
        ActionSession actionSession = ActionSessionManager.getCurrentSessionMust();
        if(actionSession.registerRecursion("BASE_ROLE_MEMBER|USERROLEDETAIL|SYNC",String.format("%s||%s",et.getRole_id(),et.getUser_id()))) {
            // 新增、修改判断对应表是否存在记录，存在-跳过，不存在-插入
            // 删除判断对应表是否存在，存在-删除，不存在-跳过
            UserRoleDetailDTO urd = new UserRoleDetailDTO();
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(userRoleDetailService.FIELD_USEROBJECTID, et.getUser_id());
            searchContextDTO.eq(userRoleDetailService.FIELD_USERROLEID, et.getRole_id());

            UserRoleDetailDTO find = userRoleDetailService.selectOne(searchContextDTO, true);
            List<String> roleDetailIdList = new ArrayList<>();
            if (isDel) {
                if (ObjectUtils.isNotEmpty(find))
                    roleDetailIdList.add(find.getUserRoleDetailId());
                userRoleDetailService.remove(roleDetailIdList);
                return;
            } else {
                if (ObjectUtils.isNotEmpty(find))
                    return;
            }

            urd.setUserRoleDetailId(et.getBase_role_memberid());
            urd.setUserRoleDetailName(et.getBase_role_membername());
            urd.setUserRoleId(et.getRole_id());
            urd.setUserObjectId(et.getUser_id());
            urd.setUserObjectName(et.getUserName());
            userRoleDetailService.save(urd);
        }
    }
}
