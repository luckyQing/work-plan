package io.github.luckyqing.common;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 分页查询公共请求参数，各业务分页查询参数继承此类
 */
@Data
public class PageReqVO {

    /** 页码，从 1 开始 */
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;

    /** 每页条数，默认 10；页面可选 10/20/50/100/500，见 js/pagination.js */
    @Min(value = 1, message = "每页条数不能小于1")
    @Max(value = 500, message = "每页条数不能大于500")
    private Integer pageSize = 10;
}
