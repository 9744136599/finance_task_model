package com.haers.finance.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.entity.FinanceModel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haers.finance.enums.Query;
import com.haers.finance.vo.FinanceModelPageVO;
import io.swagger.models.auth.In;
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
public interface FinanceModelMapper extends BaseMapper<FinanceModel> {

    Page<FinanceModelPageVO> selectPageModel(@Param("page")Page<FinanceModelPageVO> page,
                                             @Param("query")Query query,
                                             @Param("managerNames")String[] managerNames,
                                             @Param("executeNames")String[] executeNames

    );

    List<FinanceModel> listMonehAndDay(@Param("dd") String dd, @Param("month") String month, @Param("num") Integer num,
                                       @Param("numSub") Integer numSub);

    Integer isDelModel(@Param("id") List<Long> id);
}
