package com.deloitte.tms.base.core.extensions.digitaltsuite.service;

import java.util.ArrayList;
import java.util.List;

import org.jfree.util.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.inner.webservie.HandleInnerRequestAbstractImpl;
import com.deloitte.tms.base.inner.webservie.InnerWebServiceRequest;
import com.deloitte.tms.core.result.ServiceResponse;

/**
 * @description: 同步外围全量组织信息接口
 * @author: rzw
 * @create: 2022-10-14 18:49
 **/
@Component("IBaseOrgService")
public class IBaseOrgServiceRequestImpl extends HandleInnerRequestAbstractImpl {
    @Autowired
    ISyncOrgService syncOrgService;

    /*** 处理相关业务逻辑
 * @param arg0 参数
 * @return 返回ServiceResponse类型的对象
 */
    @Override
    public ServiceResponse handleRequestImpl(InnerWebServiceRequest arg0) {
        String body = arg0.getMsgBody();
        Log.debug("RECEIVE: " + body);

        List<BaseOrgDTO> list = new ArrayList<>();
        JSONArray array = JSON.parseArray(body);
        for (int i=0; i<array.size(); i++) {
            Object Enable = array.getJSONObject(i).get("Enable");
            BaseOrgDTO baseOrgDTO = JSON.toJavaObject(array.getJSONObject(i), BaseOrgDTO.class);
            baseOrgDTO.set("Enable", Enable);
            list.add(baseOrgDTO);
        }
        return syncOrgService.syncOrg(list);
    }
}
