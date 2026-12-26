package com.careerguide.dto;

/**
 * 近 7 日提交趋势里的一天。
 *
 * day 用 MM-dd，只服务「最近 7 天」这一张图，跨年也不会有歧义。
 */
public class DailyPointVO {

    private String day;
    private long total;

    public DailyPointVO() {
    }

    public DailyPointVO(String day, long total) {
        this.day = day;
        this.total = total;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}
