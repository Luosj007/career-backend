package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.AdminGuard;
import com.careerguide.common.BizException;
import com.careerguide.common.PageResult;
import com.careerguide.dto.AdminOccupationRowVO;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.OccupationRequest;
import com.careerguide.entity.MajorOccupation;
import com.careerguide.entity.Occupation;
import com.careerguide.entity.OccupationSkill;
import com.careerguide.mapper.MajorOccupationMapper;
import com.careerguide.mapper.OccupationMapper;
import com.careerguide.mapper.OccupationSkillMapper;
import com.careerguide.util.DbChecks;
import com.careerguide.util.EnumCheck;
import com.careerguide.util.StringUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理端职业管理：列表、大类清单、新增、编辑、删除。
 *
 * 删除有两道限制：被专业关联的不让删（学生从专业入口会走到空），
 * 被技能关联的也不让删（职业详情页的技能清单会缺项）。两条都会说清数量。
 */
@Service
public class AdminOccupationService {

    private final OccupationMapper occupationMapper;
    private final MajorOccupationMapper majorOccupationMapper;
    private final OccupationSkillMapper occupationSkillMapper;

    public AdminOccupationService(OccupationMapper occupationMapper,
                                  MajorOccupationMapper majorOccupationMapper,
                                  OccupationSkillMapper occupationSkillMapper) {
        this.occupationMapper = occupationMapper;
        this.majorOccupationMapper = majorOccupationMapper;
        this.occupationSkillMapper = occupationSkillMapper;
    }

    public PageResult<AdminOccupationRowVO> page(int page, int size,
                                                 String keyword, String category, String linked) {
        AdminGuard.require();

        IPage<AdminOccupationRowVO> result = occupationMapper.selectAdminRowPage(
                new Page<>(page, size), StringUtil.trimToNull(keyword), StringUtil.trimToNull(category),
                EnumCheck.optional(linked, EnumCheck.LINKED, "关联状态只能是 yes / no"));
        return PageResult.of(result);
    }

    /** 大类清单（含每类数量），给筛选下拉用 */
    public List<CategoryCountVO> categories() {
        AdminGuard.require();
        return occupationMapper.selectCategories();
    }

    public AdminOccupationRowVO create(OccupationRequest req) {
        AdminGuard.require();
        normalize(req);
        checkRequired(req);
        req.setBarrier(EnumCheck.orDefault(req.getBarrier(), EnumCheck.BARRIERS, "MEDIUM",
                "进入门槛只能是 LOW / MEDIUM / HIGH"));
        checkUniqueName(req.getName(), null);

        Occupation occ = new Occupation();
        apply(req, occ);
        occupationMapper.insert(occ);
        return toRow(occ);
    }

    /** 编辑：用 UpdateWrapper 逐字段 set，null 也要真的写进去（清空定义/职责） */
    public AdminOccupationRowVO update(Long id, OccupationRequest req) {
        AdminGuard.require();
        Occupation occ = DbChecks.requireById(occupationMapper, id, "职业不存在");

        normalize(req);
        checkRequired(req);
        req.setBarrier(EnumCheck.orDefault(req.getBarrier(), EnumCheck.BARRIERS, "MEDIUM",
                "进入门槛只能是 LOW / MEDIUM / HIGH"));
        checkUniqueName(req.getName(), id);

        String barrier = req.getBarrier();
        occupationMapper.update(null, new LambdaUpdateWrapper<Occupation>()
                .eq(Occupation::getId, id)
                .set(Occupation::getCode, req.getCode())
                .set(Occupation::getName, req.getName())
                .set(Occupation::getCategory, req.getCategory())
                .set(Occupation::getBarrier, barrier)
                .set(Occupation::getDefinition, req.getDefinition())
                .set(Occupation::getDuties, req.getDuties()));

        apply(req, occ);
        return toRow(occ);
    }

    public void delete(Long id) {
        AdminGuard.require();
        DbChecks.requireById(occupationMapper, id, "职业不存在");

        long majors = majorOccupationMapper.selectCount(new LambdaQueryWrapper<MajorOccupation>()
                .eq(MajorOccupation::getOccupationId, id));
        if (majors > 0) {
            throw new BizException(409, "该职业已被 " + majors + " 个专业关联，请先在关联管理里解除");
        }

        long skills = occupationSkillMapper.selectCount(new LambdaQueryWrapper<OccupationSkill>()
                .eq(OccupationSkill::getOccupationId, id));
        if (skills > 0) {
            throw new BizException(409, "该职业还要求着 " + skills + " 项技能，请先在关联管理里解除");
        }

        occupationMapper.deleteById(id);
    }

    // ---------- 内部 ----------

    private AdminOccupationRowVO toRow(Occupation occ) {
        AdminOccupationRowVO vo = new AdminOccupationRowVO();
        vo.setId(occ.getId());
        vo.setCode(occ.getCode());
        vo.setName(occ.getName());
        vo.setCategory(occ.getCategory());
        vo.setBarrier(occ.getBarrier());
        vo.setDefinition(occ.getDefinition());
        vo.setDuties(occ.getDuties());
        vo.setSourceType(occ.getSourceType());
        vo.setCreatedAt(occ.getCreatedAt());
        vo.setSkillCount(occupationSkillMapper.selectCount(new LambdaQueryWrapper<OccupationSkill>()
                .eq(OccupationSkill::getOccupationId, occ.getId())).intValue());
        vo.setMajorCount(majorOccupationMapper.selectCount(new LambdaQueryWrapper<MajorOccupation>()
                .eq(MajorOccupation::getOccupationId, occ.getId())).intValue());
        return vo;
    }

    private void apply(OccupationRequest req, Occupation occ) {
        occ.setCode(req.getCode());
        occ.setName(req.getName());
        occ.setCategory(req.getCategory());
        occ.setDefinition(req.getDefinition());
        occ.setDuties(req.getDuties());
    }

    private void normalize(OccupationRequest req) {
        req.setCode(StringUtil.trimToNull(req.getCode()));
        req.setName(StringUtil.trimToNull(req.getName()));
        req.setCategory(StringUtil.trimToNull(req.getCategory()));
        req.setDefinition(StringUtil.trimToNull(req.getDefinition()));
        req.setDuties(StringUtil.trimToNull(req.getDuties()));
    }

    private void checkRequired(OccupationRequest req) {
        if (req.getName() == null) {
            throw new BizException(400, "职业名称不能为空");
        }
        if (req.getCategory() == null) {
            throw new BizException(400, "职业大类不能为空");
        }
    }

    /** name 是唯一索引，提前查一遍给友好提示 */
    private void checkUniqueName(String name, Long excludeId) {
        DbChecks.mustBeAbsent(occupationMapper, new LambdaQueryWrapper<Occupation>()
                        .eq(Occupation::getName, name)
                        .ne(excludeId != null, Occupation::getId, excludeId),
                "职业名称已存在：" + name);
    }
}
