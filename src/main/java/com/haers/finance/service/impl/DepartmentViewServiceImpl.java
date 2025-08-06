package com.haers.finance.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.view.DepartmentView;
import com.haers.finance.mapper.DepartmentViewMapper;
import com.haers.finance.service.DepartmentViewService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 1 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月12日
 */
@DS("hr")
@Service
public class DepartmentViewServiceImpl extends ServiceImpl<DepartmentViewMapper, DepartmentView> implements DepartmentViewService {

    @Override
    public List<DepartmentView> getHrDepartmentView() {
        return this.list(new QueryWrapper<DepartmentView>()
                .eq("是否生效",1));
    }
}
