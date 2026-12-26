package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.AdminGuard;
import com.careerguide.common.BizException;
import com.careerguide.common.PageResult;
import com.careerguide.dto.LinkOptionVO;
import com.careerguide.dto.LinkOptionsVO;
import com.careerguide.dto.LinkStatsVO;
import com.careerguide.dto.MajorOccupationRequest;
import com.careerguide.dto.MajorOccupationRowVO;
import com.careerguide.dto.OccupationSkillRequest;
import com.careerguide.dto.OccupationSkillRowVO;
import com.careerguide.entity.Major;
import com.careerguide.entity.MajorOccupation;
import com.careerguide.entity.Occupation;
import com.careerguide.entity.OccupationSkill;
import com.careerguide.entity.Skill;
import com.careerguide.mapper.MajorMapper;
import com.careerguide.mapper.MajorOccupationMapper;
import com.careerguide.mapper.OccupationMapper;
import com.careerguide.mapper.OccupationSkillMapper;
import com.careerguide.mapper.SkillMapper;
import com.careerguide.util.DbChecks;
import com.careerguide.util.EnumCheck;
import com.careerguide.util.StringUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端关联管理：专业—职业、职业—技能两组关联的查改增删。
 *
 * 两张关联表结构不同（一边是相关度，一边是要求等级 + 权重），
 * 所以各写一套读写；共同点是：
 *   · 关联双方一旦建立就不许在编辑里改，避免撞唯一索引（删了重建更清楚）
 *   · 编辑用 UpdateWrapper 逐字段 set，用户清空备注时要能真的写回 null
 */
@Service
public class AdminLinkService {

    private final MajorOccupationMapper majorOccupationMapper;
    private final OccupationSkillMapper occupationSkillMapper;
    private final MajorMapper majorMapper;
    private final OccupationMapper occupationMapper;
    private final SkillMapper skillMapper;

    public AdminLinkService(MajorOccupationMapper majorOccupationMapper,
                            OccupationSkillMapper occupationSkillMapper,
                            MajorMapper majorMapper,
                            OccupationMapper occupationMapper,
                            SkillMapper skillMapper) {
        this.majorOccupationMapper = majorOccupationMapper;
        this.occupationSkillMapper = occupationSkillMapper;
        this.majorMapper = majorMapper;
        this.occupationMapper = occupationMapper;
        this.skillMapper = skillMapper;
    }

    // ============================================================
    // 公共：统计与候选项
    // ============================================================

    public LinkStatsVO stats() {
        AdminGuard.require();
        return new LinkStatsVO(
                majorOccupationMapper.selectCount(null),
                occupationSkillMapper.selectCount(null));
    }

    /** 三个下拉的候选：专业、职业、技能，外加各自的分类说明 */
    public LinkOptionsVO options() {
        AdminGuard.require();

        LinkOptionsVO vo = new LinkOptionsVO();

        List<LinkOptionVO> majors = new ArrayList<>();
        for (Major m : majorMapper.selectList(new LambdaQueryWrapper<Major>().orderByAsc(Major::getId))) {
            majors.add(new LinkOptionVO(m.getId(), m.getName(), m.getCategory()));
        }
        vo.setMajors(majors);

        List<LinkOptionVO> occupations = new ArrayList<>();
        for (Occupation o : occupationMapper.selectList(
                new LambdaQueryWrapper<Occupation>().orderByAsc(Occupation::getId))) {
            occupations.add(new LinkOptionVO(o.getId(), o.getName(), o.getCategory()));
        }
        vo.setOccupations(occupations);

        List<LinkOptionVO> skills = new ArrayList<>();
        for (Skill s : skillMapper.selectList(new LambdaQueryWrapper<Skill>().orderByAsc(Skill::getId))) {
            skills.add(new LinkOptionVO(s.getId(), s.getName(), s.getCategory()));
        }
        vo.setSkills(skills);

        return vo;
    }

    // ============================================================
    // 专业—职业
    // ============================================================

    public PageResult<MajorOccupationRowVO> majorPage(int page, int size,
                                                      Long majorId, Long occupationId, String sourceType) {
        AdminGuard.require();

        IPage<MajorOccupationRowVO> result = majorOccupationMapper.selectRowPage(
                new Page<>(page, size), majorId, occupationId, sourceFilter(sourceType));
        return PageResult.of(result);
    }

