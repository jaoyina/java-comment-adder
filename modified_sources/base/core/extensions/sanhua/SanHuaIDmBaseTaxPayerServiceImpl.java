package com.deloitte.tms.base.core.extensions.sanhua;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.jfree.util.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncTaxPayerService;
import com.deloitte.tms.base.core.extensions.sanhua.entity.MdmTaxPayerReq;
import com.deloitte.tms.base.inner.webservie.HandleInnerRequestAbstractImpl;
import com.deloitte.tms.base.inner.webservie.InnerWebServiceRequest;
import com.deloitte.tms.core.result.ServiceResponse;

/**
 * 三花对接纳税主体接口
 **/
@Component("SanHuaIDmBaseTaxPayerService")
public class SanHuaIDmBaseTaxPayerServiceImpl extends HandleInnerRequestAbstractImpl {

	@Autowired
	ISyncTaxPayerService taxPayerService;

	/*** 处理相关业务逻辑
 * @param request 请求对象
 * @return 返回ServiceResponse类型的对象
 */
	@Override
	public ServiceResponse handleRequestImpl(InnerWebServiceRequest request) {
		String body = request.getMsgBody();
		Log.debug("RECEIVE: " + body);


		List<MdmTaxPayerReq> taxPayers = JSONObject.parseArray(body, MdmTaxPayerReq.class);

		List<BaseTaxPayerDTO> collect = taxPayers.stream().map(MdmTaxPayerReq::coverToBaseTaxPayer)
				.collect(Collectors.toList());
		return taxPayerService.syncTaxPayer(collect);
	}
}
