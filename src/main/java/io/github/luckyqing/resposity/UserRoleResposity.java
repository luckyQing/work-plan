package io.github.luckyqing.resposity;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.luckyqing.entity.UserRoleEntity;
import io.github.luckyqing.mapper.UserRoleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户角色关联表 服务实现类
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Service
public class UserRoleResposity extends ServiceImpl<UserRoleMapper, UserRoleEntity> {

    /** 查询拥有某个角色的用户ID列表 */
    public List<Long> listUserIdsByRoleId(Long roleId) {
        return list(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getRoleId, roleId))
                .stream().map(UserRoleEntity::getUserId).collect(Collectors.toList());
    }

    /** 查询用户拥有的角色ID列表 */
    public List<Long> listRoleIdsByUserId(Long userId) {
        return list(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getUserId, userId))
                .stream().map(UserRoleEntity::getRoleId).collect(Collectors.toList());
    }

    /** 删除用户的全部角色关联（逻辑删除） */
    public void removeByUserId(Long userId) {
        remove(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getUserId, userId));
    }
}
