package com.careerguide.dto;

/**
 * 管理端「关联管理 · 专业—职业」列表的一行。
 *
 * 除了关联自身的相关度/来源，还带上两端的名称，
 * 免得前端拿 id 再去查一遍字典。
 */
public class MajorOccupationRowVO {

    private Long id;

    private Long majorId;
    private String majorName;
    private String majorCategory;

    private Long occupationId;
    private String occupationName;
    /** 职业门槛，前端可以顺手提示「相关度 × 门槛」大概落在哪一档 */
    private String occupationBarrier;

    private Integer relevance;
    private String remark;
    /** OFFICIAL / REPORT / USER */
    private String sourceType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    public String getMajorCategory() {
        return majorCategory;
    }

    public void setMajorCategory(String majorCategory) {
        this.majorCategory = majorCategory;
    }

    public Long getOccupationId() {
        return occupationId;
    }

    public void setOccupationId(Long occupationId) {
        this.occupationId = occupationId;
    }

    public String getOccupationName() {
        return occupationName;
    }

    public void setOccupationName(String occupationName) {
        this.occupationName = occupationName;
    }

    public String getOccupationBarrier() {
        return occupationBarrier;
    }

    public void setOccupationBarrier(String occupationBarrier) {
        this.occupationBarrier = occupationBarrier;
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
