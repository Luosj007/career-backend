package com.careerguide.dto;

/**
 * 职业列表的一行。
 *
 * 比实体多两个统计字段：这个职业要求多少项技能、被多少个专业关联。
 * 列表页两列都要显示，直接在 SQL 里用子查询算出来，避免每行再发一次请求。
 */
public class OccupationRowVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String barrier;
    private String sourceType;
    /** 要求的技能条数，列表显示「9 项」 */
    private Integer skillCount;
    /** 关联的专业个数，列表显示「6 个」 */
    private Integer majorCount;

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

    public Integer getSkillCount() {
        return skillCount;
    }

    public void setSkillCount(Integer skillCount) {
        this.skillCount = skillCount;
    }

    public Integer getMajorCount() {
        return majorCount;
    }

    public void setMajorCount(Integer majorCount) {
        this.majorCount = majorCount;
    }
}
