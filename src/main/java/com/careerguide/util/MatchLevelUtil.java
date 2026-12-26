package com.careerguide.util;

/**
 * 匹配等级判定（需求 4.1）：根据「专业相关度 + 职业门槛」两维划分四档。
 * 纯函数，独立成工具类，便于写单元测试、答辩现场演示。
 */
public class MatchLevelUtil {

    private MatchLevelUtil() {
    }

    /**
     * @param relevance 专业—职业相关度 0-100
     * @param barrier   职业进入门槛：LOW / MEDIUM / HIGH
     * @return 高匹配 / 中匹配 / 低匹配 / 关联度低
     */
    public static String of(int relevance, String barrier) {
        boolean highRelevance = relevance >= 70;
        boolean highBarrier = "HIGH".equals(barrier);

        if (highRelevance && highBarrier) {
            return "高匹配";
        }
        if (highRelevance) {
            return "中匹配";
        }
        if (highBarrier) {
            return "低匹配";
        }
        return "关联度低";
    }
}
