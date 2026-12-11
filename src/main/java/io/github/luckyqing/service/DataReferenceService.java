package io.github.luckyqing.service;

import io.github.luckyqing.common.DictTypeConstants;
import io.github.luckyqing.entity.DemandEntity;
import io.github.luckyqing.entity.DictEntity;
import io.github.luckyqing.entity.ProjectEntity;
import io.github.luckyqing.entity.UserEntity;
import io.github.luckyqing.resposity.DemandResposity;
import io.github.luckyqing.resposity.DictResposity;
import io.github.luckyqing.resposity.ProjectResposity;
import io.github.luckyqing.resposity.TaskResposity;
import io.github.luckyqing.resposity.UserResposity;
import io.github.luckyqing.vo.config.ConfigSaveReqVO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.ToLongFunction;

/**
 * 被引用数据的删除与修改
 * 删除需求、项目、人员、字典值之前检查是否还被其他数据引用，有引用时禁止删除；
 * 字典值被引用时也禁止修改它的类别和配置值，否则引用它的数据会显示成原始编码。
 * 不允许时抛出 {@link IllegalArgumentException}，由全局异常处理把提示返回给前端
 *
 * @author collin.li
 * @date 2026-12-11
 */
@Data
@Slf4j
@Service
@RequiredArgsConstructor
public class DataReferenceService {

    private final UserResposity userResposity;
    private final ProjectResposity projectResposity;
    private final DemandResposity demandResposity;
    private final TaskResposity taskResposity;
    private final DictResposity dictResposity;

    /** 删除需求：下面还有任务时不能删除 */
    public void deleteDemand(Long demandId) {
        DemandEntity demand = requireExists(demandResposity.getById(demandId), "需求");
        long taskCount = taskResposity.countByDemandId(demandId);
        if (taskCount > 0) {
            throw new IllegalArgumentException("需求「" + demand.getDemandName() + "」下还有 " + taskCount
                    + " 个任务，不能删除。请先删除这些任务，或把它们改为其他需求");
        }
        demandResposity.removeById(demandId);
        log.info("删除需求 id={} name={}", demandId, demand.getDemandName());
    }

    /** 删除项目：下面还有需求时不能删除 */
    public void deleteProject(Long projectId) {
        ProjectEntity project = requireExists(projectResposity.getById(projectId), "项目");
        long demandCount = demandResposity.countByProjectId(projectId);
        if (demandCount > 0) {
            throw new IllegalArgumentException("项目「" + project.getProjectName() + "」下还有 " + demandCount
                    + " 个需求，不能删除。请先删除这些需求，或把它们改为其他项目");
        }
        projectResposity.removeById(projectId);
        log.info("删除项目 id={} name={}", projectId, project.getProjectName());
    }

    /**
     * 删除人员：是任务负责人，或是需求的提出人、产品、测试、研发人员时不能删除，提示改为停用
     * 不单独检查工时记录：工时表按天分表，按人查询要扫描所有分表；工时都挂在任务上，检查任务已覆盖大部分情况
     */
    public void deleteUser(Long userId) {
        UserEntity user = requireExists(userResposity.getById(userId), "人员");
        long taskCount = taskResposity.countByAssigneeId(userId);
        if (taskCount > 0) {
            throw new IllegalArgumentException("「" + user.getRealName() + "」还是 " + taskCount
                    + " 个任务的负责人，不能删除。如果此人已离开，请改为停用");
        }
        long demandCount = demandResposity.countByUserInvolved(userId);
        if (demandCount > 0) {
            throw new IllegalArgumentException("「" + user.getRealName() + "」还参与了 " + demandCount
                    + " 个需求（提出人或产品、测试、研发人员），不能删除。如果此人已离开，请改为停用");
        }
        userResposity.removeById(userId);
        log.info("删除人员 id={} username={}", userId, user.getUsername());
    }

    /** 删除字典值：还有数据在使用时不能删除 */
    public void deleteDict(Long dictId) {
        DictEntity dict = requireExists(dictResposity.getById(dictId), "配置项");
        long refCount = countDictReferences(dict.getConfigType(), dict.getConfigValue());
        if (refCount > 0) {
            throw new IllegalArgumentException("「" + dict.getConfigLabel() + "」正被 " + refCount
                    + " 条数据使用，不能删除");
        }
        dictResposity.removeById(dictId);
        log.info("删除字典 id={} type={} value={}", dictId, dict.getConfigType(), dict.getConfigValue());
    }

    /** 修改字典值：还有数据在使用时，只能改显示名称、排序和状态，不能改类别和配置值 */
    public void updateDict(ConfigSaveReqVO reqVO) {
        if (reqVO.getId() == null) {
            throw new IllegalArgumentException("配置项ID不能为空");
        }
        DictEntity old = requireExists(dictResposity.getById(reqVO.getId()), "配置项");
        boolean keyChanged = !Objects.equals(old.getConfigType(), reqVO.getConfigType().trim())
                || !Objects.equals(old.getConfigValue(), reqVO.getConfigValue().trim());
        if (keyChanged) {
            long refCount = countDictReferences(old.getConfigType(), old.getConfigValue());
            if (refCount > 0) {
                throw new IllegalArgumentException("「" + old.getConfigLabel() + "」正被 " + refCount
                        + " 条数据使用，不能修改类别或配置值，只能修改显示名称、排序和状态");
            }
        }
        dictResposity.updateConfig(reqVO);
    }

    /**
     * 统计使用某个字典值的数据条数
     * 类别和引用字段的对应关系见 {@link DictTypeConstants}；其他类别没有表引用，返回 0
     */
    private long countDictReferences(String configType, String configValue) {
        switch (configType) {
            case DictTypeConstants.DEPT:
                return userResposity.countByDept(configValue);
            case DictTypeConstants.ROLE:
                return userResposity.countByRole(configValue);
            case DictTypeConstants.TASK_TYPE:
                return taskResposity.countByTaskType(configValue);
            case DictTypeConstants.DEMAND_TYPE:
                return demandResposity.countByDemandType(configValue);
            case DictTypeConstants.PRIORITY:
                return countByIntValue(configValue, demandResposity::countByPriority);
            case DictTypeConstants.DEMAND_STATUS:
                return countByIntValue(configValue, demandResposity::countByStatus);
            default:
                return 0;
        }
    }

    /** 引用字段是整数列时：配置值不是整数，就不可能被引用 */
    private long countByIntValue(String configValue, ToLongFunction<Integer> counter) {
        try {
            return counter.applyAsLong(Integer.valueOf(configValue.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private <T> T requireExists(T entity, String name) {
        if (entity == null) {
            throw new IllegalArgumentException(name + "不存在或已删除");
        }
        return entity;
    }
}
