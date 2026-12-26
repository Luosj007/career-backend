package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.careerguide.common.BizException;
import com.careerguide.common.SubmitType;
import com.careerguide.entity.Major;
import com.careerguide.entity.MajorOccupation;
import com.careerguide.entity.Occupation;
import com.careerguide.entity.OccupationSkill;
import com.careerguide.entity.Skill;
import com.careerguide.entity.SkillAlias;
import com.careerguide.mapper.MajorMapper;
import com.careerguide.mapper.MajorOccupationMapper;
import com.careerguide.mapper.OccupationMapper;
import com.careerguide.mapper.OccupationSkillMapper;
import com.careerguide.mapper.SkillAliasMapper;
import com.careerguide.mapper.SkillMapper;
import com.careerguide.util.AliasUtil;
import com.careerguide.util.DbChecks;
import com.careerguide.util.JsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 审核通过时的「写正式表」执行器。
 *
 * 「审核流程」（校验状态、改状态、记日志、管事务）和「payload 怎么落到五张不同的表」分开，
 * 调用方必须保证在事务里——这里只管写，不管回滚。
 */
@Component
public class SubmissionWriter {

    private final MajorMapper majorMapper;
    private final OccupationMapper occupationMapper;
    private final SkillMapper skillMapper;
    private final SkillAliasMapper skillAliasMapper;
    private final MajorOccupationMapper majorOccupationMapper;
    private final OccupationSkillMapper occupationSkillMapper;

    public SubmissionWriter(MajorMapper majorMapper,
                            OccupationMapper occupationMapper,
                            SkillMapper skillMapper,
                            SkillAliasMapper skillAliasMapper,
                            MajorOccupationMapper majorOccupationMapper,
                            OccupationSkillMapper occupationSkillMapper) {
        this.majorMapper = majorMapper;
        this.occupationMapper = occupationMapper;
        this.skillMapper = skillMapper;
        this.skillAliasMapper = skillAliasMapper;
        this.majorOccupationMapper = majorOccupationMapper;
        this.occupationSkillMapper = occupationSkillMapper;
    }

    /**
     * 按提交类型把 payload 写进对应的正式表，返回新记录 id。
     * 所有写入的数据 source_type 都标 USER，用于和官方数据区分。
     */
    public Long write(String type, JsonNode p) {
        switch (SubmitType.from(type)) {
            case MAJOR:
                return writeMajor(p);
            case OCCUPATION:
                return writeOccupation(p);
            case SKILL:
                return writeSkill(p);
            case MAJOR_OCCUPATION:
                return writeMajorOccupation(p);
            case OCCUPATION_SKILL:
                return writeOccupationSkill(p);
            default:
                throw new BizException(400, "不支持的提交类型");
        }
    }

    private Long writeMajor(JsonNode p) {
        String name = require(p, "name", "专业名称");
        String category = require(p, "category", "门类");

        DbChecks.mustBeAbsent(majorMapper, new LambdaQueryWrapper<Major>().eq(Major::getName, name),
                "专业「" + name + "」已存在，可能是审核期间被他人录入，请驳回该提交");

        String code = JsonUtil.text(p, "code");
        if (code != null) {
            DbChecks.mustBeAbsent(majorMapper, new LambdaQueryWrapper<Major>().eq(Major::getCode, code),
                    "专业代码「" + code + "」已被其他专业占用，请驳回该提交");
        }

        Major m = new Major();
        m.setName(name);
        m.setCode(code);
        m.setCategory(category);
        m.setSubCategory(JsonUtil.text(p, "subCategory"));
        m.setDegree(JsonUtil.text(p, "degree"));
        m.setDescription(JsonUtil.text(p, "description"));
        m.setSourceType("USER");
        try {
            majorMapper.insert(m);
        } catch (DuplicateKeyException e) {
            throw new BizException(409, "专业「" + name + "」或专业代码已存在，请驳回该提交");
        }
        return m.getId();
    }

    private Long writeOccupation(JsonNode p) {
        String name = require(p, "name", "职业名称");
        String category = require(p, "category", "职业大类");

        DbChecks.mustBeAbsent(occupationMapper, new LambdaQueryWrapper<Occupation>().eq(Occupation::getName, name),
                "职业「" + name + "」已存在，可能是审核期间被他人录入，请驳回该提交");

        Occupation o = new Occupation();
        o.setName(name);
        o.setCategory(category);
        o.setDefinition(JsonUtil.text(p, "definition"));
        o.setDuties(JsonUtil.text(p, "duties"));
        o.setBarrier(defaultOr(JsonUtil.text(p, "barrier"), "MEDIUM"));
        o.setCode(JsonUtil.text(p, "code"));
        o.setSourceType("USER");

        try {
            occupationMapper.insert(o);
        } catch (DuplicateKeyException e) {
            throw new BizException(409, "职业「" + name + "」已存在，请驳回该提交");
        }
        return o.getId();
    }

