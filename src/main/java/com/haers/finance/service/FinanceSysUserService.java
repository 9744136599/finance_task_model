package com.haers.finance.service;

import com.haers.finance.entity.FinanceSysUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.QuerySysUser;
import com.haers.finance.enums.Result;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
public interface FinanceSysUserService extends IService<FinanceSysUser> {

    FinanceSysUser listRolePermByName(String name);

    Result<?> getUserList(QuerySysUser query);
}