    @Transactional
    public MajorOccupationRowVO createMajorLink(MajorOccupationRequest req) {
        AdminGuard.require();

        if (req.getMajorId() == null || req.getOccupationId() == null) {
            throw new BizException(400, "请选择专业和职业");
        }
        Major major = DbChecks.requireById(majorMapper, req.getMajorId(), "专业不存在");
        Occupation occupation = DbChecks.requireById(occupationMapper, req.getOccupationId(), "职业不存在");

        DbChecks.mustBeAbsent(majorOccupationMapper, new LambdaQueryWrapper<MajorOccupation>()
                        .eq(MajorOccupation::getMajorId, req.getMajorId())
                        .eq(MajorOccupation::getOccupationId, req.getOccupationId()),
                "「" + major.getName() + "」与「" + occupation.getName() + "」的关联已存在");

        MajorOccupation mo = new MajorOccupation();
        mo.setMajorId(req.getMajorId());
        mo.setOccupationId(req.getOccupationId());
        mo.setRelevance(checkRelevance(req.getRelevance()));
        mo.setRemark(StringUtil.trimToNull(req.getRemark()));
        mo.setSourceType(source(req.getSourceType()));
        majorOccupationMapper.insert(mo);

        return majorRow(mo, major, occupation);
    }

    @Transactional
    public MajorOccupationRowVO updateMajorLink(Long id, MajorOccupationRequest req) {
        AdminGuard.require();

        MajorOccupation mo = DbChecks.requireById(majorOccupationMapper, id, "关联不存在");

        Integer relevance = checkRelevance(req.getRelevance());
        String remark = StringUtil.trimToNull(req.getRemark());
        String source = source(req.getSourceType());

        // 两端不可改，只更新三个属性；remark 允许清空，所以用 set 而不是 updateById
        majorOccupationMapper.update(null, new LambdaUpdateWrapper<MajorOccupation>()
                .eq(MajorOccupation::getId, id)
                .set(MajorOccupation::getRelevance, relevance)
                .set(MajorOccupation::getRemark, remark)
                .set(MajorOccupation::getSourceType, source));

        Major major = majorMapper.selectById(mo.getMajorId());
        Occupation occupation = occupationMapper.selectById(mo.getOccupationId());
        mo.setRelevance(relevance);
        mo.setRemark(remark);
        mo.setSourceType(source);
        return majorRow(mo, major, occupation);
    }

    @Transactional
    public void deleteMajorLink(Long id) {
        AdminGuard.require();
        DbChecks.requireById(majorOccupationMapper, id, "关联不存在");
        majorOccupationMapper.deleteById(id);
    }

    // ============================================================
    // 职业—技能
    // ============================================================

    public PageResult<OccupationSkillRowVO> skillPage(int page, int size,
                                                      Long occupationId, Long skillId, String sourceType) {
        AdminGuard.require();

        IPage<OccupationSkillRowVO> result = occupationSkillMapper.selectRowPage(
                new Page<>(page, size), occupationId, skillId, sourceFilter(sourceType));
        return PageResult.of(result);
    }

    @Transactional
    public OccupationSkillRowVO createSkillLink(OccupationSkillRequest req) {
        AdminGuard.require();

        if (req.getOccupationId() == null || req.getSkillId() == null) {
            throw new BizException(400, "请选择职业和技能");
        }
        Occupation occupation = DbChecks.requireById(occupationMapper, req.getOccupationId(), "职业不存在");
        Skill skill = DbChecks.requireById(skillMapper, req.getSkillId(), "技能不存在");

        DbChecks.mustBeAbsent(occupationSkillMapper, new LambdaQueryWrapper<OccupationSkill>()
                        .eq(OccupationSkill::getOccupationId, req.getOccupationId())
                        .eq(OccupationSkill::getSkillId, req.getSkillId()),
                "「" + occupation.getName() + "」已要求「" + skill.getName() + "」");

        OccupationSkill os = new OccupationSkill();
        os.setOccupationId(req.getOccupationId());
        os.setSkillId(req.getSkillId());
        os.setRequirement(requirement(req.getRequirement()));
        os.setWeight(checkWeight(req.getWeight()));
        os.setRemark(StringUtil.trimToNull(req.getRemark()));
        os.setSourceType(source(req.getSourceType()));
        occupationSkillMapper.insert(os);

        return skillRow(os, occupation, skill);
    }

