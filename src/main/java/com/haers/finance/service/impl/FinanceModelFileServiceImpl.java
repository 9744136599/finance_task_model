package com.haers.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haers.finance.entity.FinanceModel;
import com.haers.finance.entity.FinanceModelFile;
import com.haers.finance.enums.Result;
import com.haers.finance.mapper.FinanceModelFileMapper;
import com.haers.finance.service.FinanceModelFileService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.vo.UploadVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2025年03月04日
 */
@Slf4j
@Service
public class FinanceModelFileServiceImpl extends ServiceImpl<FinanceModelFileMapper, FinanceModelFile> implements FinanceModelFileService {
    @Value("${key.uploadUrl}")
    private String uploadUrl;

    //根据ModelId查询
    @Override
    public List<FinanceModelFile> financeIdList(List<Long> fanceId) {
        return this.list(new LambdaQueryWrapper<FinanceModelFile>()
                .eq(FinanceModelFile::getIsDel, 0)
                .in(FinanceModelFile::getFinanceId, fanceId)
        );
    }

    //根据多个ID查询
    @Override
    public List<FinanceModelFile> getIdList(List<Long> fileIds) {
        return this.list(new LambdaQueryWrapper<FinanceModelFile>()
                .eq(FinanceModelFile::getIsDel, 0)
                .in(FinanceModelFile::getId, fileIds)
        );
    }

    @Override
    public void deleteFinanceId(String id) {
        this.baseMapper.deleteFinanceId(id);
    }

    @Override
    public void isDelModel(List<Long> ids) {

    }

    @Override
    public Result<?> getFileList(String id) {
        log.info("获取模块化附件列表，参数：{}", id);
        List<FinanceModelFile> financeModelFiles = this.list(
                new LambdaQueryWrapper<FinanceModelFile>()
                        .eq(FinanceModelFile::getFinanceId, id)
                        .eq(FinanceModelFile::getIsDel, 0)
        );
        if (null == financeModelFiles || 0 >= financeModelFiles.size()) {
            return Result.succeed(null);
        }
        List<UploadVo> uploadVos = new ArrayList<>();
        for (FinanceModelFile f : financeModelFiles) {
            uploadVos.add(new UploadVo(String.valueOf(f.getId()),uploadUrl + f.getId(),f.getFileName()));
        }
        return Result.succeed(uploadVos);
    }


}
