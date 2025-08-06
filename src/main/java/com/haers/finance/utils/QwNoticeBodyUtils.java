package com.haers.finance.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import io.swagger.models.auth.In;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 企业微信通知报文模板
 * @Author Zjt
 * @Date 2024/12/30 10:54
 */
public class QwNoticeBodyUtils {

    /**
     * 退回重填推送报文
     *
     * @param userCode 接受用户
     * @param sn       项目编号
     * @param msg      退回理由
     * @param agentId  退回理由
     * @return 返回的报文
     */
    public static String returnAndRewriteBody(String userCode, String sn, String msg, String agentId) {
        Map<String, Object> map = new HashMap<>();
        map.put("touser", userCode);
        map.put("msgtype", "text");
        map.put("agentid", agentId);
        Map<String, Object> mapContent = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("你好，你负责的编号为：");
        sb.append(sn);
        sb.append("<br/>");
        sb.append("项目任务被负责人/管理员退回需要重新填写，退回理由为：");
        sb.append(msg);
        sb.append("<br/>");
        sb.append("请尽快处理。");
        mapContent.put("content", sb.toString());
        map.put("text", mapContent);
        map.put("safe", "1");
        return JSONUtil.toJsonStr(map);
    }


    /**
     * 预警通知和红灯通知
     *
     * @param codeList  需要通知的用户集合
     * @param agentId   企微参数
     * @param url       跳转地址
     * @param type      通知类型 0预警 1节点红灯
     * @param modelName 模块名称
     * @param level     级别
     * @param timeNode  时间节点
     * @param modelSn   编号
     * @return
     */
    public static String warningDayAndRedBody(List<String> codeList, String agentId, String url, Integer type,
                                              String modelName, Integer level, String timeNode, String modelSn) {
        Map<String, Object> map = new HashMap<>();
        map.put("touser", String.join("|", codeList));
        map.put("msgtype", "textcard");
        map.put("agentid", agentId);
        Map<String, Object> mapContent = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"gray\">");
        sb.append(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm"));
        sb.append("</div>");
        if (0 == type) {
            mapContent.put("title", "预警通知");
            sb.append("<div class=\"normal\">你好，你的模块化即将超期，需要按节点提交。</div>");
        } else {
            mapContent.put("title", "红灯通知");
            sb.append("<div class=\"normal\">你好，你的模块化已超期，将计入模块化专项考核。</div>");
        }
        sb.append("<div class=\"normal\">模块化名称:").append(modelName).append("</div>");
        sb.append("<div class=\"normal\">模块化等级:").append(level).append("</div>");
        sb.append("<div class=\"normal\">模块化节点:").append(timeNode).append("</div>");
        sb.append("<div class=\"normal\">模块化编号:").append(modelSn).append("</div>");
        sb.append("<div class=\"normal\">详细信息请点击明细查看！</div>");
        mapContent.put("description", sb.toString());
        mapContent.put("url", url);
        mapContent.put("btntxt", "明细");
        map.put("textcard", mapContent);
        map.put("safe", "1");
        return JSONUtil.toJsonStr(map);
    }


    /**
     * 删除通知
     *
     * @param codeList  需要通知的用户集合
     * @param agentId   模块名称
     * @param modelName 跳转地址
     * @return 报文
     */
    public static String delNoticeModelBody(List<String> codeList, String agentId, String modelName) {
        Map<String, Object> map = new HashMap<>();
        map.put("touser", String.join("|", codeList));
        map.put("msgtype", "text");
        map.put("agentid", agentId);
        Map<String, Object> mapContent = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("你好，你负责/执行的的模块名称为：");
        sb.append(modelName);
        sb.append("的项目，已被管理员删除不再执行。");
        sb.append("<br/>");
        sb.append("特此通知！");
        mapContent.put("content", sb.toString());
        map.put("text", mapContent);
        map.put("safe", "1");
        return JSONUtil.toJsonStr(map);
    }

