package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.SkillRowVO;
import com.careerguide.service.SkillService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 技能接口。
 * GET /api/skills?page=1&size=15&keyword=JS&category=编程语言  分页查询（需要登录）
 * GET /api/skills/categories                                   分类清单
 */
@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public Result<PageResult<SkillRowVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.ok(skillService.page(page, size, keyword, category));
    }

    /**
     * 技能分类清单（含每类数量）。
     */
    @GetMapping("/categories")
    public Result<List<CategoryCountVO>> categories() {
        return Result.ok(skillService.categories());
    }
}
