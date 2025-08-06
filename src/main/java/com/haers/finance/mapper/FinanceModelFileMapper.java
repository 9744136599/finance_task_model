package com.haers.finance.mapper;

import com.haers.finance.entity.FinanceModelFile;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2025年03月04日
 */
@Mapper
public interface FinanceModelFileMapper extends BaseMapper<FinanceModelFile> {

    void deleteFinanceId(@Param("id") String id);
}
