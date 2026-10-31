package io.github.luckyqing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限类型，对应 t_permission.perm_type 字段
 *
 * @author collin.li
 */
@Getter
@AllArgsConstructor
public enum PermTypeEnum {

    /** 菜单 */
    MENU("menu", "菜单"),
    /** 页面 */
    PAGE("page", "页面"),
    /** 接口 */
    API("api", "接口");

    private final String code;
    private final String desc;

    /**
     * 判断给定类型值是否为当前枚举（null 安全）
     */
    public boolean is(String code) {
        return this.code.equals(code);
    }
}
