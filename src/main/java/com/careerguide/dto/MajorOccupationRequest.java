package com.careerguide.dto;

/**
 * 新增 / 编辑「专业—职业」关联的入参。
 *
 * 编辑时后端只读 relevance / remark / sourceType，
 * 两端 id 即使传了也会忽略——要换关联对象请删除后重建。
 */
public class MajorOccupationRequest {

    private Long majorId;
    private Long occupationId;
    private Integer relevance;
    private String remark;
    private String sourceType;

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public Long getOccupationId() {
        return occupationId;
    }

    public void setOccupationId(Long occupationId) {
        this.occupationId = occupationId;
    }

    public Integer getRelevance() {
        return relevance;
    }

    public void setRelevance(Integer relevance) {
        this.relevance = relevance;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
}
