package com.haers.finance.constant;

/**
 * @Description 财务定时系统常量
 * @Author Zjt
 * @Date 2024/12/17 13:58
 */
public class FinacneTaskConstant {
    //动态定时执行的bean名称
    public static final String FINANCE_TASK="financeModelTask";
    //定时创建模块和子任务方法名称
    public static final String CREATE_MODEL_TIME="financeModelCreateTask";
    //预警日扫描定时任务和子任务方法名称
    public static final String WARNING_CHECK="inspectEarlyWarningTask";
    //红的日和节点日
    public static final String RED_NODE_CHECK="redLightWarningTask";

}
