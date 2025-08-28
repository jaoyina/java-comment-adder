package com.deloitte.tms.base.core.extensions.xcmg.xxljob;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deloitte.tms.core.exception.ExceptionHandleHelper;
import com.deloitte.tms.core.result.ServiceResponse;
import com.deloitte.tms.core.session.JwtUtil;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;
import com.xxl.job.core.log.XxlJobLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

//@RestController
public class SyncUserController {

    @Autowired
    SyncUserJobHandler syncUserService;

    /*** 执行execute操作
 * @param param 字符串参数
 * @return 返回ReturnT<String>类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
    @PostMapping(value = "test")
    public ReturnT<String> execute(String param) throws Exception {
        return syncUserService.execute("{\"startTime\":\"\",\"endTime\":\"\"}");
    }

    /*** 执行main操作
 * @param args 参数
 */
    public static void main(String[] args) {
        String jwtToken = "rgYSsVW6MGFrwzVs/LB/Q2WPNH2bvpYYfUPhedk9yF9Cn+VlhIeMgULdSgCM/Dt3TXdD4Eg5b+ehFY9Vmm0zJHFSuLOU4GaguQo8VhTkVfgkyZYXzCHg7iv9t5r7sIV145JyovFyef6J1AnjfBS9HFNIiCmoDAhvTt2q+mkeQ1UeK2LvU39dpbU+b7Q6ezUsjKsEQ3DPxZohrm4XwF6bPwjv0gKpkx3Y5syBAnWabmoLZ09MeppoVDMXiNgVghjFMsIRmxCR6VUEBgacRYryyt68deVV7T5zmht/DgZ1oFRmiM/C12wcfdXVUcGg3tb+gr4VQSROxej7w5D+XteLZ0TUV+SRhh3Bf937XwpZg+YMC5KqXlMmsOXdbDpI70B5dUvBwYur0+so1xOGOJnhS0QEMSa6pDzXdMpcVCQDTw4+vDrf43bFpsPtH8aqYCZa0W9NbQEj2Kw+JtOv9VdttQzPdD+QwLti2XU0ozQ+3hUoBi9b9Ws+BnS3/ostBiFlgi9gzWnHbaUDQfYA/1C9jEipMvsvvDkApajuR09XULDsnk5jDwHhpQ/5TywSGSpjF0wzDX6h4riFNNz4NXwJ7W5SbV3DUFNTi/zg8f1NIDXjtYwwJA0lUHTYarK1NHbH5Y668miVDbZO3K0E0UwIoj1kdyqnS/fJ3jTukJRjKWR1p7raAHu5WGISWjEwV61JLNApHbdYQnmKCllRT4IWykmLAgZZyk6kOsZr4u18mLkJTBVuGC6rHswdK575E8Im2MIm8GdsggPtfpzV0C1BB8lIrQxtna0KsIZx8lwuW2rXEhSRQChob4yfNA1+18s9";
        boolean isExp = JwtUtil.isExpired(jwtToken);
        System.out.println(isExp);

    }
}
