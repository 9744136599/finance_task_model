package com.haers.finance.mapper;

import com.haers.finance.entity.FinanceUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haers.finance.enums.QuerySysUser;
import com.haers.finance.vo.FinanceUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Mapper
public interface FinanceUserMapper extends BaseMapper<FinanceUser> {
    List<FinanceUser> selectByWorkCodes(@Param("workCodes") List<String> workCodes);

    List<FinanceUserVo> pageList(@Param("query")QuerySysUser query);

    Integer selectCountNum(@Param("query")QuerySysUser query);
}
