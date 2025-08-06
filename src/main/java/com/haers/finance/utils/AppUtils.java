package com.haers.finance.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;


/**
 * @Description 随机生成appID和appSecret
 * @Author Zjt
 * @Date 2024/11/25 10:32
 */
public class AppUtils {
    //生成 app_secret 密钥
    private final static String SERVER_NAME = "haers_1985";
    private final static String PREFIX = "haers";

    /**
     * 生成APPID
     * 参考微信开放平台规则
     * 规则：获取当前时间戳转为16进制并拼接公司简称
     */
    public static String getAppId() {
        StringBuffer stringBuffer = new StringBuffer(PREFIX);
        long timestamp = System.nanoTime();
        String hexTimestamp = Long.toHexString(timestamp);
        return stringBuffer.append(hexTimestamp).toString();
    }

    /**
     * 通过appId和内置关键词生成APP Secret
     */
    public static String getAppSecret(String appId) {
        try {
            String[] array = new String[]{appId, SERVER_NAME};
            StringBuffer sb = new StringBuffer();
            // 字符串排序
            Arrays.sort(array);
            for (int i = 0; i < array.length; i++) {
                sb.append(array[i]);
            }
            String str = sb.toString();
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(str.getBytes());
            byte[] digest = md.digest();

            StringBuffer hexstr = new StringBuffer();
            String shaHex = "";
            for (int i = 0; i < digest.length; i++) {
                shaHex = Integer.toHexString(digest[i] & 0xFF);
                if (shaHex.length() < 2) {
                    hexstr.append(0);
                }
                hexstr.append(shaHex);
            }
            return hexstr.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            throw new RuntimeException();
        }
    }

    public static void main(String[] args) {
        String appId = getAppId();
        String appSecret = getAppSecret(appId);
        System.out.println("appId: " + appId);
        System.out.println("appSecret: " + appSecret);
    }
}
