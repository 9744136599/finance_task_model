package com.haers.finance.constant;

/**
 * @Description 财务系统常量类
 * @Author Zjt
 * @Date 2024/12/31 9:29
 */
public class FinanceSystemConstant {
    //汇总模块所用
    public static final String FINANCE_SUMARRY_NG_N="已完成项目数";
    public static final String FINANCE_SUMARRY_NG_G="未完成项目数";
    public static final String FINANCE_SUMARRY_NG_PERFORM="进行中项目数";
    public static final String FINANCE_SUMARRY_NG_COUNT="总数";

    public static final String AMDIN="1";
    public static final String USER="2";
    //mall常用类
    //邮件服务器的 SMTP 地址，可选，默认为 smtp.<发件人邮箱后缀>
    public static final String MALL_HOST="smtp.exmail.qq.com";
    //邮件服务器的 SMTP 端口，可选，默认 25
    public static final Integer MALL_PORT=465;
    //发件人（必须正确，否则发送失败）
    public static final String MALL_FROM="wangzhifeng@haers.com";
    //用户名，默认为发件人邮箱前缀
    public static final String MALL_USER="wangzhifeng@haers.com";
    //密码（注意，某些邮箱需要为 SMTP 服务单独设置授权码，此处填上面获取到的授权码）
    public static final String MALL_PASS="39fDiz3L4MrT8Uf8";

}
