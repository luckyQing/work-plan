package io.github.luckyqing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.luckyqing.common.JwtUtil;
import io.github.luckyqing.common.PasswordUtil;
import io.github.luckyqing.common.R;
import io.github.luckyqing.entity.UserEntity;
import io.github.luckyqing.enums.EnableStatusEnum;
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

        UserEntity user = userResposity.getOne(
                new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, reqVO.getUsername()));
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

        // 历史 MD5 密码在校验通过后改存为 BCrypt
        if (PasswordUtil.isLegacy(user.getPassword())) {
            userResposity.upgradePassword(user.getId(), user.getPassword(), reqVO.getPassword());
            log.info("用户 {} 的密码已从 MD5 升级为 BCrypt", user.getId());
        }

        // 生成 JWT token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        LoginRespVO respVO = new LoginRespVO();
        respVO.setToken(token);
        respVO.setUserId(user.getId());
        respVO.setRealName(user.getRealName());
        respVO.setRole(user.getRole());
        return R.ok(respVO);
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
