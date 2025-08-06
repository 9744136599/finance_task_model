package com.haers.finance.service;

import com.haers.finance.entity.FinanceDepartment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Result;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
public interface FinanceDepartmentService extends IService<FinanceDepartment> {

    Result<?> hrDepartment();
}
