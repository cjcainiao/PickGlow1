package com.pickglow.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 图片编辑消息类型枚举
 */
@Getter
public enum PictureEditMessageTypeEnum {

    INFO("发送通知", "INFO"),
    ERROR("发送错误", "ERROR"),
    ENTER_EDIT("进入编辑状态", "ENTER_EDIT"),
    EXIT_EDIT("退出编辑状态", "EXIT_EDIT"),
    EDIT_ACTION("执行编辑操作", "EDIT_ACTION");

    private final String text;
    private final String value;

    PictureEditMessageTypeEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    private static final Map<String, PictureEditMessageTypeEnum> VALUE_MAP = new HashMap<>();

    static {
        for (PictureEditMessageTypeEnum item : PictureEditMessageTypeEnum.values()) {
            VALUE_MAP.put(item.value, item);
        }
    }

    /**
     * 根据 value 获取枚举
     */
    public static PictureEditMessageTypeEnum getEnumByValue(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return VALUE_MAP.get(value);
    }
}
