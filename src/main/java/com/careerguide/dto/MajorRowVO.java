package com.careerguide.dto;

/**
 * 管理端专业列表的一行：比实体多了 occupationCount（对口职业数）。
 */
public class MajorRowVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String subCategory;
    private String degree;

    /** 培养方向简介，编辑弹窗要回填，所以列表一起返回 */
    private String description;

    /** 该专业关联了多少个职业，用于删除前的风险评估 */
    private Long occupationCount;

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

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOccupationCount() {
        return occupationCount;
    }

    public void setOccupationCount(Long occupationCount) {
        this.occupationCount = occupationCount;
    }
}
