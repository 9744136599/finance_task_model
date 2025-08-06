package com.haers.finance.controller;


import com.haers.finance.dto.FinanceModelDto;
import com.haers.finance.dto.FinanceModelSonDetailDto;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.service.FinanceModelSonDetailService;
import com.haers.finance.utils.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Slf4j
@Api(tags = "财务定时模块-子任务管理")
@RestController
@RequestMapping("/financeModelSonDetail")
public class FinanceModelSonDetailController {
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;

    @ApiOperation(value = "子任务提交完成", httpMethod = "POST")
    @RequestMapping(value = "/sonCommit", method = RequestMethod.POST)
    public Result<?> hrUserPulling(@RequestBody FinanceModelSonDetailDto financeModelSonDetailDto) {
        log.info("子任务提交完成开始执行---入参{}", financeModelSonDetailDto.toString());
        Assert.isNull(financeModelSonDetailDto.getFinanceModelSonDetailId(), "子任务提交完成");
        return financeModelSonDetailService.sonCommit(financeModelSonDetailDto);
    }

    @ApiOperation(value = "获取所有的子任务列表(汇总)", httpMethod = "POST")
    @RequestMapping(value = "/pageList", method = RequestMethod.POST)
    public Result<?> pageList(@RequestBody Query query) {
        log.info("获取所有子任务列表开始，参数:{}", query.toString());
        return financeModelSonDetailService.pageList(query);
    }

    @ApiOperation(value = "查看指定子任务上报详情", httpMethod = "POST")
    @RequestMapping(value = "/viewSpecifiedCommit", method = RequestMethod.POST)
    public Result<?> pageList(@RequestParam("id") String id) {
        log.info("查看指定子任务上报详情，参数:{}", id);
        Assert.isNull(id, "查看指定子任务上报详情");
        return financeModelSonDetailService.viewSpecifiedCommit(id);
    }


    @ApiOperation(value = "退回重填", httpMethod = "POST")
    @RequestMapping(value = "/returnAndRewrite", method = RequestMethod.POST)
    public Result<?> returnAndRewrite(@RequestParam("id") String id, String msg) {
        log.info("指定子任务退回重填，参数:{},{}", id, msg);
        Assert.isNull(id, "查看指定子任务上报详情");
//        Assert.isNull(msg, "查看指定子任务上报详情");
        return financeModelSonDetailService.returnAndRewrite(id, msg);
    }

    @ApiOperation(value = "删除子任务", httpMethod = "POST")
    @RequestMapping(value = "/delSonDetail", method = RequestMethod.POST)
    public Result<?> delSonDetail(@RequestParam("id") String id) {
        log.info("删除子任务，参数:{}", id);
        Assert.isNull(id, "查看指定子任务上报详情");
        return financeModelSonDetailService.delSonDetail(id);
    }


    @ApiOperation(value = "删除子任务提交时的附件", httpMethod = "POST")
    @RequestMapping(value = "/delCommitFile", method = RequestMethod.POST)
    public Result<?> delCommitFile(@RequestParam("id") String id) {
        log.info("删除子任务提交时的附件，参数:{}", id);
        Assert.isNull(id, "查看指定子任务上报详情");
        return financeModelSonDetailService.delCommitFile(id);
    }


    @ApiOperation(value = "主动提醒-企业微信", httpMethod = "POST")
    @RequestMapping(value = "/proactivelyRemind", method = RequestMethod.POST)
    public Result<?> proactivelyRemind(@RequestParam("id") String id) {
        log.info("主动提醒-企业微信，参数:{}", id);
        Assert.isNull(id, "主动提醒-企业微信");
        return financeModelSonDetailService.proactivelyRemind(id);
    }

    @ApiOperation(value = "主动提醒-邮件发送", httpMethod = "POST")
    @RequestMapping(value = "/proactivelyRemindEmaill", method = RequestMethod.POST)
    public Result<?> proactivelyRemindEmaill(@RequestParam("id") String id) {
        log.info("主动提醒-邮件发送，参数:{}", id);
        Assert.isNull(id, "主动提醒-邮件发送");
        return financeModelSonDetailService.proactivelyRemindEmaill(id);
    }
}

