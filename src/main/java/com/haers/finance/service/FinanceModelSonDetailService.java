package com.haers.finance.service;

import com.haers.finance.dto.FinanceModelSonDetailDto;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceModelSonDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.vo.poiVo.FinanceModelSonDetailPoiVo;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
public interface FinanceModelSonDetailService extends IService<FinanceModelSonDetail> {

    Result<?> sonCommit(FinanceModelSonDetailDto financeModelSonDetailDto);

    Result<?> pageList(Query query);

    Result<?> viewSpecifiedCommit(String id);

    List<FinanceModelSonDetailPoiVo> selectDetailAndSon(Query query, FinanceModelDetail financeModelDetail);

    Result<?> returnAndRewrite(String id,String msg);

    Result<?> delSonDetail(String id);

    Result<?> delCommitFile(String id);

    Result<?> proactivelyRemind(String id);

    Result<?> proactivelyRemindEmaill(String id);
}
