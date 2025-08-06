package com.haers.finance.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description 查看上报
 * @Author Zjt
 * @Date 2024/12/27 9:49
 */
@Data
public class ViewSonCommitVo {
    private String commitText;
    private List<Map<String, String>> files;

}
