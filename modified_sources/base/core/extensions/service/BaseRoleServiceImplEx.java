package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.deloitte.tms.base.core.common.dto.UserRoleDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleTypeDTO;
import com.deloitte.tms.base.core.common.service.IUserRoleService;
import com.deloitte.tms.base.core.security.dto.BaseRoleDTO;
import com.deloitte.tms.base.core.security.service.impl.BaseRoleServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Priority(100)
@Service
@Slf4j
public class BaseRoleServiceImplEx extends BaseRoleServiceImpl {

    @Autowired
    IUserRoleService userRoleService;

    /*** 执行onSyncRole操作
 * @param baseRole 角色
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public void onSyncRole(BaseRoleDTO baseRole)throws Throwable{

        UserRoleDTO userRole = setSyncValues(baseRole);
        userRoleService.save(userRole);

        //USER_ROLE与USER_ROLE_DETAIL实体上有双向的外键引用，导致JSON生成的时候会循环调用get外键实体的查询，会使程序陷入死循环
//		String roleJson = JSON.toJSONString(userRole, SerializerFeature.WriteMapNullValue);
//        String roleJson = DataObject.toJSONString(userRole, true);
//
//        HashMap<String, String> coreDataMap = new HashMap<String, String>();
//        coreDataMap.put("srfdeid", "USERROLE");
//        coreDataMap.put("srfcall", "SAVE");
//        coreDataMap.put("srfcallarg", roleJson);
//        SyncEntityByInterface.syncEntity(coreDataMap);
    }

    /*** 设置SyncValues的值
 * @param baseRole 角色
 * @return 返回UserRoleDTO类型的对象
 */
    public UserRoleDTO setSyncValues(BaseRoleDTO baseRole){
        UserRoleDTO userRole = new UserRoleDTO();
        userRole.setUserRoleId(baseRole.getBase_roleid());
        userRole.setUserRoleName(baseRole.getBase_rolename());
        userRole.setUserRoleType(baseRole.getRoleType());
        userRole.setUserData(baseRole.getBaseCompanyId4Data());     //存放所属公司ID
        userRole.setUserData2(baseRole.getRoleCode());
        return userRole;
    }

    /*** 执行onSyncRoleType操作
 * @param baseRole 角色
 * @throws Exception 当发生相关错误时抛出
 */
    @Override
    public void onSyncRoleType(BaseRoleDTO baseRole) throws Exception {
        UserRoleTypeDTO userRoleType = new UserRoleTypeDTO();
        baseRole.copyTo(userRoleType);
//        JSONObject roletype= new JSONObject() ;
//        setSyncRoleType(roletype,userRoleType);
//        HashMap<String, String> coreDataMap = new HashMap<String, String>();
//        coreDataMap.put("srfdeid", "USERROLETYPE");
//        coreDataMap.put("srfcall", "SAVE");
//        coreDataMap.put("srfcallarg",JSONObject.toJSONString(roletype, SerializerFeature.WriteMapNullValue));
//        SyncEntityByInterface.syncEntity(coreDataMap);
    }



    /*** 执行setSyncRoleType操作
 * @param roletype 类型
 * @param userRoleType 类型
 */
    public void setSyncRoleType(JSONObject roletype,UserRoleTypeDTO userRoleType)
    {
        roletype.put("USERROLETYPEID", userRoleType.getUserRoleTypeId());
        roletype.put("USERROLETYPENAME", userRoleType.getUserRoleTypeName());
        roletype.put("MEMO", userRoleType.getMemo());

    }

    @Override
    protected void onAfterRemove(String baseRoleId) throws Throwable {
        try {
            List<String> userRoleIdList = new ArrayList<>();
            userRoleIdList.add(baseRoleId);
            userRoleService.remove(userRoleIdList);
        } catch (Throwable e) {
            log.error("删除失败：" + e.getMessage());
            throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "删除失败");
        }
//        HashMap<String, String> coreDataMap = new HashMap<String, String>();
//        JSONObject obj = new JSONObject();
//        obj.put("USERROLEID", baseRole.getBase_roleid());
//        coreDataMap.put("srfdeid", "USERROLE");
//        coreDataMap.put("srfcallarg", obj.toString());
//        SyncEntityByInterface.removeEntity(coreDataMap);
    }
}
