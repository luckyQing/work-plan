package io.github.luckyqing.common;

/**
 * 字典类别，对应 t_dict.config_type
 * 与字典配置页（config-manage.html）的类别下拉框保持一致
 *
 * @author collin.li
 * @date 2026-12-11
 */
public final class DictTypeConstants {

    private DictTypeConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** 部门，被 t_user.dept 引用 */
    public static final String DEPT = "dept";

    /** 任务类型，被 t_task.task_type 引用 */
    public static final String TASK_TYPE = "task_type";

    /** 需求类型，被 t_demand.demand_type 引用 */
    public static final String DEMAND_TYPE = "demand_type";

    /** 优先级，被 t_demand.priority 引用 */
    public static final String PRIORITY = "priority";

    /** 需求状态，被 t_demand.status 引用 */
    public static final String DEMAND_STATUS = "demand_status";

    /** 角色，被 t_user.role 引用 */
    public static final String ROLE = "role";
}
