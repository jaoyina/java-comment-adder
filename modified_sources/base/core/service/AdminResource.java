package com.deloitte.tms.base.core.service;


import com.deloitte.tsuite.core.admin.FrmTableExtDef;
import com.deloitte.tsuite.core.admin.IDttAdminSystemGatewayAdminUtils;
import com.deloitte.tsuite.core.security.domain.InstallBaseDatas;
import com.deloitte.tsuite.core.service.AdminResourceBase;
import net.ibizsys.central.r8.security.AuthenticationUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统安装对外服务
 */
@RestController
public class AdminResource extends AdminResourceBase {

    @Autowired
    IDttAdminSystemGatewayAdminUtils dttAdminSystemGatewayAdminUtils;

    @Override
    protected ResponseEntity onInstallBaseDatas(InstallBaseDatas installBaseDatas) {
        genAuthenticationUser(installBaseDatas);
        dttAdminSystemGatewayAdminUtils.installBaseDatas(installBaseDatas);
        return null;
    }

    private void genAuthenticationUser(InstallBaseDatas installBaseDatas) {
        AuthenticationUser curUser = new AuthenticationUser();
        curUser.setUserid("admin");
        curUser.setUsername("admin");
        curUser.setSuperuser(1);
        curUser.setPersonid("admin");
        curUser.setPersonname("admin");
        curUser.setSrfdcsystemid(installBaseDatas.getSystemTag());
        curUser.setSrfsystemid(installBaseDatas.getSystemTag());
        curUser.setAuthorities(new ArrayList<>());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(curUser, null, curUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /*** 执行onGetExtDEF操作
 * @param strTable 字符串参数
 * @return 返回List<FrmTableExtDef>类型的列表
 */
    @Override
    public List<FrmTableExtDef> onGetExtDEF(String strTable) {
        return dttAdminSystemGatewayAdminUtils.getExtDEF(strTable);
    }
}
