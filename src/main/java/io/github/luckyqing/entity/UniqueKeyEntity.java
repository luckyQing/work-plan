package io.github.luckyqing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

/**
 * 有业务唯一键的实体基类：逻辑删除时 deleted 写入本行 ID
 * <p>
 * 这些表的唯一键包含 deleted 字段（如 uk_username(username, deleted)）。
 * 未删除的行 deleted 都是 0，同一个值只能有一条；删除后 deleted 各不相同，
 * 不再占用唯一值，多条同值的已删除记录之间也不会冲突。
 * 生成的删除 SQL 为 {@code UPDATE ... SET deleted = id WHERE id = ? AND deleted = 0}
 *
 * @author collin.li
 * @date 2026-12-11
 */
@Getter
@Setter
public abstract class UniqueKeyEntity extends AuditEntity {

    private static final long serialVersionUID = 1L;

    /** 未删除时 deleted 的值 */
    public static final String NOT_DELETED_VALUE = "0";

    /** 删除时 deleted 写入的 SQL 表达式：本行 ID */
    public static final String DELETED_VALUE_EXPRESSION = "id";

    /**
     * 逻辑删除标识：0 未删除，已删除时为本行 ID
     */
    @TableField("deleted")
    @TableLogic(value = NOT_DELETED_VALUE, delval = DELETED_VALUE_EXPRESSION)
    private Long deleted;
}
