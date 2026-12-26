package com.careerguide.util;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * JSON 取值小工具。
 *
 * 五类提交的 payload 结构各不相同，但「取一个非空字符串」「取一个整数」
 * 这类动作是共通的，集中在这里，避免每个 Service 各写一份。
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    /** 取文本字段：null / 缺失 / 空白 都归为 null，其余去首尾空格 */
    public static String text(JsonNode node, String field) {
        if (node == null) {
            return null;
        }
        JsonNode v = node.get(field);
        if (v == null || v.isNull()) {
            return null;
        }
        String s = v.asText();
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** 取整数字段：不是数字就返回 null，交给调用方决定必填还是可选 */
    public static Integer integer(JsonNode node, String field) {
        if (node == null) {
            return null;
        }
        JsonNode v = node.get(field);
        if (v == null || v.isNull() || !v.isNumber()) {
            return null;
        }
        return v.asInt();
    }

    /** 取长整数字段：用于各种 id */
    public static Long longValue(JsonNode node, String field) {
        if (node == null) {
            return null;
        }
        JsonNode v = node.get(field);
        if (v == null || v.isNull() || !v.canConvertToLong()) {
            return null;
        }
        return v.asLong();
    }
}
