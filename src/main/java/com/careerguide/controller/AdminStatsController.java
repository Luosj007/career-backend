package com.careerguide.controller;

import com.careerguide.common.Result;
import com.careerguide.dto.AdminStatsVO;
import com.careerguide.service.AdminStatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端数据总览。
 *
 * 路径以 /api/admin 开头，拦截器会强制要求 ADMIN 角色，学生 token 访问返回 403。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    public AdminStatsController(AdminStatsService adminStatsService) {
        this.adminStatsService = adminStatsService;
    }

    @GetMapping("/stats")
    public Result<AdminStatsVO> stats() {
        return Result.ok(adminStatsService.overview());
    }
}
