package io.github.luckyqing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.entity.DemandEntity;
import io.github.luckyqing.entity.ProjectEntity;
import io.github.luckyqing.entity.UserEntity;
import io.github.luckyqing.entity.TaskEntity;
import io.github.luckyqing.entity.dataobject.TaskDO;
import io.github.luckyqing.resposity.DemandResposity;
import io.github.luckyqing.resposity.ProjectResposity;
import io.github.luckyqing.resposity.TaskResposity;
import io.github.luckyqing.resposity.UserResposity;
import io.github.luckyqing.vo.schedule.SchedulePersonRespVO;
import io.github.luckyqing.vo.schedule.ScheduleReqVO;
import io.github.luckyqing.vo.schedule.ScheduleSubTaskRespVO;
import io.github.luckyqing.vo.schedule.ScheduleTaskRespVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 排期服务
 * 组装周视图所需的人员-任务数据结构
 */
@Service
public class ScheduleService {

    @Autowired
    private UserResposity userService;

    @Autowired
    private TaskResposity taskService;

    @Autowired
    private DemandResposity demandService;

    @Autowired
    private ProjectResposity projectService;

    /**
     * 分页获取周排期视图数据（按人员分页）
     * 人员在数据库中分页（部门、只看自己、关键词在 SQL 中筛选），任务只查询当前页人员的；
     * 需求下的任务作为子任务展示，独立任务单独展示
     *
     * @param reqVO      查询参数（日期范围、部门、项目、关键词、分页等）
     * @param selfUserId 当前登录用户ID（用于"只看自己"筛选）
     * @return 当前页人员排期及总人数
     */
    public PageResult<SchedulePersonRespVO> pageWeekSchedule(ScheduleReqVO reqVO, Long selfUserId) {
        String keyword = reqVO.getKeyword() == null ? null : reqVO.getKeyword().trim();
        if (keyword != null && keyword.isEmpty()) {
            keyword = null;
        }
        // "只看自己"优先于部门筛选
        Long onlyUserId = reqVO.isOnlySelf() ? selfUserId : null;

        // 1. 分页查询当前页人员（有关键词时只保留有匹配任务的人员）
        IPage<UserEntity> page = userService.pageSchedulePersons(reqVO.getPageNum(), reqVO.getPageSize(),
                onlyUserId, reqVO.getDept(), keyword, reqVO.getProjectId(),
                reqVO.getStartDate(), reqVO.getEndDate());
        List<UserEntity> users = page.getRecords();
        if (users.isEmpty()) {
            return PageResult.of(page, Collections.emptyList());
        }

        // 2. 只查询当前页人员在日期范围内的任务
        List<Long> userIds = users.stream().map(UserEntity::getId).collect(Collectors.toList());
        List<TaskDO> pageTasks = taskService.getByAssigneesAndDateRange(userIds, reqVO.getStartDate(), reqVO.getEndDate());

        // 3. 如果有项目筛选，获取该项目下的需求ID集合
        Set<Long> demandIdsInProject = resolveDemandIdsByProject(reqVO.getProjectId());

        // 4. 按人员组装排期数据
        List<SchedulePersonRespVO> result = new ArrayList<>();
        for (UserEntity user : users) {
            List<TaskDO> userTasks = filterUserTasks(pageTasks, user, demandIdsInProject, keyword);
            result.add(buildPersonRespVO(user, userTasks, reqVO));
        }
        return PageResult.of(page, result);
    }

    /**
     * 根据项目ID获取该项目下的需求ID集合
     *
     * @return 需求ID集合，无项目筛选时返回 null
     */
    private Set<Long> resolveDemandIdsByProject(Long projectId) {
        if (projectId == null) {
            return null;
        }
        List<DemandEntity> demands = demandService.list(
                new LambdaQueryWrapper<DemandEntity>().eq(DemandEntity::getProjectId, projectId));
        return demands.stream().map(DemandEntity::getId).collect(Collectors.toSet());
    }

