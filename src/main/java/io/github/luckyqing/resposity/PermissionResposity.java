package io.github.luckyqing.resposity;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.luckyqing.entity.PermissionEntity;
import io.github.luckyqing.enums.EnableStatusEnum;
import io.github.luckyqing.mapper.PermissionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 权限表 服务实现类
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Service
public class PermissionResposity extends ServiceImpl<PermissionMapper, PermissionEntity> {

    /** 查询所有未删除的权限，按排序号升序 */
    public List<PermissionEntity> listAllOrderBySort() {
        return list(new LambdaQueryWrapper<PermissionEntity>().orderByAsc(PermissionEntity::getSortOrder));
    }

    /**
     * 分页查询未删除的权限，可按权限名称模糊查询；按排序号、ID 升序
     *
     * @param permName 权限名称关键词，为空时不筛选
     */
    public IPage<PermissionEntity> pageByName(long pageNum, long pageSize, String permName) {
        return page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<PermissionEntity>()
                        .like(permName != null && !permName.isEmpty(), PermissionEntity::getPermName, permName)
                        .orderByAsc(PermissionEntity::getSortOrder)
                        .orderByAsc(PermissionEntity::getId));
    }

    /** 查询用户拥有的所有已启用权限（通过角色关联） */
    public List<PermissionEntity> selectByUserId(Long userId) {
        return baseMapper.selectByUserId(userId, EnableStatusEnum.ENABLED.getCode());
    }

    /** 查询用户拥有的已启用角色编码列表 */
    public List<String> selectRoleCodesByUserId(Long userId) {
        return baseMapper.selectRoleCodesByUserId(userId, EnableStatusEnum.ENABLED.getCode());
    }
}
