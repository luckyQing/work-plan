package io.github.luckyqing.service;

import io.github.luckyqing.common.JwtUtil;
import io.github.luckyqing.common.PasswordUtil;
import io.github.luckyqing.common.R;
import io.github.luckyqing.common.UserContext;
import io.github.luckyqing.entity.UserEntity;
import io.github.luckyqing.enums.EnableStatusEnum;
import io.github.luckyqing.enums.YesNoEnum;
import io.github.luckyqing.resposity.UserResposity;
import io.github.luckyqing.vo.auth.LoginReqVO;
import io.github.luckyqing.vo.auth.LoginRespVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务
 * 使用 JWT 生成和验证 token
 */
@Slf4j
@Service
public class AuthService {

    /** 登录失败计数 key 前缀，后接用户名 */
    private static final String KEY_LOGIN_FAIL = "login:fail:";
    /** 连续失败达到该次数后锁定 */
    private static final int MAX_FAIL_COUNT = 5;
    /** 锁定时长（分钟），从最后一次失败开始计算 */
    private static final long LOCK_MINUTES = 15;

    @Autowired
    private UserResposity userResposity;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 用户登录
     */
    public R<LoginRespVO> login(LoginReqVO reqVO) {
        if (reqVO.getUsername() == null || reqVO.getUsername().isEmpty()) {
            return R.fail("用户名不能为空");
        }
        if (reqVO.getPassword() == null || reqVO.getPassword().isEmpty()) {
            return R.fail("密码不能为空");
        }

        String failKey = KEY_LOGIN_FAIL + reqVO.getUsername();
        if (getFailCount(failKey) >= MAX_FAIL_COUNT) {
            return R.fail("密码错误次数过多，请 " + LOCK_MINUTES + " 分钟后再试");
        }

        UserEntity user = userResposity.getByUsername(reqVO.getUsername());
        if (user == null) {
            return R.fail("用户不存在");
        }
        if (!EnableStatusEnum.ENABLED.is(user.getStatus())) {
            return R.fail("账号已禁用");
        }
        if (!PasswordUtil.matches(reqVO.getPassword(), user.getPassword())) {
            long count = recordFail(failKey);
            long left = MAX_FAIL_COUNT - count;
            if (left <= 0) {
                return R.fail("密码错误次数过多，请 " + LOCK_MINUTES + " 分钟后再试");
            }
            return R.fail("密码错误，还可尝试 " + left + " 次");
        }
        stringRedisTemplate.delete(failKey);

        // 首次登录或密码被重置时，token 只能用来修改密码（由 JwtFilter 拦截其他接口）
        boolean mustChangePassword = YesNoEnum.YES.is(user.getNeedChangePwd());
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), mustChangePassword);

        LoginRespVO respVO = new LoginRespVO();
        respVO.setToken(token);
        respVO.setUserId(user.getId());
        respVO.setRealName(user.getRealName());
        respVO.setRole(user.getRole());
        respVO.setMustChangePassword(mustChangePassword);
        return R.ok(respVO);
    }

    /**
     * 管理员重置用户密码：改为随机临时密码，用户下次登录时必须修改；
     * 同时清除该用户的登录失败计数，被锁定的账号可以马上用临时密码登录
     *
     * @return 临时密码明文，只返回这一次
     * @throws IllegalArgumentException 用户不存在
     */
    public String resetPassword(Long userId) {
        UserEntity user = userResposity.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在或已删除");
        }
        String tempPassword = userResposity.resetPassword(userId);
        stringRedisTemplate.delete(KEY_LOGIN_FAIL + user.getUsername());
        log.info("管理员重置了用户密码 userId={} operatorId={}", userId, UserContext.getUserId());
        return tempPassword;
    }

    /**
     * 用户登出（JWT 无状态，客户端清除 token 即可）
     */
    public R<Void> logout() {
        return R.ok();
    }

    private long getFailCount(String key) {
        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null) {
            return 0;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 失败次数加一，并把锁定时长重置为从本次失败开始计算 */
    private long recordFail(String key) {
        Long count = stringRedisTemplate.opsForValue().increment(key);
        stringRedisTemplate.expire(key, LOCK_MINUTES, TimeUnit.MINUTES);
        return count != null ? count : 1;
    }
}
