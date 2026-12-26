package com.careerguide.service;

import com.careerguide.dto.SubmissionVO;
import com.careerguide.entity.Submission;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/**
 * 提交单实体 → VO 的转换器。
 *
 * 学生端和管理端都要返回提交单，转换逻辑只写这一处。
 * 与实体唯一的区别：payload 从数据库里的 JSON 字符串转成真正的 JSON 对象。
 */
@Component
public class SubmissionConverter {

    private final ObjectMapper objectMapper;

    public SubmissionConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * @param submitterName 提交人用户名，学生看自己的列表时可以不传（null）
     */
    public SubmissionVO toVO(Submission s, String submitterName) {
        SubmissionVO vo = new SubmissionVO();
        vo.setId(s.getId());
        vo.setSubmitType(s.getSubmitType());
        vo.setTargetKey(s.getTargetKey());
        vo.setPayload(readJson(s.getPayload()));
        vo.setReason(s.getReason());
        vo.setStatus(s.getStatus());
        vo.setSubmitterId(s.getSubmitterId());
        vo.setSubmitterName(submitterName);
        vo.setReviewerId(s.getReviewerId());
        vo.setReviewComment(s.getReviewComment());
        vo.setCreatedAt(s.getCreatedAt());
        vo.setReviewedAt(s.getReviewedAt());
        return vo;
    }

    /** 解析 payload。库里存的应该都是合法 JSON，解析失败返回 null 由调用方判断 */
    public JsonNode readJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
