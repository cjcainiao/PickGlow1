package com.pickglow.manager.dashscope.model;

import lombok.Data;

/**
 * 创建文生图任务响应类
 */
@Data
public class CreateText2ImageTaskResponse {

    /**
     * 请求唯一标识, 可用于请求明细溯源和问题排查
     */
    private String requestId;

    /**
     * 任务输出信息
     */
    private Output output;

    /**
     * 任务输出信息
     */
    @Data
    public static class Output {

        /**
         * 任务 ID
         */
        private String taskId;

        /**
         * 任务状态
         */
        private String taskStatus;
    }
}
