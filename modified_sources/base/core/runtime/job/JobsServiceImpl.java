package com.deloitte.tms.base.core.runtime.job;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.jobs.JobsClock;
import com.baomidou.jobs.model.JobsInfo;
import com.baomidou.jobs.model.JobsLog;
import com.baomidou.jobs.model.param.RegistryParam;
import com.baomidou.jobs.service.IJobsService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.deloitte.tms.base.core.jobs.dto.JobsInfoDTO;
import com.deloitte.tms.base.core.jobs.dto.JobsLockDTO;
import com.deloitte.tms.base.core.jobs.dto.JobsLogDTO;
import com.deloitte.tms.base.core.jobs.dto.JobsRegistryDTO;
import com.deloitte.tms.base.core.jobs.service.IJobsInfoService;
import com.deloitte.tms.base.core.jobs.service.IJobsLockService;
import com.deloitte.tms.base.core.jobs.service.IJobsRegistryService;
import com.deloitte.tms.base.core.runtime.ISystemRuntime;
import com.deloitte.tms.core.service.ServiceHelper;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import net.ibizsys.central.SystemGateway;
import net.ibizsys.central.r8.util.domain.DataObject;
import net.ibizsys.central.util.SearchContextDTO;
import net.ibizsys.runtime.SystemRuntimeException;

@Service
public class JobsServiceImpl implements IJobsService {

	private static final Log log = LogFactory.getLog(JobsServiceImpl.class);

	@Autowired
	SystemGateway systemGateway;

	/*** 获取SystemRuntime的值
 * @return 返回ISystemRuntime类型的对象
 */
	public ISystemRuntime getSystemRuntime() {
		return systemGateway.getSystemRuntime(ISystemRuntime.class, false);
	}

	/*** 执行registry操作
 * @param registryParam 参数
 * @return 返回布尔值结果
 */
	@Override
	public boolean registry(RegistryParam registryParam) {

//        SearchContextDTO ctx = new SearchContextDTO()
//                .eq(IJobsInfoService.FIELD_APP, registryParam.getApp());
//
//        JobsRegistryDTO jobsRegistry = new JobsRegistryDTO()
//                .setApp(registryParam.getApp())
//                .setAddress(registryParam.getAddress())
//                .setStatus(registryParam.getRegisterStatusEnum().getValue())
//                .setUpdate_time(new Timestamp(JobsClock.currentTimeMillis()));

		return false;

	}

