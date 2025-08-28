package com.deloitte.tms.base.core.extensions.digitaltsuite.service;

import java.util.ArrayList;
import java.util.List;

import org.jfree.util.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.inner.webservie.HandleInnerRequestAbstractImpl;
import com.deloitte.tms.base.inner.webservie.InnerWebServiceRequest;
import com.deloitte.tms.core.result.ServiceResponse;

/**
 * @description: 同步外围全量纳税人主体信息
 * @author: rzw
 * @create: 2022-10-17 10:19
 **/
@Component("IDmBaseTaxPayerService")
public class IBaseTaxPayerServiceImpl extends HandleInnerRequestAbstractImpl {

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

        List<BaseTaxPayerDTO> list = new ArrayList<>();
        JSONArray array = JSON.parseArray(body);
        for (int i=0; i<array.size(); i++) {
            list.add(JSON.toJavaObject(array.getJSONObject(i), BaseTaxPayerDTO.class));
        }
        return taxPayerService.syncTaxPayer(list);
    }
}
