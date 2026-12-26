package com.careerguide.dto;

import java.time.LocalDateTime;

/**
 * 审核日志的一行。
 *
 * operatorName 由 SQL 直接 join user 带出来，前端不用再拿 operationId 去翻名字。
 * comment 可能为 null（通过时允许不填备注）。
 */
public class AuditLogVO {

    private Long id;
    private Long submissionId;

    /** APPROVE 通过 / REJECT 驳回 */
    private String action;

    private Long operatorId;

    /** 操作人用户名，用户被删时为 null */
    private String operatorName;

    /** 审核备注 / 驳回理由，通过时可能为空 */
    private String comment;

    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
