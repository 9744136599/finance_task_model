package com.haers.finance.service;

import com.haers.finance.entity.view.DepartmentView;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 1 服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月12日
 */
public interface DepartmentViewService extends IService<DepartmentView> {

    List<DepartmentView> getHrDepartmentView();
}
