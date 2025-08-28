package com.deloitte.tms.base.core.extensions.xcmg.iam;

import com.deloitte.tms.base.core.extensions.rule.utils.DateUtils;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.enums.InterfaceModeEnums;
import com.deloitte.tms.core.enums.StatusEnums;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.orm.TInterfaceLog;
import com.deloitte.tms.core.service.ServiceFactory;
import com.deloitte.tms.core.service.esb.InterfaceLogService;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.esotericsoftware.kryo.util.ObjectMap;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static com.deloitte.tms.core.enums.InterfaceDirectionEnums.OUTBOUND;

@Service
public class XcmgIamService {

    private static final ILogger LOG = LoggerFactory.getLogger(XcmgIamService.class.getName());

    String domainName = CoreContextUtil.getCommonContextProperty("xcmg.iam.domainname", "https://iamsit.xcmg.com", "徐工iam接口域名");
    String appSn = CoreContextUtil.getCommonContextProperty("xcmg.iam.appSn", "APP010", "徐工iam接口应用编码");

    private static final String UIM_LOGIN_USER_ID = "uim-login-user-id";
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;


    /*** 查找或查询相关数据
 * @param token 令牌
 * @param page 分页参数
 * @param pageSize 大小
 * @param startTime 时间戳
 * @param endTime 时间戳
 * @return 返回MsgDto<AccountDto>类型的对象
 */
    public MsgDto<AccountDto> findAccounts(String token, int page, Integer pageSize, Date startTime, Date endTime) {
        pageSize = pageSize == null ? 100 : pageSize;
        AccountReqDto accountReqDto = new AccountReqDto(appSn);
        String url = domainName + "/api/v2/account/find?withUser=1&page={page}&limit={limit}&startTime={startTime}&endTime={endTime}";
        String startTimeStr = startTime == null ? "" : DateUtils.formatTime(startTime, DateUtils.ISO_DATETIME_FORMAT1);
        String endTimeStr = endTime == null ? "" : DateUtils.formatTime(endTime, DateUtils.ISO_DATETIME_FORMAT1);

        HttpHeaders headers = new HttpHeaders();
        headers.add(UIM_LOGIN_USER_ID, token);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        HttpEntity<AccountReqDto> req = new HttpEntity<>(accountReqDto, headers);
        IamAccountRespDto resp;

        InterfaceLogService interfaceLogService = ServiceFactory.getService(InterfaceLogService.class);
        String uuid = UuidGenerator.getUUID();
        // 记录数、成功数、状态、目标系统、来源系统字段必填
        TInterfaceLog interfaceLog = new TInterfaceLog();
        interfaceLog.setInterfaceLogid(uuid);
        interfaceLog.setInterfaceScope("/api/v2/account/find");
        interfaceLog.setRequestBody("token="+token+" page="+page+" pageSize="+pageSize+ " startTime="+startTimeStr+" endTime="+endTimeStr);
        interfaceLog.setInterfaceMode(InterfaceModeEnums.RESTFUL.name());
        interfaceLog.setInterfaceDirection(OUTBOUND.name());
        interfaceLog.setFromSys("TAX");
        interfaceLog.setToSys("IAM");
        interfaceLog.setRecordNumber("0");
        interfaceLog.setSuccessNumber(0L);
        interfaceLog.setStatus(StatusEnums.PROCESSING.name());
        interfaceLog.setStartDate(new Date());
        interfaceLog.setCreatedate(new Date());
        interfaceLogService.log(interfaceLog);


        try {
            String respbody = restTemplate.postForObject(url, req, String.class, page, pageSize, startTimeStr, endTimeStr);
            LOG.info("respbody", respbody);

            interfaceLog.setResponseBody(respbody);

            try {
                resp = objectMapper.readValue(respbody, IamAccountRespDto.class);
            } catch (JsonProcessingException ex) {
                LOG.error(ex.getMessage(), ex);
                interfaceLog.setStatus(StatusEnums.ERROR);
                throw new RuntimeException(ex);
            }
            if (!IamRespCode.SUCESS.equals(resp.getCode())) {
                LOG.error("iam系号接口失败", resp.toString());
                interfaceLog.setStatus(StatusEnums.ERROR);
                interfaceLog.setErrorDetail(resp.toString());
                throw new TmsRuntimeException(resp.toString());
            }

            interfaceLog.setRecordNumber(String.valueOf(resp.getMsg().getTotalcount()));
            interfaceLog.setSuccessNumber(Long.valueOf(resp.getMsg().getTotalcount()));
            interfaceLog.setStatus(StatusEnums.SUCCESS);

        } catch (RestClientResponseException e) {
            LOG.error("iam账号接口失败", String.valueOf(e.getRawStatusCode()), e.getResponseBodyAsString());
            interfaceLog.setStatus(StatusEnums.ERROR);
            throw new TmsRuntimeException("iam系统账号接口失败" + e.getResponseBodyAsString());
        } finally {
            interfaceLogService.log(interfaceLog);
        }

        return resp.getMsg();
    }

}