	/*** 执行getJobsInfoList操作
 * @param nextTime 时间戳
 * @return 返回List<JobsInfo>类型的列表
 */
	@Override
	public List<JobsInfo> getJobsInfoList(long nextTime) {
		SearchContextDTO ctx = new SearchContextDTO().eq(IJobsInfoService.FIELD_STATUS, 0)
				.lt(IJobsInfoService.FIELD_NEXT_TIME, nextTime);
		List<JobsInfoDTO> list = null;
		try {
			list = this.getSystemRuntime().getJobsInfoService().selectDefault(ctx);
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "查询JobsInfo失败", throwable);
		}
		List<JobsInfo> ret = new ArrayList<>();
		list.forEach(obj -> ret.add(change(obj)));
		return ret;
	}

	/*** 执行getJobsInfoById操作
 * @param id 唯一标识符
 * @return 返回JobsInfo类型的对象
 */
	@Override
	public JobsInfo getJobsInfoById(Long id) {
		try {
			return change(this.getSystemRuntime().getJobsInfoService().get(id));
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "查询JobsInfo失败", throwable);
		}
	}

	/*** 更新相关数据
 * @param jobsInfo 信息
 * @return 返回布尔值结果
 */
	@Override
	public boolean updateJobsInfoById(JobsInfo jobsInfo) {
		try {
			this.getSystemRuntime().getJobsInfoService().update(change(jobsInfo));
		} catch (Throwable throwable) {
			return false;
		}
		return true;
	}

	/*** 执行tryLock操作
 * @param name 名称
 * @param owner 字符串参数
 * @return 返回布尔值结果
 */
	@Override
	@Transactional
	public boolean tryLock(String name, String owner) {
		LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
		Level level = null;
		Logger logger = loggerContext.getLogger("net.ibizsys.central.database.mybatis");
		if (logger != null && logger.getLevel() != null && logger.getLevel().levelInt <= Level.DEBUG.levelInt) {
			level = logger.getLevel();
			logger.setLevel(Level.OFF);
		}
		JobsLockDTO lock = new JobsLockDTO().setName(name).setOwner(owner)
				.setCreate_time(new Timestamp(JobsClock.currentTimeMillis()));
		try {
			ServiceHelper.runAsSystemSession(new Runnable() {

				@Override
				public void run() {
					try {
						getSystemRuntime().getJobsLockService().create(lock);
					} catch (Throwable e) {
						log.error(e);
						throw new SystemRuntimeException(getSystemRuntime(), "创建JobsLock失败", e);
					}
				}
			});

		} catch (Throwable throwable) {
			log.error(throwable);
			throw new SystemRuntimeException(this.getSystemRuntime(), "创建JobsLock失败", throwable);
		} finally {
			if (level != null) {
				logger.setLevel(level);
			}
		}
		return true;
	}

	/*** 执行unlock操作
 * @param name 名称
 * @param owner 字符串参数
 * @return 返回布尔值结果
 */
	@Override
	@Transactional
	public boolean unlock(String name, String owner) {
		LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
		Level level = null;
		Logger logger = loggerContext.getLogger("net.ibizsys.central.database.mybatis");
		if (logger != null && logger.getLevel() != null && logger.getLevel().levelInt <= Level.DEBUG.levelInt) {
			level = logger.getLevel();
			logger.setLevel(Level.OFF);
		}
		SearchContextDTO ctx = new SearchContextDTO().eq(IJobsLockService.FIELD_NAME, name)
				.eq(IJobsLockService.FIELD_OWNER, owner);
		List<JobsLockDTO> locks = null;
		try {
			locks = this.getSystemRuntime().getJobsLockService().selectDefault(ctx);
			List<Long> ids = locks.stream().map(lock -> lock.getId()).collect(Collectors.toList());
			this.getSystemRuntime().getJobsLockService().remove(ids);
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "查询JobsLock失败", throwable);
		} finally {
			if (level != null) {
				logger.setLevel(level);
			}
		}
		return true;
	}

	/*** 移除TimeOutApp
 * @param timeout 时间戳
 * @return 返回整数结果
 */
	@Override
	public int removeTimeOutApp(int timeout) {
		SearchContextDTO ctx = new SearchContextDTO().eq(IJobsRegistryService.FIELD_STATUS, 0)
				.lte(IJobsRegistryService.FIELD_UPDATE_TIME, new Timestamp(JobsClock.currentTimeMillis() - timeout));
		try {
			List<JobsRegistryDTO> jobsRegistries = this.getSystemRuntime().getJobsRegistryService().selectDefault(ctx);
			jobsRegistries.stream().forEach(jobsRegistry -> {
				try {
					jobsRegistry.setStatus(0);
					this.getSystemRuntime().getJobsRegistryService().update(jobsRegistry);
				} catch (Throwable throwable) {
					throw new SystemRuntimeException(this.getSystemRuntime(), "更新JobsRegistry失败", throwable);
				}
			});
			return 1;
		} catch (Throwable throwable) {
			log.debug(throwable);
			return 1;
//            throw new SystemRuntimeException(this.getSystemRuntime(), "查询JobsRegistry失败", throwable);
		}

	}

	/*** 移除App
 * @param registryParam 参数
 * @return 返回布尔值结果
 */
	@Override
	public boolean removeApp(RegistryParam registryParam) {
		SearchContextDTO ctx = new SearchContextDTO().eq(IJobsRegistryService.FIELD_APP, registryParam.getApp())
				.eq(IJobsRegistryService.FIELD_ADDRESS, registryParam.getAddress());
		try {
			List<JobsRegistryDTO> jobsRegistries = this.getSystemRuntime().getJobsRegistryService().selectDefault(ctx);
			jobsRegistries.stream().forEach(jobsRegistry -> {
				try {
					jobsRegistry.setApp(registryParam.getApp());
					jobsRegistry.setAddress(registryParam.getAddress());
					jobsRegistry.setStatus(registryParam.getRegisterStatusEnum().getValue());
					this.getSystemRuntime().getJobsRegistryService().update(jobsRegistry);
				} catch (Throwable throwable) {
					log.error("移除JobsLock失败", throwable);
				}
			});
			return true;
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "查询JobsRegistry失败", throwable);
		}

	}

	/*** 执行getAppAddressList操作
 * @param app 字符串参数
 * @return 返回List<String>类型的列表
 */
	@Override
	public List<String> getAppAddressList(String app) {
		SearchContextDTO ctx = new SearchContextDTO().eq(IJobsRegistryService.FIELD_APP, app);
		List<JobsRegistryDTO> jobsRegistryList = null;
		try {
			jobsRegistryList = this.getSystemRuntime().getJobsRegistryService().selectDefault(ctx);
			return CollectionUtils.isEmpty(jobsRegistryList) ? null
					: jobsRegistryList.stream().map(jobsRegistry -> jobsRegistry.getAddress())
							.collect(Collectors.toList());
		} catch (Throwable throwable) {
			throw new SystemRuntimeException(this.getSystemRuntime(), "查询JobsRegistry失败", throwable);
		}

	}

	/*** 保存或存储数据
 * @param jobsLog 作业
 * @return 返回布尔值结果
 */
	@Override
	public boolean saveOrUpdateLogById(JobsLog jobsLog) {
		if (null == jobsLog) {
			return false;
		}
		if (jobsLog.getId() == null) {
			try {
				this.getSystemRuntime().getJobsLogService().create(change(jobsLog));
				return true;
			} catch (Throwable throwable) {
				log.error("插入JobsLog失败", throwable);
				return false;
			}
		} else {
			try {
				this.getSystemRuntime().getJobsLogService().update(change(jobsLog));
				return true;
			} catch (Throwable throwable) {
				log.error("更新JobsLog失败", throwable);
				return false;
			}
		}
	}

	private JobsInfo change(JobsInfoDTO dto) {
		if (dto == null)
			return null;
		JobsInfo jobsInfo = new JobsInfo();
		jobsInfo.setApp(dto.getApp());
		jobsInfo.setAuthor(dto.getAuthor());
		jobsInfo.setCron(dto.getCron());
		jobsInfo.setFailRetryCount(dto.getFail_retry_count());
		jobsInfo.setHandler(dto.getHandler());
		jobsInfo.setParam(dto.getParam());
		jobsInfo.setRemark(dto.getRemark());
		jobsInfo.setStatus(dto.getStatus());
		jobsInfo.setTenantId(dto.getTenant_id());
		jobsInfo.setTimeout(dto.getTimeout());
		if (dto.getId() != null)
			jobsInfo.setId(DataObject.getLongValue(dto.getId(), dto.getCreate_time().getTime()));
		if (dto.getLast_time() != null)
			jobsInfo.setLastTime(dto.getLast_time());
		if (dto.getNext_time() != null)
			jobsInfo.setNextTime(dto.getNext_time());

		return jobsInfo;
	}

	private JobsInfoDTO change(JobsInfo et) {
		if (et == null)
			return null;
		JobsInfoDTO jobsInfo = new JobsInfoDTO();
		if (et.getId() != null)
			jobsInfo.setId(et.getId());
		if (et.getLastTime() != null)
			jobsInfo.setLast_time(et.getLastTime());
		if (et.getNextTime() != null)
			jobsInfo.setNext_time(et.getNextTime());
		return jobsInfo;
	}

	private JobsLogDTO change(JobsLog et) {
		if (et == null)
			return null;
		JobsLogDTO jobsLog = new JobsLogDTO().setAddress(et.getAddress()).setFail_retry_count(et.getFailRetryCount())
				.setHandler(et.getHandler()).setParam(et.getParam()).setTrigger_code(et.getTriggerCode())
				.setTrigger_msg(et.getTriggerMsg()).setTrigger_type(et.getTriggerType());
		if (et.getId() != null)
			jobsLog.setId(et.getId());
		if (et.getCreateTime() != null)
			jobsLog.setCreate_time(new Timestamp(et.getCreateTime()));
		if (et.getJobId() != null) {
			try {
				jobsLog.setJob_id(et.getJobId());
				JobsInfoDTO jobsInfo = this.getSystemRuntime().getJobsInfoService().get(et.getJobId());
			} catch (Throwable e) {
				log.error(String.format("登记任务日志错误：获取任务发送错误:%s", e.getMessage()));
			}
		}
		return jobsLog;
	}
}
