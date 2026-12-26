package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.SkillRowVO;
import com.careerguide.entity.Skill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 技能表的数据访问层。
 */
@Mapper
public interface SkillMapper extends BaseMapper<Skill> {

    /**
     * 技能库分页：带「被多少职业要求」的计数和别名串。
     *
     * keyword 同时匹配技能名和别名——搜「JS」能命中 JavaScript，这是技能库的核心体验。
     * 别名用 GROUP_CONCAT 拼成 aliasText，Service 再拆成 List，避免用 collection 映射。
     */
    @Select("<script>" +
            "SELECT s.id, s.name, s.category, s.description, " +
            "       s.source_type AS sourceType, " +
            "       (SELECT COUNT(*) FROM occupation_skill os WHERE os.skill_id = s.id) AS occupationCount, " +
            "       (SELECT GROUP_CONCAT(sa.alias ORDER BY sa.alias SEPARATOR '|') " +
            "          FROM skill_alias sa WHERE sa.skill_id = s.id) AS aliasText " +
            "FROM skill s " +
            "<where>" +
            "  <if test=\"keyword != null and keyword != ''\">" +
            "    AND (s.name LIKE CONCAT('%', #{keyword}, '%')" +
            "      OR EXISTS (SELECT 1 FROM skill_alias sa " +
            "                 WHERE sa.skill_id = s.id AND sa.alias LIKE CONCAT('%', #{keyword}, '%')))" +
            "  </if>" +
            "  <if test=\"category != null and category != ''\">" +
            "    AND s.category = #{category}" +
            "  </if>" +
            "</where>" +
            "ORDER BY s.id" +
            "</script>")
    IPage<SkillRowVO> selectRowPage(IPage<SkillRowVO> page,
                                    @Param("keyword") String keyword,
                                    @Param("category") String category);

    /**
     * 技能分类清单 + 每类数量，给左侧分类栏用。
     */
    @Select("SELECT category AS name, COUNT(*) AS `count` FROM skill " +
            "GROUP BY category ORDER BY CONVERT(category USING gbk)")
    List<CategoryCountVO> selectCategories();
}