    /**
     * 筛选某个用户在当前条件下的任务
     */
    private List<TaskDO> filterUserTasks(List<TaskDO> allTasks, UserEntity user,
                                       Set<Long> demandIdsInProject, String keyword) {
        return allTasks.stream()
                .filter(t -> t.getAssigneeId().equals(user.getId()))
                .filter(t -> {
                    if (demandIdsInProject != null && t.getDemandId() != null) {
                        return demandIdsInProject.contains(t.getDemandId());
                    }
                    return demandIdsInProject == null;
                })
                .filter(t -> {
                    if (keyword != null && !keyword.isEmpty()) {
                        // 不区分大小写，与人员分页 SQL 的 LIKE（MySQL 默认排序规则）保持一致
                        String kw = keyword.toLowerCase();
                        return containsIgnoreCase(t.getTaskName(), kw) || containsIgnoreCase(user.getRealName(), kw);
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    private static boolean containsIgnoreCase(String text, String lowerKeyword) {
        return text != null && text.toLowerCase().contains(lowerKeyword);
    }

    /**
     * 组装单个人员的排期RespVO
     * 将任务按需求分组：有需求的任务归入需求主任务下作为子任务，无需求的作为独立任务
     */
    private SchedulePersonRespVO buildPersonRespVO(UserEntity user, List<TaskDO> userTasks, ScheduleReqVO reqVO) {
        // 按需求ID分组
        Map<Long, List<TaskDO>> tasksByDemand = new LinkedHashMap<>();
        List<TaskDO> independentTasks = new ArrayList<>();
        for (TaskDO t : userTasks) {
            if (t.getDemandId() != null) {
                tasksByDemand.computeIfAbsent(t.getDemandId(), k -> new ArrayList<>()).add(t);
            } else {
                independentTasks.add(t);
            }
        }

        List<ScheduleTaskRespVO> taskVOList = new ArrayList<>();

        // 需求级别的主任务（含子任务）
        for (Map.Entry<Long, List<TaskDO>> entry : tasksByDemand.entrySet()) {
            DemandEntity demand = demandService.getById(entry.getKey());
            if (demand == null) {
                continue;
            }
            taskVOList.add(buildDemandTaskRespVO(demand, entry.getValue(), reqVO));
        }

        // 独立任务（无关联需求）
        for (TaskDO t : independentTasks) {
            taskVOList.add(buildIndependentTaskRespVO(t));
        }

        SchedulePersonRespVO personVO = new SchedulePersonRespVO();
        personVO.setUserId(user.getId());
        personVO.setName(user.getRealName());
        personVO.setTasks(taskVOList);
        return personVO;
    }

    /**
     * 构建需求级别的主任务RespVO
     * 日期范围取子任务的最小开始日期和最大结束日期，工时取子任务之和
     */
    private ScheduleTaskRespVO buildDemandTaskRespVO(DemandEntity demand, List<TaskDO> subTasks, ScheduleReqVO reqVO) {
        String minStart = subTasks.stream().map(t -> t.getStartDate().toString())
                .min(String::compareTo).orElse(reqVO.getStartDate());
        String maxEnd = subTasks.stream().map(t -> t.getEndDate().toString())
                .max(String::compareTo).orElse(reqVO.getEndDate());
        BigDecimal totalH = subTasks.stream().map(TaskEntity::getTotalHours).reduce(BigDecimal.ZERO, BigDecimal::add);

        ScheduleTaskRespVO taskVO = new ScheduleTaskRespVO();
        taskVO.setDemandId(demand.getId());
        taskVO.setTaskName(demand.getDemandName());
        taskVO.setTaskType(demand.getDemandType());
        // 设置项目名称
        if (demand.getProjectId() != null) {
            ProjectEntity project = projectService.getById(demand.getProjectId());
            if (project != null) {
                taskVO.setProjectName(project.getProjectName());
            }
        }
        taskVO.setStartDate(minStart);
        taskVO.setEndDate(maxEnd);
        taskVO.setTotalHours(totalH);

        List<ScheduleSubTaskRespVO> subList = new ArrayList<>();
        for (TaskDO st : subTasks) {
            ScheduleSubTaskRespVO subVO = new ScheduleSubTaskRespVO();
            subVO.setTaskId(st.getId());
            subVO.setName(st.getTaskName());
            subVO.setType(st.getTaskType());
            subVO.setStartDate(st.getStartDate().toString());
            subVO.setEndDate(st.getEndDate().toString());
            subVO.setTotalHours(st.getTotalHours());
            subList.add(subVO);
        }
        taskVO.setSubTasks(subList);
        return taskVO;
    }

    /**
     * 构建独立任务RespVO（无关联需求的任务）
     */
    private ScheduleTaskRespVO buildIndependentTaskRespVO(TaskDO task) {
        ScheduleTaskRespVO taskVO = new ScheduleTaskRespVO();
        taskVO.setTaskId(task.getId());
        taskVO.setTaskName(task.getTaskName());
        taskVO.setTaskType(task.getTaskType());
        taskVO.setStartDate(task.getStartDate().toString());
        taskVO.setEndDate(task.getEndDate().toString());
        taskVO.setTotalHours(task.getTotalHours());
        taskVO.setSubTasks(Collections.emptyList());
        return taskVO;
    }
}
