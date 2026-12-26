package com.careerguide.controller;

import com.careerguide.common.PageResult;
import com.careerguide.common.Result;
import com.careerguide.dto.SubmissionVO;
import com.careerguide.dto.SubmitRequest;
import com.careerguide.dto.SubmitResponse;
import com.careerguide.service.SubmissionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提交接口（学生端）。
 *
 * POST /api/submissions      提交补充数据，进入待审核队列
 * GET  /api/submissions/mine 我的提交列表（可按状态筛选）
 * GET  /api/submissions/{id} 提交单详情（学生只能看自己的）
 */
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public Result<SubmitResponse> create(@RequestBody SubmitRequest req) {
        return Result.ok(submissionService.create(req));
    }

    @GetMapping("/mine")
    public Result<PageResult<SubmissionVO>> pageMine(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return Result.ok(submissionService.pageMine(page, size, status));
    }

    @GetMapping("/{id}")
    public Result<SubmissionVO> detail(@PathVariable Long id) {
        return Result.ok(submissionService.detail(id));
    }
}
