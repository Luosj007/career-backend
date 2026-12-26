package com.careerguide.util;

/**
 * 字符串小工具。
 */
public final class StringUtil {

    private StringUtil() {
    }

    /** 去首尾空格；null 或全空白统一归为 null（库里没有「空字符串」，只有「没填」） */
    public static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
