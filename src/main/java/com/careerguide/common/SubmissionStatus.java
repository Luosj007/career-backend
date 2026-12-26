package com.careerguide.common;

import com.careerguide.util.StringUtil;

import java.util.Set;

/**
 * 提交单状态常量。全站统一引用，不再散落字符串字面量。
 */
public final class SubmissionStatus {

    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    private static final Set<String> ALL = Set.of(PENDING, APPROVED, REJECTED);

    private SubmissionStatus() {
    }

    /** 列表筛选值：空表示「全部」返回 null；传了必须是合法状态，避免传错静默查空 */
    public static String filter(String raw) {
        String s = StringUtil.trimToNull(raw);
        if (s == null) {
            return null;
        }
        if (!ALL.contains(s)) {
            throw new BizException(400, "状态只能是 PENDING / APPROVED / REJECTED");
        }
        return s;
    }
}
