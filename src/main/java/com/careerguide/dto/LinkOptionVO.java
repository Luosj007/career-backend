package com.careerguide.dto;

/**
 * 关联管理弹窗 / 筛选下拉里的一个候选项。
 * extra 用来放分类（专业门类、职业大类、技能分类），
 * 名字相近时能一眼区分，例如「JavaScript · 编程语言」。
 */
public class LinkOptionVO {

    private Long id;
    private String name;
    private String extra;

    public LinkOptionVO() {
    }

    public LinkOptionVO(Long id, String name, String extra) {
        this.id = id;
        this.name = name;
        this.extra = extra;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExtra() {
        return extra;
    }

    public void setExtra(String extra) {
        this.extra = extra;
    }
}
