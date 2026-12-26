package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.careerguide.dto.OccupationSkillRowVO;
import com.careerguide.entity.OccupationSkill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 职业-技能关联表的数据访问层。
 */
@Mapper
public interface OccupationSkillMapper extends BaseMapper<OccupationSkill> {

    /**
     * 管理端关联列表：带上职业名 / 技能名，按权重降序。
     * 三个筛选条件都可空，空表示不限。
     */
    @Select("<script>" +
            "SELECT os.id, os.occupation_id AS occupationId, o.name AS occupationName, " +
            "       os.skill_id AS skillId, s.name AS skillName, s.category AS skillCategory, " +
            "       os.requirement, os.weight, os.remark, os.source_type AS sourceType " +
            "FROM occupation_skill os " +
            "JOIN occupation o ON o.id = os.occupation_id " +
            "JOIN skill s ON s.id = os.skill_id " +
            "WHERE 1 = 1 " +
            "<if test=\"occupationId != null\">AND os.occupation_id = #{occupationId} </if>" +
            "<if test=\"skillId != null\">AND os.skill_id = #{skillId} </if>" +
            "<if test=\"sourceType != null and sourceType != ''\">AND os.source_type = #{sourceType} </if>" +
            "ORDER BY os.weight DESC, os.id " +
            "</script>")
    IPage<OccupationSkillRowVO> selectRowPage(IPage<OccupationSkillRowVO> page,
                                              @Param("occupationId") Long occupationId,
                                              @Param("skillId") Long skillId,
                                              @Param("sourceType") String sourceType);
}
