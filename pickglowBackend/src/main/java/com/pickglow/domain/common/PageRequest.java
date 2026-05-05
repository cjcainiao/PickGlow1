package com.pickglow.domain.common;

import lombok.Data;

/**
 * 通用分页请求
 *
 * @author zbc
 */
@Data
public class PageRequest {
    
    /**
     * 当前页码
     */
    private int current = 1;

    /**
     * 每页数量
     */
    private int pageSize = 10;

    /**
     * 要排序的字段
     */
    private String sortField;

    /**
     * 排序顺序(默认降序)
     */
    private String sortOrder = "descend";
}