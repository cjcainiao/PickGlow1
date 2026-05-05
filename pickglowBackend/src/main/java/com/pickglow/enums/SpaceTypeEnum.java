package com.pickglow.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 空间类型枚举
 */
@Getter
public enum SpaceTypeEnum {

    PRIVATE("私有空间", 0),
    TEAM("团队空间", 1),
    ;
    private final String text;
    private final Integer value;

    SpaceTypeEnum(String text, Integer value) {
        this.text = text;
        this.value = value;
    }

    private static final Map<Integer, SpaceTypeEnum> VALUE_MAP = new HashMap<>();

    static {
        for (SpaceTypeEnum anEnum : SpaceTypeEnum.values()) {
            VALUE_MAP.put(anEnum.value, anEnum); // anEnum.value: 0/1
        }
    }

    /**
     * 根据 "0、1" 获得枚举对象
     *
     * @param value "0、1"
     * @return 对应的枚举对象
     */
    public static SpaceTypeEnum getEnumByValue(Integer value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        return VALUE_MAP.get(value);
    }
}
