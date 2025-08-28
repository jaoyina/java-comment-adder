package com.deloitte.tms.base.core.service;

import com.deloitte.tms.base.core.base.dto.MsgIntNotificationDTO;
import com.deloitte.tms.base.core.common.dto.LoginLogDTO;
import com.deloitte.tms.base.core.extensions.service.MsgIntNotificationServiceImplEx;
import com.deloitte.tms.base.core.service.dto.UpdateIsDoneModel;
import com.deloitte.tms.base.workflow.enums.WFActionEnum;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.session.JwtUtil;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.session.UserInfo;
import com.deloitte.tms.core.session.UserToken;
import com.deloitte.tms.core.util.web.CookieUtil;
import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.security.IUserContext;
import net.ibizsys.runtime.security.UserContext;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.h2.util.StringUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class UpdateIMsgsDoneResource {
	private static final Log log = LogFactory.getLog(UpdateIMsgsDoneResource.class);
	
	/*** 更新相关数据
 * @param request 请求对象
 * @param httprequest 请求对象
 * @return 返回字符串结果
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@PostMapping("/updateIsDone2.do")
	public String updateIsDone(@RequestBody UpdateIsDoneModel request, HttpServletRequest httprequest) throws Throwable {
		MsgIntNotificationServiceImplEx msgIntNotificationServie = SpringContextHolder.getBean(MsgIntNotificationServiceImplEx.class);
		String parameter = request.getId();
		String userId = ServiceContext.getUserId();
		String action = request.getAction();
		SearchContextDTO selectCond = new SearchContextDTO();
		selectCond.eq(msgIntNotificationServie.FIELD_FILEAT2, parameter);
		selectCond.eq(msgIntNotificationServie.FIELD_ISDONE, 0);
		List<MsgIntNotificationDTO> select = msgIntNotificationServie.selectDefault(selectCond);

		if (WFActionEnum.WF_ACTION_CLOSE.getCode().equals(action)) {
			// 撤销时删除消息
			msgIntNotificationServie.remove(select.stream().map(MsgIntNotificationDTO::getMsgIntNotificationId).collect(Collectors.toList()));
		} else {
			// 其他情况更新为已办已阅
			for (MsgIntNotificationDTO msgIntNotification: select) {
				msgIntNotification.setIsdone(1);
				msgIntNotification.setIsRead(1);
				msgIntNotificationServie.save(msgIntNotification);
			}
		}

		return "200";
	}

	/*** 更新相关数据
 * @param request 请求对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@PostMapping("/updateIsDone.do")
	public void updateIsDone(HttpServletRequest request) throws Throwable {
		MsgIntNotificationServiceImplEx msgIntNotificationServie = SpringContextHolder.getBean(MsgIntNotificationServiceImplEx.class);
		String parameter = request.getParameter("id");
		SearchContextDTO selectCond = new SearchContextDTO();
		selectCond.eq(msgIntNotificationServie.FIELD_MSGINTNOTIFICATIONID, parameter);
		List<MsgIntNotificationDTO> select = msgIntNotificationServie.selectDefault(selectCond);
		if (!select.isEmpty()) {
			MsgIntNotificationDTO msgIntNotification = select.get(0);
			msgIntNotification.setIsRead(1);
			msgIntNotificationServie.save(msgIntNotification);
		}
	}

}