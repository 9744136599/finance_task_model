package com.haers.finance.mapper;

import com.haers.finance.entity.FilePartDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 文件分片信息表，仅在手动分片上传时使用 Mapper 接口
 * </p>
 *
 * @author Zero
 * @since 2024年12月19日
 */
@Mapper
public interface FilePartDetailMapper extends BaseMapper<FilePartDetail> {

}
