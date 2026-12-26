package com.careerguide.dto;

/**
 * 管理端新增 / 编辑专业的入参。
 *
 * 新增与编辑共用：编辑时数据库里被清空的字段要真的写成 NULL，
 * 所以 Service 用 UpdateWrapper 逐字段 set，而不是 updateById。
 */
public class MajorRequest {

    private String code;
    private String name;
    private String category;
    private String subCategory;
    private String degree;
    private String description;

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
