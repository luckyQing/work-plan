package io.github.luckyqing.resposity;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.common.PasswordUtil;
import io.github.luckyqing.common.R;
import io.github.luckyqing.entity.UserEntity;
import io.github.luckyqing.enums.EnableStatusEnum;
import io.github.luckyqing.mapper.UserMapper;
import io.github.luckyqing.vo.user.UserListReqVO;
import io.github.luckyqing.vo.user.UserPageReqVO;
import io.github.luckyqing.vo.user.UserRespVO;
import io.github.luckyqing.vo.user.UserSaveReqVO;
import io.github.luckyqing.vo.user.ChangePasswordReqVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
@Service
public class UserResposity extends ServiceImpl<UserMapper, UserEntity> {

    /**
     * 查询用户列表（下拉框用），默认只返回启用的用户；includeDisabled 为 true 时也返回停用的用户
     */
    public List<UserRespVO> listUsers(UserListReqVO reqVO) {
        boolean onlyEnabled = !Boolean.TRUE.equals(reqVO.getIncludeDisabled());
        LambdaQueryWrapper<UserEntity> qw = new LambdaQueryWrapper<UserEntity>()
                .eq(reqVO.getDept() != null && !reqVO.getDept().isEmpty(), UserEntity::getDept, reqVO.getDept())
                .eq(onlyEnabled, UserEntity::getStatus, EnableStatusEnum.ENABLED.getCode());
        return list(qw).stream().map(this::toRespVO).collect(Collectors.toList());
    }

    /**
     * 分页查询用户，可选按部门筛选；按 ID 升序保证翻页顺序稳定
     */
    public PageResult<UserRespVO> pageUsers(UserPageReqVO reqVO) {
        LambdaQueryWrapper<UserEntity> qw = new LambdaQueryWrapper<UserEntity>()
                .eq(reqVO.getDept() != null && !reqVO.getDept().isEmpty(), UserEntity::getDept, reqVO.getDept())
                .orderByAsc(UserEntity::getId);
        Page<UserEntity> page = page(new Page<>(reqVO.getPageNum(), reqVO.getPageSize()), qw);
        List<UserRespVO> list = page.getRecords().stream().map(this::toRespVO).collect(Collectors.toList());
        return PageResult.of(page, list);
    }

    public UserRespVO getUserById(Long id) {
        UserEntity user = getById(id);
        return user != null ? toRespVO(user) : null;
    }

    /** 按登录账号查询未删除的用户，不存在时返回 null */
    public UserEntity getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
    }

    /** 统计某个部门下未删除的用户数（含停用） */
    public long countByDept(String dept) {
        return count(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getDept, dept));
    }

    /** 统计使用某个角色值的未删除用户数（含停用） */
    public long countByRole(String role) {
        return count(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getRole, role));
    }

    public R<Void> addUser(UserSaveReqVO reqVO) {
        UserEntity exist = getByUsername(reqVO.getUsername());
        if (exist != null) return R.fail("用户名已存在");
        UserEntity user = toEntity(reqVO);
        user.setPassword(PasswordUtil.encode(reqVO.getPassword()));
        save(user);
        return R.ok();
    }

    public R<Void> updateUser(UserSaveReqVO reqVO) {
        UserEntity user = toEntity(reqVO);
        if (reqVO.getPassword() != null && !reqVO.getPassword().isEmpty()) {
            user.setPassword(PasswordUtil.encode(reqVO.getPassword()));
        } else {
            user.setPassword(null);
        }
        updateById(user);
        return R.ok();
    }

    /**
     * 分页查询周排期要展示的人员（供排期服务调用），只包含启用的人员；
     * 参数含义见 {@link UserMapper#selectSchedulePersons}
     */
    public IPage<UserEntity> pageSchedulePersons(long pageNum, long pageSize, Long userId, String dept,
                                                 String keyword, Long projectId, String startDate, String endDate) {
        return baseMapper.selectSchedulePersons(new Page<>(pageNum, pageSize),
                EnableStatusEnum.ENABLED.getCode(), userId, dept, keyword, projectId, startDate, endDate);
    }

    /**
     * 修改个人密码
     */
    public R<Void> changePassword(Long userId, ChangePasswordReqVO reqVO) {
        if (!reqVO.getNewPassword().equals(reqVO.getConfirmPassword())) {
            return R.fail("两次输入的新密码不一致");
        }
        UserEntity user = getById(userId);
        if (user == null) return R.fail("用户不存在");
        if (!PasswordUtil.matches(reqVO.getOldPassword(), user.getPassword())) {
            return R.fail("原密码错误");
        }
        UserEntity update = new UserEntity();
        update.setId(userId);
        update.setPassword(PasswordUtil.encode(reqVO.getNewPassword()));
        updateById(update);
        return R.ok();
    }

    private UserRespVO toRespVO(UserEntity user) {
        UserRespVO vo = new UserRespVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setDept(user.getDept());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    private UserEntity toEntity(UserSaveReqVO reqVO) {
        UserEntity user = new UserEntity();
        user.setId(reqVO.getId());
        user.setUsername(reqVO.getUsername());
        user.setRealName(reqVO.getRealName());
        user.setDept(reqVO.getDept());
        user.setRole(reqVO.getRole());
        user.setStatus(reqVO.getStatus());
        return user;
    }
}
