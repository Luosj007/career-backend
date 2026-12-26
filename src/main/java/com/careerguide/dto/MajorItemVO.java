package com.careerguide.dto;

/**
 * 职业详情里的「关联专业」单项。
 * matchLevel 由 Service 根据 relevance + 职业 barrier 计算，Mapper 只查前三项。
 */
public class MajorItemVO {

    private Long majorId;
    private String name;
    private Integer relevance;
    /** 匹配等级：高匹配 / 中匹配 / 低匹配 / 关联度低 */
    private String matchLevel;

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getRelevance() {
        return relevance;
    }

    public void setRelevance(Integer relevance) {
        this.relevance = relevance;
    }

    public String getMatchLevel() {
        return matchLevel;
    }

    public void setMatchLevel(String matchLevel) {
        this.matchLevel = matchLevel;
    }
}
