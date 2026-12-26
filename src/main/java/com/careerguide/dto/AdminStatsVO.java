package com.careerguide.dto;

import java.util.List;

/**
 * 管理端「数据总览」的全部指标。
 *
 * 一次请求返回整页需要的数据，避免前端发七八个请求各取一个 count。
 * 数据量都很小（几条 COUNT），合并成一个接口反而更快。
 */
public class AdminStatsVO {

    // ---------- 数据规模 ----------
    private long majorCount;
    /** 门类数，如 工学、管理学 */
    private long majorCategoryCount;
    private long occupationCount;
    /** 职业大类数，如 技术类、设计类 */
    private long occupationCategoryCount;
    private long skillCount;
    /** 技能分类数 */
    private long skillCategoryCount;

    // ---------- 待办 ----------
    private long pendingCount;
    /** 其中积压超过 24 小时的 */
    private long pendingOver24h;
    /** 一个专业都没挂的职业 */
    private long orphanOccupationCount;
    /** 一条技能都没要求的职业 */
    private long noSkillOccupationCount;

    // ---------- 近 7 日 ----------
    private long weeklyTotal;
    /** 近 7 日已审核的单里通过的比例，0-100；没有已审核记录时为 null */
    private Integer weeklyApprovalRate;
    /** 固定 7 项，没提交的日期补 0 */
    private List<DailyPointVO> weeklyTrend;

    // ---------- 最近提交 ----------
    private List<SubmissionVO> recent;

    public long getMajorCount() {
        return majorCount;
    }

    public void setMajorCount(long majorCount) {
        this.majorCount = majorCount;
    }

    public long getMajorCategoryCount() {
        return majorCategoryCount;
    }

    public void setMajorCategoryCount(long majorCategoryCount) {
        this.majorCategoryCount = majorCategoryCount;
    }

    public long getOccupationCount() {
        return occupationCount;
    }

    public void setOccupationCount(long occupationCount) {
        this.occupationCount = occupationCount;
    }

    public long getOccupationCategoryCount() {
        return occupationCategoryCount;
    }

    public void setOccupationCategoryCount(long occupationCategoryCount) {
        this.occupationCategoryCount = occupationCategoryCount;
    }

    public long getSkillCount() {
        return skillCount;
    }

    public void setSkillCount(long skillCount) {
        this.skillCount = skillCount;
    }

    public long getSkillCategoryCount() {
        return skillCategoryCount;
    }

    public void setSkillCategoryCount(long skillCategoryCount) {
        this.skillCategoryCount = skillCategoryCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getPendingOver24h() {
        return pendingOver24h;
    }

    public void setPendingOver24h(long pendingOver24h) {
        this.pendingOver24h = pendingOver24h;
    }

    public long getOrphanOccupationCount() {
        return orphanOccupationCount;
    }

    public void setOrphanOccupationCount(long orphanOccupationCount) {
        this.orphanOccupationCount = orphanOccupationCount;
    }

    public long getNoSkillOccupationCount() {
        return noSkillOccupationCount;
    }

    public void setNoSkillOccupationCount(long noSkillOccupationCount) {
        this.noSkillOccupationCount = noSkillOccupationCount;
    }

    public long getWeeklyTotal() {
        return weeklyTotal;
    }

    public void setWeeklyTotal(long weeklyTotal) {
        this.weeklyTotal = weeklyTotal;
    }

    public Integer getWeeklyApprovalRate() {
        return weeklyApprovalRate;
    }

    public void setWeeklyApprovalRate(Integer weeklyApprovalRate) {
        this.weeklyApprovalRate = weeklyApprovalRate;
    }

    public List<DailyPointVO> getWeeklyTrend() {
        return weeklyTrend;
    }

    public void setWeeklyTrend(List<DailyPointVO> weeklyTrend) {
        this.weeklyTrend = weeklyTrend;
    }

    public List<SubmissionVO> getRecent() {
        return recent;
    }

    public void setRecent(List<SubmissionVO> recent) {
        this.recent = recent;
    }
}
