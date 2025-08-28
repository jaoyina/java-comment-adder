package com.deloitte.tms.base.core.extensions.digitaltsuite.service;

import java.util.ArrayList;
import java.util.List;

import org.jfree.util.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.inner.webservie.HandleInnerRequestAbstractImpl;
import com.deloitte.tms.base.inner.webservie.InnerWebServiceRequest;
import com.deloitte.tms.core.result.ServiceResponse;

/**
 * @description: 同步外围全量用户信息接口
 * @author: rzw
 * @create: 2022-10-13 17:54
 **/
@Component("IDmBaseUserService")
public class IBaseUserServiceRequestImpl extends HandleInnerRequestAbstractImpl {

    @Autowired
    ISyncUserService syncUserService;

    /*** 处理相关业务逻辑
 * @param arg0 参数
 * @return 返回ServiceResponse类型的对象
 */
    @Override
    public ServiceResponse handleRequestImpl(InnerWebServiceRequest arg0) {
        String body = arg0.getMsgBody();
        Log.debug("RECEIVE: " + body);

        List<BaseUserDTO> list = new ArrayList<>();
        JSONArray array = JSON.parseArray(body);
        for (int i=0; i<array.size(); i++) {
            Object Enable = array.getJSONObject(i).get("Enable");
            BaseUserDTO baseUserDTO = JSON.toJavaObject(array.getJSONObject(i), BaseUserDTO.class);
            baseUserDTO.set("Enable", Enable);
            list.add(baseUserDTO);
        }
        return syncUserService.syncUser(list);
    }
}
