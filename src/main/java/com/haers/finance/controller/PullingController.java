package com.haers.finance.controller;

import com.haers.finance.enums.Result;
import com.haers.finance.service.EmployeeViewService;
import com.haers.finance.service.FinanceCompanyService;
import com.haers.finance.service.FinanceDepartmentService;
import com.haers.finance.service.FinanceUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Description 财务定时模块-主动拉取类
 * @Author Zjt
 * @Date 2024/12/16 9:02
 */
@Slf4j
@Api(tags = "财务定时模块-拉取组织架构")
@RestController
@RequestMapping("/pulling")
public class PullingController {

    @Autowired
    private EmployeeViewService employeeViewService;

    @Resource
    private FinanceUserService financeUserService;

    @Resource
    private FinanceDepartmentService financeDepartmentService;

    @Resource
    private FinanceCompanyService financeCompanyService;

    @ApiOperation(value = "从HR视图拉取员工", httpMethod = "GET")
    @RequestMapping(value = "/hrUser", method = RequestMethod.GET)
    public Result<?> hrUserPulling() {
        log.info("从HR视图拉取员工----------start");
        return financeUserService.hrUserPulling();
    }

 
    @ApiOperation(value = "从HR视图拉取部门", httpMethod = "GET")
    @RequestMapping(value = "/hrDepartment", method = RequestMethod.GET)
    public Result<?> hrDepartment() {
        log.info("从HR视图拉取部门架构----------start");
        return financeDepartmentService.hrDepartment();
    }

    @ApiOperation(value = "从HR视图拉取公司", httpMethod = "GET")
    @RequestMapping(value = "/hrCompany", method = RequestMethod.GET)
    public Result<?> hrCompany() {
        System.out.println("start");
        log.info("从HR视图拉取公司----------start");
        return financeCompanyService.hrCompany();
    }
}
