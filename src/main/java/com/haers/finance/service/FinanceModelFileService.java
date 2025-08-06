package com.haers.finance.service;

import com.haers.finance.entity.FinanceModelFile;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.enums.Result;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2025年03月04日
 */
public interface FinanceModelFileService extends IService<FinanceModelFile> {

    List<FinanceModelFile> financeIdList(List<Long> fanceId);

    List<FinanceModelFile> getIdList(List<Long> fileIds);

    void deleteFinanceId(String id);

    void isDelModel(List<Long> ids);

    Result<?> getFileList(String id);
}
