package com.haers.finance.mapper;

import com.haers.finance.entity.FinanceModelSon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Mapper
public interface FinanceModelSonMapper extends BaseMapper<FinanceModelSon> {

    void isDel();
}
