package com.deloitte.tms.base.core.base.dataimport.worker;

import com.deloitte.tms.core.result.BgTaskResult;
import com.deloitte.tms.core.service.bgtask.AbstractBgTaskWorker;

import java.io.Serializable;

/**
 * BaseBgTaskWorker
 *
 * @author songyubo 2023/4/21 15:38
 */
public abstract class BaseBgTaskWorker<T extends Serializable> extends AbstractBgTaskWorker<T> {

    /**
     * 实现任务执行逻辑
     *
     * @return 任务执行结果
     */
    @Override
    public BgTaskResult<?> doTask() throws InterruptedException {
        try {
            BgTaskResult<?> bgTaskResult = doCall();
            return bgTaskResult == null ?
                    BgTaskResult.success(getBgTaskId(), null, "") :
                    bgTaskResult;
        } catch (Throwable e) {
            logger.error(e);
            return BgTaskResult.error(getBgTaskId(), e);
        }
    }

    /*** 执行doCall操作
 * @return 返回BgTaskResult<?>类型的对象
 * @throws Throwable 当发生Throwable相关错误时抛出
 */
    public abstract BgTaskResult<?> doCall() throws Throwable;

}
