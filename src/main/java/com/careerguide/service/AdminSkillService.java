package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.careerguide.common.AdminGuard;
import com.careerguide.common.BizException;
import com.careerguide.common.PageResult;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.SkillRequest;
import com.careerguide.dto.SkillRowVO;
import com.careerguide.entity.OccupationSkill;
import com.careerguide.entity.Skill;
import com.careerguide.entity.SkillAlias;
import com.careerguide.mapper.OccupationSkillMapper;
import com.careerguide.mapper.SkillAliasMapper;
import com.careerguide.mapper.SkillMapper;
import com.careerguide.util.AliasUtil;
import com.careerguide.util.DbChecks;
import com.careerguide.util.StringUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端技能管理：列表、分类清单、新增、编辑、删除。
 *
 * 读接口直接复用 SkillService（它已经把 GROUP_CONCAT 的别名串拆成了 List）；
 * 写接口这边负责别名冲突校验和全量替换。
 */
@Service
public class AdminSkillService {

    private final SkillService skillService;
    private final SkillMapper skillMapper;
    private final SkillAliasMapper skillAliasMapper;
    private final OccupationSkillMapper occupationSkillMapper;

    public AdminSkillService(SkillService skillService,
                             SkillMapper skillMapper,
                             SkillAliasMapper skillAliasMapper,
                             OccupationSkillMapper occupationSkillMapper) {
        this.skillService = skillService;
        this.skillMapper = skillMapper;
        this.skillAliasMapper = skillAliasMapper;
        this.occupationSkillMapper = occupationSkillMapper;
    }

    public PageResult<SkillRowVO> page(int page, int size, String keyword, String category) {
        AdminGuard.require();
        return skillService.page(page, size, StringUtil.trimToNull(keyword), StringUtil.trimToNull(category));
    }

    public List<CategoryCountVO> categories() {
        AdminGuard.require();
        return skillService.categories();
    }

    @Transactional
    public SkillRowVO create(SkillRequest req) {
        AdminGuard.require();
        normalize(req);
        checkRequired(req);
        checkUniqueName(req.getName(), null);

        List<String> aliases = cleanAliases(req.getAliases());
        checkAliases(aliases, null);

        Skill skill = new Skill();
        apply(req, skill);
        skillMapper.insert(skill);
        insertAliases(skill.getId(), aliases);

        return toRow(skill, aliases);
    }

    /**
     * 编辑：别名按「全量替换」处理——传什么就是什么，没传等于清空。
     * 先校验再删旧插新，任何一步失败整个事务回滚，不会出现别名只换了一半。
     */
    @Transactional
    public SkillRowVO update(Long id, SkillRequest req) {
        AdminGuard.require();
        Skill skill = DbChecks.requireById(skillMapper, id, "技能不存在");

        normalize(req);
        checkRequired(req);
        checkUniqueName(req.getName(), id);

        List<String> aliases = cleanAliases(req.getAliases());
        checkAliases(aliases, id);

        skillMapper.update(null, new LambdaUpdateWrapper<Skill>()
                .eq(Skill::getId, id)
                .set(Skill::getName, req.getName())
                .set(Skill::getCategory, req.getCategory())
                .set(Skill::getDescription, req.getDescription()));

        skillAliasMapper.delete(new LambdaQueryWrapper<SkillAlias>().eq(SkillAlias::getSkillId, id));
        insertAliases(id, aliases);

        apply(req, skill);
        return toRow(skill, aliases);
    }

    @Transactional
    public void delete(Long id) {
        AdminGuard.require();
        DbChecks.requireById(skillMapper, id, "技能不存在");

        long used = occupationSkillMapper.selectCount(new LambdaQueryWrapper<OccupationSkill>()
                .eq(OccupationSkill::getSkillId, id));
        if (used > 0) {
            throw new BizException(409, "该技能已被 " + used + " 个职业要求，请先在关联管理里解除");
        }

        // 没有职业要求了，别名是技能的附属数据，一起删
        skillAliasMapper.delete(new LambdaQueryWrapper<SkillAlias>().eq(SkillAlias::getSkillId, id));
        skillMapper.deleteById(id);
    }

    // ---------- 内部 ----------

    private SkillRowVO toRow(Skill skill, List<String> aliases) {
        SkillRowVO vo = new SkillRowVO();
        vo.setId(skill.getId());
        vo.setName(skill.getName());
        vo.setCategory(skill.getCategory());
        vo.setDescription(skill.getDescription());
        vo.setSourceType(skill.getSourceType());
        vo.setAliases(new ArrayList<>(aliases));
        vo.setOccupationCount(occupationSkillMapper.selectCount(new LambdaQueryWrapper<OccupationSkill>()
                .eq(OccupationSkill::getSkillId, skill.getId())).intValue());
        return vo;
    }

    private void checkAliases(List<String> aliases, Long selfId) {
        AliasUtil.checkAvailable(skillMapper, skillAliasMapper, aliases, selfId, "");
    }

    /** 去空、去重；超过上限直接拒绝，避免一个技能挂几十个同义词 */
    private List<String> cleanAliases(List<String> raw) {
        List<String> out = AliasUtil.clean(raw);
        if (out.size() > AliasUtil.MAX_ALIASES) {
            throw new BizException(400, "别名最多 " + AliasUtil.MAX_ALIASES + " 个");
        }
        return out;
    }

    private void insertAliases(Long skillId, List<String> aliases) {
        for (String alias : aliases) {
            SkillAlias sa = new SkillAlias();
            sa.setSkillId(skillId);
            sa.setAlias(alias);
            skillAliasMapper.insert(sa);
        }
    }

    private void apply(SkillRequest req, Skill skill) {
        skill.setName(req.getName());
        skill.setCategory(req.getCategory());
        skill.setDescription(req.getDescription());
    }

    private void normalize(SkillRequest req) {
        req.setName(StringUtil.trimToNull(req.getName()));
        req.setCategory(StringUtil.trimToNull(req.getCategory()));
        req.setDescription(StringUtil.trimToNull(req.getDescription()));
    }

    private void checkRequired(SkillRequest req) {
        if (req.getName() == null) {
            throw new BizException(400, "技能名称不能为空");
        }
        if (req.getCategory() == null) {
            throw new BizException(400, "技能分类不能为空");
        }
    }

    private void checkUniqueName(String name, Long excludeId) {
        DbChecks.mustBeAbsent(skillMapper, new LambdaQueryWrapper<Skill>()
                        .eq(Skill::getName, name)
                        .ne(excludeId != null, Skill::getId, excludeId),
                "技能名称已存在：" + name);
    }
}
