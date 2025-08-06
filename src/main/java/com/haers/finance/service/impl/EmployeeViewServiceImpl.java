package com.haers.finance.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.view.EmployeeView;
import com.haers.finance.mapper.EmployeeViewMapper;
import com.haers.finance.service.EmployeeViewService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * <p>
 * 3 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月12日
 */
@DS("hr")
@Service
public class EmployeeViewServiceImpl extends ServiceImpl<EmployeeViewMapper, EmployeeView> implements EmployeeViewService {

    @Override
    public List<EmployeeView> getHrUserView() {
        QueryWrapper<EmployeeView> queryWrapper = new QueryWrapper();
        queryWrapper.in("员工状态", Arrays.asList("正式员工","试用员工","实习员工"));
        queryWrapper.isNotNull("邮箱");
        return this.list(queryWrapper);
    }
}
