package io.github.luckyqing.mapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.luckyqing.entity.DemandEntity;
import io.github.luckyqing.entity.dataobject.DemandDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
/**
 * <p>
 * 需求表 Mapper 接口
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
public interface DemandMapper extends BaseMapper<DemandEntity> {
    /**
     * 分页查询需求（关联项目名称、创建人姓名）
     *
     * @param page       分页参数，由 MyBatis-Plus 分页插件追加 COUNT 和 LIMIT
     * @param demandName 需求名称，模糊匹配，可为空
     * @return 当前页需求（含关联信息）
     */
    IPage<DemandDO> selectPageWithDetail(IPage<DemandDO> page, @Param("demandName") String demandName);
}
