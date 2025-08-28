package com.deloitte.tms.base.core.extensions.service;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Priority;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.IR8SystemGatewayUAAUtils;
import net.ibizsys.central.r8.security.AuthenticationUser;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.runtime.security.UserContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.base.dto.BaseDashboardDTO;
import com.deloitte.tms.base.core.base.service.impl.BaseDashboardServiceImpl;

@Priority(100)
@Service
@Slf4j
public class BaseDashboardServiceImplEx extends BaseDashboardServiceImpl{

	@Autowired
    private IR8SystemGatewayUAAUtils iR8SystemGatewayUAAUtils;
	
	/*** 执行fetchOrgswitch操作
 * @param dto 数据传输对象
 * @return 返回Page<BaseDashboardDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public Page<BaseDashboardDTO> fetchOrgswitch(ISearchContextDTO dto) throws Throwable {
		String orgId = (String)dto.get("id");
    	String system = this.getSystemRuntime().getName();
    	String username = UserContext.getCurrent().getUsername();
//    	iR8SystemGatewayUAAUtils.resetByUsername(username);
    	AuthenticationUser remoteAuthUser = iR8SystemGatewayUAAUtils.loadUserByUsername(system, orgId, username);
    	AuthenticationUser authUser = AuthenticationUser.getAuthenticationUser();
    	authUser.setSessionParams(remoteAuthUser.getSessionParams());
    	authUser.setOrgid(remoteAuthUser.getOrgid());
    	authUser.setOrgcode(remoteAuthUser.getOrgcode());
    	authUser.setOrgname(remoteAuthUser.getOrgname());
    	authUser.setOrgInfo(remoteAuthUser.getOrgInfo());
    	authUser.setPorg(remoteAuthUser.getPorg());
    	authUser.setSorg(remoteAuthUser.getSorg());
    	
//    	UserContext.setCurrent(authUser);
    	List<BaseDashboardDTO> datas = new ArrayList<>();
    	return new PageImpl<BaseDashboardDTO>(datas, dto.getPageable(), datas.size());
	}
}
