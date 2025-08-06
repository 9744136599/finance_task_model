package com.haers.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.*;
import com.haers.finance.enums.BasePage;
import com.haers.finance.enums.QuerySysUser;
import com.haers.finance.enums.Result;
import com.haers.finance.mapper.FinanceSysUserMapper;
import com.haers.finance.mapper.FinanceUserMapper;
import com.haers.finance.service.BaseService;
import com.haers.finance.service.FinanceDepartmentService;
import com.haers.finance.service.FinanceSysUserRoleService;
import com.haers.finance.service.FinanceSysUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.vo.FinanceUserVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Service
public class FinanceSysUserServiceImpl extends ServiceImpl<FinanceSysUserMapper, FinanceSysUser> implements FinanceSysUserService {
    @Resource
    private FinanceUserMapper financeUserServiceMapper;
    @Resource
    private FinanceSysUserRoleService financeSysUserRoleService;
    @Resource
    private BaseService baseService;

    @Override
    public FinanceSysUser listRolePermByName(String name) {
        FinanceSysUser sysUser = this.getOne(new QueryWrapper<FinanceSysUser>().eq("user_name", name));
        if (null == sysUser) {
            return null;
        }
        Set<String> roles = this.baseMapper.listRolesByName(name);
        Set<FinanceSysRole> sysRoles = new HashSet<>();
        for (String role : roles) {
            Set<FinancePermissions> sysPermissions = this.baseMapper.listPermsByRoleName(role);
            FinanceSysRole sysRole = new FinanceSysRole();
            sysRole.setRoleName(role);
            sysRole.setPermissions(sysPermissions);
            sysRoles.add(sysRole);
        }
        sysUser.setRoles(sysRoles);
        return sysUser;
    }

    @Override
    public Result<?> getUserList(QuerySysUser query) {
        Integer num = financeUserServiceMapper.selectCountNum(query);
        if (null == num || 0 == num) {
            return Result.succeed(new BasePage<>());
        }
        List<FinanceUserVo> list = financeUserServiceMapper.pageList(query);
        List<String> works = list.stream().map(FinanceUserVo::getWorkCode).collect(Collectors.toList());
        List<FinanceSysUserRole> financeSysUserRoles = financeSysUserRoleService.list(
                new QueryWrapper<FinanceSysUserRole>()
                        .eq("is_del", 0)
                        .in("work_code", works)
        );
        createDepartMent(list);
        for (FinanceUserVo financeSysUserVoIPage : list) {
            for (FinanceSysUserRole financeSysUserRole : financeSysUserRoles) {
                if (Objects.equals(financeSysUserRole.getWorkCode(), financeSysUserVoIPage.getWorkCode())) {
                    if (financeSysUserRole.getRoleId() == 1) {
                        financeSysUserVoIPage.setRoleName("管理员");
                    } else if (financeSysUserRole.getRoleId() == 2) {
                        financeSysUserVoIPage.setRoleName("用户");
                    }
                    break;
                }
            }
        }
        return Result.succeed(BasePage.createBasePage(list, num, query.getPageSize(), query.getOffset()));
    }

    /**
     * 获取部门
     *
     * @param list
     */
    private void createDepartMent(List<FinanceUserVo> list) {
        List<FinanceDepartment> financeDepartmentList = baseService.getDepartment();
        Map<String, String> departmentMap = financeDepartmentList.stream().collect(Collectors.toMap(FinanceDepartment::getDepartmentCode, FinanceDepartment::getDepartmentName));
        list.forEach(i -> {
            i.setDepartmentName(departmentMap.get(i.getDepartmentCode()));
        });
    }

}
