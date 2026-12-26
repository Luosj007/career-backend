package com.careerguide.dto;

import java.time.LocalDateTime;

/**
 * 提交成功后的返回：只给前端需要的几个字段，不把整张表回抛。
 */
public class SubmitResponse {

    private Long id;
    private String submitType;
    private String status;
    private String targetKey;
    private LocalDateTime createdAt;

    public SubmitResponse() {
    }

    public SubmitResponse(Long id, String submitType, String status, String targetKey, LocalDateTime createdAt) {
        this.id = id;
        this.submitType = submitType;
        this.status = status;
        this.targetKey = targetKey;
        this.createdAt = createdAt;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTargetKey() {
        return targetKey;
    }

    public void setTargetKey(String targetKey) {
        this.targetKey = targetKey;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
