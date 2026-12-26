package com.careerguide.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.careerguide.common.BizException;
import com.careerguide.entity.Skill;
import com.careerguide.entity.SkillAlias;
import com.careerguide.mapper.SkillAliasMapper;
import com.careerguide.mapper.SkillMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 技能别名工具：JSON/集合清洗去重、可用性校验集中在这里，供管理端增改与学生提交共用。
 */
public final class AliasUtil {

    public static final int MAX_ALIASES = 10;

    private AliasUtil() {
    }

    /** 从 payload 的 aliases 数组解析并去重；不是数组时抛 400 */
    public static List<String> fromJson(JsonNode payload) {
        JsonNode arr = payload.get("aliases");
        if (arr == null || arr.isNull()) {
            return new ArrayList<>();
        }
        if (!arr.isArray()) {
            throw new BizException(400, "aliases 必须是字符串数组");
        }
        List<String> raw = new ArrayList<>();
        for (JsonNode a : arr) {
            if (a != null && !a.isNull()) {
                raw.add(a.asText());
            }
        }
        return clean(raw);
    }

    /** 去空白、trim、按原顺序去重 */
    public static List<String> clean(Collection<String> raw) {
        Set<String> out = new LinkedHashSet<>();
        if (raw != null) {
            for (String a : raw) {
                String t = StringUtil.trimToNull(a);
                if (t != null) {
                    out.add(t);
                }
            }
        }
        return new ArrayList<>(out);
    }

    /**
     * 校验别名可用：既不能等于已有技能名，也不能被别的技能占用。
     *
     * @param selfSkillId 编辑技能时传自己的 id 排除自己；新增/提交传 null
     * @param tipSuffix   额外提示尾巴，如审核写入时的「，请驳回该提交」，平时传空串
     */
    public static void checkAvailable(SkillMapper skillMapper, SkillAliasMapper skillAliasMapper,
                                      List<String> aliases, Long selfSkillId, String tipSuffix) {
        for (String alias : aliases) {
            DbChecks.mustBeAbsent(skillMapper, new LambdaQueryWrapper<Skill>()
                            .eq(Skill::getName, alias)
                            .ne(selfSkillId != null, Skill::getId, selfSkillId),
                    "别名「" + alias + "」与已有技能名称重复" + tipSuffix);

            DbChecks.mustBeAbsent(skillAliasMapper, new LambdaQueryWrapper<SkillAlias>()
                            .eq(SkillAlias::getAlias, alias)
                            .ne(selfSkillId != null, SkillAlias::getSkillId, selfSkillId),
                    "别名「" + alias + "」已被其他技能占用" + tipSuffix);
        }
    }
}
