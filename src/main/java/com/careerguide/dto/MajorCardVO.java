package com.careerguide.dto;

/**
 * 专业库卡片需要的一行数据。
 *
 * 比 Major 实体多了 occupationCount：卡片上直接告诉用户点进去有多少对口职业，
 * 免得每个专业都点一遍才知道是空的。
 */
public class MajorCardVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String subCategory;
    private String degree;
    private String description;

    /** 对口职业数 */
    private Integer occupationCount;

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

    public Integer getOccupationCount() {
        return occupationCount;
    }

    public void setOccupationCount(Integer occupationCount) {
        this.occupationCount = occupationCount;
    }
}
