package com.haers.finance.controller.test;

import cn.hutool.json.JSONUtil;
import com.haers.finance.config.task.CronTaskRegistrar;
import com.haers.finance.config.task.SchedulingRunnable;
import com.haers.finance.constant.FinacneTaskConstant;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceTaskLog;
import com.haers.finance.mapper.FinanceModelDetailMapper;
import com.haers.finance.service.FinanceTaskLogService;
import com.haers.finance.utils.FinanceTaskUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/12/25 15:45
 */
@Api(tags = "财务定时模块-定时任务测试API")
@Slf4j
@RestController
@RequestMapping("/Test/task")
public class WarningTaskController {
    @Resource
    private FinanceModelDetailMapper financeModelDetailMapper;
    @Resource
    private FinanceTaskLogService financeTaskLogService;
    @Autowired
    private CronTaskRegistrar cronTaskRegistrar;

    @ApiOperation(value = "定时扫描生成预警节点定时", httpMethod = "GET")
    @RequestMapping(value = "/warningDayTask", method = RequestMethod.GET)
    public void warningDayTask() {
        log.info("定时扫描生成次日预警定时:开始");
        List<FinanceModelDetail> financeModelDetails = financeModelDetailMapper.selectByDateAfterTomorrow();
        if (null == financeModelDetails || 0 >= financeModelDetails.size()) {
            financeTaskLogService.save(new FinanceTaskLog(5,
                    "定时扫描生成次日预警定时未找到需要预警的项目",
                    "执行完成", null));
            log.info("定时扫描生成次日预警定时:未找到需要推送的数据。结束");
            return;
        }
        String describe="定时扫描生成次日预警定时共生成" + financeModelDetails.size() + "条定时";
        log.info(describe);
        List<Map<String, Object>> body = new ArrayList<>();
        //生成待执行的定时任务
        for (FinanceModelDetail financeModelDetail : financeModelDetails) {
            String cron = FinanceTaskUtils.getMmDdCron(financeModelDetail.getEarlyWarning(), financeModelDetail.getSn() + "项目生成预警CRON");
            SchedulingRunnable task = new SchedulingRunnable(
                    FinacneTaskConstant.FINANCE_TASK,
                    FinacneTaskConstant.WARNING_CHECK,
                    String.valueOf(financeModelDetail.getId())
            );
            cronTaskRegistrar.addCronTask(task, cron);
            Map<String, Object> map = new HashMap<>();
            map.put("body", financeModelDetail.getId());
            map.put("crom", cron);
            body.add(map);
        }
        financeTaskLogService.save(new FinanceTaskLog(
                5,
                describe,
                "正常结束", JSONUtil.toJsonStr(body)
        ));
        log.info("定时扫描生成次日预警定时:结束");

    }
}
