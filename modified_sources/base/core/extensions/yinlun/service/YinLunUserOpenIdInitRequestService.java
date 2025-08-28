package com.deloitte.tms.base.core.extensions.yinlun.service;

import com.deloitte.tms.base.inner.webservie.HandleInnerRequestAbstractImpl;
import com.deloitte.tms.base.inner.webservie.InnerWebServiceRequest;
import com.deloitte.tms.core.exception.TmsRuntimeException;
import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.ServiceFactory;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Primary
@Service("YinLunUserOpenIdInitRequestService")
public class YinLunUserOpenIdInitRequestService extends HandleInnerRequestAbstractImpl<String> {
	private static final ILogger log = LoggerFactory.getLogger(YinLunUserOpenIdInitRequestService.class);

	/*** 处理相关业务逻辑
 * @param request 请求对象
 * @return 返回ServiceResponse<String>类型的对象
 */
	@Override
	public ServiceResponse<String> handleRequestImpl(InnerWebServiceRequest request) {
		try {
			YinLunUserOpenIdInitService service = ServiceFactory.getService(YinLunUserOpenIdInitService.class);
			ServiceResponse<String> response = service.initFeiShuUserInfo();
			return response;
		} catch (TmsRuntimeException e) {
			throw e;
		} catch (Exception ex) {
			log.error(ex);
			throw new TmsRuntimeException(ex);
		}
	}
}
