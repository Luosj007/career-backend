package com.careerguide.dto;

/**
 * 审核操作的入参（通过 / 驳回共用）。
 *
 * 驳回时必填——它是提交人知道「为什么被驳回」的唯一来源；
 * 通过时可选，用来记录「为什么同意」。
 */
public class ReviewRequest {

    /** 审核备注 / 驳回理由 */
    private String reviewComment;

    public String getReviewComment() {
        return reviewComment;
    }

    public void setReviewComment(String reviewComment) {
        this.reviewComment = reviewComment;
    }
}
