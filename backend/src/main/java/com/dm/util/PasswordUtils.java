package com.dm.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码工具类：SHA-256 加盐哈希。
 *
 * 说明：课程项目范围内采用固定盐做单向哈希，数据库不存储明文密码。
 * 生产环境应改用 BCrypt 等带随机盐的算法。
 */
public final class PasswordUtils {

    private static final String SALT = "dm#study#2026";

    private PasswordUtils() {
    }

    /**
     * 对明文密码加盐后做 SHA-256，返回小写十六进制字符串。
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("密码不能为空");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((SALT + plainPassword).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 算法不可用", e);
        }
    }

    /**
     * 校验明文密码与库中哈希是否一致。
     */
    public static boolean matches(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        return hash(plainPassword).equals(storedHash);
    }
}
