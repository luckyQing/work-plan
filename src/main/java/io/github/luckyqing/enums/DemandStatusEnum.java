package io.github.luckyqing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 需求状态，对应 t_demand.status 字段（与字典 demand_status 的 config_value 保持一致）
 *
 * @author collin.li
 */
@Getter
@AllArgsConstructor
public enum DemandStatusEnum {

    /** 待开始 */
    TODO(10, "待开始"),
    /** 进行中 */
    DOING(20, "进行中"),
    /** 已完成 */
    DONE(30, "已完成");

    private final Integer code;
    private final String desc;

    /**
     * 判断给定状态值是否为当前枚举（null 安全）
     */
    public boolean is(Integer code) {
        return this.code.equals(code);
    }
}
