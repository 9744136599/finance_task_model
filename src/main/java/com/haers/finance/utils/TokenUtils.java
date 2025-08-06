package com.haers.finance.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * @Description 计算token验证token
 * @Author Zjt
 * @Date 2024/11/25 14:26
 */
public class TokenUtils {
    // 设定用于生成和验证Token的密钥
    private static final String SECRET_KEY = "haers-1985";
    // 设定Token的有效期（单位：秒）
    private static final long TOKEN_EXPIRATION_TIME = 3600;

    //对载荷进行哈希散列运算
    public static String sha1(String data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA1");
        md.update(data.getBytes());
        StringBuffer buf = new StringBuffer();
        byte[] bits = md.digest();
        for (int i = 0; i < bits.length; i++) {
            int a = bits[i];
            if (a < 0) a += 256;
            if (a < 16) buf.append("0");
            buf.append(Integer.toHexString(a));
        }
        return buf.toString();
    }

    /**
     * @param timestamp 时间戳 秒级别的
     * @param payload   载荷体
     * @return
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     */
    public static String generateToken(long timestamp, String payload) throws Throwable {
//        String data = timestamp + "." + sha1(payload);
        String data = timestamp + "." + payload;
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256Hmac.init(secretKeySpec);
        byte[] hash = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        String token = Base64.getEncoder().encodeToString(hash) + "." + data;
        return token;
    }

    /**
     * @param token           token
     * @param expectedPayload 生成token时使用的载荷体
     * @return
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     */
    public static boolean validateToken(String token, String expectedPayload) throws NoSuchAlgorithmException, InvalidKeyException {
        if (token == null || !token.contains(".")) {
            return false;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) { // 验证Token格式：哈希值.时间戳.载荷体
            return false;
        }
        String encodedHash = parts[0];
        String timestampStr = parts[1];
        String actualPayload = parts[2];

        long timestamp = Long.parseLong(timestampStr.split("\\.")[0]); // 提取时间戳（假设时间戳与载荷体之间以'.'分隔，此处处理可能略显冗余，因为已确定格式）

        // 校验Token是否过期
        long currentTime = System.currentTimeMillis() / 1000;
        if (Math.abs(currentTime - timestamp) > TOKEN_EXPIRATION_TIME) {
            return false;
        }

        // 校验载荷体是否匹配
        if (!actualPayload.equals(expectedPayload)) {
            return false;
        }

        // 重新计算哈希值并与Token中的哈希值进行比对
        String data = timestamp + "." + actualPayload;
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256Hmac.init(secretKeySpec);
        byte[] hash = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        String calculatedTokenHash = Base64.getEncoder().encodeToString(hash);

        // 比对生成的哈希值与Token中的哈希值部分
        return encodedHash.equals(calculatedTokenHash);
    }
    public static String getAccessToken(long timestamp, String payload, String key) throws Throwable {
        String token = generateToken(timestamp, payload);
        String accessToken=AESUtil.encrypt(token, key);
        System.out.println(accessToken);
        return accessToken;
    }

    public static boolean validateAccessToken(String token, String key) throws Exception {
        String accessToken = AESUtil.decrypt(token, key);
        String[] parts = accessToken.split("\\.");
        if (parts.length != 3) { // 验证Token格式：哈希值.时间戳.载荷体
            return false;
        }
        String actualPayload = parts[2];
        return validateToken(accessToken,actualPayload);
    }

    public static void main(String[] args) {
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String payload = "userId=12345&role=admin"; // 示例载荷体
            //老版本的
            String token = generateToken(timestamp, payload);
            System.out.println("生成的Token: " + token);

            // 验证Token时，需提供与生成时相同的载荷体
            boolean isValid = validateToken(token, payload);
            System.out.println("Token是否有效? " + isValid);

            // 尝试使用不同的载荷体进行验证（应该返回false）
            boolean isInvalid = validateToken(token, "userId=54321&role=guest");
            System.out.println("使用不同载荷体的Token是否有效? " + isInvalid);


            //新版本的
            String token1 = getAccessToken(timestamp, payload, "CsR9xfakXf/hl3106OCLBQ==");
            System.out.println("生成的Token1: " + token1);
            // 验证Token时，需提供与生成时相同的载荷体
            boolean isValid1 = validateAccessToken(token1, "CsR9xfakXf/hl3106OCLBQ==");
            System.out.println("Token1是否有效? " + isValid1);
            // 尝试使用不同的载荷体进行验证（应该返回false）
            boolean isInvalid1 = validateAccessToken(token1, "CsR9xfakXf/hl3106OCLBQ==");
            System.out.println("使用不同载荷体的Token1是否有效? " + isInvalid1);

        } catch (Throwable e) {
            e.printStackTrace();
        }
    }
}
