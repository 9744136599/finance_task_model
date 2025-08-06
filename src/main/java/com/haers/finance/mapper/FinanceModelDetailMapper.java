package com.haers.finance.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.entity.FinanceModelDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.SummaryQuery;
import com.haers.finance.vo.poiVo.FinanceModelDetailPoiVo;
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
public interface FinanceModelDetailMapper extends BaseMapper<FinanceModelDetail> {

    List<FinanceModelDetail> selectByDateAfterTomorrow();

    List<FinanceModelDetail> selectByDateAfterTomorrowTimeNode();

    Page<FinanceModelDetail> selectFinanceModelDetailsPage(
            @Param("page") Page<FinanceModelDetail> page,
            @Param("query") Query query,
            @Param("managerNames") String[] managerNames,
            @Param("executeNames") String[] executeNames);

    List<FinanceModelDetail> summaryModelDetail(@Param("query") SummaryQuery query);

    List<FinanceModelDetail> getProjectSchedule(@Param("query") SummaryQuery query);

    List<FinanceModelDetailPoiVo> exportModelDetailList(@Param("modelName")String modelName,
                                                        @Param("level")Integer level,
                                                        @Param("managerNamesCode")String[] managerNamesCode,
                                                        @Param("executeNamesCode")String[] executeNamesCode,
                                                        @Param("createTimeStart")String startTime,
                                                        @Param("createTimeEnd")String endTime,
                                                        @Param("sn")String sn,
                                                        @Param("actualStatus")Integer actualStatus);

    List<FinanceModelDetailPoiVo> exportModelDetailListV1(@Param("modelName")String modelName,
                                                        @Param("level")Integer level,
                                                        @Param("managerNamesCode")String[] managerNamesCode,
                                                        @Param("executeNamesCode")String[] executeNamesCode,
                                                        @Param("startTime")String startTime,
                                                        @Param("endTime")String endTime,
                                                        @Param("sn")String sn,
                                                        @Param("actualStatus")Integer actualStatus,
                                                        @Param("workCode")String workCode
    );
}
