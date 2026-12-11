package io.github.luckyqing.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类
 */
public class JwtUtil {

    /** 密钥（至少32字节） */
    private static final String SECRET = "work-plan-jwt-secret-key-2025-abc";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    /** 过期时间：24小时 */
    private static final long EXPIRE_MS = 24 * 60 * 60 * 1000L;

    /** 声明：需要先修改密码。带这个声明的 token 只能调用修改密码接口 */
    private static final String CLAIM_MUST_CHANGE_PASSWORD = "mustChangePwd";

    /**
     * 生成 JWT token
     *
     * @param mustChangePassword 是否需要先修改密码（首次登录或密码被重置）
     */
    public static String generateToken(Long userId, String username, String role, boolean mustChangePassword) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .claim(CLAIM_MUST_CHANGE_PASSWORD, mustChangePassword)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_MS))
                .signWith(KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析 token，返回 Claims；无效或过期返回 null
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder().setSigningKey(KEY).build()
                    .parseClaimsJws(token).getBody();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * token 是否带有"需要先修改密码"声明；token 无效时返回 false（由认证环节拒绝）
     */
    public static boolean isPasswordChangeRequired(String token) {
        Claims claims = parseToken(token);
        return claims != null && Boolean.TRUE.equals(claims.get(CLAIM_MUST_CHANGE_PASSWORD, Boolean.class));
    }

    /**
     * 从 token 中获取用户ID
     */
    public static Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims != null ? Long.valueOf(claims.getSubject()) : null;
    }
}
