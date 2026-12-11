package io.github.luckyqing.vo.auth;

import lombok.Data;

/**
 * 登录成功返回数据
 */
@Data
public class LoginRespVO {

    /** 登录令牌 */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 用户真实姓名 */
    private String realName;

    /** 用户角色: ADMIN/USER */
    private String role;

    /** 是否需要先修改密码（首次登录或密码被管理员重置）；为 true 时 token 只能用来修改密码 */
    private Boolean mustChangePassword;
}
