package io.github.luckyqing.common;

import cn.hutool.crypto.digest.BCrypt;

import java.security.SecureRandom;

/**
 * 密码加密、校验，以及生成临时密码
 * 密码统一用 BCrypt（自带随机盐）保存
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /** Hutool BCrypt 生成和校验的格式（$2a$） */
    private static final String BCRYPT_PREFIX = "$2a$";

    /** 临时密码长度 */
    private static final int TEMP_PASSWORD_LENGTH = 10;

    /** 临时密码用的字母，去掉了容易看错的 I、O、l、o */
    private static final String TEMP_LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";

    /** 临时密码用的数字，去掉了容易看错的 0、1 */
    private static final String TEMP_DIGITS = "23456789";

    private static final String TEMP_CHARS = TEMP_LETTERS + TEMP_DIGITS;

    private static final SecureRandom RANDOM = new SecureRandom();

    /** 加密明文密码 */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /** 校验明文密码与已保存的 BCrypt 密码是否匹配；保存的值不是 BCrypt 格式时按不匹配处理 */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null || !storedPassword.startsWith(BCRYPT_PREFIX)) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, storedPassword);
        } catch (IllegalArgumentException e) {
            // 库中数据格式损坏时按不匹配处理
            return false;
        }
    }

    /** 生成临时密码（管理员重置密码用）：随机字母和数字，至少各含一个 */
    public static String generateTemporary() {
        char[] chars = new char[TEMP_PASSWORD_LENGTH];
        chars[0] = randomChar(TEMP_LETTERS);
        chars[1] = randomChar(TEMP_DIGITS);
        for (int i = 2; i < chars.length; i++) {
            chars[i] = randomChar(TEMP_CHARS);
        }
        // 打乱顺序，避免前两位固定是字母、数字
        for (int i = chars.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = chars[i];
            chars[i] = chars[j];
            chars[j] = tmp;
        }
        return new String(chars);
    }

    private static char randomChar(String source) {
        return source.charAt(RANDOM.nextInt(source.length()));
    }
}
