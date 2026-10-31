package io.github.luckyqing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 启用/禁用状态，对应 t_user、t_role、t_permission、t_dict 的 status 字段
 *
 * @author collin.li
 */
@Getter
@AllArgsConstructor
public enum EnableStatusEnum {

    /** 禁用 */
    DISABLED(0, "禁用"),
    /** 启用 */
    ENABLED(1, "启用");

    private final Integer code;
    private final String desc;

    /**
     * 判断给定状态值是否为当前枚举（null 安全）
     */
    public boolean is(Integer code) {
        return this.code.equals(code);
    }
}