    /** 写技能 + 它的别名。别名撞车必须失败并整体回滚，不能只插一半 */
    private Long writeSkill(JsonNode p) {
        String name = require(p, "name", "技能名称");
        String category = require(p, "category", "技能分类");

        DbChecks.mustBeAbsent(skillMapper, new LambdaQueryWrapper<Skill>().eq(Skill::getName, name),
                "技能「" + name + "」已存在，可能是审核期间被他人录入，请驳回该提交");

        // 提交到审核之间别名可能已被占用，写库前再查一次
        List<String> aliases = AliasUtil.fromJson(p);
        AliasUtil.checkAvailable(skillMapper, skillAliasMapper, aliases, null, "，请驳回该提交");

        Skill sk = new Skill();
        sk.setName(name);
        sk.setCategory(category);
        sk.setDescription(JsonUtil.text(p, "description"));
        sk.setSourceType("USER");
        try {
            skillMapper.insert(sk);
        } catch (DuplicateKeyException e) {
            throw new BizException(409, "技能「" + name + "」已存在，请驳回该提交");
        }

        for (String alias : aliases) {
            SkillAlias sa = new SkillAlias();
            sa.setSkillId(sk.getId());
            sa.setAlias(alias);
            try {
                skillAliasMapper.insert(sa);
            } catch (DuplicateKeyException e) {
                throw new BizException(409, "别名「" + alias + "」已被占用，请驳回该提交");
            }
        }
        return sk.getId();
    }

    private Long writeMajorOccupation(JsonNode p) {
        Long majorId = requireLong(p, "majorId", "专业 id");
        Long occupationId = requireLong(p, "occupationId", "职业 id");
        Integer relevance = JsonUtil.integer(p, "relevance");
        if (relevance == null) {
            throw new BizException(400, "提交内容缺少专业相关度");
        }

        DbChecks.requireById(majorMapper, majorId, "专业不存在，可能已被删除");
        DbChecks.requireById(occupationMapper, occupationId, "职业不存在，可能已被删除");
        DbChecks.mustBeAbsent(majorOccupationMapper, new LambdaQueryWrapper<MajorOccupation>()
                        .eq(MajorOccupation::getMajorId, majorId)
                        .eq(MajorOccupation::getOccupationId, occupationId),
                "该专业与职业的关联已存在，可能是审核期间被他人录入，请驳回该提交");

        MajorOccupation mo = new MajorOccupation();
        mo.setMajorId(majorId);
        mo.setOccupationId(occupationId);
        mo.setRelevance(relevance);
        mo.setRemark(JsonUtil.text(p, "remark"));
        mo.setSourceType("USER");
        try {
            majorOccupationMapper.insert(mo);
        } catch (DuplicateKeyException e) {
            throw new BizException(409, "该专业与职业的关联已存在，请驳回该提交");
        }
        return mo.getId();
    }

    private Long writeOccupationSkill(JsonNode p) {
        Long occupationId = requireLong(p, "occupationId", "职业 id");
        Long skillId = requireLong(p, "skillId", "技能 id");

        DbChecks.requireById(occupationMapper, occupationId, "职业不存在，可能已被删除");
        DbChecks.requireById(skillMapper, skillId, "技能不存在，可能已被删除");
        DbChecks.mustBeAbsent(occupationSkillMapper, new LambdaQueryWrapper<OccupationSkill>()
                        .eq(OccupationSkill::getOccupationId, occupationId)
                        .eq(OccupationSkill::getSkillId, skillId),
                "该职业与技能的关联已存在，可能是审核期间被他人录入，请驳回该提交");

        OccupationSkill os = new OccupationSkill();
        os.setOccupationId(occupationId);
        os.setSkillId(skillId);
        os.setRequirement(defaultOr(JsonUtil.text(p, "requirement"), "REQUIRED"));
        os.setWeight(defaultOr(JsonUtil.integer(p, "weight"), 3));
        os.setRemark(JsonUtil.text(p, "remark"));
        os.setSourceType("USER");
        try {
            occupationSkillMapper.insert(os);
        } catch (DuplicateKeyException e) {
            throw new BizException(409, "该职业与技能的关联已存在，请驳回该提交");
        }
        return os.getId();
    }

    private String require(JsonNode p, String field, String label) {
        String v = JsonUtil.text(p, field);
        if (v == null) {
            throw new BizException(400, "提交内容缺少" + label);
        }
        return v;
    }

    private Long requireLong(JsonNode p, String field, String label) {
        Long v = JsonUtil.longValue(p, field);
        if (v == null || v <= 0) {
            throw new BizException(400, "提交内容缺少" + label);
        }
        return v;
    }

    private <T> T defaultOr(T value, T fallback) {
        return value == null ? fallback : value;
    }
}
