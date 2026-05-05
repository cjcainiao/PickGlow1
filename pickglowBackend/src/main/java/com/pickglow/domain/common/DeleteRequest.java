package com.pickglow.domain.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用删除请求
 *
 * @author zbc
 */
@Data
public class DeleteRequest implements Serializable {

    private static final long serialVersionUID = 1078566037547657649L;
    /**
     * 根据 id 删除
     */
    private Long id;
}
