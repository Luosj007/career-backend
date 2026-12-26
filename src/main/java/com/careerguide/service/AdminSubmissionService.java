package com.careerguide.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.AdminGuard;
import com.careerguide.common.BizException;
import com.careerguide.common.LoginUser;
import com.careerguide.common.PageResult;
import com.careerguide.common.SubmissionStatus;
import com.careerguide.common.SubmitType;
import com.careerguide.dto.ApproveResponse;
import com.careerguide.dto.SubmissionVO;
import com.careerguide.entity.AuditLog;
import com.careerguide.entity.Submission;
import com.careerguide.entity.User;
import com.careerguide.mapper.AuditLogMapper;
import com.careerguide.mapper.SubmissionMapper;
import com.careerguide.mapper.UserMapper;
import com.careerguide.util.DbChecks;
import com.careerguide.util.StringUtil;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端审核业务：看待审核队列、通过、驳回。
 *
 * 学生端视角在 SubmissionService（只能看自己的），这里是管理员视角（能看全部人的）。
 * 「payload 怎么落到正式表」交给 SubmissionWriter，这里只管审核流程本身。
 */
@Service
public class AdminSubmissionService {

    private final SubmissionMapper submissionMapper;
    private final AuditLogMapper auditLogMapper;
    private final UserMapper userMapper;
    private final SubmissionConverter converter;
    private final SubmissionWriter writer;

    public AdminSubmissionService(SubmissionMapper submissionMapper,
                                  AuditLogMapper auditLogMapper,
                                  UserMapper userMapper,
                                  SubmissionConverter converter,
                                  SubmissionWriter writer) {
        this.submissionMapper = submissionMapper;
        this.auditLogMapper = auditLogMapper;
        this.userMapper = userMapper;
        this.converter = converter;
        this.writer = writer;
    }

    /** 管理端提交单列表：可看全部人的，按状态筛选（不传则查全部），最新的在前 */
    public PageResult<SubmissionVO> pageForAdmin(int page, int size, String status) {
        AdminGuard.require();
        String statusFilter = SubmissionStatus.filter(status);

        Page<Submission> result = submissionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Submission>()
                        .eq(statusFilter != null, Submission::getStatus, statusFilter)
                        .orderByDesc(Submission::getCreatedAt)
                        .orderByDesc(Submission::getId));

        // 批量取提交人用户名，避免逐条查库（N+1）
        Set<Long> submitterIds = result.getRecords().stream()
                .map(Submission::getSubmitterId)
                .collect(Collectors.toSet());
        Map<Long, String> nameMap = new HashMap<>();
        if (!submitterIds.isEmpty()) {
            for (User u : userMapper.selectBatchIds(submitterIds)) {
                nameMap.put(u.getId(), u.getUsername());
            }
        }

        List<SubmissionVO> list = result.getRecords().stream()
                .map(s -> converter.toVO(s, nameMap.get(s.getSubmitterId())))
                .toList();
        return PageResult.ofList(list, result);
    }

    /** 管理端看单条详情：不校验归属，任何人的提交都能看 */
    public SubmissionVO detailForAdmin(Long id) {
        AdminGuard.require();
        Submission s = DbChecks.requireById(submissionMapper, id, "提交单不存在");
        User submitter = userMapper.selectById(s.getSubmitterId());
        return converter.toVO(s, submitter == null ? null : submitter.getUsername());
    }

    /**
     * 审核通过：把 payload 写进正式表，再把提交单置为已通过。
     * 写正式表 → 改状态 → 记审核日志三件事在同一事务里，任一步失败全部回滚。
     */
    @Transactional
    public ApproveResponse approve(Long id, String reviewComment) {
        LoginUser me = AdminGuard.require();
        String comment = normalizeComment(reviewComment, false, "审核备注");
        Submission s = requirePending(id);

        JsonNode payload = converter.readJson(s.getPayload());
        if (payload == null) {
            throw new BizException(400, "提交内容格式异常，无法解析");
        }

        Long createdEntityId = writer.write(s.getSubmitType(), payload);
        finishReview(s, SubmissionStatus.APPROVED, me.getId(), comment, "APPROVE");

        return new ApproveResponse(id, SubmissionStatus.APPROVED, createdEntityId,
                SubmitType.from(s.getSubmitType()).successMessage());
    }

    /**
     * 驳回提交单：更新状态 + 记录审核日志，同一事务。
     * 条件更新 WHERE status = 'PENDING' 保证并发审核只有一个能成功。
     */
    @Transactional
    public SubmissionVO reject(Long id, String reviewComment) {
        LoginUser me = AdminGuard.require();
        String comment = normalizeComment(reviewComment, true, "驳回理由");
        Submission s = requirePending(id);

        finishReview(s, SubmissionStatus.REJECTED, me.getId(), comment, "REJECT");
        return converter.toVO(s, null);
    }

    /** 审核备注/理由统一校验：驳回必填，通过选填，最长 500 字 */
    private String normalizeComment(String raw, boolean required, String label) {
        String comment = StringUtil.trimToNull(raw);
        if (comment == null) {
            if (required) {
                throw new BizException(400, label + "不能为空");
            }
            return null;
        }
        if (comment.length() > 500) {
            throw new BizException(400, label + "不能超过 500 字");
        }
        return comment;
    }

    private Submission requirePending(Long id) {
        Submission s = DbChecks.requireById(submissionMapper, id, "提交单不存在");
        if (!SubmissionStatus.PENDING.equals(s.getStatus())) {
            throw new BizException(409, "该提交单已处理过，不能重复审核");
        }
        return s;
    }

    /** 条件更新状态 + 记审核日志；同步更新内存中的 s 供返回 VO 直接使用 */
    private void finishReview(Submission s, String targetStatus, Long reviewerId,
                              String comment, String action) {
        LocalDateTime now = LocalDateTime.now();
        int rows = submissionMapper.update(null, new LambdaUpdateWrapper<Submission>()
                .eq(Submission::getId, s.getId())
                .eq(Submission::getStatus, SubmissionStatus.PENDING)
                .set(Submission::getStatus, targetStatus)
                .set(Submission::getReviewerId, reviewerId)
                .set(Submission::getReviewComment, comment)
                .set(Submission::getReviewedAt, now));
        if (rows == 0) {
            throw new BizException(409, "该提交单已被其他管理员处理");
        }

        AuditLog log = new AuditLog();
        log.setSubmissionId(s.getId());
        log.setAction(action);
        log.setOperatorId(reviewerId);
        log.setComment(comment);
        auditLogMapper.insert(log);

        s.setStatus(targetStatus);
        s.setReviewerId(reviewerId);
        s.setReviewComment(comment);
        s.setReviewedAt(now);
    }
}
