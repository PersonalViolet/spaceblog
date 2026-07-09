package com.anon.spaceblogserver.modules.tag.constants;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 标签绑定目标类型
 */
public enum TagTargetTypeConstant {

    ARTICLE("article"),
    USER("user"),
    VIDEO("video");

    private final String code;

    /**
     * code 到枚举实例的静态索引（用于 O(1) 查找）
     */
    private static final Map<String, TagTargetTypeConstant> CODE_INDEX;

    static {
        Map<String, TagTargetTypeConstant> codeIndex = new HashMap<>();
        for (TagTargetTypeConstant type : values()) {
            codeIndex.put(type.code, type);
        }
        CODE_INDEX = Collections.unmodifiableMap(codeIndex);
    }

    TagTargetTypeConstant(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static TagTargetTypeConstant fromCode(String targetType) {
        if (targetType == null || targetType.trim().isEmpty()) {
            return null;
        }
        String normalized = targetType.trim().toLowerCase(Locale.ROOT);
        return CODE_INDEX.get(normalized);
    }
}
