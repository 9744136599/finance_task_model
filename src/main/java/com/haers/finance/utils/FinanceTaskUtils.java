package com.haers.finance.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.entity.*;
import com.haers.finance.entity.view.CorporationView;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.service.BaseService;
import com.haers.finance.utils.json.EntityJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Description 财务模块化定时系统中常用的通用方法集合类
 * @Author Zjt
 * @Date 2024/12/17 11:02
 */
@Slf4j
public class FinanceTaskUtils {

    /**
     * 从用户集合中获取指定用户姓名
     *
     * @param financeUsers 用户集合数据体
     * @param code         用户工号
     * @param path         调用来源
     * @return
     */
    public static String getUserName(List<FinanceUser> financeUsers, String code, String path) {
        log.info("{}方法使用了通用Utils中的getUserName方法,Code={}", path, code);
        List<String> list = financeUsers.stream()
                .filter(i -> i.getWorkCode().equals(code))
                .map(FinanceUser::getWorkName)
                .collect(Collectors.toList());
        if (1 != list.size()) {
            log.error("{}方法使用了通用Utils中的getUserName方法,获取的结果与预期不符。集合长度{}", path, list.size());
            throw new ParamIsNullException(ReturnCode.PARAM_ERROR.getCode(), ReturnCode.PARAM_ERROR.getValue());
        }
        return list.get(0);
    }

    /**
     * 获取cron表达式
     *
     * @param frequencyType 类型 0每月，1每季，2每日
     * @param time
     * @return
     */
    public static String getCron(Integer frequencyType, String time) {
        String cron = null;
        if (2 != frequencyType) {
            time = extractTime(time);
        }
        String[] timeDivision = time.split(":");
        switch (frequencyType) {
            case 0:
                log.info("创建模块化定时任务---创建定时任务----频率：月。");
                cron = "0 " + timeDivision[1] + " " + timeDivision[0] + " * * ? ";
                break;
            case 1:
                log.info("创建模块化定时任务---创建定时任务----频率：季。");
                cron = "0 " + timeDivision[1] + " " + timeDivision[0] + " * * ? ";
                break;
            case 2:
                log.info("创建模块化定时任务---创建定时任务----频率：日。");
                cron = "0 " + timeDivision[1] + " " + timeDivision[0] + " * * ? ";
                break;
            default:
                throw new ParamIsNullException(ReturnCode.PARAM_FREQUENCY.getCode(), ReturnCode.PARAM_FREQUENCY.getValue());
        }
        return cron;
    }

    public static String getCronTimeNode(Integer frequencyType, String time) throws Throwable {
        String cron = null;
        SimpleDateFormat formatter = new SimpleDateFormat("dd日HH:mm", Locale.CHINA);
        switch (frequencyType) {
            case 0:
                log.info("创建模块化定时任务---创建定时任务----频率：月。");
                Date date = formatter.parse(time);
                int hour = date.getHours(); // 获取小时
                int minute = date.getMinutes(); // 获取分钟
                int day = date.getDate(); // 获取日
                cron = "0 " + minute + " " + hour + " " + day + " * ? ";
                break;
            case 1:
                log.info("创建模块化定时任务---创建定时任务----频率：季。");
                Date dateOne = formatter.parse(time);
                int hourOne = dateOne.getHours(); // 获取小时
                int minuteOne = dateOne.getMinutes(); // 获取分钟
                int dayOne = dateOne.getDate(); // 获取日
                cron = "0 " + minuteOne + " " + hourOne + " " + dayOne + " 1,4,7,10 ? ";
                break;
            case 2:
                log.info("创建模块化定时任务---创建定时任务----频率：日。");
                String[] timeDivision = time.split(":");

                cron = "0 " + timeDivision[1] + " " + timeDivision[0] + " * * ? ";
                break;
            default:
                throw new ParamIsNullException(ReturnCode.PARAM_FREQUENCY.getCode(), ReturnCode.PARAM_FREQUENCY.getValue());
        }
        return cron;
    }

    /**
     * 获取企业微信AccessToken
     *
     * @param corpID 企业ID
     * @param secret
     * @return
     */
    public static String getAccessToken(String corpID, String secret) {
        String token = null;
        String body = HttpUtil.get("https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=" + corpID + "&corpsecret=" + secret);
        System.out.println(body);
        Map<String, Object> map = EntityJsonUtil.entityJson(body, Map.class);
        if (0 == Integer.parseInt(String.valueOf(map.get("errcode")))) {
            token = String.valueOf(map.get("access_token"));
        }
        return token;
    }


