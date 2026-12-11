package io.github.luckyqing.controller;

import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.common.R;
import io.github.luckyqing.common.RoleConstants;
import org.apache.shiro.authz.annotation.RequiresRoles;
import io.github.luckyqing.vo.config.ConfigPageReqVO;
import io.github.luckyqing.vo.config.ConfigRespVO;
import io.github.luckyqing.vo.config.ConfigSaveReqVO;
import io.github.luckyqing.resposity.DictResposity;
import io.github.luckyqing.service.DataReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 系统配置接口
 * 提供配置项的增删改查，支持按类别查询
 */
@RestController
@RequestMapping("/api/config")
public class SysConfigController {

    @Autowired
    private DictResposity configService;

    @Autowired
    private DataReferenceService dataReferenceService;

    /**
     * 按类别查询配置项（按排序号升序）
     *
     * @param configType 配置类别
     * @return 配置项列表
     */
    @GetMapping("/list")
    public R<List<ConfigRespVO>> listByType(@RequestParam String configType) {
        return R.ok(configService.listByType(configType));
    }

    /**
     * 查询所有配置项，按类别分组
     *
     * @return Map<类别, 配置项列表>
     */
    @GetMapping("/all")
    public R<Map<String, List<ConfigRespVO>>> listAll() {
        return R.ok(configService.listAllGrouped());
    }

    /**
     * 分页查询配置项（字典配置管理页用）
     * 可按类别筛选、按显示名称或配置值模糊查询；pageSize 默认 20、最大 500
     */
    @GetMapping("/page")
    public R<PageResult<ConfigRespVO>> page(@Valid ConfigPageReqVO reqVO) {
        return R.ok(configService.pageConfigs(reqVO));
    }

    /**
     * 新增配置项
     */
    @PostMapping
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> add(@Valid @RequestBody ConfigSaveReqVO reqVO) {
        configService.addConfig(reqVO);
        return R.ok();
    }

    /**
     * 更新配置项，被引用时不能修改类别和配置值
     */
    @PutMapping
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> update(@Valid @RequestBody ConfigSaveReqVO reqVO) {
        dataReferenceService.updateDict(reqVO);
        return R.ok();
    }

    /**
     * 删除配置项，被引用时不能删除
     */
    @DeleteMapping("/{id}")
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> delete(@PathVariable Long id) {
        dataReferenceService.deleteDict(id);
        return R.ok();
    }
}
