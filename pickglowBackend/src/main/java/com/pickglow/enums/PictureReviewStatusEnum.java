package com.pickglow.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 图片审核状态枚举
 */
@Getter
public enum PictureReviewStatusEnum {
    REVIEWING("待审核", 0),
    PASS("审核通过", 1),
    REJECT("审核失败", 2),
    ;

    private final String text;
    private final Integer value;

    PictureReviewStatusEnum(String text, Integer value) {
        this.text = text;
        this.value = value;
    }


    private static final Map<Integer, PictureReviewStatusEnum> VALUE_MAP = new HashMap<>();

    static {
        for (PictureReviewStatusEnum anEnum : PictureReviewStatusEnum.values()) {
            VALUE_MAP.put(anEnum.value, anEnum); // anEnum.value: 0/1/2
        }
    }

    /**
     * 根据 "0、1、2" 获得枚举对象
     *
     * @param value "0、1、2"
     * @return 对应的枚举对象
     */
    public static PictureReviewStatusEnum getEnumByValue(Integer value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        return VALUE_MAP.get(value);
    }
}
