package com.haers.finance.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.entity.FinanceModelSonDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.SummaryQuery;
import com.haers.finance.vo.poiVo.FinanceModelSonDetailCountPoiVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Mapper
public interface FinanceModelSonDetailMapper extends BaseMapper<FinanceModelSonDetail> {

    List<FinanceModelSonDetailCountPoiVo> exportModelSonList(String modelName, Integer level, String[] managerNamesCode,
                                                             String[] executeNamesCode, String createTimeStart,
                                                             String createTimeEnd, String sn,String workCode);

    List<FinanceModelSonDetail> getTaskSituation(@Param("query") SummaryQuery query);

    List<FinanceModelSonDetail> getUnTaskSituation(@Param("query") SummaryQuery query);

    Page<FinanceModelSonDetail> pageList(Page<FinanceModelSonDetail> page,@Param("query") Query query,
                                         @Param("managerNamesCode") String[] managerNamesCode,
                                         @Param("executeNamesCode") String[] executeNamesCode);
}
