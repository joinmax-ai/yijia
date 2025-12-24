package com.yijia.shopping.common.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具
 * 使用BCrypt进行密码加密和验
 */
public class PasswordUtils {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /**
     * 加密密码
     * 
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    /**
     * 验证密码
     * 
     * @param rawPassword     明文密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return ENCODER.matches(rawPassword, encodedPassword);
    }

    /**
     * 判断密码是否款要重新加
     * 
     * @param encodedPassword 加密后的密码
     * @return 是否款要重新加
     */
    public static boolean upgradeEncoding(String encodedPassword) {
        return ENCODER.upgradeEncoding(encodedPassword);
    }
}
