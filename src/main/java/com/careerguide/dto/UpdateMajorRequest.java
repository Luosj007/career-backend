package com.careerguide.dto;

/**
 * 切换当前专业的入参。
 */
public class UpdateMajorRequest {

    /** 目标专业 id，必填且必须存在 */
    private Long majorId;

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }
}
