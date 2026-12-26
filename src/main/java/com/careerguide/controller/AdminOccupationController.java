package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.AdminOccupationRowVO;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.OccupationRequest;
import com.careerguide.service.AdminOccupationService;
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
 * 管理端职业管理接口。
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色。
 *
 * GET    /api/admin/occupations             列表（关键字 / 大类 / 是否已关联专业）
 * GET    /api/admin/occupations/categories  大类清单
 * POST   /api/admin/occupations             新增
 * PUT    /api/admin/occupations/{id}        编辑
 * DELETE /api/admin/occupations/{id}        删除（有关联数据时拒绝）
 */
@RestController
@RequestMapping("/api/admin/occupations")
public class AdminOccupationController {

    private final AdminOccupationService adminOccupationService;

    public AdminOccupationController(AdminOccupationService adminOccupationService) {
        this.adminOccupationService = adminOccupationService;
    }

    @GetMapping
    public Result<PageResult<AdminOccupationRowVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String linked) {
        return Result.ok(adminOccupationService.page(page, size, keyword, category, linked));
    }

    @GetMapping("/categories")
    public Result<List<CategoryCountVO>> categories() {
        return Result.ok(adminOccupationService.categories());
    }

    @PostMapping
    public Result<AdminOccupationRowVO> create(@RequestBody OccupationRequest req) {
        return Result.ok(adminOccupationService.create(req));
    }

    @PutMapping("/{id}")
    public Result<AdminOccupationRowVO> update(@PathVariable Long id, @RequestBody OccupationRequest req) {
        return Result.ok(adminOccupationService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminOccupationService.delete(id);
        return Result.ok(null);
    }
}
