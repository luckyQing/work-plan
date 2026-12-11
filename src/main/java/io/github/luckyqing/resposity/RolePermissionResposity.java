package io.github.luckyqing.resposity;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.luckyqing.entity.RolePermissionEntity;
import io.github.luckyqing.mapper.RolePermissionMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 角色权限关联表 服务实现类
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Service
public class RolePermissionResposity extends ServiceImpl<RolePermissionMapper, RolePermissionEntity> {

    /** 查询角色拥有的权限ID列表 */
    public List<Long> listPermissionIdsByRoleId(Long roleId) {
        return list(new LambdaQueryWrapper<RolePermissionEntity>().eq(RolePermissionEntity::getRoleId, roleId))
                .stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toList());
    }

    /** 删除角色的全部权限关联（逻辑删除） */
    public void removeByRoleId(Long roleId) {
        remove(new LambdaQueryWrapper<RolePermissionEntity>().eq(RolePermissionEntity::getRoleId, roleId));
    }

    /** 删除某个权限的全部角色关联（逻辑删除） */
    public void removeByPermissionId(Long permissionId) {
        remove(new LambdaQueryWrapper<RolePermissionEntity>().eq(RolePermissionEntity::getPermissionId, permissionId));
    }
}
