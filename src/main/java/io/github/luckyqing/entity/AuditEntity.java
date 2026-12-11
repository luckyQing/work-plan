package io.github.luckyqing.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体公共字段：主键、创建人、修改人、创建时间、修改时间
 * 逻辑删除字段按删除方式不同放在子类：{@link BaseEntity}、{@link UniqueKeyEntity}
 * <p>
 * 实体类沿用 @Getter/@Setter，不用 @Data：@Data 生成的 equals/hashCode 只比较本类字段，
 * 子类继承后所有对象会按父类字段判等
 *
 * @author collin.li
 * @date 2026-12-11
 */
@Getter
@Setter
public abstract class AuditEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 创建人ID
     */
    @TableField(value = "create_id", fill = FieldFill.INSERT)
    private Long createId;

    /**
     * 修改人ID
     */
    @TableField(value = "update_id", fill = FieldFill.INSERT_UPDATE)
    private Long updateId;

    /**
     * 创建时间（同时是 t_work_log 的分片键，插入时必须有值）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
