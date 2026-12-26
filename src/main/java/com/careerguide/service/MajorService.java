package com.careerguide.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.PageResult;
import com.careerguide.dto.MajorCardVO;
import com.careerguide.dto.MajorDetailVO;
import com.careerguide.dto.MajorRecommendVO;
import com.careerguide.dto.OccupationItemVO;
import com.careerguide.entity.Major;
import com.careerguide.mapper.MajorMapper;
import com.careerguide.util.DbChecks;
import com.careerguide.util.MatchLevelUtil;
import com.careerguide.util.StringUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 专业业务：列表分页查询，可按门类、专业类筛选。
 */
@Service
public class MajorService {

    private final MajorMapper majorMapper;

    public MajorService(MajorMapper majorMapper) {
        this.majorMapper = majorMapper;
    }

    /** 专业库列表：卡片形式，带对口职业数 */
    public PageResult<MajorCardVO> page(int page, int size,
                                        String keyword, String category, String subCategory) {
        IPage<MajorCardVO> result = majorMapper.selectCardPage(
                new Page<>(page, size),
                StringUtil.trimToNull(keyword),
                StringUtil.trimToNull(category),
                StringUtil.trimToNull(subCategory));
        return PageResult.of(result);
    }

    /**
     * 专业详情：首页 hero 与专业详情页共用的基本信息。
     */
    public MajorDetailVO detail(Long majorId) {
        Major major = DbChecks.requireById(majorMapper, majorId, "专业不存在");

        MajorDetailVO vo = new MajorDetailVO();
        vo.setId(major.getId());
        vo.setCode(major.getCode());
        vo.setName(major.getName());
        vo.setCategory(major.getCategory());
        vo.setSubCategory(major.getSubCategory());
        vo.setDegree(major.getDegree());
        vo.setDescription(major.getDescription());
        return vo;
    }

    /**
     * 按专业推荐职业：查该专业所有关联职业，按匹配等级分四档返回（首页核心）。
     */
    public MajorRecommendVO listOccupations(Long majorId) {
        Major major = DbChecks.requireById(majorMapper, majorId, "专业不存在");

        List<OccupationItemVO> items = majorMapper.selectOccupations(majorId);

        // 用 LinkedHashMap 保证四档顺序固定：高 → 中 → 低 → 关联度低
        Map<String, List<OccupationItemVO>> grouped = new LinkedHashMap<>();
        grouped.put("高匹配", new ArrayList<>());
        grouped.put("中匹配", new ArrayList<>());
        grouped.put("低匹配", new ArrayList<>());
        grouped.put("关联度低", new ArrayList<>());
        for (OccupationItemVO item : items) {
            String level = MatchLevelUtil.of(item.getRelevance(), item.getBarrier());
            grouped.get(level).add(item);
        }

        MajorRecommendVO vo = new MajorRecommendVO();
        vo.setMajorId(majorId);
        vo.setMajorName(major.getName());
        vo.setSkillCount(majorMapper.countSkills(majorId));

        List<MajorRecommendVO.MatchGroup> groups = new ArrayList<>();
        for (Map.Entry<String, List<OccupationItemVO>> entry : grouped.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                MajorRecommendVO.MatchGroup g = new MajorRecommendVO.MatchGroup();
                g.setMatchLevel(entry.getKey());
                g.setOccupations(entry.getValue());
                groups.add(g);
            }
        }
        vo.setGroups(groups);
        return vo;
    }
}
