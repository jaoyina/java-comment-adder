package com.deloitte.tms.base.core.extensions.service;

import com.alibaba.fastjson.JSON;
import com.deloitte.tms.base.core.common.dto.OrgSecUserDTO;
import com.deloitte.tms.base.core.common.service.impl.OrgSecUserServiceImpl;
import net.ibizsys.central.util.ISearchContextDTO;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;
import net.ibizsys.runtime.security.UserContext;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Priority;
import java.util.*;

@Priority(100)
@Service
public class OrgSecUserServiceImplEx extends OrgSecUserServiceImpl {

    @Override
    protected void onRemoveDefault(List<String> keys) throws Throwable {

    }

    /*** 执行fetchCurUserOrgLIst操作
 * @param dto 数据传输对象
 * @return 返回Page<OrgSecUserDTO>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    @Override
    public Page<OrgSecUserDTO> fetchCurUserOrgLIst(ISearchContextDTO dto)throws Throwable{

        if (ObjectUtils.isEmpty(dto.get("srfaction"))){
            return new PageImpl<>(new ArrayList<>());
        }
        String strAction = dto.get("srfaction").toString();
        if ("fetchOrgs".equals(strAction)) {
            // 取出用户所属组织列表
            Page<OrgSecUserDTO> lOrgSecUser  = super.fetchCurUserOrgLIst(dto);
            List<OrgSecUserDTO> sortOrgSecUser = new ArrayList<>();
            List<Map<String, String>> resultOrgs = new ArrayList<>();
            Map<String, String> single;
            String defaultId = null;
            for (OrgSecUserDTO org : lOrgSecUser) {
                if (StringUtils.isEmpty(org.getOrgId())) {
                    continue;
                }
                // 默认机构
                if (org.getDefaultFlag() == 1) {
                    defaultId = org.getOrgId();
                    single = new HashMap<>();
                    single.put("id", org.getOrgId());
                    single.put("text", org.getOrgName());
                    resultOrgs.add(single);
                } else {
                    sortOrgSecUser.add(org);
                }
            }

            Collections.sort(sortOrgSecUser, Comparator.comparing(OrgSecUserDTO::getOrgName));

            for (OrgSecUserDTO org : sortOrgSecUser) {
                single = new HashMap<>();
                single.put("id", org.getOrgId());
                single.put("text", org.getOrgName());
                if(!resultOrgs.contains(single)) {
                    resultOrgs.add(single);
                }
            }

            // 默认选择当前登录的组织机构id
            if (ObjectUtils.isNotEmpty(UserContext.getCurrent()) && !StringUtils.isEmpty(UserContext.getCurrent().getOrgid())) {
                defaultId = UserContext.getCurrent().getOrgid();
            }

            // 返回用户所属组织列表
//            mdAjaxActionResult.setExtAttr("list", JSON.parseArray(JSON.toJSONString(resultOrgs)));
//            mdAjaxActionResult.setExtAttr("defaultId", defaultId);
            List<OrgSecUserDTO> orgSecUserDTOList = lOrgSecUser.getContent();
            if (ObjectUtils.isNotEmpty(orgSecUserDTOList)){
                for (OrgSecUserDTO secUserDTO : orgSecUserDTOList) {
                    secUserDTO.set("defaultId", defaultId);
                }
            }
            return new PageImpl<>(orgSecUserDTOList);
        } else if ("switchOrg".equals(strAction)) {
//            //请求参数：组织机构id
//            String id = dto.get("oid").toString();
//            ((BaseContext)this.getSystemRuntime()).(id)BaseUAAResource.;
            return new PageImpl<>(new ArrayList<>());

        }else if("fetchLang".equals(strAction)){
            //取得当前session中的Lang
//            return BaseUtil.fetchLang();

        }else if("switchLang".equals(strAction)){
            //请求参数：语言locale
//            String localization = this.getWebContext().getPostOrParamValue("oid");
//            BaseUtil.switchLang(localization);
//            return mdAjaxActionResult;
        }
            return new PageImpl<>(new ArrayList<>());
    }

}
