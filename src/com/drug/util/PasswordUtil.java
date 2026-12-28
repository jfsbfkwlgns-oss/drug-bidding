package com.drug.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * 密码工具类。
 *
 * 存储方案：password = SHA-256(salt + 明文密码)，salt 为 16 字节随机数的十六进制串。
 * 为什么不用 MD5：MD5 已被证明存在碰撞攻击，且不加盐时彩虹表可秒破。
 * 每个用户独立随机盐，使得两个用户用同一密码时，库里的哈希值也不同。
 */
public class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    /** 生成 32 位十六进制随机盐（16 字节）。 */
    public static String randomSalt() {
        byte[] b = new byte[16];
        RANDOM.nextBytes(b);
        return toHex(b);
    }

    /** 计算 SHA-256(salt + password) 的十六进制串，长度 64。 */
    public static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (Exception e) {
            // SHA-256 是 JDK 必备算法，正常不会失败；包装成运行时异常便于上层统一处理
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /** 校验明文密码是否与库中哈希值匹配。 */
    public static boolean verify(String salt, String rawPassword, String storedHash) {
        if (salt == null || rawPassword == null || storedHash == null) {
            return false;
        }
        return hash(salt, rawPassword).equalsIgnoreCase(storedHash);
    }

    /** 字节数组转十六进制小写串。 */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // & 0xff 的作用：byte 是有符号的，负数直接格式化会得到 ffffff 前缀
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /** 命令行自测入口：生成一个 salt 与其对应哈希，可直接粘到 SQL 里造测试账号。 */
    public static void main(String[] args) {
        String salt = randomSalt();
        System.out.println("salt     = " + salt);
        System.out.println("hash(123456) = " + hash(salt, "123456"));
    }
}
