package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.careerguide.entity.SkillAlias;
import org.apache.ibatis.annotations.Mapper;

/**
 * 技能别名表的数据访问层。
 */
@Mapper
public interface SkillAliasMapper extends BaseMapper<SkillAlias> {
}
