package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.careerguide.entity.Submission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提交单表的数据访问层。
 */
@Mapper
public interface SubmissionMapper extends BaseMapper<Submission> {
}
