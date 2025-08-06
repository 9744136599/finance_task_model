package com.haers.finance.task;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.FinanceCompany;
import com.haers.finance.entity.FinanceDepartment;
import com.haers.finance.entity.FinanceTaskLog;
import com.haers.finance.entity.view.CorporationView;
import com.haers.finance.entity.view.DepartmentView;
import com.haers.finance.enums.Result;
import com.haers.finance.service.DepartmentViewService;
import com.haers.finance.service.FinanceDepartmentService;
import com.haers.finance.service.FinanceTaskLogService;
import com.haers.finance.utils.FinanceTaskUtils;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description 定时更新公司架构
 * @Author Zjt
 * @Date 2025/1/9 12:40
 */
@Slf4j
@Component
@EnableScheduling
public class DepartmentTask {
    @Resource
    private FinanceDepartmentService financeDepartmentService;
    @Resource
    private DepartmentViewService departmentViewService;
    @Resource
    private FinanceTaskLogService financeTaskLogService;

    /**
     * 每天早上1点10分0秒执行获取第二天需要执行的推送项目
     */
    @Scheduled(cron = "0 10 1 * * ? ")
    public void projectTask() {
        log.info("定时扫描同步集团部门架构-开始");
        Map<String, Object> map = new HashMap<>();
        List<DepartmentView> departmentViews = departmentViewService.getHrDepartmentView();
        List<FinanceDepartment> financeDepartments = financeDepartmentService.list(
                new QueryWrapper<FinanceDepartment>()
                        .eq("is_del",0)
        );
        //HR系统CODE
        Set<String> departmentViewCode = departmentViews.stream()
                .map(DepartmentView::getDepartmentCode)
                .collect(Collectors.toSet());
        //本系统的CODE
        Set<String> financeDepartCode = financeDepartments.stream()
                .map(FinanceDepartment::getDepartmentCode)
                .collect(Collectors.toSet());
        //计算本系统数据与终端数据是否有多出的部分，如有，则删
        List<FinanceDepartment> result = financeDepartments.stream()
                .filter(bean -> !departmentViewCode.contains(bean.getDepartmentCode()))
                .collect(Collectors.toList());
        log.info("定时扫描同步集团部门架构-需要删除的部门数据，供{}条",result.size());
        map.put("isDelSize", result.size());
        if (0 < result.size()) {
            List<FinanceDepartment> financeDepartmentsDel = result.stream().peek(i -> i.setIsDel(1)).collect(Collectors.toList());
            financeDepartmentService.updateBatchById(financeDepartmentsDel);
        }
        //计算本系统与终端数据是否存在缺少部分，如有，则新增
        List<DepartmentView> departmentViewsNew = departmentViews.stream()
                .filter(bean -> !financeDepartCode.contains(bean.getDepartmentCode()))
                .collect(Collectors.toList());
        log.info("定时扫描同步集团部门架构-需要新增的部门数据，供{}条",result.size());
        map.put("newSize", departmentViewsNew.size());
        if (0 < departmentViewsNew.size()) {
            List<FinanceDepartment> financeDepartmentsNew = getConvertDepartment(departmentViewsNew);
            financeDepartmentService.saveBatch(financeDepartmentsNew);
        }
        log.info("定时扫描同步集团部门架构-结束");
        financeTaskLogService.save(new FinanceTaskLog(
                8,
                "定时扫描同步集团公司架构",
                "正常结束", JSONUtil.toJsonStr(map.toString())
        ));
    }


    /**
     * hr视图获取员工数据转换为财务系统数据结构
     *
     * @param departmentViews HR视图数据体
     * @return 财务系统数据体
     */
    private List<FinanceDepartment> getConvertDepartment(List<DepartmentView> departmentViews) {
        return departmentViews.stream().map(i -> new FinanceDepartment(i.getDepartmentCode(), i.getDepartmentName(),
                i.getSuperiorDepartmentCode(), i.getCompanyCode())).collect(Collectors.toList());
    }
}
