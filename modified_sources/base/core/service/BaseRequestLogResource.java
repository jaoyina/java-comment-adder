package com.deloitte.tms.base.core.service;

import java.sql.Timestamp;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.tms.base.core.dev.dto.FrmRequestLogDTO;
import com.deloitte.tms.base.core.dev.service.IFrmRequestLogService;
import com.deloitte.tms.base.srv.util.json.JsonUtil;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.service.CoreExecutorService;
import com.deloitte.tms.core.service.ServiceHelper;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.string.StringUtil;
import com.deloitte.tms.core.util.string.UuidGenerator;
import com.deloitte.tms.core.util.web.WebUtil;

import net.ibizsys.central.r8.security.AuthenticationUser;

/**
 * 前端操作审计
 */
@RestController
public class BaseRequestLogResource {
	private static final CoreExecutorService threadPool = ServiceHelper.newFixedThreadPool("requestLog-threadPool");
	private static final ILogger logger = LoggerFactory.getLogger(BaseRequestLogResource.class);

	private static final String REQUEST_TYPE_SPLIT = "->";
	@Autowired
	IFrmRequestLogService requestLogService;
	private static final int MAX_LEN_REQUEST_LOG_TYPE = 2000;

	/*** 执行log操作
 * @param request 请求对象
 * @param requestLogs 请求对象
 * @return 返回ResponseEntity类型的对象
 */
	@PostMapping(value = "/uaa/log")
	public ResponseEntity log(HttpServletRequest request, @RequestBody List<FrmRequestLogDTO> requestLogs) {
		AuthenticationUser curUser = AuthenticationUser.getAuthenticationUser();
		String subsystem = WebUtil.getHeader(request, "srfsystemid");
		String strIpAddress = WebUtil.getIpAddr(request);
		if (threadPool.getQueueCount() > threadPool.getCorePoolSize()) {
			log2db(curUser, subsystem, strIpAddress, requestLogs);
		} else {
			threadPool.execute(new Runnable() {

				@Override
				public void run() {
					log2db(curUser, subsystem, strIpAddress, requestLogs);
				}
			});
		}

		return ResponseEntity.ok().body(null);
	}

	private void log2db(AuthenticationUser curUser, String subsystem, String strIpAddress,
			List<FrmRequestLogDTO> requestLogs) {
		try {
			for (FrmRequestLogDTO requestLogDTO : requestLogs) {
				requestLogDTO.setFrmRequestLogUuid(UuidGenerator.getTimestampUuid());
				requestLogDTO.setRecUpdUid(curUser.getUserid());
				requestLogDTO.setRecCrtUid(curUser.getUserid());
				requestLogDTO.setOrgId(curUser.getOrgid());
				requestLogDTO.setRecCrtDt(new Timestamp(System.currentTimeMillis()));
				requestLogDTO.setTimestampVersion(new Timestamp(System.currentTimeMillis()));
				requestLogDTO.setRequestId(ServiceContext.getRequestUuid());
				requestLogDTO.setTenantCode(ServiceContext.getTenantCode());
				requestLogDTO.setTenantId(ServiceContext.getTenantId());
				requestLogDTO.setRecVersion(1L);
				requestLogDTO.setRequestIpIp(strIpAddress);
				if (StringUtil.isNotEmpty(requestLogDTO.getRequesType())) {
					String requestType = requestLogDTO.getRequesType();

					if (requestType.contains("?")) {
						requestType = requestType.substring(0, requestType.indexOf('?'));
					}
					if (requestType.contains(REQUEST_TYPE_SPLIT)) {
						Set<String> requestTypeSet = new LinkedHashSet<>(
								StringUtil.toListBySplit(requestLogDTO.getRequesType(), REQUEST_TYPE_SPLIT));

						requestType = StringUtil.toString(requestTypeSet, REQUEST_TYPE_SPLIT);
					}
					requestType = StringUtil.remove(requestType, "undefined").trim();
					if (requestType.startsWith(REQUEST_TYPE_SPLIT)) {

						if (StringUtil.isNotEmpty(subsystem)) {
							requestType = subsystem.toUpperCase() + " " + requestType;
						}
					}
					if (requestType.length() > MAX_LEN_REQUEST_LOG_TYPE) {
						requestLogDTO.setRequesType(requestType.substring(0, MAX_LEN_REQUEST_LOG_TYPE));
					}

				}
				int idx = requestLogDTO.getRequestUrlUrl().indexOf('?');
				if (idx > 0) {
					requestLogDTO.setQueryString(requestLogDTO.getRequestUrlUrl().substring(idx + 1));
					requestLogDTO.setRequestUrlUrl(requestLogDTO.getRequestUrlUrl().substring(0, idx));
				}
			}

			requestLogService.rawCreate(requestLogs, false);
		} catch (Throwable throwable) {
			logger.debug("前端操作审计日志内容:\n" + JsonUtil.bean2json(requestLogs));
			logger.error("前端操作审计异常", throwable);
		}
	}
}
