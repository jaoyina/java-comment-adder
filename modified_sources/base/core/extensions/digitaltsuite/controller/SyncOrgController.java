package com.deloitte.tms.base.core.extensions.digitaltsuite.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.deloitte.tms.base.core.base.dto.BaseOrgDTO;
import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncOrgService;
import com.deloitte.tms.base.inner.webservie.IInnerRestRequest;
import com.deloitte.tms.core.result.ServiceResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * @description: 同步外围全量组织信息
 * @author: rzw
 * @create: 2022-10-13 10:41
 **/
@Api(value="/syncorg", tags={"同步外围全量组织信息接口"})
@Controller("SyncOrgController")
@RequestMapping(value = "/syncorg/")
public class SyncOrgController implements IInnerRestRequest<List<BaseOrgDTO>, String> {

    @Autowired
    ISyncOrgService suiteOrgService;


    /*** 处理相关业务逻辑
 * @param baseOrgDTOList 列表数据
 * @return 返回ServiceResponse<String>类型的对象
 */
    @ApiOperation(value = "外围全量组织信息", notes = "同步外围全量组织信息", response = ServiceResponse.class)
    @Override
    @ResponseBody
    @PostMapping(value = "handleInnerRestRequest.do")
    public ServiceResponse<String> handleInnerRestRequest(@RequestBody List<BaseOrgDTO> baseOrgDTOList) {
        return suiteOrgService.syncOrg(baseOrgDTOList);
    }
}
