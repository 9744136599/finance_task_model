package com.haers.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haers.finance.constant.FinanceSystemConstant;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceModelSonDetail;
import com.haers.finance.enums.SummaryQuery;
import com.haers.finance.mapper.FinanceModelDetailMapper;
import com.haers.finance.mapper.FinanceModelSonDetailMapper;
import com.haers.finance.service.FinanceModelSonDetailService;
import com.haers.finance.service.SummaryService;
import com.haers.finance.vo.ProjectScheduleVo;
import com.haers.finance.vo.SummaryModelDetail;
import com.haers.finance.vo.TaskSituationVo;
import com.haers.finance.vo.TaskUnSituationVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description 汇总的实现类
 * @Author Zjt
 * @Date 2025/1/2 9:32
 */
@Slf4j
@Service
public class SummaryServiceImpl implements SummaryService {
    @Resource
    private FinanceModelDetailMapper financeModelDetailMapper;
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;
    @Resource
    private FinanceModelSonDetailMapper financeModelSonDetailMapper;

    @Override
    public List<SummaryModelDetail> summaryModelDetail(SummaryQuery query) {
        List<FinanceModelDetail> financeModelDetail = financeModelDetailMapper.summaryModelDetail(query);
        if (null == financeModelDetail || 0 >= financeModelDetail.size()) {
            return summaryModelDetailZero();
        }
        List<SummaryModelDetail> summaryModelDetails = new ArrayList<>();

        //获取完成
        long countZero = financeModelDetail.stream()
                .filter(bean -> bean.getActualStatus() == 0)
                .count();
        long countFive = financeModelDetail.stream()
                .filter(bean -> bean.getActualStatus() == 5)
                .count();
        long countOne = financeModelDetail.stream()
                .filter(bean -> bean.getActualStatus() == 1)
                .count();
        summaryModelDetails.add(new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_N, (int) (countFive + countZero + countOne)));
        //获取未完成
        long countTwo = financeModelDetail.stream()
                .filter(bean -> bean.getActualStatus() == 2)
                .count();
        summaryModelDetails.add(new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_G, (int) countTwo));
        //获取进行中
        long countFour = financeModelDetail.stream()
                .filter(bean -> bean.getActualStatus() == 4)
                .count();
        summaryModelDetails.add(new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_PERFORM, (int) countFour));
        //获取总数
        summaryModelDetails.add(new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_COUNT, financeModelDetail.size()));
        return summaryModelDetails;
    }

    @Override
    public List<ProjectScheduleVo> getProjectSchedule(SummaryQuery query) {
        List<FinanceModelDetail> financeModelDetail = financeModelDetailMapper.getProjectSchedule(query);
        if (null == financeModelDetail || 0 >= financeModelDetail.size()) {
            return new ArrayList<>();
        }
        List<Long> modelIds = financeModelDetail.stream().map(FinanceModelDetail::getId).collect(Collectors.toList());
        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailService.list(new LambdaQueryWrapper<FinanceModelSonDetail>()
                .in(FinanceModelSonDetail::getModelId, modelIds)
                .eq(FinanceModelSonDetail::getIsDel, 0)
        );
        List<ProjectScheduleVo> projectScheduleVos = new ArrayList<>();
        for (FinanceModelDetail f : financeModelDetail) {
            ProjectScheduleVo projectScheduleVo = new ProjectScheduleVo();
            Double num = calculateCompletionRate(financeModelSonDetails, f.getId());
            projectScheduleVo.setNum(num);
            projectScheduleVo.setModelName(f.getModelName());
            projectScheduleVos.add(projectScheduleVo);
        }
        return projectScheduleVos;
    }

    @Override
    public List<TaskSituationVo> getTaskSituation(SummaryQuery query) {
        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailMapper.getTaskSituation(query);
        if (null == financeModelSonDetails || 0 >= financeModelSonDetails.size()) {
            return new ArrayList<>();
        }
        //提取用户名称和code去重
        List<String[]> userList = financeModelSonDetails.stream()
                .collect(Collectors.toMap(
                        FinanceModelSonDetail::getManagerCode,
                        FinanceModelSonDetail::getManagerName,
                        (existing, replacement) -> existing
                ))
                .entrySet()
                .stream()
                .map(entry -> new String[]{entry.getKey(), entry.getValue()})
                .collect(Collectors.toList());
        List<TaskSituationVo> taskSituationVos = new ArrayList<>();
        for (String[] s : userList) {
            TaskSituationVo taskSituationVo = new TaskSituationVo();
            taskSituationVo.setUserName(s[1]);
            taskSituationVo.setCompletedNum(modelDetailCountType(financeModelSonDetails, s[0], 0));
            taskSituationVo.setPerformNum(modelDetailCountType(financeModelSonDetails, s[0], 2));
            taskSituationVo.setIncompleteNum(modelDetailCountType(financeModelSonDetails, s[0], 1));
            taskSituationVos.add(taskSituationVo);
        }

        return taskSituationVos;
    }

    @Override
    public List<TaskUnSituationVo> getUnTaskSituation(SummaryQuery query) {
        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailMapper.getUnTaskSituation(query);
        if (null == financeModelSonDetails || 0 >= financeModelSonDetails.size()) {
            return new ArrayList<>();
        }
        //提取用户名称和code去重
        List<String[]> userList = financeModelSonDetails.stream()
                .collect(Collectors.toMap(
                        FinanceModelSonDetail::getManagerCode,
                        FinanceModelSonDetail::getManagerName,
                        (existing, replacement) -> existing
                ))
                .entrySet()
                .stream()
                .map(entry -> new String[]{entry.getKey(), entry.getValue()})
                .collect(Collectors.toList());
        List<TaskUnSituationVo> taskUnSituationVos = new ArrayList<>();
        for (String[] s : userList) {
            TaskUnSituationVo taskUnSituationVo = new TaskUnSituationVo();
            taskUnSituationVo.setUserName(s[1]);
            long count = financeModelSonDetails.stream().filter(i -> i.getManagerCode().equals(s[0])).count();
            taskUnSituationVo.setIncompleteNum(Math.toIntExact(count));
            taskUnSituationVos.add(taskUnSituationVo);
        }
        return taskUnSituationVos;
    }

    /**
     * @param financeModelSonDetails 数据
     * @param code                   编码
     * @param type                   类型
     * @return 返回的统计数量
     */
    private Integer modelDetailCountType(List<FinanceModelSonDetail> financeModelSonDetails, String code, int type) {
        List<FinanceModelSonDetail> userFinanceModelSons = financeModelSonDetails.stream().
                filter(i -> i.getManagerCode().equals(code)).collect(Collectors.toList());
        long count = userFinanceModelSons.stream().filter(i -> i.getActualType() == type).count();
        return Math.toIntExact(count);
    }


    /**
     * 汇总统计项目为0时
     *
     * @return 返回数据
     */
    private List<SummaryModelDetail> summaryModelDetailZero() {
        SummaryModelDetail N = new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_N, 0);
        SummaryModelDetail G = new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_G, 0);
        SummaryModelDetail C = new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_COUNT, 0);
        SummaryModelDetail P = new SummaryModelDetail(FinanceSystemConstant.FINANCE_SUMARRY_NG_PERFORM, 0);
        return Arrays.asList(N, G, C, P);
    }

    /**
     * 计算项目完成率
     *
     * @param tasks     子任务数据
     * @param projectId 当前项目的ID
     * @return
     */
    private double calculateCompletionRate(List<FinanceModelSonDetail> tasks, Long projectId) {
        List<FinanceModelSonDetail> projectTasks = tasks.stream()
                .filter(task -> Objects.equals(task.getModelId(), projectId))
                .collect(Collectors.toList());
        int totalTasks = projectTasks.size();
        int completedTasks = (int) projectTasks.stream()
                .filter(task -> 0 == task.getActualStatus())
                .count();
        if (totalTasks == 0) {
            return 0.00;
        }
        BigDecimal bigDecimal = new BigDecimal(completedTasks).divide(new BigDecimal(totalTasks), 2, RoundingMode.HALF_UP);
        return Double.valueOf(String.valueOf(bigDecimal));
    }


    public static void main(String[] args) {
        System.out.println(1 / 2);
    }

}
