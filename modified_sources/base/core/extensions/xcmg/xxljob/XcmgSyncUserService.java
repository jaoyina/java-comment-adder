package com.deloitte.tms.base.core.extensions.xcmg.xxljob;

import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncUserService;
import com.deloitte.tms.base.core.extensions.rule.utils.DateUtils;
import com.deloitte.tms.base.core.extensions.xcmg.iam.*;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.result.ServiceResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.deloitte.tms.base.core.extensions.rule.utils.DateUtils.ISO_DATE_FORMAT;

@Service
public class XcmgSyncUserService {

    private static final ILogger LOG = LoggerFactory.getLogger(XcmgSyncUserService.class.getName());

    @Autowired
    XcmgIamService iamService;
    @Autowired
    XcmgIamSysTokenService tokenService;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    ISyncUserService syncUserService;

    /*** 执行syncUser操作
 * @param startDateStr 日期时间
 * @param endDateStr 日期时间
 * @return 返回ServiceResponse类型的对象
 */
    public ServiceResponse syncUser(String startDateStr, String endDateStr) {
        String token = tokenService.getSysToken();
        Date startDate, endDate;
        if (StringUtils.isNotEmpty(startDateStr)) {
            startDate = DateUtils.parse(startDateStr, DateUtils.ISO_DATETIME_FORMAT1);
        } else {
            startDate = DateUtils.parse("1900-01-01", ISO_DATE_FORMAT);
        }
        if (StringUtils.isNotEmpty(endDateStr)) {
            endDate = DateUtils.parse(endDateStr, DateUtils.ISO_DATETIME_FORMAT1);
        } else {
            endDate = null;
        }

        int page = 1, pageSize=100;
        int totalPageCount = 0;

        ServiceResponse serviceResponse = new ServiceResponse();
        long totalCount = 0;
        do {
            MsgDto<AccountDto> msgDto = iamService.findAccounts(token, page, pageSize, startDate, endDate);
            totalPageCount = msgDto.getTotalPageCount();
            totalCount = msgDto.getTotalcount();

            ServiceResponse resp = saveUser(msgDto.getDataList());
            serviceResponse.setSuccessCount(serviceResponse.getSuccessCount() + resp.getSuccessCount());
            serviceResponse.setMessageInfo(serviceResponse.getMessageInfo() + resp.getMessageInfo());

            page++;
        } while (page <= totalPageCount);
        serviceResponse.setErrorCount(totalCount - serviceResponse.getSuccessCount());
        return serviceResponse;
    }


    /*** 保存或存储数据
 * @param accountDtoList 数量
 * @return 返回ServiceResponse类型的对象
 */
    public ServiceResponse saveUser(List<AccountDto> accountDtoList) {
        List<BaseUserDTO> baseUserDTOList = new ArrayList<>(accountDtoList.size());
        for (AccountDto accountDto : accountDtoList) {
            BaseUserDTO baseUserDTO = new BaseUserDTO();
            baseUserDTO.setBaseUserName(accountDto.getLoginName());
            if (accountDto.getUserInfo() != null) {
                UserInfoDto userInfo = accountDto.getUserInfo();
                baseUserDTO.setEmail(userInfo.getEmail());
                baseUserDTO.setMobile(userInfo.getTelephone());
                baseUserDTO.setCname(userInfo.getName());
                baseUserDTO.setBaseCompanyCode4Data("徐工机械");
                baseUserDTO.setMima("Dtt123$%^123");
                int enabledFlag = accountDto.getStatus() == 1 ? 1 : 0;
                baseUserDTO.setEnabledFlag(enabledFlag);
                baseUserDTO.set("Enable", enabledFlag);
                if (userInfo.getExtraAttrs() != null && userInfo.getExtraAttrs().getWorkList() != null) {
                    List<UserInfoDto.WorkListElement> workList = null;
                    try {
                        workList = objectMapper.readValue(userInfo.getExtraAttrs().getWorkList(), new TypeReference<List<UserInfoDto.WorkListElement>>() {});
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                    if (workList != null && !workList.isEmpty()) {
                        UserInfoDto.WorkListElement workListElement = workList.get(0);
                        baseUserDTO.setOrgName(workListElement.getLeg_orgname());
                        baseUserDTO.set("orgCode", workListElement.getLeg_orgid());
                    }
                } else {
                    baseUserDTO.setOrgName("徐工集团工程机械股份有限公司");
                }
            }
            baseUserDTOList.add(baseUserDTO);
        }
        ServiceResponse serviceResponse = syncUserService.syncUser(baseUserDTOList);
        LOG.info("serviceResponse=", serviceResponse.toString());
        return serviceResponse;
    }

}
