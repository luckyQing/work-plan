package io.github.luckyqing.vo.config;

import io.github.luckyqing.common.PageReqVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典配置分页查询请求参数（默认每页 20 条）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConfigPageReqVO extends PageReqVO {
    /** 字典配置默认每页条数 */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /** 配置类别（精确匹配，可选） */
    private String configType;

    /** 关键词：模糊匹配显示名称或配置值（可选） */
    private String keyword;

    public ConfigPageReqVO() {
        // 未传 pageSize 时按字典配置的默认值查询
        setPageSize(DEFAULT_PAGE_SIZE);
    }
}