    /**
     * 删除通知proactivelyRemind
     *
     * @param userCode 需要通知的用户集合
     * @param agentId  模块名称
     * @param sn       编号
     * @return 报文
     */
    public static String proactivelyRemind(String userCode, String agentId, String sn) {
        Map<String, Object> map = new HashMap<>();
        map.put("touser", userCode);
        map.put("msgtype", "text");
        map.put("agentid", agentId);
        Map<String, Object> mapContent = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("你好，管理员主动提醒你查看当前任务，编号：");
        sb.append(sn);
        sb.append("请及时查看!");
        mapContent.put("content", sb.toString());
        map.put("text", mapContent);
        map.put("safe", "1");
        return JSONUtil.toJsonStr(map);
    }


    /**
     * 创建通知
     *
     * @param codeList  需要通知的用户集合
     * @param agentId   企微参数
     * @param url       跳转地址
     * @param modelName 模块名称
     * @param level     级别
     * @param timeNode  时间节点
     * @param modelSn   编号
     * @return
     */
    public static String cereteModelDetail(List<String> codeList, String agentId, String url, String modelName,
                                           Integer level, String timeNode, String modelSn) {
        Map<String, Object> map = new HashMap<>();
        map.put("touser", String.join("|", codeList));
        map.put("msgtype", "textcard");
        map.put("agentid", agentId);
        Map<String, Object> mapContent = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"gray\">");
        sb.append(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm"));
        sb.append("</div>");
        mapContent.put("title", "定时待办创建通知");
        sb.append("<div class=\"normal\">你好，你有新的模块化任务需要完成，请在模块化节点日前完成。</div>");
        sb.append("<div class=\"normal\">模块化名称:").append(modelName).append("</div>");
        sb.append("<div class=\"normal\">模块化等级:").append(level).append("</div>");
        sb.append("<div class=\"normal\">模块化节点:").append(timeNode).append("</div>");
        sb.append("<div class=\"normal\">模块化编号:").append(modelSn).append("</div>");
        sb.append("<div class=\"normal\">详细信息请点击明细查看！</div>");
        mapContent.put("description", sb.toString());
        mapContent.put("url", url);
        mapContent.put("btntxt", "明细");
        map.put("textcard", mapContent);
        map.put("safe", "1");
        return JSONUtil.toJsonStr(map);
    }

    /**
     * 完成通知
     *
     * @param code      需要通知的用户集合
     * @param agentId   企微参数
     * @param url       跳转地址
     * @param modelName 模块名称
     * @param level     级别
     * @param timeNode  时间节点
     * @param modelSn   编号
     * @return
     */
    public static String completeModelDetail(String code, String agentId, String url, String modelName,
                                             Integer level, String timeNode, String modelSn) {
        Map<String, Object> map = new HashMap<>();
        map.put("touser", code);
        map.put("msgtype", "textcard");
        map.put("agentid", agentId);
        Map<String, Object> mapContent = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"gray\">");
        sb.append(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm"));
        sb.append("</div>");
        mapContent.put("title", "完成通知");
        sb.append("<div class=\"normal\">你好，你管理的模块化子任务已经全部完成，请审核各子任务。。</div>");
        sb.append("<div class=\"normal\">模块化名称:").append(modelName).append("</div>");
        sb.append("<div class=\"normal\">模块化等级:").append(level).append("</div>");
        sb.append("<div class=\"normal\">模块化节点:").append(timeNode).append("</div>");
        sb.append("<div class=\"normal\">模块化编号:").append(modelSn).append("</div>");
        sb.append("<div class=\"normal\">详细信息请点击明细查看！</div>");
        mapContent.put("description", sb.toString());
        mapContent.put("url", url);
        mapContent.put("btntxt", "明细");
        map.put("textcard", mapContent);
        map.put("safe", "1");
        return JSONUtil.toJsonStr(map);
    }


}
