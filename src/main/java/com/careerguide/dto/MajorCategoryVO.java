package com.careerguide.dto;

import java.util.List;

/**
 * 一个门类及其下属的专业类，给管理端「门类 / 专业类」两个联动下拉用。
 */
public class MajorCategoryVO {

    private String category;
    private List<String> subCategories;

    public MajorCategoryVO() {
    }

    public MajorCategoryVO(String category, List<String> subCategories) {
        this.category = category;
        this.subCategories = subCategories;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getSubCategories() {
        return subCategories;
    }

    public void setSubCategories(List<String> subCategories) {
        this.subCategories = subCategories;
    }
}
