package io.github.luckyqing.controller;

import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.common.R;
import io.github.luckyqing.common.RoleConstants;
import org.apache.shiro.authz.annotation.RequiresRoles;
import io.github.luckyqing.vo.demand.DemandPageReqVO;
import io.github.luckyqing.vo.demand.DemandRespVO;
import io.github.luckyqing.vo.demand.DemandSaveReqVO;
import io.github.luckyqing.resposity.DemandResposity;
import io.github.luckyqing.service.DataReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 需求管理接口
 * 提供需求的录入、查看、修改、删除功能
 */
@RestController
@RequestMapping("/api/demand")
public class DemandController {

    @Autowired
    private DemandResposity demandService;

    @Autowired
    private DataReferenceService dataReferenceService;

    /**
     * 分页查询需求（含项目名称、创建人姓名），可按需求名称模糊查询
     * pageNum 从 1 开始，pageSize 默认 10、最大 500
     *
     * @param reqVO 分页及查询参数
     * @return 当前页需求及总条数
     */
    @GetMapping("/page")
    public R<PageResult<DemandRespVO>> page(@Valid DemandPageReqVO reqVO) {
        return R.ok(demandService.pageDemandsWithDetail(reqVO));
    }

    /**
     * 根据ID查询需求详情
     *
     * @param id 需求ID
     * @return 需求信息
     */
    @GetMapping("/{id}")
    public R<DemandRespVO> getById(@PathVariable Long id) {
        return R.ok(demandService.getDemandById(id));
    }

    /**
     * 新增需求
     * 自动设置当前登录用户为创建人
     *
     * @param reqVO   需求信息
     * @param request HTTP请求（获取当前登录用户ID）
     * @return 操作结果
     */
    @PostMapping
    public R<Void> add(@Valid @RequestBody DemandSaveReqVO reqVO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        demandService.addDemand(reqVO, userId);
        return R.ok();
    }

    /**
     * 更新需求信息
     *
     * @param reqVO 需求信息
     * @return 操作结果
     */
    @PutMapping
    public R<Void> update(@Valid @RequestBody DemandSaveReqVO reqVO) {
        demandService.updateDemand(reqVO);
        return R.ok();
    }

    /**
     * 删除需求（逻辑删除），下面还有任务时不能删除
     *
     * @param id 需求ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> delete(@PathVariable Long id) {
        dataReferenceService.deleteDemand(id);
        return R.ok();
    }

    /** 开始需求（待开始 → 进行中） */
    @PostMapping("/{id}/start")
    public R<Void> start(@PathVariable Long id) {
        return demandService.startDemand(id);
    }

    /** 完成需求（进行中 → 已完成，需所有子任务已完成） */
    @PostMapping("/{id}/complete")
    public R<Void> complete(@PathVariable Long id) {
        return demandService.completeDemand(id);
    }

    /** 查询进行中的需求（周排期录入任务用） */
    @GetMapping("/active")
    public R<List<DemandRespVO>> listActive() {
        return R.ok(demandService.listActiveDemands());
    }
}
