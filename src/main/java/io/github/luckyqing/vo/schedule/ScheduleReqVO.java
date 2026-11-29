package io.github.luckyqing.vo.schedule;
import io.github.luckyqing.common.PageReqVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * 周排期分页查询请求参数（按人员分页，每页默认 20 人）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScheduleReqVO extends PageReqVO {
    /** 周排期默认每页人数 */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /** 周开始日期 yyyy-MM-dd */
    private String startDate;
    /** 周结束日期 yyyy-MM-dd */
    private String endDate;
    /** 部门（字典值，可选） */
    private String dept;
    /** 项目ID（可选） */
    private Long projectId;
    /** 是否只看自己 */
    private boolean onlySelf;
    /** 搜索关键词（可选） */
    private String keyword;

    public ScheduleReqVO() {
        // 未传 pageSize 时按周排期的默认值查询
        setPageSize(DEFAULT_PAGE_SIZE);
    }
}
