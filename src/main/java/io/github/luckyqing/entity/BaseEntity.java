package io.github.luckyqing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

/**
 * 实体基类（没有业务唯一键的表）：逻辑删除时 deleted 写 1
 * 有业务唯一键的表用 {@link UniqueKeyEntity}
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Getter
@Setter
public abstract class BaseEntity extends AuditEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 逻辑删除标识：0 未删除，1 已删除
     */
    @TableField("deleted")
    @TableLogic
    private Integer deleted;
}
