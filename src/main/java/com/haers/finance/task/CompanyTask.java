package com.haers.finance.task;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.config.task.SchedulingRunnable;
import com.haers.finance.constant.FinacneTaskConstant;
import com.haers.finance.entity.FinanceCompany;
import com.haers.finance.entity.FinanceModel;
import com.haers.finance.entity.FinanceTaskLog;
import com.haers.finance.entity.view.CorporationView;
import com.haers.finance.service.CorporationViewService;
import com.haers.finance.service.FinanceCompanyService;
import com.haers.finance.service.FinanceTaskLogService;
import com.haers.finance.utils.FinanceDateUtils;
import com.haers.finance.utils.FinanceTaskUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 定时更新公司架构
 * @Author Zjt
 * @Date 2025/1/8 15:31
 */
@Slf4j
@Component
@EnableScheduling
public class CompanyTask {
    @Resource
    private FinanceTaskLogService financeTaskLogService;
    @Resource
    private FinanceCompanyService financeCompanyService;
    @Autowired
    private CorporationViewService corporationViewService;

    /**
     * 每天早上1点20分0秒执行获取第二天需要执行的推送项目
     */
    @Scheduled(cron = "0 20 1 * * ? ")
    public void projectTask() {
        log.info("定时扫描同步集团公司架构-开始");
        List<FinanceCompany> financeCompanies = financeCompanyService.list(
                new QueryWrapper<FinanceCompany>()
                        .eq("is_del", 0)
        );
        List<CorporationView> corporationViews = corporationViewService.getHrCompanyView();
        // 提取code字段作为集合元素
        Set<String> financeCodes = financeCompanies.stream()
                .map(FinanceCompany::getCompanyCode)
                .collect(Collectors.toSet());

        Set<String> corporationCodes = corporationViews.stream()
                .map(CorporationView::getCompanyCode)
                .collect(Collectors.toSet());

        List<CorporationView> corporationViewNew = corporationViews.stream().
                filter(i -> !financeCodes.contains(i.getCompanyCode())).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>();
        //计算HR系统比财务系统多出来的交集
        log.info("定时扫描同步集团公司架构-需要新增的数据供{}条", corporationViewNew.size());
        map.put("hrSize", corporationViewNew.size());
        if (0 < corporationViewNew.size()) {
            List<FinanceCompany> companines = FinanceTaskUtils.getConvertCorporation(corporationViewNew);
            financeCompanyService.saveBatch(companines);
        }
        //计算本系统与HR系统差异

        List<FinanceCompany> financeCompanysNew = financeCompanies.stream().
                filter(i -> !corporationCodes.contains(i.getCompanyCode())).collect(Collectors.toList());
        log.info("定时扫描同步集团公司架构-需要废除的老架构供{}条", financeCompanysNew.size());
        map.put("financeSize", financeCompanysNew.size());
        if (0 < financeCompanysNew.size()) {
            List<FinanceCompany> financeCompaniesNews = financeCompanysNew.stream().peek(i -> i.setIsDel(1)).collect(Collectors.toList());
            financeCompanyService.updateBatchById(financeCompaniesNews);
        }
        financeTaskLogService.save(new FinanceTaskLog(
                7,
                "定时扫描同步集团公司架构",
                "正常结束", JSONUtil.toJsonStr(map.toString())
        ));
    }
}
