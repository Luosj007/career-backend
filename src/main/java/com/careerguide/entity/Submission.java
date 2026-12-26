package com.careerguide.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 提交单（submission）对应的实体类。
 *
 * 学生提交的补充内容先进这张表，管理员审核通过后才写进正式表（两阶段写入）。
 */
@TableName("submission")
public class Submission {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 提交类型：MAJOR / OCCUPATION / SKILL / MAJOR_OCCUPATION / OCCUPATION_SKILL */
    private String submitType;

    /** 频率限制键，如 occupation:提示词工程师 */
    private String targetKey;

    /** 提交内容，JSON 字符串，结构随 submitType 变化 */
    private String payload;

    /** 提交依据，必填 */
    private String reason;

    /** PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回 */
    private String status;

    /** 提交人 id */
    private Long submitterId;

    /** 审核人 id */
    private Long reviewerId;

    /** 驳回理由 / 通过备注 */
    private String reviewComment;

    private LocalDateTime createdAt;

    /** 审核完成时间 */
    private LocalDateTime reviewedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubmitType() {
        return submitType;
    }

    public void setSubmitType(String submitType) {
        this.submitType = submitType;
    }

    public String getTargetKey() {
        return targetKey;
    }

    public void setTargetKey(String targetKey) {
        this.targetKey = targetKey;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getSubmitterId() {
        return submitterId;
    }

    public void setSubmitterId(Long submitterId) {
        this.submitterId = submitterId;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewComment() {
        return reviewComment;
    }

    public void setReviewComment(String reviewComment) {
        this.reviewComment = reviewComment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
