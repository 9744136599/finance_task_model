package com.haers.finance.vo;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/11 16:18
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@ApiModel(description = "财务定时模块-新建模块化项目-上传")
public class UploadVo {
    private String id;
    private String path;
    private String fileName;

    public UploadVo(String id, String path, String fileName) {
        this.id = id;
        this.path = path;
        this.fileName = fileName;
    }

    public UploadVo() {
    }


}
