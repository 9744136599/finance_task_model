package com.haers.finance.controller;


import com.haers.finance.aop.notNull.notNull;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.service.FinanceModelDetailService;
import com.haers.finance.utils.Assert;
import com.haers.finance.vo.LoginUserVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Slf4j
@Api(tags = "财务定时模块-项目管理")
@RestController
@RequestMapping("/financeModelDetail")
public class FinanceModelDetailController extends BaseToolV1 {

    @Resource
    private FinanceModelDetailService financeModelDetailService;


    @ApiOperation(value = "分页查询项目列表", httpMethod = "POST")
    @RequestMapping(value = "/selectPage", method = RequestMethod.POST)
    public Result<?> selectFinanceModelDetailPage(
            @RequestBody Query query,
            HttpServletRequest request
    ) {
        log.info("分页查询ModelDetail开始执行-----");
        query.setWorkCode(getWorkCode(request));
        return financeModelDetailService.selectModelPage(query);
    }

    @ApiOperation(value = "查询指定项目的子任务", httpMethod = "POST")
    @RequestMapping(value = "/selectSon", method = RequestMethod.POST)
    @notNull("查询指定项目的子任务")
    public Result<?> selectDetailAndSon(@RequestBody Query query,HttpServletRequest request) {
        log.info("查询指定项目的子任务开始，参数{}", query);
        Assert.isNull(query.getId(), "查询指定项目的子任务");
        query.setWorkCode(getWorkCode(request));
        return financeModelDetailService.selectDetailAndSon(query);
    }

    @ApiOperation(value = "关闭指定项目", httpMethod = "POST")
    @RequestMapping(value = "/checkSonComplete", method = RequestMethod.POST)
    @notNull("关闭指定项目")
    public Result<?> checkSonComplete(@RequestParam("id") String id) {
        log.info("关闭指定项目-----");
        return financeModelDetailService.checkSonComplete(id);
    }


    @ApiOperation(value = "查看指定项目内容", httpMethod = "POST")
    @RequestMapping(value = "/viewCheckModelDetail", method = RequestMethod.POST)
    public Result<?> viewCheckModelDetail(@RequestParam("id") String id) {
        Assert.isNull(id, "查看指定项目内容");
        log.info("查看指定项目内容，参数{}", id);
        return financeModelDetailService.viewCheckModelDetail(id);
    }

    @ApiOperation(value = "完成指定项目", httpMethod = "POST")
    @RequestMapping(value = "/completeModelDetail", method = RequestMethod.POST)
    public Result<?> completeModelDetail(@RequestParam("id") String id) {
        log.info("完成指定项目,参数id:{}", id);
        Assert.isNull(id, "完成指定项目");
        return financeModelDetailService.completeModelDetail(id);
    }

    @ApiOperation(value = "删除指定项目", httpMethod = "POST")
    @RequestMapping(value = "/delModelDetail", method = RequestMethod.POST)
    public Result<?> delModelDetail(@RequestParam("id") String id) {
        log.info("删除指定项目,参数id:{}", id);
        Assert.isNull(id, "完成指定项目");
        return financeModelDetailService.delModelDetail(id);
    }

    @ApiOperation(value = "获取项目附件列表", httpMethod = "GET")
    @RequestMapping(value = "/getFileList", method = RequestMethod.GET)
    public Result<?> switchType(@RequestParam("id") String id) {
        log.info("获取项目附件列表---入参{}", id);
        Assert.isNull(id, "获取项目附件列表");
        return financeModelDetailService.getFileList(id);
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