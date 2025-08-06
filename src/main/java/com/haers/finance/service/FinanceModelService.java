package com.haers.finance.service;

import com.haers.finance.dto.FinanceModelDto;
import com.haers.finance.entity.FinanceModel;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.vo.poiVo.FinanceModelImportVo;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
public interface FinanceModelService extends IService<FinanceModel> {

    Result<?> createModel(FinanceModelDto financeModelDto, List<FinanceUser> financeUsers);



    Result<?> getAllModelPage(Query query);

    Result<?> updateModel(FinanceModelDto financeModelDto, List<FinanceUser> user);

    Result<?> delModel(String id);

    Result<?> switchEmail(String id, String type);

    Result<?> switchType(String id, String type);

    List<FinanceModelImportVo> FinanceModelImportList();

    Result<?> batchModel(List<FinanceModelImportVo> financeModelImportVos);
}
