package com.careerguide.dto;

/**
 * 职业大类的分布数量，给列表页「按大类浏览」用。
 */
public class CategoryCountVO {

    private String name;
    private Integer count;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
