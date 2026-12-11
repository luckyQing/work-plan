package io.github.luckyqing.resposity;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.common.R;
import io.github.luckyqing.convert.EntityConvert;
import io.github.luckyqing.entity.DemandEntity;
import io.github.luckyqing.entity.TaskEntity;
import io.github.luckyqing.entity.dataobject.DemandDO;
import io.github.luckyqing.enums.DemandStatusEnum;
import io.github.luckyqing.enums.TaskStatusEnum;
import io.github.luckyqing.mapper.DemandMapper;
import io.github.luckyqing.vo.demand.DemandPageReqVO;
import io.github.luckyqing.vo.demand.DemandRespVO;
import io.github.luckyqing.vo.demand.DemandSaveReqVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 需求表 服务实现类
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Service
public class DemandResposity extends ServiceImpl<DemandMapper, DemandEntity> {

    /** 成员字段（逗号分隔用户ID）中包含某个用户，{0} 为用户ID字符串，参数化传入 */
    private static final String PRODUCT_MEMBER_CONTAINS = "FIND_IN_SET({0}, product_members) > 0";
    private static final String TEST_MEMBER_CONTAINS = "FIND_IN_SET({0}, test_members) > 0";
    private static final String DEV_MEMBER_CONTAINS = "FIND_IN_SET({0}, dev_members) > 0";

    /** 查询某个项目下未删除需求的ID集合 */
    public Set<Long> listIdsByProjectId(Long projectId) {
        return list(new LambdaQueryWrapper<DemandEntity>()
                .select(DemandEntity::getId)
                .eq(DemandEntity::getProjectId, projectId))
                .stream().map(DemandEntity::getId).collect(Collectors.toSet());
    }

    /** 统计某个项目下未删除的需求数 */
    public long countByProjectId(Long projectId) {
        return count(new LambdaQueryWrapper<DemandEntity>().eq(DemandEntity::getProjectId, projectId));
    }

    /** 统计某人作为提出人，或产品、测试、研发人员参与的未删除需求数 */
    public long countByUserInvolved(Long userId) {
        String id = String.valueOf(userId);
        return count(new LambdaQueryWrapper<DemandEntity>()
                .and(w -> w.eq(DemandEntity::getCreatorId, userId)
                        .or().apply(PRODUCT_MEMBER_CONTAINS, id)
                        .or().apply(TEST_MEMBER_CONTAINS, id)
                        .or().apply(DEV_MEMBER_CONTAINS, id)));
    }

    /** 统计使用某个需求类型的未删除需求数 */
    public long countByDemandType(String demandType) {
        return count(new LambdaQueryWrapper<DemandEntity>().eq(DemandEntity::getDemandType, demandType));
    }

    /** 统计使用某个优先级的未删除需求数 */
    public long countByPriority(Integer priority) {
        return count(new LambdaQueryWrapper<DemandEntity>().eq(DemandEntity::getPriority, priority));
    }

    /** 统计处于某个状态的未删除需求数 */
    public long countByStatus(Integer status) {
        return count(new LambdaQueryWrapper<DemandEntity>().eq(DemandEntity::getStatus, status));
    }

    /**
     * 分页查询需求（含项目名称、创建人姓名），可按需求名称模糊查询；按创建时间倒序
     *
     * @param reqVO 分页及查询参数
     * @return 当前页需求及总条数
     */
    public PageResult<DemandRespVO> pageDemandsWithDetail(DemandPageReqVO reqVO) {
        String name = reqVO.getDemandName() == null ? null : reqVO.getDemandName().trim();
        IPage<DemandDO> page = baseMapper.selectPageWithDetail(
                new Page<>(reqVO.getPageNum(), reqVO.getPageSize()), name);
        List<DemandRespVO> list = page.getRecords().stream().map(this::toRespVO).collect(Collectors.toList());
        return PageResult.of(page, list);
    }

    /**
     * 根据ID查询需求详情
     *
     * @param id 需求ID
     * @return 需求RespVO
     */
    public DemandRespVO getDemandById(Long id) {
        DemandEntity demand = getById(id);
        if (demand == null) {
            return null;
        }
        DemandDO d = EntityConvert.INSTANCE.toDemandDO(demand);
        return toRespVO(d);
    }

    /**
     * 新增需求
     *
     * @param reqVO     需求信息
     * @param creatorId 创建人ID（当前登录用户）
     */
    public void addDemand(DemandSaveReqVO reqVO, Long creatorId) {
        DemandEntity demand = toEntity(reqVO);
        demand.setCreatorId(creatorId);
        save(demand);
    }

