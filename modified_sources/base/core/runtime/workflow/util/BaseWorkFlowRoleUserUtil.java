package com.deloitte.tms.base.core.runtime.workflow.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;

import com.deloitte.tms.base.core.base.dto.BaseWorkFlowDTO;
import com.deloitte.tms.base.core.common.dto.UserRoleDetailDTO;
import com.deloitte.tms.base.core.common.service.IUserRoleDetailService;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;

import net.ibizsys.central.r8.ou.util.domain.Emp;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.IEntityDTO;
import net.ibizsys.central.util.SearchContextDTO;

public class BaseWorkFlowRoleUserUtil {
	
	/*** 执行getBaseWorkFlowWFRoleUser操作
 * @param entity 实体对象
 * @param userRoleIdField 唯一标识符字符串
 * @param userIdField 唯一标识符字符串
 * @return 返回List<Emp>类型的列表
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	public static List<Emp> getBaseWorkFlowWFRoleUser(IEntityDTO entity, String userRoleIdField, String userIdField) throws Throwable {
		IUserRoleDetailService roleService = SpringContextHolder.getBean(IUserRoleDetailService.class);
        Map<String, BaseUserDTO> userMap = findAllUserMap();
        String userRoleIds = (String) entity.get(userRoleIdField);
		String userIds = (String) entity.get(userIdField);
		Set<String> roleSet = new HashSet<String>();
		Set<String> idSet = new HashSet<String>();
		
		//处理角色
		if (userRoleIds!=null) {
			String[] userRoleIdList = userRoleIds.split(";");
			for (String id: userRoleIdList) {
				SearchContextDTO sc = new SearchContextDTO();
				sc.eq(IUserRoleDetailService.FIELD_USERROLEID, id);
				List<UserRoleDetailDTO> list = roleService.selectDefault(sc);
				for (UserRoleDetailDTO detail : list) {
					roleSet.add(detail.getUserObjectId());
				}
			}
		}
		
		//处理指定人员
		if (userIds!=null) {
			String[] userIdList = userIds.split(";");
			for (String id: userIdList) {
				idSet.add(id);
			}
		}
		
		if (!idSet.isEmpty()&&!roleSet.isEmpty()) {
			//均存在，只保留在角色中的指定人员
			idSet.retainAll(roleSet);
		} else if (!roleSet.isEmpty()) {
			//不存在人员则将所有角色人员作为结果
			idSet = roleSet;
		}
		
		//此时idSet就是符合条件的人员
		List<Emp> userList = new ArrayList<Emp>();
		Iterator<String> it = idSet.iterator();
		while (it.hasNext()) {
			String userid = it.next();
			//增加有效用户
			if (userMap.containsKey(userid)&&1==userMap.get(userid).getEnabledFlag()) {
				Emp emp = new Emp();
		        emp.setUserid(userid);
		        emp.setUsername(userMap.get(userid).getBaseUserName());
		        userList.add(emp);
			}	
		}
		
		return userList;
	}
	
	private static Map<String, BaseUserDTO> findAllUserMap() throws Throwable {
		IBaseUserService baseUserService = SpringContextHolder.getBean(IBaseUserService.class);
		Map<String, BaseUserDTO> map = new HashMap<>();
		List<BaseUserDTO> list = baseUserService.selectDefault(new SearchContextDTO());
		for (BaseUserDTO user : list) {
			map.put(user.getBaseuserid(), user);
		}
		return map;
	}
}
