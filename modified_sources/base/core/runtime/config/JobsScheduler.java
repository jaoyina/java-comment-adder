package com.deloitte.tms.base.core.runtime.config;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.baomidou.jobs.executor.IJobsExecutor;
import com.baomidou.jobs.rpc.remoting.invoker.JobsRpcInvokerFactory;
import com.baomidou.jobs.rpc.remoting.invoker.call.CallType;
import com.baomidou.jobs.rpc.remoting.invoker.reference.JobsRpcReferenceBean;
import com.baomidou.jobs.rpc.remoting.invoker.route.LoadBalance;
import com.baomidou.jobs.rpc.remoting.net.NetEnum;
import com.baomidou.jobs.rpc.remoting.net.impl.servlet.server.ServletServerHandler;
import com.baomidou.jobs.rpc.remoting.provider.JobsRpcProviderFactory;
import com.baomidou.jobs.service.IJobsService;
import com.baomidou.jobs.service.JobsHeartbeat;
import com.baomidou.jobs.service.JobsHelper;
import com.deloitte.tms.core.session.ServiceContext;

import lombok.extern.slf4j.Slf4j;

/**
 * Jobs Scheduler
 *
 * @author xxl jobob
 * @since 2019-06-22
 */
@Slf4j
@Component
public class JobsScheduler implements CommandLineRunner {

    private ScheduledExecutorService executor;

    /*** 执行run操作
 * @param args 字符串参数
 * @throws Exception 当发生相关错误时抛出
 */
    @Override
    public void run(String... args) throws Exception {
        // init rpc
        initRpcProvider();

        /**
         * jobs 执行心跳
         * 10 秒后第一次执行，之后每隔 10 秒执行一次
         */
        executor = new ScheduledThreadPoolExecutor(5);
        executor.scheduleAtFixedRate(new JobsHeartbeat(), 30, 30, TimeUnit.SECONDS);
        
      
        // 启动清理异常注册
        ServiceContext.setEntityOptimisticLockEnabled(false);
        JobsHelper.getJobsService().cleanTimeoutApp();
        log.debug("init jobs admin success.");
    }

    /*** 删除相关资源
 * @throws Exception 当发生相关错误时抛出
 */
    public void destroy() throws Exception {
        // stop-schedule
        if (null != executor) {
            executor.shutdown();
        }

        // stop rpc
        stopRpcProvider();
    }

    /**
     * ---------------------- admin rpc provider (no server version) ----------------------
     */
    private static ServletServerHandler servletServerHandler;

    private void initRpcProvider() {
        // init
        JobsRpcProviderFactory jobsRpcProviderFactory = new JobsRpcProviderFactory();
        jobsRpcProviderFactory.initConfig(
                NetEnum.NETTY_HTTP,
                JobsHelper.getJobsRpcSerializer(),
                null,
                0,
                JobsHelper.getJobsProperties().getAdminAccessToken(),
                null,
                null);

        // add services
        jobsRpcProviderFactory.addService(IJobsService.class.getName(), null, JobsHelper.getJobsService());

        // servlet handler
        servletServerHandler = new ServletServerHandler(jobsRpcProviderFactory);
    }

    private void stopRpcProvider() throws Exception {
        JobsRpcInvokerFactory.getInstance().stop();
    }

    /*** 执行invokeAdminService操作
 * @param request 请求对象
 * @param response 响应对象
 * @throws IOException 当发生IO相关错误时抛出
 * @throws ServletException 当发生Servlet相关错误时抛出
 */
    public static void invokeAdminService(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        servletServerHandler.handle(null, request, response);
    }


    /**
     * ---------------------- executor-client ----------------------
     */
    private static Map<String, IJobsExecutor> JOBS_EXECUTOR = new ConcurrentHashMap<>();

    /*** 执行getJobsExecutor操作
 * @param address 字符串参数
 * @return 返回IJobsExecutor类型的对象
 */
    public static IJobsExecutor getJobsExecutor(String address) {
        // valid
        if (address == null || address.trim().length() == 0) {
            return null;
        }

        // load-cache
        address = address.trim();
        IJobsExecutor jobsExecutor = JOBS_EXECUTOR.get(address);
        if (jobsExecutor != null) {
            return jobsExecutor;
        }

        // set-cache
        jobsExecutor = (IJobsExecutor) new JobsRpcReferenceBean(
                NetEnum.NETTY_HTTP,
                JobsHelper.getJobsRpcSerializer(),
                CallType.SYNC,
                LoadBalance.ROUND,
                IJobsExecutor.class,
                null,
                5000,
                address,
                JobsHelper.getJobsProperties().getAppAccessToken(),
                null,
                null).getObject();

        JOBS_EXECUTOR.put(address, jobsExecutor);
        return jobsExecutor;
    }

}
