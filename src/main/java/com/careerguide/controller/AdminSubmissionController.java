package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.ApproveResponse;
import com.careerguide.dto.ReviewRequest;
import com.careerguide.dto.SubmissionVO;
import com.careerguide.service.AdminSubmissionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端审核接口。
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色，学生 token 访问返回 403。
 *
 * GET  /api/admin/submissions               提交单列表（可按状态筛选）
 * POST /api/admin/submissions/{id}/approve  通过（写入正式表）
 * POST /api/admin/submissions/{id}/reject   驳回
 */
@RestController
@RequestMapping("/api/admin/submissions")
public class AdminSubmissionController {

    private final AdminSubmissionService adminSubmissionService;

    public AdminSubmissionController(AdminSubmissionService adminSubmissionService) {
        this.adminSubmissionService = adminSubmissionService;
    }

    @GetMapping
    public Result<PageResult<SubmissionVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return Result.ok(adminSubmissionService.pageForAdmin(page, size, status));
    }

    /** 单条详情：管理员能看任何人的提交，审核详情页用 */
    @GetMapping("/{id}")
    public Result<SubmissionVO> detail(@PathVariable Long id) {
        return Result.ok(adminSubmissionService.detailForAdmin(id));
    }

    /** 通过：Body 可以不传；传了就是审核备注 */
    @PostMapping("/{id}/approve")
    public Result<ApproveResponse> approve(@PathVariable Long id,
                                           @RequestBody(required = false) ReviewRequest req) {
        String comment = req == null ? null : req.getReviewComment();
        return Result.ok(adminSubmissionService.approve(id, comment));
    }

    /** 驳回：Body 必传，reviewComment 不能为空 */
    @PostMapping("/{id}/reject")
    public Result<SubmissionVO> reject(@PathVariable Long id, @RequestBody ReviewRequest req) {
        return Result.ok(adminSubmissionService.reject(id, req.getReviewComment()));
    }
}
