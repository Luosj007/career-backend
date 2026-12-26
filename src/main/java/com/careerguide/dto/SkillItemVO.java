package com.careerguide.dto;

/**
 * 职业详情里的「技能清单」单项。
 */
public class SkillItemVO {

    private Long skillId;
    private String name;
    private String category;
    /** REQUIRED 必备 / BONUS 加分 */
    private String requirement;
    /** 重要性权重 1-5 */
    private Integer weight;
    private String remark;

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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
}
