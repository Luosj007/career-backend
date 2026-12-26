package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.SkillRequest;
import com.careerguide.dto.SkillRowVO;
import com.careerguide.service.AdminSkillService;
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
 * 管理端技能管理接口。
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色。
 *
 * GET    /api/admin/skills             列表（关键字同时搜名称与别名）
 * GET    /api/admin/skills/categories  分类清单
 * POST   /api/admin/skills             新增
 * PUT    /api/admin/skills/{id}        编辑（别名全量替换）
 * DELETE /api/admin/skills/{id}        删除（被职业要求时拒绝）
 */
@RestController
@RequestMapping("/api/admin/skills")
public class AdminSkillController {

    private final AdminSkillService adminSkillService;

    public AdminSkillController(AdminSkillService adminSkillService) {
        this.adminSkillService = adminSkillService;
    }

    @GetMapping
    public Result<PageResult<SkillRowVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.ok(adminSkillService.page(page, size, keyword, category));
    }

    @GetMapping("/categories")
    public Result<List<CategoryCountVO>> categories() {
        return Result.ok(adminSkillService.categories());
    }

    @PostMapping
    public Result<SkillRowVO> create(@RequestBody SkillRequest req) {
        return Result.ok(adminSkillService.create(req));
    }

    @PutMapping("/{id}")
    public Result<SkillRowVO> update(@PathVariable Long id, @RequestBody SkillRequest req) {
        return Result.ok(adminSkillService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminSkillService.delete(id);
        return Result.ok(null);
    }
}
