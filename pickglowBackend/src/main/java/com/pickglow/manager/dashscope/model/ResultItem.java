package com.pickglow.manager.dashscope.model;

import lombok.Data;

@Data
public class ResultItem {

    /**
     * 原始 Prompt
     */
    private String origPrompt;

    /**
     * 润色后的 Prompt
     */
    private String actualPrompt;

    /**
     * 模型输出的图片
     */
    private String url;
}
