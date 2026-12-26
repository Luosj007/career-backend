package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.LinkOptionsVO;
import com.careerguide.dto.LinkStatsVO;
import com.careerguide.dto.MajorOccupationRequest;
import com.careerguide.dto.MajorOccupationRowVO;
import com.careerguide.dto.OccupationSkillRequest;
import com.careerguide.dto.OccupationSkillRowVO;
import com.careerguide.service.AdminLinkService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端关联管理接口。
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色。
 *
 * GET    /api/admin/links/stats                  两个 Tab 的条数
 * GET    /api/admin/links/options                专业 / 职业 / 技能候选项
 * GET    /api/admin/links/major-occupation       专业—职业列表
 * POST   /api/admin/links/major-occupation       新增
 * PUT    /api/admin/links/major-occupation/{id}  编辑（只改相关度 / 备注 / 来源）
 * DELETE /api/admin/links/major-occupation/{id}  删除
 * GET    /api/admin/links/occupation-skill       职业—技能列表（其余同上）
 */
@RestController
@RequestMapping("/api/admin/links")
public class AdminLinkController {

    private final AdminLinkService adminLinkService;

    public AdminLinkController(AdminLinkService adminLinkService) {
        this.adminLinkService = adminLinkService;
    }

    @GetMapping("/stats")
    public Result<LinkStatsVO> stats() {
        return Result.ok(adminLinkService.stats());
    }

    @GetMapping("/options")
    public Result<LinkOptionsVO> options() {
        return Result.ok(adminLinkService.options());
    }

    // ---------- 专业—职业 ----------

    @GetMapping("/major-occupation")
    public Result<PageResult<MajorOccupationRowVO>> majorPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long occupationId,
            @RequestParam(required = false) String sourceType) {
        return Result.ok(adminLinkService.majorPage(page, size, majorId, occupationId, sourceType));
    }

    @PostMapping("/major-occupation")
    public Result<MajorOccupationRowVO> createMajorLink(@RequestBody MajorOccupationRequest req) {
        return Result.ok(adminLinkService.createMajorLink(req));
    }

    @PutMapping("/major-occupation/{id}")
    public Result<MajorOccupationRowVO> updateMajorLink(@PathVariable Long id,
                                                        @RequestBody MajorOccupationRequest req) {
        return Result.ok(adminLinkService.updateMajorLink(id, req));
    }

    @DeleteMapping("/major-occupation/{id}")
    public Result<Void> deleteMajorLink(@PathVariable Long id) {
        adminLinkService.deleteMajorLink(id);
        return Result.ok(null);
    }

    // ---------- 职业—技能 ----------

    @GetMapping("/occupation-skill")
    public Result<PageResult<OccupationSkillRowVO>> skillPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long occupationId,
            @RequestParam(required = false) Long skillId,
            @RequestParam(required = false) String sourceType) {
        return Result.ok(adminLinkService.skillPage(page, size, occupationId, skillId, sourceType));
    }

    @PostMapping("/occupation-skill")
    public Result<OccupationSkillRowVO> createSkillLink(@RequestBody OccupationSkillRequest req) {
        return Result.ok(adminLinkService.createSkillLink(req));
    }

    @PutMapping("/occupation-skill/{id}")
    public Result<OccupationSkillRowVO> updateSkillLink(@PathVariable Long id,
                                                        @RequestBody OccupationSkillRequest req) {
        return Result.ok(adminLinkService.updateSkillLink(id, req));
    }

    @DeleteMapping("/occupation-skill/{id}")
    public Result<Void> deleteSkillLink(@PathVariable Long id) {
        adminLinkService.deleteSkillLink(id);
        return Result.ok(null);
    }
}
