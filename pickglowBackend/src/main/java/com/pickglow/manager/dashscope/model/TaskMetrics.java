package com.pickglow.manager.dashscope.model;

import lombok.Data;

/**
 * 表示任务的统计信息
 */
@Data
public class TaskMetrics {

    /**
     * 总任务数
     */
    private Integer total;

    /**
     * 成功任务数
     */
    private Integer succeeded;

    /**
     * 失败任务数
     */
    private Integer failed;
}