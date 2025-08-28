package com.deloitte.tms.base.core.extensions.digitaltsuite.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncUserService;
import com.deloitte.tms.base.core.security.dto.BaseUserDTO;
import com.deloitte.tms.base.inner.webservie.IInnerRestRequest;
import com.deloitte.tms.core.result.ServiceResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * @description:
 * @author: rzw
 * @create: 2022-10-10 10:22
 **/
@Api(value="/syncuser", tags={"同步外围全量用户信息接口"})
@Controller("SyncUserController")
@RequestMapping(value = "/syncuser/")
public class SyncUserController implements IInnerRestRequest<List<BaseUserDTO>, String> {


    @Autowired
    ISyncUserService userService;

    /*** 处理相关业务逻辑
 * @param baseUserDTOList 列表数据
 * @return 返回ServiceResponse<String>类型的对象
 */
    @ApiOperation(value = "外围全量用户信息", notes = "同步外围全量用户信息", response = ServiceResponse.class)
    @Override
    @ResponseBody
    @PostMapping(value = "handleInnerRestRequest.do")
    public ServiceResponse<String> handleInnerRestRequest(@RequestBody List<BaseUserDTO> baseUserDTOList) {
        return userService.syncUser(baseUserDTOList);
    }
}
