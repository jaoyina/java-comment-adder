package com.deloitte.tms.base.core.extensions.digitaltsuite.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.deloitte.tms.base.core.base.dto.BaseTaxPayerDTO;
import com.deloitte.tms.base.core.extensions.digitaltsuite.service.ISyncTaxPayerService;
import com.deloitte.tms.base.inner.webservie.IInnerRestRequest;
import com.deloitte.tms.core.result.ServiceResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * @description: 同步外围全纳税人主体信息
 * @author: rzw
 * @create: 2022-10-17 10:15
 **/
@Api(value="/synctaxpayer", tags={"同步外围全量纳税人主体信息"})
@Controller("SyncTaxPayerController")
@RequestMapping(value = "/synctaxpayer/")
public class SyncTaxPayerController implements IInnerRestRequest<List<BaseTaxPayerDTO>, String> {

    @Autowired
    ISyncTaxPayerService syncTaxPayerService;

    /*** 处理相关业务逻辑
 * @param baseUserDTOList 列表数据
 * @return 返回ServiceResponse<String>类型的对象
 */
    @ApiOperation(value = "外围全量纳税人主体信息", notes = "同步外围全量纳税人主体信息", response = ServiceResponse.class)
    @Override
    @ResponseBody
    @PostMapping(value = "handleInnerRestRequest.do")
    public ServiceResponse<String> handleInnerRestRequest(@RequestBody List<BaseTaxPayerDTO> baseUserDTOList) {
        return syncTaxPayerService.syncTaxPayer(baseUserDTOList);
    }
}
