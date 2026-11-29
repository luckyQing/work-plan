package io.github.luckyqing.vo.demand;

import io.github.luckyqing.common.PageReqVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 需求分页查询请求参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DemandPageReqVO extends PageReqVO {
    /** 需求名称（模糊查询，可选） */
    private String demandName;
}
