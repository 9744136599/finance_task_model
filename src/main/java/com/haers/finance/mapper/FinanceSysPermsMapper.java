package com.haers.finance.mapper;

import com.haers.finance.entity.FinancePermissions;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haers.finance.vo.FinanceRoleVo;
import com.haers.finance.vo.LoginRole;
import com.haers.finance.vo.LoginUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 权限表 Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2025年01月02日
 */
@Mapper
public interface FinanceSysPermsMapper extends BaseMapper<FinancePermissions> {

    List<FinanceRoleVo> getRoleList(@Param("id") Long id);

    List<LoginRole> getRoleSys(@Param("id") Long id);
}
