package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.AdminGuard;
import com.careerguide.common.BizException;
import com.careerguide.common.PageResult;
import com.careerguide.dto.MajorCategoryVO;
import com.careerguide.dto.MajorRequest;
import com.careerguide.dto.MajorRowVO;
import com.careerguide.entity.Major;
import com.careerguide.entity.MajorOccupation;
import com.careerguide.mapper.MajorMapper;
import com.careerguide.mapper.MajorOccupationMapper;
import com.careerguide.util.DbChecks;
import com.careerguide.util.StringUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端专业管理：列表、门类清单、新增、编辑、删除。
 *
 * 删除前先数一遍 major_occupation：有对口职业就不让删，
 * 否则那个职业会从所有专业入口里消失，变成孤立数据。
 */
@Service
public class AdminMajorService {

    private final MajorMapper majorMapper;
    private final MajorOccupationMapper majorOccupationMapper;

    public AdminMajorService(MajorMapper majorMapper, MajorOccupationMapper majorOccupationMapper) {
        this.majorMapper = majorMapper;
        this.majorOccupationMapper = majorOccupationMapper;
    }

    public PageResult<MajorRowVO> page(int page, int size, String keyword, String category, String subCategory) {
        AdminGuard.require();

        IPage<MajorRowVO> result = majorMapper.selectRowPage(
                new Page<>(page, size),
                StringUtil.trimToNull(keyword),
                StringUtil.trimToNull(category),
                StringUtil.trimToNull(subCategory));
        return PageResult.of(result);
    }

    /** 门类 + 下属专业类，给「门类 / 专业类」两个联动下拉用 */
    public List<MajorCategoryVO> categories() {
        AdminGuard.require();

        // 只取两列做分组，比先查全表再在内存里筛更省
        List<Major> rows = majorMapper.selectList(new LambdaQueryWrapper<Major>()
                .select(Major::getCategory, Major::getSubCategory)
                .groupBy(Major::getCategory, Major::getSubCategory)
                .orderByAsc(Major::getCategory));

        Map<String, List<String>> grouped = new LinkedHashMap<>();
        for (Major m : rows) {
            List<String> subs = grouped.computeIfAbsent(m.getCategory(), k -> new ArrayList<>());
            if (m.getSubCategory() != null && !m.getSubCategory().isBlank()) {
                subs.add(m.getSubCategory());
            }
        }

        List<MajorCategoryVO> list = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            list.add(new MajorCategoryVO(entry.getKey(), entry.getValue()));
        }
        return list;
    }

    public MajorRowVO create(MajorRequest req) {
        AdminGuard.require();
        normalize(req);
        checkRequired(req);
        checkUnique(req, null);

        Major major = new Major();
        apply(req, major);
        majorMapper.insert(major);
        return toRow(major);
    }

    /**
     * 编辑：用 UpdateWrapper 逐字段 set。
     * updateById 把 null 当「不修改」，用户清空专业类/学位后旧值会残留。
     */
    public MajorRowVO update(Long id, MajorRequest req) {
        AdminGuard.require();
        Major major = DbChecks.requireById(majorMapper, id, "专业不存在");

        normalize(req);
        checkRequired(req);
        checkUnique(req, id);

        majorMapper.update(null, new LambdaUpdateWrapper<Major>()
                .eq(Major::getId, id)
                .set(Major::getCode, req.getCode())
                .set(Major::getName, req.getName())
                .set(Major::getCategory, req.getCategory())
                .set(Major::getSubCategory, req.getSubCategory())
                .set(Major::getDegree, req.getDegree())
                .set(Major::getDescription, req.getDescription()));

        apply(req, major);
        return toRow(major);
    }

    public void delete(Long id) {
        AdminGuard.require();
        DbChecks.requireById(majorMapper, id, "专业不存在");

        long links = majorOccupationMapper.selectCount(
                new LambdaQueryWrapper<MajorOccupation>().eq(MajorOccupation::getMajorId, id));
        if (links > 0) {
            throw new BizException(409, "该专业已关联 " + links + " 个职业，请先在关联管理里解除");
        }

        majorMapper.deleteById(id);
    }

    // ---------- 内部 ----------

    private MajorRowVO toRow(Major major) {
        MajorRowVO vo = new MajorRowVO();
        vo.setId(major.getId());
        vo.setCode(major.getCode());
        vo.setName(major.getName());
        vo.setCategory(major.getCategory());
        vo.setSubCategory(major.getSubCategory());
        vo.setDegree(major.getDegree());
        vo.setDescription(major.getDescription());
        vo.setOccupationCount(majorOccupationMapper.selectCount(
                new LambdaQueryWrapper<MajorOccupation>().eq(MajorOccupation::getMajorId, major.getId())));
        return vo;
    }

    private void apply(MajorRequest req, Major major) {
        major.setCode(req.getCode());
        major.setName(req.getName());
        major.setCategory(req.getCategory());
        major.setSubCategory(req.getSubCategory());
        major.setDegree(req.getDegree());
        major.setDescription(req.getDescription());
    }

    /** 空字符串统一转 null：库里没有「空专业类」这种状态，只有「没填」 */
    private void normalize(MajorRequest req) {
        req.setCode(StringUtil.trimToNull(req.getCode()));
        req.setName(StringUtil.trimToNull(req.getName()));
        req.setCategory(StringUtil.trimToNull(req.getCategory()));
        req.setSubCategory(StringUtil.trimToNull(req.getSubCategory()));
        req.setDegree(StringUtil.trimToNull(req.getDegree()));
        req.setDescription(StringUtil.trimToNull(req.getDescription()));
    }

    private void checkRequired(MajorRequest req) {
        if (req.getName() == null) {
            throw new BizException(400, "专业名称不能为空");
        }
        if (req.getCategory() == null) {
            throw new BizException(400, "所属门类不能为空");
        }
    }

    /** name / code 在库里都是唯一索引，提前查一遍给友好提示，而不是让 DB 抛 500 */
    private void checkUnique(MajorRequest req, Long excludeId) {
        DbChecks.mustBeAbsent(majorMapper, new LambdaQueryWrapper<Major>()
                        .eq(Major::getName, req.getName())
                        .ne(excludeId != null, Major::getId, excludeId),
                "专业名称已存在：" + req.getName());

        if (req.getCode() != null) {
            DbChecks.mustBeAbsent(majorMapper, new LambdaQueryWrapper<Major>()
                            .eq(Major::getCode, req.getCode())
                            .ne(excludeId != null, Major::getId, excludeId),
                    "专业代码已存在：" + req.getCode());
        }
    }
}
