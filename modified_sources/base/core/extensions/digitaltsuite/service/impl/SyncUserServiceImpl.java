package com.deloitte.tms.base.core.extensions.digitaltsuite.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.tms.base.core.base.dataimport.BaseUserImportDataRuntime;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncUserService;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.core.security.service.IBaseUserService;
import com.deloitte.tms.core.constants.CoreConfigHelper;
import com.deloitte.tms.core.exception.BusinessException;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.util.bean.BeanUtil;

import lombok.extern.slf4j.Slf4j;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.runtime.security.UserContext;

/**
 * @description: 同步外围全量用户信息
 * @author: rzw
 * @create: 2022-10-10 11:04
 **/
@Slf4j
@Service("SyncUserServiceImpl")
public class SyncUserServiceImpl extends BaseUserImportDataRuntime implements ISyncUserService {


    @Autowired
    IBaseUserService baseUserService;

    /*** 执行syncUser操作
 * @param list 列表数据
 * @return 返回ServiceResponse类型的对象
 */
    @Override
    public ServiceResponse syncUser(List<BaseUserDTO> list) {
        super.initMap();
        ServiceResponse res = new ServiceResponse();
        try {
            List<String> result = new ArrayList<>();

            int line = 0;

            for (BaseUserDTO baseUser : list) {

                String error = "";

                line ++;

                baseUser.setBirthday(baseUser.getBirthday());
                baseUser.setReserver19(baseUser.getReserver19());

                //校验用户是否存在
                BaseUserDTO userDTO = baseUserMap.get().get(baseUser.getBaseUserName());
                if (ObjectUtils.isNotEmpty(userDTO)) {
                    error +="用户名已存在！";
                }


                String baseUserName = baseUser.getBaseUserName();
                String orgName = baseUser.getOrgName();
                String orgCode = (String) baseUser.get("orgCode");
                String baseCompanyCode4Data = baseUser.getBaseCompanyCode4Data();
                if (baseUserMap.get().containsKey(baseUserName)) {
                    baseUser.setBaseuserid(baseUserMap.get().get(baseUserName).getBaseuserid());
                }
                if (StringUtils.isBlank(baseUserName)) {
                    error +="用户名不能为空！";
                }
                if (StringUtils.isBlank(baseUser.getCname())) {
                    error +="中文姓名不能为空！";
                }

                if (StringUtils.isNotBlank(baseUser.getEmail())) {
                    EmailValidator validator = EmailValidator.getInstance();
                    if (!validator.isValid(baseUser.getEmail())) {
                        error +="邮件地址内容必须为电子邮件格式！";
                    }
                }

                Integer uerOrgRoleIsolationField =(Integer) BeanUtil.getIntPropertyField(baseUser,
						CoreConfigHelper.getFieldNameOfUerOrgRoleIsolation());
                if (uerOrgRoleIsolationField != null && uerOrgRoleIsolationField == 1) {
                    baseUserRoleEnableMap.get().put(baseUserName, uerOrgRoleIsolationField.toString());
                } else if (baseUserRoleEnableMap.get().containsKey(baseUserName)) {
                    baseUserRoleEnableMap.get().remove(baseUserName);
                }
                BaseOrgDTO topOrg = new BaseOrgDTO();
                if (StringUtils.isBlank(baseCompanyCode4Data)) {
                    error +="顶级组织不能为空！";
                } else {
                    topOrg = orghashMap.get().get(baseCompanyCode4Data);
                    if (topOrg != null) {
                        if (!"10".equals(topOrg.getOrgType())) {
                            error +=" 所属顶级组织类型不正确！";
                        }

                        baseUser.setBaseCompanyId4Data(topOrg.getBaseorgid());
                    } else {
                        error +=" 所属顶级组织名称不存在！";
                    }
                }

                if (StringUtils.isBlank(orgName)) {
                    error +="默认组织不能为空！";
                } else {
                    BaseOrgDTO baseOrg = orghashMap.get().get(orgName);
                    baseOrg = baseOrg == null ? orgCodehashMap.get().get(orgCode) : baseOrg;
                    if (baseOrg != null) {
                        if (topOrg != null) {
                            if (!topOrg.getBaseorgid().equals(baseOrg.getBaseCompanyId4Data()) && !topOrg.getBaseorgid().equals(baseOrg.getBaseorgid())) {
                                error +=" 所属组织 " + orgName + " 不在所属顶级组织 " + baseCompanyCode4Data + " 下存在！";
                            }
                        }
                        baseUser.setOrg_id(baseOrg.getBaseorgid());
                        baseUser.setOrgName(orgName);
                    } else {
                        error +=" 默认所属组织名称不存在！";
                    }
                }

                if (StringUtils.isNotBlank(baseUser.getDeptName())) {
                    if (StringUtils.isBlank(baseDeptMap.get().get(baseUser.getDeptName()))) {
                        error +=" 默认所属部门不存在！";
                    } else {
                        baseUser.setDept_id(baseDeptMap.get().get(baseUser.getDeptName()));
                    }
                }



                //合规校验 只能是 0/1
                if (ObjectUtils.isNotEmpty(baseUser.getReserver())) {
                    error =  complianceVerif(error , baseUser.getReserver(), "是否接收邮件,只能填写1或0！");
                }

                if (null == baseUser.getEnabledFlag()) {
                    error +="是否有效不能为空！";
                } else {
                    error = complianceVerif(error, DataObject.getStringValue(baseUser.getEnabledFlag(), ""), "是否有效,只能填写1或0！");
                }

                if (ObjectUtils.isEmpty(baseUser.get("Enable"))) {
                    error +="逻辑有效标志不能为空！";
                } else {
                    error = complianceVerif(error, DataObject.getStringValue(baseUser.get("Enable"), ""), "逻辑有效标志，只能填写1或0！");
                }


                if (StringUtils.isBlank(error)) {

                    String userId =  UserContext.getCurrent().getUserid();

                    if (StringUtils.isBlank(baseUser.getCreateMan())) {
                        baseUser.setCreateMan(userId);
                    }

                    if (StringUtils.isBlank(baseUser.getUpdateMan())) {
                        baseUser.setUpdateMan(userId);
                    }

                    baseUserService.create(baseUser);
                } else {
                    error = "第" + line + "行:" + error;
                    result.add(error);
                }
            }
            if (CollectionUtils.isEmpty(result)) {
                res.setSuccess(true);
                res.setSuccessCount(list.size());
            } else {
                StringBuilder stringBuilder = new StringBuilder();
                for (String error : result) {
                    stringBuilder.append(error);
                }
                throw new BusinessException(stringBuilder.toString());
            }
        } catch (Throwable e) {
            res.setSuccess(false);
            res.setMessageInfo(e.getMessage());
        }
        return res;
    }

    /**
     * 合规校验
     * @param error
     * @param verifField
     * @param message
     */
    public String complianceVerif(String error, String verifField, String message) {
        if (!"0".equals(verifField) && !"1".equals(verifField)) {
            error +=message;
        }
        return error;
    }
}
