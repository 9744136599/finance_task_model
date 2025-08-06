package com.haers.finance.config.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.FinanceTask;
import com.haers.finance.service.FinanceTaskService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description 项目启动后加载数据库中状态正常的定时任务
 * @Author Zjt
 * @Date 2024/12/16 14:14
 */
@Slf4j
@Service
public class SysJobRunner implements CommandLineRunner {

    @Autowired
    private FinanceTaskService financeTaskService;
    @Autowired
    private CronTaskRegistrar cronTaskRegistrar;

    @Override
    public void run(String... args) {
        log.info("财务系统动态定时任务开机加载-取消加载定时任务。");
//        FinanceTask financeTask = new FinanceTask();
//        List<FinanceTask> jobList = financeTaskService.list(new QueryWrapper<FinanceTask>().eq("is_del", 0));
//        if (CollectionUtils.isNotEmpty(jobList)) {
//            for (FinanceTask job : jobList) {
//                SchedulingRunnable task = new SchedulingRunnable(job.getBeanName(), job.getMethodName(), job.getMethodParams());
//                cronTaskRegistrar.addCronTask(task, job.getCronExpression());
//            }
//            log.info("财务系统动态定时任务开机加载完成，共加载{}条定时任务。", jobList.size());
//        } else {
//            log.info("财务系统动态定时任务开机加载未发现存在任务。");
//        }
    }
}
