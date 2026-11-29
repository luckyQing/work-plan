package io.github.luckyqing.vo.permission;

import io.github.luckyqing.common.PageReqVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限分页查询请求参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PermissionPageReqVO extends PageReqVO {
    /** 权限名称（模糊查询，可选） */
    private String permName;
}
