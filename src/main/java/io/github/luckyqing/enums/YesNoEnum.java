package io.github.luckyqing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 是/否标识，对应 tinyint 类型的开关字段（如 t_user.need_change_pwd）
 *
 * @author collin.li
 * @date 2026-12-12
 */
@Getter
@AllArgsConstructor
public enum YesNoEnum {

    /** 否 */
    NO(0, "否"),
    /** 是 */
    YES(1, "是");

    private final Integer code;
    private final String desc;

    /**
     * 判断给定值是否为当前枚举（null 安全）
     */
    public boolean is(Integer code) {
        return this.code.equals(code);
    }
}
