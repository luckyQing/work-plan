package io.github.luckyqing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应状态码，对应 {@link io.github.luckyqing.common.R#getCode()}
 *
 * @author collin.li
 */
@Getter
@AllArgsConstructor
public enum ResultCodeEnum {

    /** 成功 */
    SUCCESS(200, "success"),
    /** 未登录或登录已过期 */
    UNAUTHORIZED(401, "未登录"),
    /** 无权限 */
    FORBIDDEN(403, "无权限访问"),
    /** 首次登录或密码被重置，需要先修改密码 */
    PASSWORD_CHANGE_REQUIRED(428, "请先修改密码"),
    /** 失败 */
    FAIL(500, "失败");

    private final int code;
    private final String msg;
}