    @Transactional
    public OccupationSkillRowVO updateSkillLink(Long id, OccupationSkillRequest req) {
        AdminGuard.require();

        OccupationSkill os = DbChecks.requireById(occupationSkillMapper, id, "关联不存在");

        String requirement = requirement(req.getRequirement());
        Integer weight = checkWeight(req.getWeight());
        String remark = StringUtil.trimToNull(req.getRemark());
        String source = source(req.getSourceType());

        occupationSkillMapper.update(null, new LambdaUpdateWrapper<OccupationSkill>()
                .eq(OccupationSkill::getId, id)
                .set(OccupationSkill::getRequirement, requirement)
                .set(OccupationSkill::getWeight, weight)
                .set(OccupationSkill::getRemark, remark)
                .set(OccupationSkill::getSourceType, source));

        Occupation occupation = occupationMapper.selectById(os.getOccupationId());
        Skill skill = skillMapper.selectById(os.getSkillId());
        os.setRequirement(requirement);
        os.setWeight(weight);
        os.setRemark(remark);
        os.setSourceType(source);
        return skillRow(os, occupation, skill);
    }

    @Transactional
    public void deleteSkillLink(Long id) {
        AdminGuard.require();
        DbChecks.requireById(occupationSkillMapper, id, "关联不存在");
        occupationSkillMapper.deleteById(id);
    }

    // ============================================================
    // 内部
    // ============================================================

    private MajorOccupationRowVO majorRow(MajorOccupation mo, Major major, Occupation occupation) {
        MajorOccupationRowVO vo = new MajorOccupationRowVO();
        vo.setId(mo.getId());
        vo.setMajorId(mo.getMajorId());
        vo.setMajorName(major != null ? major.getName() : null);
        vo.setMajorCategory(major != null ? major.getCategory() : null);
        vo.setOccupationId(mo.getOccupationId());
        vo.setOccupationName(occupation != null ? occupation.getName() : null);
        vo.setOccupationBarrier(occupation != null ? occupation.getBarrier() : null);
        vo.setRelevance(mo.getRelevance());
        vo.setRemark(mo.getRemark());
        vo.setSourceType(mo.getSourceType());
        return vo;
    }

    private OccupationSkillRowVO skillRow(OccupationSkill os, Occupation occupation, Skill skill) {
        OccupationSkillRowVO vo = new OccupationSkillRowVO();
        vo.setId(os.getId());
        vo.setOccupationId(os.getOccupationId());
        vo.setOccupationName(occupation != null ? occupation.getName() : null);
        vo.setSkillId(os.getSkillId());
        vo.setSkillName(skill != null ? skill.getName() : null);
        vo.setSkillCategory(skill != null ? skill.getCategory() : null);
        vo.setRequirement(os.getRequirement());
        vo.setWeight(os.getWeight());
        vo.setRemark(os.getRemark());
        vo.setSourceType(os.getSourceType());
        return vo;
    }

    private Integer checkRelevance(Integer relevance) {
        if (relevance == null) {
            throw new BizException(400, "请填写相关度");
        }
        if (relevance < 0 || relevance > 100) {
            throw new BizException(400, "相关度需在 0-100 之间");
        }
        return relevance;
    }

    private Integer checkWeight(Integer weight) {
        if (weight == null) {
            throw new BizException(400, "请填写权重");
        }
        if (weight < 1 || weight > 5) {
            throw new BizException(400, "权重需在 1-5 之间");
        }
        return weight;
    }

    /**
     * 筛选来源：空表示「全部」；传了就必须是已知枚举，
     * 否则静默返回空列表会让人以为「真的没有 REPORT 数据」。
     */
    private String sourceFilter(String raw) {
        return EnumCheck.orDefault(raw, EnumCheck.SOURCES, null, "未知的数据来源：" + raw);
    }

    private String source(String raw) {
        return EnumCheck.orDefault(raw, EnumCheck.SOURCES, "OFFICIAL", "未知的数据来源：" + raw);
    }

    private String requirement(String raw) {
        return EnumCheck.orDefault(raw, EnumCheck.REQUIREMENTS, "REQUIRED", "未知的要求等级：" + raw);
    }
}
