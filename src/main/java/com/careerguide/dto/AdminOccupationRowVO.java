package com.careerguide.dto;

import java.time.LocalDateTime;

/**
 * 管理端职业列表的一行。
 *
 * 比学生端的 OccupationRowVO 多了 definition / duties——
 * 编辑弹窗要回填这两个长文本，学生端列表用不到，所以分开两个 VO。
 */
public class AdminOccupationRowVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String barrier;
    private String definition;
    private String duties;
    private String sourceType;

    /** 该职业要求了多少项技能 */
    private Integer skillCount;

    /** 有多少个专业关联到它；为 0 就是「未关联」，学生从专业入口走不到 */
    private Integer majorCount;

    /** 入库时间，未关联职业页用来显示「N 天前」 */
    private LocalDateTime createdAt;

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
