package com.haers.finance.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.entity.FinancePermissions;
import com.haers.finance.entity.FinanceSysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haers.finance.enums.QuerySysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Mapper
public interface FinanceSysUserMapper extends BaseMapper<FinanceSysUser> {
    /**
     * 根据userName获取角色列表
     *
     * @param userName
     * @return 角色列表
     */
    Set<String> listRolesByName(@Param("userName") String userName);
    /**
     * 根据userName获取权限列表
     *
     * @param userName
     * @return 权限列表
     */
    Set<String> listPermsByName(@Param("userName") String userName);

    /**
     * 根据roleName获取权限列表
     *
     * @param roleName
     * @return 权限列表
     */
    Set<FinancePermissions> listPermsByRoleName(@Param("roleName") String roleName);

    Page<FinanceSysUser> getUserList(Page<FinanceSysUser> page, QuerySysUser query);

    List<FinanceSysUser> getListCode(List<String> workCode);
}
