package com.haers.finance.service;

import com.haers.finance.entity.FinanceModelDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.SummaryQuery;
import com.haers.finance.vo.FinanceModelDetailPageVO;
import com.haers.finance.vo.ProjectScheduleVo;
import com.haers.finance.vo.SummaryModelDetail;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
public interface FinanceModelDetailService extends IService<FinanceModelDetail> {


    Result<?> selectModelPage(Query query);

    Result<?> selectDetailAndSon(Query query);

    Result<?> checkSonComplete(String id);

    Result<?> viewCheckModelDetail(String id);

    Result<?> completeModelDetail(String id);

    Result<?> delModelDetail(String id);

    Result<?> getFileList(String id);
}
