package com.careerguide.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.BizException;
import com.careerguide.common.PageResult;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.MajorItemVO;
import com.careerguide.dto.OccupationDetailVO;
import com.careerguide.dto.OccupationRowVO;
import com.careerguide.entity.Occupation;
import com.careerguide.mapper.OccupationMapper;
import com.careerguide.util.MatchLevelUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 职业业务：列表分页查询、详情。
 */
@Service
public class OccupationService {

    private final OccupationMapper occupationMapper;

    public OccupationService(OccupationMapper occupationMapper) {
        this.occupationMapper = occupationMapper;
    }

    /**
     * 分页查询职业列表。
     *
     * 四个条件都可空：keyword 按名称模糊，category 大类，barrier 门槛，sort=majors 按关联专业数降序。
     * 返回的行带 skillCount / majorCount，列表页不用再逐行查。
     */
    public PageResult<OccupationRowVO> page(int page, int size, String keyword,
                                           String category, String barrier, String sort) {
        Page<OccupationRowVO> p = new Page<>(page, size);
        IPage<OccupationRowVO> result = occupationMapper.selectRowPage(p, keyword, category, barrier, sort);
        return PageResult.of(result);
    }

    /**
     * 职业大类清单（含每类职业数），给列表页的「按大类浏览」用。
     */
    public List<CategoryCountVO> categories() {
        return occupationMapper.selectCategories();
    }

    /**
     * 职业详情：基本信息 + 技能清单（已排序）+ 关联专业（已算匹配等级）。
     */
    public OccupationDetailVO detail(Long id) {
        Occupation occ = occupationMapper.selectById(id);
        if (occ == null) {
            throw new BizException(404, "职业不存在");
        }

        OccupationDetailVO vo = new OccupationDetailVO();
        vo.setId(occ.getId());
        vo.setCode(occ.getCode());
        vo.setName(occ.getName());
        vo.setCategory(occ.getCategory());
        vo.setDefinition(occ.getDefinition());
        vo.setDuties(occ.getDuties());
        vo.setBarrier(occ.getBarrier());
        vo.setSourceType(occ.getSourceType());

        vo.setSkills(occupationMapper.selectSkills(id));

        List<MajorItemVO> majors = occupationMapper.selectRelatedMajors(id);
        for (MajorItemVO m : majors) {
            m.setMatchLevel(MatchLevelUtil.of(m.getRelevance(), occ.getBarrier()));
        }
        vo.setRelatedMajors(majors);

        return vo;
    }
}
