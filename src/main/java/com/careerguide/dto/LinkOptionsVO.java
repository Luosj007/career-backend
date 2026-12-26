package com.careerguide.dto;

import java.util.List;

/**
 * 关联管理左侧下拉与弹窗的候选项集合。
 *
 * 专业 11 条、职业 31 条、技能 51 条，一次全给比按关键字远程搜索更省事，
 * 前端的 antd Select 自带本地过滤。
 */
public class LinkOptionsVO {

    private List<LinkOptionVO> majors;
    private List<LinkOptionVO> occupations;
    private List<LinkOptionVO> skills;

    public List<LinkOptionVO> getMajors() {
        return majors;
    }

    public void setMajors(List<LinkOptionVO> majors) {
        this.majors = majors;
    }

    public List<LinkOptionVO> getOccupations() {
        return occupations;
    }

    public void setOccupations(List<LinkOptionVO> occupations) {
        this.occupations = occupations;
    }

    public List<LinkOptionVO> getSkills() {
        return skills;
    }

    public void setSkills(List<LinkOptionVO> skills) {
        this.skills = skills;
    }
}
