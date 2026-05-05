package com.pickglow.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 获取预制标签和分类
 */
@Data
public class PictureTagCategory {
    /**
     * 标签列表
     */
    List<String> tagList;

    /**
     * 分类列表
     */
    List<String> categoryList;

}