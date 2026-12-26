package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.BizException;
import com.careerguide.common.LoginUser;
import com.careerguide.common.PageResult;
import com.careerguide.common.SubmissionStatus;
import com.careerguide.common.SubmitType;
import com.careerguide.common.UserContext;
import com.careerguide.dto.SubmissionVO;
import com.careerguide.dto.SubmitRequest;
import com.careerguide.dto.SubmitResponse;
import com.careerguide.entity.Major;
import com.careerguide.entity.MajorOccupation;
import com.careerguide.entity.Occupation;
import com.careerguide.entity.OccupationSkill;
import com.careerguide.entity.Skill;
import com.careerguide.entity.Submission;
import com.careerguide.mapper.MajorMapper;
import com.careerguide.mapper.MajorOccupationMapper;
import com.careerguide.mapper.OccupationMapper;
import com.careerguide.mapper.OccupationSkillMapper;
import com.careerguide.mapper.SkillAliasMapper;
import com.careerguide.mapper.SkillMapper;
import com.careerguide.mapper.SubmissionMapper;
import com.careerguide.util.AliasUtil;
import com.careerguide.util.DbChecks;
import com.careerguide.util.EnumCheck;
import com.careerguide.util.JsonUtil;
import com.careerguide.util.StringUtil;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 提交业务（学生端）：学生提交补充数据，写进 submission 表等管理员审核。
 *
 * 支持五类提交：MAJOR / OCCUPATION / SKILL / MAJOR_OCCUPATION / OCCUPATION_SKILL。
 * 提交内容一律进 payload（JSON），不直接写正式表——审核通过时才写（两阶段写入）。
 *
 * 校验顺序固定（需求 9.3）：
 *   登录 → 类型 → 依据 → 内容字段 → 正式表重复(409) → 已有待审(409) → 频率(429) → 落库
 */
@Service
public class SubmissionService {

    /** 同一用户对同一实体，24 小时内最多提交几次 */
    private static final int MAX_PER_DAY = 3;

    private final SubmissionMapper submissionMapper;
    private final MajorMapper majorMapper;
    private final OccupationMapper occupationMapper;
    private final SkillMapper skillMapper;
    private final SkillAliasMapper skillAliasMapper;
    private final MajorOccupationMapper majorOccupationMapper;
    private final OccupationSkillMapper occupationSkillMapper;
    private final SubmissionConverter converter;

    public SubmissionService(SubmissionMapper submissionMapper,
                             MajorMapper majorMapper,
                             OccupationMapper occupationMapper,
                             SkillMapper skillMapper,
                             SkillAliasMapper skillAliasMapper,
                             MajorOccupationMapper majorOccupationMapper,
                             OccupationSkillMapper occupationSkillMapper,
                             SubmissionConverter converter) {
        this.submissionMapper = submissionMapper;
        this.majorMapper = majorMapper;
        this.occupationMapper = occupationMapper;
        this.skillMapper = skillMapper;
        this.skillAliasMapper = skillAliasMapper;
        this.majorOccupationMapper = majorOccupationMapper;
        this.occupationSkillMapper = occupationSkillMapper;
        this.converter = converter;
    }

    public SubmitResponse create(SubmitRequest req) {
        LoginUser me = UserContext.requireLogin();

        // 1. 类型（SubmitType.from 内部统一校验合法值）
        SubmitType submitType = SubmitType.from(req.getSubmitType());
        if (req.getTargetId() != null) {
            throw new BizException(400, "暂不支持修改已有数据，本接口只支持新增");
        }

        // 2. 依据：审核判断的核心材料，必填
        String reason = StringUtil.trimToNull(req.getReason());
        if (reason == null) {
            throw new BizException(400, "提交依据不能为空");
        }
        if (reason.length() > 500) {
            throw new BizException(400, "提交依据不能超过 500 字");
        }

        // 3. 内容必须是 JSON 对象
        JsonNode payload = req.getPayload();
        if (payload == null || !payload.isObject()) {
            throw new BizException(400, "提交内容不能为空");
        }

        // 4. 按类型校验内容，同时检查正式表是否已有，返回频率限制键
        String targetKey = validateByType(submitType, payload);

        // 5. 已有待审核的同内容，不必重复排队
        DbChecks.mustBeAbsent(submissionMapper, new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getStatus, SubmissionStatus.PENDING)
                        .eq(Submission::getTargetKey, targetKey),
                "该内容已有待审核的提交，请等待审核结果");

        // 6. 频率限制：同一用户对同一实体 24 小时最多 3 次
        checkFrequency(me.getId(), targetKey);