    /**
     * 更新需求信息
     *
     * @param reqVO 需求信息
     */
    public void updateDemand(DemandSaveReqVO reqVO) {
        DemandEntity demand = toEntity(reqVO);
        updateById(demand);
    }

    /**
     * Entity 转 RespVO
     */
    private DemandRespVO toRespVO(DemandDO demand) {
        DemandRespVO vo = new DemandRespVO();
        vo.setId(demand.getId());
        vo.setDemandName(demand.getDemandName());
        vo.setDemandType(demand.getDemandType());
        vo.setProjectId(demand.getProjectId());
        vo.setProjectName(demand.getProjectName());
        vo.setDescription(demand.getDescription());
        vo.setStatus(demand.getStatus());
        vo.setPriority(demand.getPriority());
        vo.setCreatorId(demand.getCreatorId());
        vo.setCreatorName(demand.getCreatorName());
        vo.setStartDate(demand.getStartDate());
        vo.setEndDate(demand.getEndDate());
        vo.setTotalHours(demand.getTotalHours());
        vo.setProductMembers(demand.getProductMembers());
        vo.setTestMembers(demand.getTestMembers());
        vo.setDevMembers(demand.getDevMembers());
        vo.setCreateTime(demand.getCreateTime());
        return vo;
    }

    /**
     * ReqVO 转 Entity
     */
    private DemandEntity toEntity(DemandSaveReqVO reqVO) {
        DemandEntity demand = new DemandEntity();
        demand.setId(reqVO.getId());
        demand.setDemandName(reqVO.getDemandName());
        demand.setDemandType(reqVO.getDemandType());
        demand.setProjectId(reqVO.getProjectId());
        demand.setDescription(reqVO.getDescription());
        demand.setStatus(reqVO.getStatus());
        demand.setPriority(reqVO.getPriority());
        if (reqVO.getStartDate() != null) {
            demand.setStartDate(LocalDate.parse(reqVO.getStartDate()));
        }
        if (reqVO.getEndDate() != null) {
            demand.setEndDate(LocalDate.parse(reqVO.getEndDate()));
        }
        demand.setTotalHours(reqVO.getTotalHours());
        demand.setProductMembers(reqVO.getProductMembers());
        demand.setTestMembers(reqVO.getTestMembers());
        demand.setDevMembers(reqVO.getDevMembers());
        return demand;
    }

    @Autowired
    private TaskResposity taskService;

    /** 开始需求 */
    public R<Void> startDemand(Long id) {
        DemandEntity demand = getById(id);
        if (demand == null) {
            return R.fail("需求不存在");
        }
        if (demand.getStatus() != null && !DemandStatusEnum.TODO.is(demand.getStatus())) {
            return R.fail("只有待开始的需求才能开始");
        }
        DemandEntity update = new DemandEntity();
        update.setId(id);
        update.setStatus(DemandStatusEnum.DOING.getCode());
        updateById(update);
        return R.ok();
    }

    /** 完成需求（需所有子任务已完成） */
    public R<Void> completeDemand(Long id) {
        DemandEntity demand = getById(id);
        if (demand == null) {
            return R.fail("需求不存在");
        }
        if (!DemandStatusEnum.DOING.is(demand.getStatus())) {
            return R.fail("只有进行中的需求才能完成");
        }
        // 检查该需求下是否有未完成的任务
        long unfinished = taskService.count(new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getDemandId, id)
                .ne(TaskEntity::getStatus, TaskStatusEnum.DONE.getCode()));
        if (unfinished > 0) {
            return R.fail("该需求下还有 " + unfinished + " 个未完成的任务，无法完成");
        }
        DemandEntity update = new DemandEntity();
        update.setId(id);
        update.setStatus(DemandStatusEnum.DONE.getCode());
        updateById(update);
        return R.ok();
    }

    /** 查询进行中的需求（周排期录入任务用） */
    public List<DemandRespVO> listActiveDemands() {
        List<DemandEntity> list = list(new LambdaQueryWrapper<DemandEntity>()
                .eq(DemandEntity::getStatus, DemandStatusEnum.DOING.getCode())
                .orderByDesc(DemandEntity::getCreateTime));
        return EntityConvert.INSTANCE.toDemandDOList(list).stream()
                .map(this::toRespVO).collect(Collectors.toList());
    }
}
