package com.haers.finance.controller;

import com.haers.finance.dto.FinanceModelDto;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.SummaryQuery;
import com.haers.finance.service.FinanceModelDetailService;
import com.haers.finance.service.SummaryService;
import com.haers.finance.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @Description 汇总
 * @Author Zjt
 * @Date 2024/12/31 8:46
 */
@Slf4j
@Api(tags = "财务定时模块-汇总管理")
@RestController
@RequestMapping("/summary")
public class SummaryController extends BaseToolV1 {
    @Resource
    private SummaryService summaryService;

    @ApiOperation(value = "获取项目汇总数据", httpMethod = "POST")
    @RequestMapping(value = "/summaryModelDetail", method = RequestMethod.POST)
    public Result<?> summaryModelDetail(@RequestBody SummaryQuery query, HttpServletRequest request) {
        log.info("获取项目汇总内容---入参{}", query.toString());
        query = getSplit(query);
        query.setWorkCode(getWorkCode(request));
        List<SummaryModelDetail> summaryModelDetail = summaryService.summaryModelDetail(query);
        return Result.succeed(summaryModelDetail);
    }


    @ApiOperation(value = "获取项目进展数据", httpMethod = "POST")
    @RequestMapping(value = "/getProjectSchedule", method = RequestMethod.POST)
    public Result<?> getProjectSchedule(@RequestBody SummaryQuery query, HttpServletRequest request) {
        log.info("获取项目进展数据---入参{}", query.toString());
        query = getSplit(query);
        query.setWorkCode(getWorkCode(request));
        List<ProjectScheduleVo> summaryModelDetail = summaryService.getProjectSchedule(query);
        return Result.succeed(summaryModelDetail);
    }


    @ApiOperation(value = "获取人员任务分布", httpMethod = "POST")
    @RequestMapping(value = "/getTaskSituation", method = RequestMethod.POST)
    public Result<?> getTaskSituation(@RequestBody SummaryQuery query, HttpServletRequest request) {
        log.info("据获取人员任务分布---入参{}", query.toString());
        query = getSplit(query);
        query.setWorkCode(getWorkCode(request));
        List<TaskSituationVo> taskSituationVos = summaryService.getTaskSituation(query);
        return Result.succeed(taskSituationVos);
    }

    @ApiOperation(value = "获取人员任务未完成", httpMethod = "POST")
    @RequestMapping(value = "/getUnTaskSituation", method = RequestMethod.POST)
    public Result<?> getUnTaskSituation(@RequestBody SummaryQuery query, HttpServletRequest request) {
        log.info("据获取人员任务分布---入参{}", query.toString());
        query.setWorkCode(getWorkCode(request));
        List<TaskUnSituationVo> taskUnSituationVos = summaryService.getUnTaskSituation(query);
        return Result.succeed(taskUnSituationVos);
    }

    /**
     * 分割负责人和执行人查询参数
     *
     * @param query 数据体
     * @return 数据体
     */
    private SummaryQuery getSplit(SummaryQuery query) {
        if (null != query.getExecuteNames() && 0 < query.getExecuteNames().length()) {
            query.setExecuteCodes(query.getExecuteNames().split(","));
        }
        if (null != query.getManagerName() && 0 < query.getManagerName().length()) {
            query.setManagerCodes(query.getManagerName().split(","));
        }
        return query;
    }

    /**
     * 获取当前登陆人工号
     *
     * @param request
     * @return 工号
     */
    private String getWorkCode(HttpServletRequest request) {
        LoginUserVo loginUserVo = financeSysUser(request);
        if (2 == Integer.valueOf(loginUserVo.getRoles().get(0).getRoleId())) {
            return loginUserVo.getUserName();
        }
        return null;
    }
}
