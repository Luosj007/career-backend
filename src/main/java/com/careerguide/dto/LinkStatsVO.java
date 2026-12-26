package com.careerguide.dto;

/**
 * 关联管理两个 Tab 的条数，进页面时一次拿到，
 * 不用为了显示另一个 Tab 的数字多请求一次列表。
 */
public class LinkStatsVO {

    /** 专业—职业关联条数 */
    private long majorOccupation;
    /** 职业—技能关联条数 */
    private long occupationSkill;

    public LinkStatsVO() {
    }

    public LinkStatsVO(long majorOccupation, long occupationSkill) {
        this.majorOccupation = majorOccupation;
        this.occupationSkill = occupationSkill;
    }

    public long getMajorOccupation() {
        return majorOccupation;
    }

    public void setMajorOccupation(long majorOccupation) {
        this.majorOccupation = majorOccupation;
    }

    public long getOccupationSkill() {
        return occupationSkill;
    }

    public void setOccupationSkill(long occupationSkill) {
        this.occupationSkill = occupationSkill;
    }
}
