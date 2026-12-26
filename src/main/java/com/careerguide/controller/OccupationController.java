package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.OccupationDetailVO;
import com.careerguide.dto.OccupationRowVO;
import com.careerguide.service.OccupationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 职业接口。
 * GET /api/occupations?page=1&size=10&keyword=xx&category=技术类&barrier=HIGH&sort=majors  分页查询（需要登录）
 * GET /api/occupations/categories                                                          大类清单
 * GET /api/occupations/{id}                                                                详情
 */
@RestController
@RequestMapping("/api/occupations")
public class OccupationController {

    private final OccupationService occupationService;

    public OccupationController(OccupationService occupationService) {
        this.occupationService = occupationService;
    }

    @GetMapping
    public Result<PageResult<OccupationRowVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String barrier,
            @RequestParam(required = false) String sort) {
        return Result.ok(occupationService.page(page, size, keyword, category, barrier, sort));
    }

    /**
     * 职业大类清单（含每类职业数）。必须声明在 /{id} 之前，避免 categories 被当成 id。
     */
    @GetMapping("/categories")
    public Result<List<CategoryCountVO>> categories() {
        return Result.ok(occupationService.categories());
    }

    @GetMapping("/{id}")
    public Result<OccupationDetailVO> detail(@PathVariable Long id) {
        return Result.ok(occupationService.detail(id));
    }
}
