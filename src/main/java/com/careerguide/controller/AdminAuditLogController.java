package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.AuditLogVO;
import com.careerguide.service.AdminAuditLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端审核日志接口。
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色，学生 token 访问返回 403。
 *
 * GET /api/admin/logs  日志列表，可按关键字、动作、最近天数筛选
 */
@RestController
@RequestMapping("/api/admin/logs")
public class AdminAuditLogController {

    private final AdminAuditLogService adminAuditLogService;

    public AdminAuditLogController(AdminAuditLogService adminAuditLogService) {
        this.adminAuditLogService = adminAuditLogService;
    }

    @GetMapping
    public Result<PageResult<AuditLogVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Integer days) {
        return Result.ok(adminAuditLogService.page(page, size, keyword, action, days));
    }
}
