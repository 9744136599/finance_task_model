package com.haers.finance.utils;

import cn.hutool.core.date.DateUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Date;

/**
 * @Description 财务定时日期工具类
 * @Author Zjt
 * @Date 2024/12/25 14:19
 */
public class FinanceDateUtils {

    /**
     * 获取指定日期的次日的DD部分
     *
     * @param date 日期
     * @return 次日的DD部分
     */
    public static String getNextDay(Date date) {
        return DateUtil.format(DateUtil.offsetDay(date, 1), "dd");
    }

}
