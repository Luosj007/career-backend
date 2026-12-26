package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.MajorCategoryVO;
import com.careerguide.dto.MajorRequest;
import com.careerguide.dto.MajorRowVO;
import com.careerguide.service.AdminMajorService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端专业管理接口。
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色。
 *
 * GET    /api/admin/majors             列表（关键字 / 门类 / 专业类筛选）
 * GET    /api/admin/majors/categories  门类与下属专业类
 * POST   /api/admin/majors             新增
 * PUT    /api/admin/majors/{id}        编辑
 * DELETE /api/admin/majors/{id}        删除（有关联职业时拒绝）
 */
@RestController
@RequestMapping("/api/admin/majors")
public class AdminMajorController {

    private final AdminMajorService adminMajorService;

    public AdminMajorController(AdminMajorService adminMajorService) {
        this.adminMajorService = adminMajorService;
    }

    @GetMapping
    public Result<PageResult<MajorRowVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory) {
        return Result.ok(adminMajorService.page(page, size, keyword, category, subCategory));
    }

    @GetMapping("/categories")
    public Result<List<MajorCategoryVO>> categories() {
        return Result.ok(adminMajorService.categories());
    }

    @PostMapping
    public Result<MajorRowVO> create(@RequestBody MajorRequest req) {
        return Result.ok(adminMajorService.create(req));
    }

    @PutMapping("/{id}")
    public Result<MajorRowVO> update(@PathVariable Long id, @RequestBody MajorRequest req) {
        return Result.ok(adminMajorService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminMajorService.delete(id);
        return Result.ok(null);
    }
}
