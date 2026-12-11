package io.github.luckyqing.vo.user;

import lombok.Data;

/**
 * 用户列表查询请求参数
 */
@Data
public class UserListReqVO {

    /** 部门（字典值，可选） */
    private String dept;

    /** 是否包含停用的用户，默认不包含（下拉框只显示启用的用户） */
    private Boolean includeDisabled;
}
