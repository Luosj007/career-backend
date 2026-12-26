package com.careerguide.dto;

/**
 * 专业详情（首页 hero 与专业详情页共用）。
 *
 * 只放专业自身的属性；对口职业数、四档分布这类统计由推荐接口另行提供，
 * 避免一个接口承担两种职责。
 */
public class MajorDetailVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String subCategory;
    private String degree;
    private String description;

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
}
