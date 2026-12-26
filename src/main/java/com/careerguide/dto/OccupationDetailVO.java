package com.careerguide.dto;

import java.util.List;

/**
 * 职业详情：一个接口返回详情页要的全部三块内容——
 * 基本信息 + 技能清单 + 关联专业。
 */
public class OccupationDetailVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String definition;
    private String duties;
    private String barrier;
    private String sourceType;

    private List<SkillItemVO> skills;
    private List<MajorItemVO> relatedMajors;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public String getDefinition() {
        return definition;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getDuties() {
        return duties;
    }

    public void setDuties(String duties) {
        this.duties = duties;
    }

    public String getBarrier() {
        return barrier;
    }

    public void setBarrier(String barrier) {
        this.barrier = barrier;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public List<SkillItemVO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillItemVO> skills) {
        this.skills = skills;
    }

    public List<MajorItemVO> getRelatedMajors() {
        return relatedMajors;
    }

    public void setRelatedMajors(List<MajorItemVO> relatedMajors) {
        this.relatedMajors = relatedMajors;
    }
}
