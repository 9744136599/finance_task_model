package com.haers.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.dto.SysUserRoleDto;
import com.haers.finance.entity.FinanceSysUser;
import com.haers.finance.entity.FinanceSysUserRole;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceSysUserRoleMapper;
import com.haers.finance.service.FinanceSysUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.service.FinanceSysUserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 用户与角色对应关系 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Service
public class FinanceSysUserRoleServiceImpl extends ServiceImpl<FinanceSysUserRoleMapper, FinanceSysUserRole> implements FinanceSysUserRoleService {
    @Resource
    private FinanceSysUserService financeSysUserService;


    @Override
    public Result<?> updateUserRole(SysUserRoleDto sysUserRoleDto) {
        FinanceSysUserRole financeSysUserRole = this.getOne(
                new QueryWrapper<FinanceSysUserRole>()
                        .eq("is_del", 0)
                        .eq("work_code", sysUserRoleDto.getWorkCode())
        );
        if (null != financeSysUserRole) {
            financeSysUserRole.setIsDel(1);
            this.updateById(financeSysUserRole);
        }
        FinanceSysUser sysUser = financeSysUserService.getOne(
                new LambdaQueryWrapper<FinanceSysUser>()
                        .eq(FinanceSysUser::getWorkCoke, sysUserRoleDto.getWorkCode())
                        .eq(FinanceSysUser::getIsDel, 0)
        );
        FinanceSysUserRole sysUserRole = new FinanceSysUserRole(sysUser.getId(), Long.parseLong(sysUserRoleDto.getRoleId()), sysUserRoleDto.getWorkCode());
        boolean flag = this.save(sysUserRole);
        return flag ? Result.succeed("设置完成") : Result.failed(ReturnCode.ERROR);
    }
}
