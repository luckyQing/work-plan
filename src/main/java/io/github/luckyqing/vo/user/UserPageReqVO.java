package io.github.luckyqing.vo.user;

import io.github.luckyqing.common.PageReqVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户分页查询请求参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserPageReqVO extends PageReqVO {
    /** 部门（字典值，可选） */
    private String dept;
}
