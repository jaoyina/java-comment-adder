package com.deloitte.tms.base.core.extensions.xcmg.xxljob;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.exception.ExceptionResult;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.service.ServiceHelper;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;
import com.xxl.job.core.log.XxlJobLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@JobHandler(value = "syncUserJobHandler")
@Component
public class SyncUserJobHandler extends IJobHandler {

    @Autowired
    XcmgSyncUserService syncUserService;

    /*** 执行execute操作
 * @param param 字符串参数
 * @return 返回ReturnT<String>类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    @Override
    public ReturnT<String> execute(String param) throws Exception {

        JSONObject json = JSON.parseObject(param);
        String startTime = json.getString("startTime");
        String endTime = json.getString("endTime");
        String tenantId = json.getString("tenantId");

        final ServiceResponse[] serviceResponse = new ServiceResponse[1];

        ServiceHelper.runAsSystemSession(tenantId, null, new Runnable() {
            @Override
            public void run() {
                try {
                    serviceResponse[0] = syncUserService.syncUser(startTime, endTime);
                    XxlJobLogger.log(serviceResponse[0].toString());
                } catch (Exception e) {
                    XxlJobLogger.log(e.getMessage(), e);
                    ExceptionResult exceptionResult = new ExceptionResult(e);
                    serviceResponse[0]= new ServiceResponse<>(exceptionResult);
                }
            }
        });
        if(serviceResponse[0].isSuccess()){
            return ReturnT.SUCCESS;
        }else {
            return ReturnT.FAIL;
        }

    }
}
