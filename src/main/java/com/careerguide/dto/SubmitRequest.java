package com.careerguide.dto;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 学生提交补充数据的入参。
 *
 * payload 用 JsonNode 接收，好处是五类提交的内容结构差异再大都能装，
 * 且 Service 层可以按字段名逐个校验，不用为每类建一个 DTO。
 */
public class SubmitRequest {

    /** 提交类型：MAJOR / OCCUPATION / SKILL / MAJOR_OCCUPATION / OCCUPATION_SKILL */
    private String submitType;

    /** 针对的已有实体 id，新增类不传 */
    private Long targetId;

    /** 提交内容，结构随 submitType 变化 */
    private JsonNode payload;

    /** 提交依据，必填 */
    private String reason;

    public String getSubmitType() {
        return submitType;
    }

    public void setSubmitType(String submitType) {
        this.submitType = submitType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public JsonNode getPayload() {
        return payload;
    }

    public void setPayload(JsonNode payload) {
        this.payload = payload;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
