package io.github.luckyqing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.luckyqing.entity.PermissionEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * <p>
 * 权限表 Mapper 接口
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
public interface PermissionMapper extends BaseMapper<PermissionEntity> {

    /**
     * 查询用户拥有的所有权限（通过角色关联）
     *
     * @param userId 用户ID
     * @param status 权限状态，见 {@link io.github.luckyqing.enums.EnableStatusEnum}
     */
    @Select("SELECT DISTINCT p.* FROM t_permission p " +
            "INNER JOIN t_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN t_user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND p.deleted = 0 AND p.status = #{status}")
    List<PermissionEntity> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 查询用户拥有的角色编码列表
     *
     * @param userId 用户ID
     * @param status 角色状态，见 {@link io.github.luckyqing.enums.EnableStatusEnum}
     */
    @Select("SELECT r.role_code FROM t_role r " +
            "INNER JOIN t_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0 AND r.status = #{status}")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId, @Param("status") Integer status);
}
