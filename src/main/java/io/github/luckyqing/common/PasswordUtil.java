package io.github.luckyqing.common;

import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.crypto.digest.DigestUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

/**
 * 密码加密与校验
 * 新密码统一用 BCrypt（自带随机盐）保存；
 * 兼容历史数据中不加盐的 MD5（32 位十六进制），校验通过后由调用方改存为 BCrypt。
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /** 历史 MD5 密码格式 */
    private static final Pattern LEGACY_MD5 = Pattern.compile("^[0-9a-fA-F]{32}$");

    /** Hutool BCrypt 生成和校验的格式（$2a$） */
    private static final String BCRYPT_PREFIX = "$2a$";

    /** 加密明文密码 */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /** 校验明文密码与已保存的密码是否匹配，支持 BCrypt 和历史 MD5 */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith(BCRYPT_PREFIX)) {
            try {
                return BCrypt.checkpw(rawPassword, storedPassword);
            } catch (IllegalArgumentException e) {
                // 库中数据格式损坏时按不匹配处理
                return false;
            }
        }
        if (isLegacy(storedPassword)) {
            byte[] expected = storedPassword.toLowerCase().getBytes(StandardCharsets.UTF_8);
            byte[] actual = DigestUtil.md5Hex(rawPassword).getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(expected, actual);
        }
        return false;
    }

    /** 已保存的密码是否为历史 MD5 格式，需要改存为 BCrypt */
    public static boolean isLegacy(String storedPassword) {
        return storedPassword != null && LEGACY_MD5.matcher(storedPassword).matches();
    }
}
