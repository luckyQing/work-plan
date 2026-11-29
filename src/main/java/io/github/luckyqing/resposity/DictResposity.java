package io.github.luckyqing.resposity;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.entity.DictEntity;
import io.github.luckyqing.mapper.DictMapper;
import io.github.luckyqing.vo.config.ConfigPageReqVO;
import io.github.luckyqing.vo.config.ConfigRespVO;
import io.github.luckyqing.vo.config.ConfigSaveReqVO;
import io.github.luckyqing.common.DbExceptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 字典配置表 服务实现类
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Slf4j
@Service
public class DictResposity extends ServiceImpl<DictMapper, DictEntity> {

    public List<ConfigRespVO> listByType(String configType) {
        List<DictEntity> list = list(new LambdaQueryWrapper<DictEntity>()
                .eq(DictEntity::getConfigType, configType)
                .orderByAsc(DictEntity::getSortOrder));
        return list.stream().map(this::toRespVO).collect(Collectors.toList());
    }

    public Map<String, List<ConfigRespVO>> listAllGrouped() {
        List<DictEntity> all = list(new LambdaQueryWrapper<DictEntity>()
                .orderByAsc(DictEntity::getConfigType)
                .orderByAsc(DictEntity::getSortOrder));
        return all.stream().map(this::toRespVO)
                .collect(Collectors.groupingBy(ConfigRespVO::getConfigType, LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 分页查询字典配置（管理页面用），可按类别筛选、按显示名称或配置值模糊查询；
     * 按类别、排序号、ID 升序，保证翻页顺序稳定
     */
    public PageResult<ConfigRespVO> pageConfigs(ConfigPageReqVO reqVO) {
        String type = reqVO.getConfigType() == null ? "" : reqVO.getConfigType().trim();
        String kw = reqVO.getKeyword() == null ? "" : reqVO.getKeyword().trim();
        // 逻辑删除条件（deleted = 0）由 MyBatis-Plus @TableLogic 自动追加
        Page<DictEntity> page = page(new Page<>(reqVO.getPageNum(), reqVO.getPageSize()),
                new LambdaQueryWrapper<DictEntity>()
                        .eq(!type.isEmpty(), DictEntity::getConfigType, type)
                        .and(!kw.isEmpty(), w -> w.like(DictEntity::getConfigLabel, kw)
                                .or().like(DictEntity::getConfigValue, kw))
                        .orderByAsc(DictEntity::getConfigType)
                        .orderByAsc(DictEntity::getSortOrder)
                        .orderByAsc(DictEntity::getId));
        List<ConfigRespVO> list = page.getRecords().stream().map(this::toRespVO).collect(Collectors.toList());
        return PageResult.of(page, list);
    }

    /** 新增配置项：同一类别下配置值不能重复 */
    public void addConfig(ConfigSaveReqVO reqVO) {
        DictEntity config = toEntity(reqVO);
        checkValueUnique(config.getConfigType(), config.getConfigValue(), null);
        try {
            save(config);
        } catch (RuntimeException e) {
            throw translateDuplicate(config.getConfigValue(), e);
        }
    }

    /** 修改配置项：同一类别下配置值不能与其他配置项重复 */
    public void updateConfig(ConfigSaveReqVO reqVO) {
        DictEntity config = toEntity(reqVO);
        checkValueUnique(config.getConfigType(), config.getConfigValue(), config.getId());
        try {
            updateById(config);
        } catch (RuntimeException e) {
            throw translateDuplicate(config.getConfigValue(), e);
        }
    }

    /**
     * 检查同一类别下配置值是否已被其他（未删除的）配置项使用
     *
     * @param excludeId 修改时排除自身，新增时传 null
     */
    private void checkValueUnique(String configType, String configValue, Long excludeId) {
        // 逻辑删除条件（deleted = 0）由 MyBatis-Plus @TableLogic 自动追加
        long count = count(new LambdaQueryWrapper<DictEntity>()
                .eq(DictEntity::getConfigType, configType)
                .eq(DictEntity::getConfigValue, configValue)
                .ne(excludeId != null, DictEntity::getId, excludeId));
        if (count > 0) {
            throw new IllegalArgumentException("该类别下已存在配置值「" + configValue + "」，请换一个值");
        }
    }

    /**
     * 唯一键 uk_config_type_config_value 不含 deleted 字段，已逻辑删除的配置项仍占用配置值，
     * 上面的检查查不到这种情况（并发提交也可能绕过检查），由数据库唯一键兜底，这里转成可读的提示；
     * 不是唯一键冲突的异常原样抛出，交给全局异常处理
     */
    private RuntimeException translateDuplicate(String configValue, RuntimeException e) {
        if (!DbExceptions.isDuplicateKey(e)) {
            return e;
        }
        log.warn("字典配置值唯一键冲突 configValue={} 原因={}", configValue, DbExceptions.rootMessage(e));
        return new IllegalArgumentException("该类别下配置值「" + configValue + "」已被使用（可能是已删除的配置项），请换一个值");
    }

    private ConfigRespVO toRespVO(DictEntity config) {
        ConfigRespVO vo = new ConfigRespVO();
        vo.setId(config.getId());
        vo.setConfigType(config.getConfigType());
        vo.setConfigLabel(config.getConfigLabel());
        vo.setConfigValue(config.getConfigValue());
        vo.setSortOrder(config.getSortOrder());
        vo.setStatus(config.getStatus());
        return vo;
    }

    private DictEntity toEntity(ConfigSaveReqVO reqVO) {
        DictEntity config = new DictEntity();
        config.setId(reqVO.getId());
        config.setConfigType(reqVO.getConfigType().trim());
        config.setConfigLabel(reqVO.getConfigLabel().trim());
        // 去掉首尾空格，避免 "10" 和 "10 " 看起来一样却被当成不同的值
        config.setConfigValue(reqVO.getConfigValue().trim());
        config.setSortOrder(reqVO.getSortOrder());
        config.setStatus(reqVO.getStatus());
        return config;
    }
}
