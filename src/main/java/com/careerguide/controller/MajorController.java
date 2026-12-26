package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.MajorCardVO;
import com.careerguide.dto.MajorDetailVO;
import com.careerguide.dto.MajorRecommendVO;
import com.careerguide.service.MajorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 专业接口。
 * GET /api/majors?page=1&size=10&keyword=软件&category=工学&subCategory=计算机类  专业库列表（需要登录）
 * GET /api/majors/{id}                                                           详情
 * GET /api/majors/{id}/occupations                                               对口职业（四档分组）
 */
@RestController
@RequestMapping("/api/majors")
public class MajorController {

    private final MajorService majorService;

    public MajorController(MajorService majorService) {
        this.majorService = majorService;
    }

    @GetMapping
    public Result<PageResult<MajorCardVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory) {
        return Result.ok(majorService.page(page, size, keyword, category, subCategory));
    }

    @GetMapping("/{id}")
    public Result<MajorDetailVO> detail(@PathVariable Long id) {
        return Result.ok(majorService.detail(id));
    }

    @GetMapping("/{id}/occupations")
    public Result<MajorRecommendVO> listOccupations(@PathVariable Long id) {
        return Result.ok(majorService.listOccupations(id));
    }
}
