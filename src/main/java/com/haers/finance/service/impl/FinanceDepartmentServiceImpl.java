package com.haers.finance.service.impl;

import com.haers.finance.entity.view.DepartmentView;
import com.haers.finance.entity.FinanceDepartment;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceDepartmentMapper;
import com.haers.finance.service.DepartmentViewService;
import com.haers.finance.service.FinanceDepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Slf4j
@Service
public class FinanceDepartmentServiceImpl extends ServiceImpl<FinanceDepartmentMapper, FinanceDepartment> implements FinanceDepartmentService {
    @Resource
    private DepartmentViewService departmentViewService;

    @Override
    public Result<?> hrDepartment() {
        List<DepartmentView> departmentViews = departmentViewService.getHrDepartmentView();
        List<FinanceDepartment> departments = getConvertDepartment(departmentViews);
        this.saveBatch(departments);
        log.info("从HR视图拉取部门----------end，执行状态码{}", ReturnCode.SUCCESS.getCode());
        return Result.succeed("主动拉取部门完成！");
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
