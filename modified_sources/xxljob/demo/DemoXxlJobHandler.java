package com.deloitte.tms.xxljob.demo;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.deloitte.tms.core.log.ILogger;
import com.deloitte.tms.core.log.LoggerFactory;
import com.deloitte.tms.core.util.file.JsonUtil;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;

@JobHandler(value = "DemoXxlJobHandle")
@Component
public class DemoXxlJobHandler extends IJobHandler {
	protected ILogger logger = LoggerFactory.getLogger(this.getClass());

	/*** 执行execute操作
 * @param param 字符串参数
 * @return 返回ReturnT<String>类型的对象
 * @throws Exception 当发生相关错误时抛出
 */
	@Override
	public ReturnT<String> execute(String param) throws Exception {
		logger.debug("参数信息: " + param);
		Map<String, Object> paramMap = JsonUtil.json2map(param);
		logger.info("DemoXxlJobHandler.execute(), paramMap:\n" + paramMap.toString());
		if (!paramMap.isEmpty()) {
			throw new RuntimeException("异常测试");
		}
		return SUCCESS;
	}

}
