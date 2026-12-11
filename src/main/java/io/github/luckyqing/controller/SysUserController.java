package io.github.luckyqing.controller;

import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.common.R;
import io.github.luckyqing.common.RoleConstants;
import org.apache.shiro.authz.annotation.RequiresRoles;
import io.github.luckyqing.vo.user.ChangePasswordReqVO;
import io.github.luckyqing.vo.user.UserListReqVO;
import io.github.luckyqing.vo.user.UserPageReqVO;
import io.github.luckyqing.vo.user.UserRespVO;
import io.github.luckyqing.vo.user.UserSaveReqVO;
import io.github.luckyqing.resposity.UserResposity;
import io.github.luckyqing.service.AuthService;
import io.github.luckyqing.service.DataReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 用户管理接口
 * 提供用户的增删改查功能
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private UserResposity userService;

    @Autowired
    private DataReferenceService dataReferenceService;

    @Autowired
    private AuthService authService;

    /**
     * 查询用户列表
     * 可选按部门筛选，不传 deptId 则查询全部
     *
     * @param reqVO 查询参数
     * @return 用户列表
     */
    @GetMapping("/list")
    public R<List<UserRespVO>> list(UserListReqVO reqVO) {
        return R.ok(userService.listUsers(reqVO));
    }

    /**
     * 分页查询用户（人员管理页使用）
     * 可选按部门筛选；pageNum 从 1 开始，pageSize 默认 10、最大 500
     *
     * @param reqVO 分页及查询参数
     * @return 当前页用户及总条数
     */
    @GetMapping("/page")
    public R<PageResult<UserRespVO>> page(@Valid UserPageReqVO reqVO) {
        return R.ok(userService.pageUsers(reqVO));
    }

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public R<UserRespVO> getById(@PathVariable Long id) {
        return R.ok(userService.getUserById(id));
    }

    /**
     * 新增用户
     *
     * @param reqVO 用户信息
     * @return 操作结果
     */
    @PostMapping
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> add(@Valid @RequestBody UserSaveReqVO reqVO) {
        return userService.addUser(reqVO);
    }

    /**
     * 更新用户信息
     *
     * @param reqVO 用户信息
     * @return 操作结果
     */
    @PutMapping
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> update(@Valid @RequestBody UserSaveReqVO reqVO) {
        return userService.updateUser(reqVO);
    }

    /**
     * 删除用户（逻辑删除），还是任务负责人或需求参与人时不能删除
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequiresRoles(RoleConstants.ADMIN)
    public R<Void> delete(@PathVariable Long id) {
        dataReferenceService.deleteUser(id);
        return R.ok();
    }

    /**
     * 重置用户密码（管理员用）
     * 改为随机临时密码并返回，用户下次登录时必须修改；临时密码只返回这一次
     *
     * @param id 用户ID
     * @return 临时密码
     */
    @PostMapping("/{id}/resetPassword")
    @RequiresRoles(RoleConstants.ADMIN)
    public R<String> resetPassword(@PathVariable Long id) {
        return R.ok(authService.resetPassword(id));
    }

    /**
     * 修改个人密码
     */
    @PostMapping("/changePassword")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordReqVO reqVO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.changePassword(userId, reqVO);
    }
}
