package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.careerguide.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表的数据访问层。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
