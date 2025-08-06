package com.haers.finance.utils;

import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.config.CustomizeException;
import com.haers.finance.enums.ReturnCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author
 * @date 2023/7/11$ 15:55$
 * @description 数据校验
 * @see
 * @since
 */
@Slf4j
public class Assert {
    public static void isBlank(String str, String message) {
        if (StringUtils.isBlank(str)) {
            throw new CustomizeException(message);
        }
    }

    public static void isBlank(String str, String message, Integer code) {
        if (StringUtils.isBlank(str)) {
            throw new CustomizeException(code, message);
        }
    }

    public static void isNull(Object object, String message) {
        if (object == null) {
            log.info("方法：{}参数验证为空值！", message);
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
    }

    public static void isNull(Object object) {
        if (object == null) {
            throw new ParamIsNullException(ReturnCode.PARA_NULL.getCode(), ReturnCode.PARA_NULL.getValue());
        }
    }

    public static void isNull(Object object, int code, String msg) {
        if (object == null) {
            log.error(msg + "功能，参数验证为NULL。");
            throw new CustomizeException(code);
        }
    }

    public static void isNull(Object object, String message, Integer code) {
        if (object == null) {
            throw new CustomizeException(code, message);
        }
    }

    public static void isNull(Object object, Integer returnCode) {
        if (object == null) {
            throw new CustomizeException(returnCode);
        }
    }

    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new CustomizeException(message);
        }
    }

    public static boolean checkCellphone(String cellphone) {
        String regex = "^((13[0-9])|(14[5|7])|(15([0-3]|[5-9]))|(18[0,5-9]))\\d{8}$";
        return check(cellphone, regex);
    }

    static boolean flag = false;

    public static boolean check(String str, String regex) {
        try {
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(str);
            flag = matcher.matches();
        } catch (Exception e) {
            flag = false;
        }
        return flag;
    }

    //字符串为null返回0.00
    public static Double isDoubleString(String value) {
        if (null == value || 0 == value.length()) {
            return 0.00;
        }
        return Double.valueOf(value);
    }

    //字符串为null返回0
    public static Integer isIntegerString(String value) {
        if (null == value || 0 < value.length()) {
            return 0;
        }
        return Integer.valueOf(value);
    }
}
