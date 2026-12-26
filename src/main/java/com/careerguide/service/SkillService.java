package com.careerguide.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.PageResult;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.SkillRowVO;
import com.careerguide.mapper.SkillMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 技能业务：技能库列表、分类统计。
 */
@Service
public class SkillService {

    /** GROUP_CONCAT 用的分隔符，和 Mapper 里保持一致 */
    private static final String ALIAS_SEP = "\\|";

    private final SkillMapper skillMapper;

    public SkillService(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    /**
     * 技能库分页：keyword 同时搜名称和别名，category 按分类筛。
     */
    public PageResult<SkillRowVO> page(int page, int size, String keyword, String category) {
        Page<SkillRowVO> p = new Page<>(page, size);
        IPage<SkillRowVO> result = skillMapper.selectRowPage(p, keyword, category);

        // 把 GROUP_CONCAT 出来的 "JS|ES6" 拆成数组，没有别名就给空数组（前端不用判 null）
        for (SkillRowVO row : result.getRecords()) {
            String text = row.getAliasText();
            if (text == null || text.isBlank()) {
                row.setAliases(new ArrayList<>());
            } else {
                row.setAliases(Arrays.asList(text.split(ALIAS_SEP)));
            }
        }

        return PageResult.of(result);
    }

    /**
     * 技能分类清单（含每类数量），给左侧分类栏用。
     */
    public List<CategoryCountVO> categories() {
        return skillMapper.selectCategories();
    }
}
