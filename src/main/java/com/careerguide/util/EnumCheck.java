package com.careerguide.util;

import com.careerguide.common.BizException;

import java.util.Set;

/**
 * 业务固定取值（枚举字符串）校验。
 */
public final class EnumCheck {

    public static final Set<String> BARRIERS = Set.of("LOW", "MEDIUM", "HIGH");
    public static final Set<String> REQUIREMENTS = Set.of("REQUIRED", "BONUS");
    public static final Set<String> SOURCES = Set.of("OFFICIAL", "REPORT", "USER");
    public static final Set<String> LINKED = Set.of("yes", "no");

    private EnumCheck() {
    }

    /** 选填值：空返回 null，传了就必须在合法集合里，否则抛 400（保留原始大小写，用于 yes/no） */
    public static String optional(String raw, Set<String> allowed, String errorMessage) {
        String s = StringUtil.trimToNull(raw);
        if (s != null && !allowed.contains(s)) {
            throw new BizException(400, errorMessage);
        }
        return s;
    }

    /** 枚举值（大写枚举）：空返回 defaultValue（可传 null）；非空统一转大写后再校验 */
    public static String orDefault(String raw, Set<String> allowed, String defaultValue, String errorMessage) {
        String s = StringUtil.trimToNull(raw);
        if (s == null) {
            return defaultValue;
        }
        String upper = s.toUpperCase();
        if (!allowed.contains(upper)) {
            throw new BizException(400, errorMessage);
        }
        return upper;
    }
}
