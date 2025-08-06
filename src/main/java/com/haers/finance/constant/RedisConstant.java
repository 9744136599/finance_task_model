package com.haers.finance.constant;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/2 17:00
 */
public class RedisConstant {

    private RedisConstant() {}

    public static final String PREFIX_ACCESS_TOKEN = "access_token";
    //正常token
    public static final String PREFIX_SHIRO_JWT = "shiro:jwt:";
    //注销token logout
    public static final String PREFIX_SHIRO_JWT_LOGOUT = "shiro:jwt:logout:";
    //登录USERID
    public static final String PREFIX_SHIRO_JWT_USERID = "shiro:jwt:userid:";
}
