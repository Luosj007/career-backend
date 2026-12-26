package com.careerguide.dto;

/**
 * 新增 / 编辑「职业—技能」关联的入参。
 *
 * 编辑时后端只读 requirement / weight / remark / sourceType，
 * 两端 id 即使传了也会忽略。
 */
public class OccupationSkillRequest {

    private Long occupationId;
    private Long skillId;
    /** REQUIRED 必备 / BONUS 加分 */
    private String requirement;
    /** 重要性权重 1-5 */
    private Integer weight;
    private String remark;
    private String sourceType;

    public Long getOccupationId() {
        return occupationId;
    }

    public void setOccupationId(Long occupationId) {
        this.occupationId = occupationId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getRequirement() {
        return requirement;
    }

    public void setRequirement(String requirement) {
        this.requirement = requirement;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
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
