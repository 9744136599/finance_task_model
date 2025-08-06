package com.haers.finance.utils;

import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import com.haers.finance.constant.FinanceSystemConstant;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/7 15:52
 */
@Slf4j
public class EmailUtils {

    public static MailAccount getMailAccount() {
        MailAccount account = new MailAccount();
        account.setHost(FinanceSystemConstant.MALL_HOST);
        account.setPort(FinanceSystemConstant.MALL_PORT);
        account.setAuth(true);
        account.setFrom(FinanceSystemConstant.MALL_FROM);
        account.setUser(FinanceSystemConstant.MALL_USER);
        account.setPass(FinanceSystemConstant.MALL_PASS);
        account.setSocketFactoryClass("javax.net.ssl.SSLSocketFactory");
        account.setSocketFactoryPort(465);
        account.setSslEnable(true);
        account.setSocketFactoryFallback(true);
        return account;
    }

    /**
     * 发送单个邮件
     *
     * @param userEmail   收件地址
     * @param title       主题
     * @param content     内容
     * @param mailAccount 发送方信息
     */
    public static void sendEmail(String userEmail, String title, String content, MailAccount mailAccount) {
        log.info("单收件人发送邮件收件地址：{}",userEmail);
        String result=MailUtil.send(mailAccount,userEmail, title, content, false);
        log.info("单收件人发送邮件结果：{}",result);
    }

    /**
     * 发送多个邮件
     *
     * @param userEmail   收件地址
     * @param title       主题
     * @param content     内容
     * @param mailAccount 发送方信息
     */
    public static void sendEmailList(List<String> userEmail, String title, String content, MailAccount mailAccount) {
        log.info("单收件人发送邮件收件地址：{}",userEmail);
        String result=MailUtil.send(mailAccount,userEmail, title, content, false);
        log.info("单收件人发送邮件结果：{}",result);
    }
}
