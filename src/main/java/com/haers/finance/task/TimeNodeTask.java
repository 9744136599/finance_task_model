package com.haers.finance.task;

import cn.hutool.json.JSONUtil;
import com.haers.finance.config.task.CronTaskRegistrar;
import com.haers.finance.config.task.SchedulingRunnable;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceTaskLog;
import com.haers.finance.mapper.FinanceModelDetailMapper;
import com.haers.finance.service.FinanceTaskLogService;
import com.haers.finance.constant.FinacneTaskConstant;
import com.haers.finance.utils.FinanceTaskUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/25 16:37
 */
@Slf4j
@Component
@EnableScheduling
public class TimeNodeTask {
    @Resource
    private FinanceModelDetailMapper financeModelDetailMapper;
    @Resource
    private FinanceTaskLogService financeTaskLogService;
    @Autowired
    private CronTaskRegistrar cronTaskRegistrar;


    /**
     * 每天晚上23点30分0秒执行获取第二天需要执行的推送项目
     */
    @Scheduled(cron = "0 30 23 * * ? ")
    public void warningDayTask() {
        log.info("定时扫描生成次日节点定时:开始");
        List<FinanceModelDetail> financeModelDetails = financeModelDetailMapper.selectByDateAfterTomorrowTimeNode();
        if (null == financeModelDetails || 0 >= financeModelDetails.size()) {
            financeTaskLogService.save(new FinanceTaskLog(6,
                    "定时扫描生成次日节点定时未找到需要节点定时的项目",
                    "执行完成", null));
            log.info("定时扫描生成次日节点定时:未找到需要的数据。结束");
            return;
        }
        String describe="定时扫描生成次日节点定时共生成" + financeModelDetails.size() + "条定时";
        log.info(describe);
        List<Map<String, Object>> body = new ArrayList<>();
        //生成待执行的定时任务
        for (FinanceModelDetail financeModelDetail : financeModelDetails) {
            String cron = FinanceTaskUtils.getMmDdCron(financeModelDetail.getNodeTime(), financeModelDetail.getSn() + "项目生成节点CRON");
            SchedulingRunnable task = new SchedulingRunnable(
                    FinacneTaskConstant.FINANCE_TASK,
                    FinacneTaskConstant.RED_NODE_CHECK,
                    String.valueOf(financeModelDetail.getId())
            );
            cronTaskRegistrar.addCronTask(task, cron);
            Map<String, Object> map = new HashMap<>();
            map.put("body", financeModelDetail.getId());
            map.put("crom", cron);
            body.add(map);
        }
        financeTaskLogService.save(new FinanceTaskLog(
                6,
                describe,
                "正常结束", JSONUtil.toJsonStr(body)
        ));
        log.info("定时扫描生成次日节点定时:结束");

    }
}
