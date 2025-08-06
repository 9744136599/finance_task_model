package com.haers.finance.service;

import com.haers.finance.dto.SysUserRoleDto;
import com.haers.finance.entity.FinanceSysUserRole;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Result;

/**
 * <p>
 * 用户与角色对应关系 服务类
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
public interface FinanceSysUserRoleService extends IService<FinanceSysUserRole> {

    Result<?> updateUserRole(SysUserRoleDto sysUserRoleDto);
}
