package io.github.luckyqing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态，对应 t_task.status 字段
 *
 * @author collin.li
 */
@Getter
@AllArgsConstructor
public enum TaskStatusEnum {

    /** 待开始 */
    TODO(0, "待开始"),
    /** 进行中 */
    DOING(1, "进行中"),
    /** 已完成 */
    DONE(2, "已完成");

    private final Integer code;
    private final String desc;

    /**
     * 判断给定状态值是否为当前枚举（null 安全）
     */
    public boolean is(Integer code) {
        return this.code.equals(code);
    }
}
