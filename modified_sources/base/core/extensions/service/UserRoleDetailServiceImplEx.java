package com.deloitte.tms.base.core.extensions.service;

import com.deloitte.tms.base.core.common.dto.UserRoleDetailDTO;
import com.deloitte.tms.base.core.common.service.impl.UserRoleDetailServiceImpl;
import com.deloitte.tms.base.core.security.dto.RoleMemberDTO;
import com.deloitte.tms.base.core.security.service.IRoleMemberService;
import liquibase.pro.packaged.S;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.util.ActionSession;
import net.ibizsys.runtime.util.ActionSessionManager;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.List;

@Priority(100)
@Service
public class UserRoleDetailServiceImplEx  extends UserRoleDetailServiceImpl {

    @Autowired
    IRoleMemberService roleMemberService;

    @Override
    protected void onBeforeRemove(String key) throws Throwable {
        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(this.FIELD_USERROLEDETAILID, key);
        UserRoleDetailDTO userRoleDetailDTO = selectOne(searchContextDTO, true);
        if (ObjectUtils.isNotEmpty(userRoleDetailDTO))
            syncData(userRoleDetailDTO, true);
        super.onBeforeRemove(key);
    }

    /*** 执行onBeforeCreate操作
 * @param et 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onBeforeCreate(UserRoleDetailDTO et) throws Throwable {

        SearchContextDTO searchContextDTO = new SearchContextDTO();
        searchContextDTO.eq(this.FIELD_USEROBJECTID, et.getUserObjectId());
        searchContextDTO.eq(this.FIELD_USERROLEID, et.getUserRoleId());
        if (ObjectUtils.isEmpty(selectOne(searchContextDTO, true)))
            super.onBeforeCreate(et);
        syncData(et, false);
    }

    /*** 更新相关数据
 * @param et 参数
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void update(UserRoleDetailDTO et) throws Throwable {
        super.update(et);
        syncData(et, false);
    }

    private void syncData(UserRoleDetailDTO et, boolean isDel) throws Throwable {
        //与BASE_ROLE_MEMBER处理存在递归 设置递归条件  避免递归操作
        ActionSession actionSession = ActionSessionManager.getCurrentSessionMust();
        if(actionSession.registerRecursion("BASE_ROLE_MEMBER|USERROLEDETAIL|SYNC",String.format("%s||%s",et.getUserRoleId(),et.getUserObjectId()))) {
            // 新增、修改判断对应表是否存在记录，存在-跳过，不存在-插入
            // 删除判断对应表是否存在，存在-删除，不存在-跳过
            SearchContextDTO searchContextDTO = new SearchContextDTO();
            searchContextDTO.eq(roleMemberService.FIELD_USER_ID, et.getUserObjectId());
            searchContextDTO.eq(roleMemberService.FIELD_ROLE_ID, et.getUserRoleId());
            RoleMemberDTO rm = roleMemberService.selectOne(searchContextDTO, true);
            if (isDel) {
                if (ObjectUtils.isNotEmpty(rm)) {
                    String id = rm.getBase_role_memberid();
                    rm = new RoleMemberDTO();
                    rm.setBase_role_memberid(id);

                    List<String> stringList = new ArrayList<>();
                    stringList.add(rm.getBase_role_memberid());
                    roleMemberService.remove(stringList);
                }
                return;
            } else {
                if (ObjectUtils.isNotEmpty(rm)) {
                    return;
                } else {
                    rm = new RoleMemberDTO();
                }
            }
            rm.setBase_role_memberid(et.getUserRoleDetailId());
            rm.setBase_role_membername(et.getUserRoleDetailName());
            rm.setUser_id(et.getUserObjectId());
            rm.setRole_id(et.getUserRoleId());
            roleMemberService.save(rm);
        }
    }

}
