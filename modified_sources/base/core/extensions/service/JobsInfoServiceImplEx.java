package com.deloitte.tms.base.core.extensions.service;

import java.sql.Timestamp;
import java.util.List;

import javax.annotation.Priority;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.baomidou.jobs.JobsClock;
import com.baomidou.jobs.api.JobsResponse;
import com.baomidou.jobs.executor.IJobsExecutor;
import com.baomidou.jobs.model.JobsLog;
import com.baomidou.jobs.model.param.TriggerParam;
import com.baomidou.jobs.rpc.remoting.invoker.call.CallType;
import com.baomidou.jobs.rpc.remoting.invoker.reference.JobsRpcReferenceBean;
import com.baomidou.jobs.rpc.remoting.invoker.route.LoadBalance;
import com.baomidou.jobs.rpc.remoting.net.NetEnum;
import com.baomidou.jobs.rpc.serialize.impl.KryoRpcSerializer;
import com.baomidou.jobs.service.IJobsService;
import com.baomidou.jobs.service.JobsHelper;
import com.baomidou.jobs.trigger.TriggerTypeEnum;
import com.deloitte.tms.base.core.jobs.dto.JobsInfoDTO;
import com.deloitte.tms.base.core.jobs.dto.JobsInfoStartInputDTO;
import com.deloitte.tms.base.core.jobs.dto.JobsInfoStopInputDTO;
import com.deloitte.tms.base.core.jobs.service.impl.JobsInfoServiceImpl;
import com.deloitte.tms.core.context.CoreContextUtil;
import com.deloitte.tms.core.session.ServiceContext;
import com.deloitte.tms.core.util.hardware.NetUtil;
import com.deloitte.tms.core.util.web.WebUtil;

import net.ibizsys.central.r8.util.SpringContextHolder;
import net.ibizsys.runtime.dataentity.DataEntityRuntimeException;

@Priority(100)
@Service
public class JobsInfoServiceImplEx extends JobsInfoServiceImpl {
	@Override
	protected void onBeforeCreate(JobsInfoDTO dto) throws Throwable {
		dto.setCreate_time(new Timestamp(System.currentTimeMillis()));
		dto.setUpdate_time(new Timestamp(System.currentTimeMillis()));
		dto.setTenant_id(ServiceContext.getTenantId());
	}
	@Override
	protected void onBeforeUpdate(JobsInfoDTO dto) throws Throwable {
		dto.setUpdate_time(new Timestamp(System.currentTimeMillis()));
		dto.setTenant_id(ServiceContext.getTenantId());
	}
	/*** 执行onStart操作
 * @param dto 数据传输对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public void onStart(JobsInfoStartInputDTO dto) throws Throwable {
		JobsInfoDTO jobsInfo = this.get(dto.getId());
		jobsInfo.setStatus(0);
		jobsInfo.setLast_time(0L);
		if (!JobsHelper.cronValidate(jobsInfo.getCron()))
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "CRON 表达式不可用" + jobsInfo.getCron());

		// next trigger time (10s后生效，避开预读周期)
		jobsInfo.setNext_time(JobsHelper.cronNextTime(jobsInfo.getCron()) + 10000);
		this.update(jobsInfo);
	}

	@Override
	protected void onStop(JobsInfoStopInputDTO dto) throws Throwable {
		JobsInfoDTO jobsInfo = this.get(dto.getId());
		jobsInfo.setStatus(1);
		jobsInfo.setLast_time(0L);
		this.update(jobsInfo);
	}

	/*** 执行onExecute操作
 * @param dto 数据传输对象
 * @return 返回JobsInfoDTO类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
	@Override
	public JobsInfoDTO onExecute(JobsInfoDTO dto) throws Throwable {
		String strParam = dto.getParam();
		if (dto.getId() == null)
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(), "未指定任务标识");
		JobsInfoDTO dbJobInfo = this.get(dto.getId());
		TriggerParam triggerParam = new TriggerParam();
		triggerParam.setJobId(dbJobInfo.getId());
		triggerParam.setTenantId(dbJobInfo.getTenant_id());
		triggerParam.setHandler(dbJobInfo.getHandler());
		triggerParam.setParam(StringUtils.isNotBlank(strParam) ? strParam : dbJobInfo.getParam());
		IJobsService jobsService = SpringContextHolder.getBean(IJobsService.class);

		boolean isJobAddressRouteBySpringCloudEnabled = CoreContextUtil
				.getCommonBooleanContextProperty("job.routeBySpringCloud.enabled", true, "工作流任务寻址使用微服务方式");
		int portJobAddressRouteBySpringCloud = CoreContextUtil
				.getCommonIntContextProperty("job.routeBySpringCloud.port", 9999, "工作流任务寻址端口号");
		String address;
		logger.debug("是否启用工作流任务寻址使用微服务方式: " + isJobAddressRouteBySpringCloudEnabled);
		if (isJobAddressRouteBySpringCloudEnabled) {
			//对于我们系统，目前因为工作流只在base端运行
			String appServiceUrl = CoreContextUtil.getBaseServiceContextUrl();
			logger.debug("找到微服务首页地址: " + appServiceUrl);
			address = NetUtil.formatIp(WebUtil.getHostname(appServiceUrl)) + ":" + portJobAddressRouteBySpringCloud;
		} else {
			List<String> registryList = jobsService.getAppAddressList(dbJobInfo.getApp());
			address = JobsHelper.getJobsExecutorRouter().route(dbJobInfo.getApp(), registryList);
		}
		logger.debug("工作流服务地址: " + address);
		try {
			IJobsExecutor jobsExecutor = (IJobsExecutor) new JobsRpcReferenceBean(NetEnum.NETTY_HTTP,
					new KryoRpcSerializer(), CallType.SYNC, LoadBalance.ROUND, IJobsExecutor.class, null, 60000,
					address, null, null, null).getObject();
			JobsResponse response = jobsExecutor.run(triggerParam);
			JobsLog temp = new JobsLog();
			temp.setAddress(address);
			temp.setJobId(dbJobInfo.getId());
			temp.setCreateTime(JobsClock.currentTimeMillis());
			temp.setHandler(dbJobInfo.getHandler());
			temp.setParam(StringUtils.isNotBlank(strParam) ? strParam : dbJobInfo.getParam());
			temp.setFailRetryCount(dbJobInfo.getFail_retry_count());
			temp.setTriggerCode(response.getCode());
			temp.setTriggerType(TriggerTypeEnum.MANUAL.getTitle());
			temp.setTriggerMsg(response.getMsg());
			jobsService.saveOrUpdateLogById(temp);
			dto.any().put("response", response);
		} catch (Exception e) {
			throw new DataEntityRuntimeException(this.getDataEntityRuntime(),
					String.format("执行任务%s异常:", dbJobInfo.getId(), e.getMessage()));
		}
		return dto;

	}
}
