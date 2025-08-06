package com.haers.finance.service;

import com.haers.finance.entity.FinanceCompany;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Result;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月16日
 */
public interface FinanceCompanyService extends IService<FinanceCompany> {
    Result<?> hrCompany();
}
