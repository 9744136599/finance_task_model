package com.haers.finance.controller.test;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.FinanceCompany;
import com.haers.finance.entity.FinanceDepartment;
import com.haers.finance.entity.FinanceTaskLog;
import com.haers.finance.entity.view.CorporationView;
import com.haers.finance.entity.view.DepartmentView;
import com.haers.finance.service.*;
import com.haers.finance.utils.FinanceTaskUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/11 16:36
 */

@Slf4j
@Api(tags = "财务定时模块-定时任务测试API")
@RestController
@RequestMapping("/Test/task")
public class PullingTaskController {
//    @Resource
//    private FinanceTaskLogService financeTaskLogService;
//    @Resource
//    private FinanceCompanyService financeCompanyService;
//    @Autowired
//    private CorporationViewService corporationViewService;
//    @Resource
//    private FinanceDepartmentService financeDepartmentService;
//    @Resource
//    private DepartmentViewService departmentViewService;
//
//
//    @ApiOperation(value = "定时扫描同步集团公司架构", httpMethod = "POST")
//    @RequestMapping(value = "/projectTaskCompany", method = RequestMethod.POST)
//    public void projectTask() {
//        log.info("定时扫描同步集团公司架构-开始");
//        List<FinanceCompany> financeCompanies = financeCompanyService.list(
//                new QueryWrapper<FinanceCompany>()
//                        .eq("is_del",0)
//        );
//        List<CorporationView> corporationViews = corporationViewService.getHrCompanyView();
//        // 提取code字段作为集合元素
//        Set<String> financeCodes = financeCompanies.stream()
//                .map(FinanceCompany::getCompanyCode)
//                .collect(Collectors.toSet());
//
//        Set<String> corporationCodes = corporationViews.stream()
//                .map(CorporationView::getCompanyCode)
//                .collect(Collectors.toSet());
//
//        List<CorporationView> corporationViewNew = corporationViews.stream().
//                filter(i -> !financeCodes.contains(i.getCompanyCode())).collect(Collectors.toList());
//        Map<String, Object> map = new HashMap<>();
//        //计算HR系统比财务系统多出来的交集
//        if (0 < corporationViewNew.size()) {
//            log.info("定时扫描同步集团公司架构-HR系统存在新架构更新");
//            map.put("hrSize", corporationViewNew.size());
//            List<FinanceCompany> companines = FinanceTaskUtils.getConvertCorporation(corporationViewNew);
//            financeCompanyService.saveBatch(companines);
//        }
//        //计算本系统与HR系统差异
//
//        List<FinanceCompany> financeCompanysNew = financeCompanies.stream().
//                filter(i -> !corporationCodes.contains(i.getCompanyCode())).collect(Collectors.toList());
//        if (0 < financeCompanysNew.size()) {
//            log.info("定时扫描同步集团公司架构-HR系统存在废除老架构更新");
//            map.put("financeSize", financeCompanysNew.size());
//            List<FinanceCompany> financeCompaniesNews = financeCompanysNew.stream().peek(i -> i.setIsDel(1)).collect(Collectors.toList());
//            financeCompanyService.updateBatchById(financeCompaniesNews);
//        }
//        financeTaskLogService.save(new FinanceTaskLog(
//                7,
//                "定时扫描同步集团公司架构",
//                "正常结束", JSONUtil.toJsonStr(map.toString())
//        ));
//    }
//
//
//    /**
//     * 每天早上1点10分0秒执行获取第二天需要执行的推送项目
//     */
//    @ApiOperation(value = "定时扫描同步集团部门架构", httpMethod = "POST")
//    @RequestMapping(value = "/projectTaskDepart", method = RequestMethod.POST)
//    public void projectTaskDepart() {
//        log.info("定时扫描同步集团部门架构-开始");
//        Map<String, Object> map = new HashMap<>();
//        List<DepartmentView> departmentViews = departmentViewService.getHrDepartmentView();
//        List<FinanceDepartment> financeDepartments = financeDepartmentService.list(
//                new QueryWrapper<FinanceDepartment>()
//                        .eq("is_del",0)
//        );
//        //HR系统CODE
//        Set<String> departmentViewCode = departmentViews.stream()
//                .map(DepartmentView::getDepartmentCode)
//                .collect(Collectors.toSet());
//        //本系统的CODE
//        Set<String> financeDepartCode = financeDepartments.stream()
//                .map(FinanceDepartment::getDepartmentCode)
//                .collect(Collectors.toSet());
//        //计算本系统数据与终端数据是否有多出的部分，如有，则删
//        List<FinanceDepartment> result = financeDepartments.stream()
//                .filter(bean -> !departmentViewCode.contains(bean.getDepartmentCode()))
//                .collect(Collectors.toList());
//        log.info("定时扫描同步集团部门架构-需要删除的部门数据，供{}条",result.size());
//        map.put("isDelSize", result.size());
//        if (0 < result.size()) {
//            List<FinanceDepartment> financeDepartmentsDel = result.stream().peek(i -> i.setIsDel(1)).collect(Collectors.toList());
//            financeDepartmentService.updateBatchById(financeDepartmentsDel);
//        }
//        //计算本系统与终端数据是否存在缺少部分，如有，则新增
//        List<DepartmentView> departmentViewsNew = departmentViews.stream()
//                .filter(bean -> !financeDepartCode.contains(bean.getDepartmentCode()))
//                .collect(Collectors.toList());
//        log.info("定时扫描同步集团部门架构-需要新增的部门数据，供{}条",result.size());
//        map.put("newSize", departmentViewsNew.size());
//        if (0 < departmentViewsNew.size()) {
//            List<FinanceDepartment> financeDepartmentsNew = getConvertDepartment(departmentViewsNew);
//            financeDepartmentService.saveBatch(financeDepartmentsNew);
//        }
//        log.info("定时扫描同步集团部门架构-结束");
//        financeTaskLogService.save(new FinanceTaskLog(
//                8,
//                "定时扫描同步集团公司架构",
//                "正常结束", JSONUtil.toJsonStr(map.toString())
//        ));
//    }
//
//
//    /**
//     * hr视图获取员工数据转换为财务系统数据结构
//     *
//     * @param departmentViews HR视图数据体
//     * @return 财务系统数据体
//     */
//    private List<FinanceDepartment> getConvertDepartment(List<DepartmentView> departmentViews) {
//        return departmentViews.stream().map(i -> new FinanceDepartment(i.getDepartmentCode(), i.getDepartmentName(),
//                i.getSuperiorDepartmentCode(), i.getCompanyCode())).collect(Collectors.toList());
//    }
//
//



}
