package com.haers.finance.config.task;

import java.util.concurrent.ScheduledFuture;

/**
 * @Description 定时任务线程池的执行结果
 * @Author Zjt
 * @Date 2024/12/16 14:07
 */
public class ScheduledTask {

    volatile ScheduledFuture<?> future;
    /**
     * 取消定时任务
     */
    public void cancel() {
        ScheduledFuture<?> future = this.future;
        if (future != null) {
            future.cancel(true);
        }
    }
}
