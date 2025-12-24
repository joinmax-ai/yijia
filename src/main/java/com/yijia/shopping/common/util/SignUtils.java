package com.yijia.shopping.common.util;

import cn.hutool.crypto.digest.DigestUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 签名工具
 * 规则: MD5(param1Value + param2Value + ... + timestamp + secret).toUpperCase()
 */
@Slf4j
public class SignUtils {

    /**
     * 生成签名
     * 
     * @param params    参数Map（按key升序排列后拼接value
     * @param timestamp 时间戳（毫秒
     * @param secret    密钥
     * @return 签名字符串（大写
     */
    public static String generateSign(Map<String, String> params, String timestamp, String secret) {
        // 1. 按key ASCII码升序排
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);

        // 2. 拼接value（空值不参与
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            String value = params.get(key);
            if (value != null && !value.isEmpty()) {
                sb.append(value);
            }
        }

        // 3. 追加时间戳和密钥
        sb.append(timestamp).append(secret);

        // 4. MD5加密并转大写
        String sign = DigestUtil.md5Hex(sb.toString()).toUpperCase();

        log.debug("签名原文: {}, 签名结果: {}", sb, sign);
        return sign;
    }

    /**
     * 验证签名
     */
    public static boolean verifySign(Map<String, String> params, String sign, String timestamp, String secret) {
        String expectedSign = generateSign(params, timestamp, secret);
        boolean result = expectedSign.equals(sign);
        if (!result) {
            log.warn("签名验证失败，期 {}, 实际: {}", expectedSign, sign);
        }
        return result;
    }

    /**
     * 生成时间戳（毫秒
     */
    public static String generateTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * 验证时间戳是否在有效范围内（5分钟
     */
    public static boolean isTimestampValid(String timestamp) {
        try {
            long ts = Long.parseLong(timestamp);
            long now = System.currentTimeMillis();
            long diff = Math.abs(now - ts);
            return diff <= 5 * 60 * 1000; // 5分钟
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
