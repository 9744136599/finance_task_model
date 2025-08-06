package com.haers.finance.enums;

/**
 * @author
 * @date 2023/6/19$ 14:27$
 * @description
 * @see
 * @since
 */
public enum ReturnCode {
    SUCCESS("成功!", 0),
    ERROR("系统繁忙!", -1),
    USER_NO_LOGIN("用户未登录，请登录",1),
    USER_NO_PASSWORD("密码错误，请检查",1),
    USER_NO_USER("该账号不存在",1),
    USER_PERMISSION("当前用户不具备该资源的访问权限",2),
    //参数值获取值错误 10000 叠加
    PARA_NULL("参数存在空值，请检查!", 10001),
    PARA_ERROR("参数值错误，请检查!", 10002),
    HR_GET_USER_NULL("获取HR员工视图内容失败!", 10003),
    PARAM_ERROR("获取数据有误!", 10004),
    PARAM_FREQUENCY("模块频率错误请检查!", 10005),
    PARAM_FREQUENCY_TASK("模块创建定时任务失败!", 10006),
    PARAM_CON_ERROR("数据转换出错！", 10007),
    PARAM_FILE_NULL("上传文件为空文件！！", 10008),

    ACCESS_TOKEN_ERROR("获取企业微信TOKEN失败，无法调用企业微信能力！", 20001),
    SELECT_NULL_ERROR("数据查找为空", 20007),
    REQUEST_COMPLETE_INVALID("子任务均完成才能关闭项目！", 20008),
    REQUEST_UPDATE_INVALID("当前更新请求操作失败", 20008),
    REQUEST_TASK_INVALID_BY_PROJECT_CLOSE("该项目已关闭，当前请求操作失败", 20009),
    ;

    private String value;
    private int code;

    private ReturnCode(String value, int code) {
        this.value = value;
        this.code = code;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public static String getReturnByCode(int code) {
        for (ReturnCode color : ReturnCode.values()) {
            if (color.getCode() == code) {
                return color.getValue();
            }
        }
        return "未知错误，请联系对应开发人员！";
    }
}
