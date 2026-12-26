package com.careerguide.common;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 提交类型枚举：一处定义五类 type 与中文表名，校验分派和审核提示共用。
 */
public enum SubmitType {

    MAJOR("专业"),
    OCCUPATION("职业"),
    SKILL("技能"),
    MAJOR_OCCUPATION("专业-职业关联"),
    OCCUPATION_SKILL("职业-技能关联");

    private final String label;

    SubmitType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 校验并解析提交类型；不认识的值抛 400，并列出全部合法类型 */
    public static SubmitType from(String type) {
        if (type != null) {
            try {
                return valueOf(type.trim());
            } catch (IllegalArgumentException ignored) {
                // 落到下面的统一报错
            }
        }
        String all = Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(" / "));
        throw new BizException(400, "提交类型只能是 " + all);
    }

    /** 写入正式表后给管理员看的提示，如「已写入专业表」 */
    public String successMessage() {
        return "已写入" + label + "表";
    }
}