        // 7. 落库：createdAt 直接赋值，省去插入后再查一次库拿数据库默认值
        Submission s = new Submission();
        s.setSubmitType(submitType.name());
        s.setTargetKey(targetKey);
        s.setPayload(payload.toString());
        s.setReason(reason);
        s.setStatus(SubmissionStatus.PENDING);
        s.setSubmitterId(me.getId());
        s.setCreatedAt(LocalDateTime.now());
        submissionMapper.insert(s);
        return new SubmitResponse(s.getId(), s.getSubmitType(), s.getStatus(), s.getTargetKey(), s.getCreatedAt());
    }

    /** 按提交类型分派校验，返回 targetKey */
    private String validateByType(SubmitType type, JsonNode p) {
        switch (type) {
            case MAJOR:
                return validateMajor(p);
            case OCCUPATION:
                return validateOccupation(p);
            case SKILL:
                return validateSkill(p);
            case MAJOR_OCCUPATION:
                return validateMajorOccupation(p);
            case OCCUPATION_SKILL:
                return validateOccupationSkill(p);
            default:
                throw new BizException(400, "不支持的提交类型");
        }
    }

    /** 新增专业：名称、门类必填；专业代码若填则不能与已有重复 */
    private String validateMajor(JsonNode p) {
        String name = requireText(p, "name", "专业名称", 100);
        requireText(p, "category", "门类", 50);
        optionalText(p, "subCategory", "专业类", 50);
        optionalText(p, "degree", "授予学位", 50);

        DbChecks.mustBeAbsent(majorMapper, new LambdaQueryWrapper<Major>().eq(Major::getName, name),
                "专业「" + name + "」已存在，无需提交");

        String code = JsonUtil.text(p, "code");
        if (code != null) {
            if (code.length() > 20) {
                throw new BizException(400, "专业代码不能超过 20 字");
            }
            DbChecks.mustBeAbsent(majorMapper, new LambdaQueryWrapper<Major>().eq(Major::getCode, code),
                    "专业代码「" + code + "」已被其他专业占用");
        }
        return "major:" + name;
    }

    /** 新增职业：名称、大类必填；门槛若填只能是三档 */
    private String validateOccupation(JsonNode p) {
        String name = requireText(p, "name", "职业名称", 100);
        requireText(p, "category", "职业大类", 50);

        String barrier = JsonUtil.text(p, "barrier");
        if (barrier != null && !EnumCheck.BARRIERS.contains(barrier)) {
            throw new BizException(400, "进入门槛只能是 LOW / MEDIUM / HIGH");
        }

        DbChecks.mustBeAbsent(occupationMapper, new LambdaQueryWrapper<Occupation>().eq(Occupation::getName, name),
                "职业「" + name + "」已存在，无需提交");
        return "occupation:" + name;
    }

    /**
     * 新增技能：名称、分类必填；别名可选但必须全局唯一。
     * 别名要拦两种撞车：撞已有技能名、撞已有别名，否则「检索归一」会失效。
     */
    private String validateSkill(JsonNode p) {
        String name = requireText(p, "name", "技能名称", 100);
        requireText(p, "category", "技能分类", 50);

        DbChecks.mustBeAbsent(skillMapper, new LambdaQueryWrapper<Skill>().eq(Skill::getName, name),
                "技能「" + name + "」已存在，无需提交");

        List<String> aliases = AliasUtil.fromJson(p);
        for (String alias : aliases) {
            if (alias.length() > 100) {
                throw new BizException(400, "别名不能超过 100 字：" + alias);
            }
        }
        if (aliases.size() > AliasUtil.MAX_ALIASES) {
            throw new BizException(400, "别名最多 " + AliasUtil.MAX_ALIASES + " 个");
        }
        AliasUtil.checkAvailable(skillMapper, skillAliasMapper, aliases, null, "");
        return "skill:" + name;
    }

    /** 专业-职业关联：两边必须真实存在，相关度 0-100，同一组合不能重复 */
    private String validateMajorOccupation(JsonNode p) {
        Long majorId = requireId(p, "majorId", "专业 id");
        Long occupationId = requireId(p, "occupationId", "职业 id");
        Integer relevance = JsonUtil.integer(p, "relevance");
        if (relevance == null) {
            throw new BizException(400, "专业相关度不能为空");
        }
        if (relevance < 0 || relevance > 100) {
            throw new BizException(400, "专业相关度必须在 0-100 之间");
        }
        optionalText(p, "remark", "关联说明", 255);

        DbChecks.requireById(majorMapper, majorId, "专业不存在");
        DbChecks.requireById(occupationMapper, occupationId, "职业不存在");
        DbChecks.mustBeAbsent(majorOccupationMapper, new LambdaQueryWrapper<MajorOccupation>()
                        .eq(MajorOccupation::getMajorId, majorId)
                        .eq(MajorOccupation::getOccupationId, occupationId),
                "该专业与职业的关联已存在，无需提交");
        return "major_occ:" + majorId + ":" + occupationId;
    }

    /** 职业-技能关联：两边必须真实存在，requirement 与 weight 有取值约束 */
    private String validateOccupationSkill(JsonNode p) {
        Long occupationId = requireId(p, "occupationId", "职业 id");
        Long skillId = requireId(p, "skillId", "技能 id");

        String requirement = JsonUtil.text(p, "requirement");
        if (requirement != null && !EnumCheck.REQUIREMENTS.contains(requirement)) {
            throw new BizException(400, "要求等级只能是 REQUIRED / BONUS");
        }
        Integer weight = JsonUtil.integer(p, "weight");
        if (weight != null && (weight < 1 || weight > 5)) {
            throw new BizException(400, "重要性权重必须在 1-5 之间");
        }
        optionalText(p, "remark", "说明", 255);

        DbChecks.requireById(occupationMapper, occupationId, "职业不存在");
        DbChecks.requireById(skillMapper, skillId, "技能不存在");
        DbChecks.mustBeAbsent(occupationSkillMapper, new LambdaQueryWrapper<OccupationSkill>()
                        .eq(OccupationSkill::getOccupationId, occupationId)
                        .eq(OccupationSkill::getSkillId, skillId),
                "该职业与技能的关联已存在，无需提交");
        return "occ_skill:" + occupationId + ":" + skillId;
    }

    /** 我的提交：分页查当前登录人的提交单，可按状态筛选，最新的在前 */
    public PageResult<SubmissionVO> pageMine(int page, int size, String status) {
        LoginUser me = UserContext.requireLogin();
        String statusFilter = SubmissionStatus.filter(status);

        Page<Submission> result = submissionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getSubmitterId, me.getId())
                        .eq(statusFilter != null, Submission::getStatus, statusFilter)
                        .orderByDesc(Submission::getCreatedAt)
                        .orderByDesc(Submission::getId));
        List<SubmissionVO> list = result.getRecords().stream()
                .map(s -> converter.toVO(s, null))
                .toList();
        return PageResult.ofList(list, result);
    }

    /** 提交单详情：学生只能看自己的，管理员能看全部 */
    public SubmissionVO detail(Long id) {
        LoginUser me = UserContext.requireLogin();
        Submission s = DbChecks.requireById(submissionMapper, id, "提交单不存在");

        boolean isAdmin = "ADMIN".equals(me.getRole());
        if (!isAdmin && !me.getId().equals(s.getSubmitterId())) {
            throw new BizException(403, "无权查看该提交单");
        }
        return converter.toVO(s, isAdmin ? null : me.getUsername());
    }

    /** 频率限制：同一用户对同一实体 24 小时内最多 3 次 */
    private void checkFrequency(Long submitterId, String targetKey) {
        Long count = submissionMapper.selectCount(new LambdaQueryWrapper<Submission>()
                .eq(Submission::getSubmitterId, submitterId)
                .eq(Submission::getTargetKey, targetKey)
                .ge(Submission::getCreatedAt, LocalDateTime.now().minusHours(24)));
        if (count != null && count >= MAX_PER_DAY) {
            throw new BizException(429, "同一内容 24 小时内最多提交 " + MAX_PER_DAY + " 次，请稍后再试");
        }
    }

    /** 必填文本字段，带最大长度校验 */
    private String requireText(JsonNode p, String field, String label, int maxLen) {
        String v = JsonUtil.text(p, field);
        if (v == null) {
            throw new BizException(400, label + "不能为空");
        }
        if (maxLen > 0 && v.length() > maxLen) {
            throw new BizException(400, label + "不能超过 " + maxLen + " 字");
        }
        return v;
    }

    /** 选填文本字段，只校验长度 */
    private void optionalText(JsonNode p, String field, String label, int maxLen) {
        String v = JsonUtil.text(p, field);
        if (v != null && maxLen > 0 && v.length() > maxLen) {
            throw new BizException(400, label + "不能超过 " + maxLen + " 字");
        }
    }

    /** 必填的正整数 id */
    private Long requireId(JsonNode p, String field, String label) {
        JsonNode v = p.get(field);
        if (v == null || v.isNull() || !v.canConvertToLong() || v.asLong() <= 0) {
            throw new BizException(400, label + "不能为空");
        }
        return v.asLong();
    }
}
