package com.haers.finance.service;

import com.haers.finance.entity.view.EmployeeView;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 3 服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月12日
 */
public interface EmployeeViewService extends IService<EmployeeView> {


    List<EmployeeView> getHrUserView();
}
