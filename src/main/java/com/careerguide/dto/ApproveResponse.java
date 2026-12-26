package com.careerguide.dto;

/**
 * 审核通过的返回。
 *
 * 比驳回多一个 createdEntityId：告诉你「这条提交写进正式表后，新记录的 id 是多少」。
 * 管理员点完通过能立刻看到实际效果，而不是只收到一句「成功」。
 */
public class ApproveResponse {

    private Long submissionId;
    private String status;

    /** 新写入正式表的记录 id（如 occupation.id） */
    private Long createdEntityId;

    /** 说明这次通过做了什么，如「已写入职业表」 */
    private String message;

    public ApproveResponse() {
    }

    public ApproveResponse(Long submissionId, String status, Long createdEntityId, String message) {
        this.submissionId = submissionId;
        this.status = status;
        this.createdEntityId = createdEntityId;
        this.message = message;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCreatedEntityId() {
        return createdEntityId;
    }

    public void setCreatedEntityId(Long createdEntityId) {
        this.createdEntityId = createdEntityId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
