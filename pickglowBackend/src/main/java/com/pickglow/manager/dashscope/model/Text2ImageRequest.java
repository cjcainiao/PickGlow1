package com.pickglow.manager.dashscope.model;

import lombok.Data;

/**
 * 用户文生图请求
 */
@Data
public class Text2ImageRequest {

    /**
     * 提示词
     */
    private String prompt;

    /**
     * 图片大小
     */
    private String size = "1024*1024";

    /**
     * 图片数量
     */
    private Integer number = 1;

    /**
     * 是否使用提示词扩展
     */
    private boolean prompt_extend;

    /**
     * 是否添加水印标识
     */
    private boolean watermark = true;
}