    /**
     * @param accessToken 调用令牌
     * @param body        报文体
     * @param requestId   RequestId
     */
    public static void getPushNotice(String accessToken, String body, Long requestId) {
        log.info("发送企业微信通知，报文{},RequestId:{}", body, requestId);
        String message = HttpUtil.post("https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token=" + accessToken, body);
        log.info("发送企业微信通知，企业微信服务器返回报文{},RequestId:{}", message, requestId);
    }

    /**
     * 根据日期时间创建定时器
     *
     * @param date
     * @param msg
     * @return
     */
    public static String getMmDdCron(Date date, String msg) {
        String time = DateUtil.format(date, "yyyy,MM,dd,hh,mm,ss");
        String[] times = time.split(",");
        String cron = times[5] + " " + times[4] + " " + times[3] + " " + times[2] + " " + times[1] + " ? ";
        log.info("{},生成的表达式:{}", msg, cron);
        return cron;
    }

    /**
     * 去除汉字只保留时分
     *
     * @param input
     * @return
     */
    public static String extractTime(String input) {
        // 定义正则表达式，匹配时分部分
        String regex = "\\d{2}:\\d{2}";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group();
        } else {
            return "未找到时间";
        }
    }

    /**
     * 去除日 并对日加1
     * 举例 1日 19:36 、13日 13:23
     * 输出：01 19:36   13 13:23
     *
     * @param dateString
     * @return
     */
    public static String formatDateString(String dateString) {
        // 使用正则表达式匹配日期部分（假设日期部分总是以“日”结尾，且前面是数字）
        Pattern pattern = Pattern.compile("(\\d+)日");
        Matcher matcher = pattern.matcher(dateString);

        if (matcher.find()) {
            // 获取匹配到的数字部分
            String dayPart = matcher.group(1);
            // 使用String.format来格式化数字为两位数
            String formattedDayPart = String.format("%02d", Integer.parseInt(dayPart));
            // 替换原字符串中的日期部分为格式化后的日期部分（去掉“日”字）
            return dateString.replaceFirst(pattern.pattern(), formattedDayPart);
        } else {
            // 如果没有匹配到日期部分，则返回原字符串（或者你可以抛出异常）
            return dateString;
        }
    }


    /**
     * hr视图获取员工数据转换为财务系统数据结构
     *
     * @param corporationViews HR视图数据体
     * @return 财务系统数据体
     */
    public static List<FinanceCompany> getConvertCorporation(List<CorporationView> corporationViews) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentTimeStr = sdf.format(new Date());
        return corporationViews.stream().map(i -> new FinanceCompany(i.getCompanyCode(), i.getCompanyName(), '0', currentTimeStr)).collect(Collectors.toList());
    }


    /**
     * 授权登录根据code换取用户身份
     *
     * @param accessToken 调用令牌
     * @param body        报文体
     */
    public static String getCodeUser(String accessToken, String body) {
        log.info("授权登录根据code换取用户身份，报文{}", body);
        String url = "https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo?access_token=" + accessToken + "&code=" + body;
        String message = HttpUtil.get(url);
        log.info("授权登录根据code换取用户身份，企业微信服务器返回报文{}", message);
        return message;
    }

    /**
     * list转Map方便获取
     */
    public static Map<String, FinanceModelFile> getEntityMapFinanceModelFile(List<FinanceModelFile> financeModelFiles) {
        return financeModelFiles.stream()
                .collect(Collectors.toMap(
                        f -> String.valueOf(f.getFinanceId()),
                        f -> f,
                        (existing, replacement) -> existing,
                        HashMap::new
                ));
    }


    public static void main(String[] args) {
        //System.out.println(getAccessToken("ww1dbaba6b36cf85be", "q123WjMrisATmB36tZu_J5J76OscilPGRToeqMsAjPU"));
        String time = DateUtil.format(new Date(), "yyyy,mm,dd,hh,mm,ss");
        System.out.println(time);
        String[] timeNa = time.split(",");
        System.out.println(timeNa.toString());
    }


}
