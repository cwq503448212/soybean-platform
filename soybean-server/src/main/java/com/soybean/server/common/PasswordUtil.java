package com.soybean.server.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 密码工具：SHA-256 + 随机盐，存储格式为 "salt$hash"
 *
 * <p>不引入 spring-security-crypto，避免增加额外依赖</p>
 */
public final class PasswordUtil {

    private static final String SEPARATOR = "$";

    private static final int SALT_LENGTH = 8;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        byte[] saltBytes = new byte[SALT_LENGTH];
        RANDOM.nextBytes(saltBytes);
        String salt = toHex(saltBytes);

        return salt + SEPARATOR + sha256(salt + rawPassword);
    }

    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }

        int index = encodedPassword.indexOf(SEPARATOR);
        if (index <= 0) {
            return false;
        }

        String salt = encodedPassword.substring(0, index);
        String expected = encodedPassword.substring(index + 1);
        String actual = sha256(salt + rawPassword);

        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(String content) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(content.getBytes(StandardCharsets.UTF_8));

            return toHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(Character.forDigit((b >> 4) & 0xF, 16));
            builder.append(Character.forDigit(b & 0xF, 16));
        }

        return builder.toString();
    }
}
