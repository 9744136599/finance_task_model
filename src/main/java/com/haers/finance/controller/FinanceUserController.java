package com.haers.finance.controller;


import com.haers.finance.entity.FinanceUser;
import com.haers.finance.enums.Result;
import com.haers.finance.service.BaseService;
import com.haers.finance.service.FinanceUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Api(tags = "财务定时模块-人员管理")
@Slf4j
@RestController
@RequestMapping("/financeUser")
public class FinanceUserController {
    @Resource
    private BaseService baseService;
    @Autowired
    private FinanceUserService financeUserService;

    @ApiOperation(value = "部门人员级联查询", httpMethod = "GET")
    @RequestMapping(value = "/subOrdinateQuery", method = RequestMethod.GET)
    public Result<?> subOrdinateQuery(){
        log.info("部门人员级联内容获取开始");
        return financeUserService.subOrdinateQuery();
    }

    @ApiOperation(value = "创建用户", httpMethod = "GET")
    @RequestMapping(value = "/createUser", method = RequestMethod.GET)
    public Result<?> createUser() {
        System.out.println("主动创建用户");
        log.info("从HR视图拉取公司----------start");
        return baseService.createUser();
    }
}

