package com.haers.finance.service;

import com.haers.finance.enums.SummaryQuery;
import com.haers.finance.vo.ProjectScheduleVo;
import com.haers.finance.vo.SummaryModelDetail;
import com.haers.finance.vo.TaskSituationVo;
import com.haers.finance.vo.TaskUnSituationVo;

import java.util.List;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/2 9:31
 */
public interface SummaryService {
    List<SummaryModelDetail> summaryModelDetail(SummaryQuery query);

    List<ProjectScheduleVo> getProjectSchedule(SummaryQuery query);

    List<TaskSituationVo> getTaskSituation(SummaryQuery query);

    List<TaskUnSituationVo> getUnTaskSituation(SummaryQuery query);
}
