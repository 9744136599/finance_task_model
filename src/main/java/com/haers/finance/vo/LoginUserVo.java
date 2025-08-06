package com.haers.finance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.List;

/**
 * @Description 登录返回VO类
 * @Author Zjt
 * @Date 2025/1/6 11:09
 */
@Data
public class LoginUserVo {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;
    //账号
    private String userName;
    //名称
    private String nickName;
    //职位
    private String positionName;
    //令牌
    private String token;
    //角色
    private List<LoginRole> roles;
}
