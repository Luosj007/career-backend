package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.careerguide.dto.MajorCardVO;
import com.careerguide.dto.MajorRowVO;
import com.careerguide.dto.OccupationItemVO;
import com.careerguide.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 专业表的数据访问层。
 * 继承 BaseMapper 后，增删改查（selectList / selectById / insert / updateById / deleteById）
 * 全都自带，不用写 SQL。复杂查询再单独写。
 */
@Mapper
public interface MajorMapper extends BaseMapper<Major> {

    /**
     * 卡片与管理端表格字段完全一致，共用同一段查询（列别名直接映射驼峰属性）。
     * keyword 同时匹配专业名称与专业代码，专业库与管理端同一口径。
     */
    String MAJOR_PAGE_SQL = "<script>" +
            "SELECT m.id, m.code, m.name, m.category, m.sub_category AS subCategory, m.degree, m.description, " +
            "       (SELECT COUNT(*) FROM major_occupation mo WHERE mo.major_id = m.id) AS occupationCount " +
            "FROM major m " +
            "<where>" +
            "  <if test=\"keyword != null and keyword != ''\">" +
            "    AND (m.name LIKE CONCAT('%', #{keyword}, '%') OR m.code LIKE CONCAT('%', #{keyword}, '%'))" +
            "  </if>" +
            "  <if test=\"category != null and category != ''\">AND m.category = #{category}</if>" +
            "  <if test=\"subCategory != null and subCategory != ''\">AND m.sub_category = #{subCategory}</if>" +
            "</where>" +
            "ORDER BY m.id" +
            "</script>";

    /**
     * 查某专业的关联职业，按相关度降序。
     */
    @Select("SELECT mo.occupation_id AS occupationId, o.name, o.category, o.barrier, mo.relevance, mo.remark, " +
            "(SELECT COUNT(*) FROM occupation_skill os WHERE os.occupation_id = o.id) AS skillCount " +
            "FROM major_occupation mo JOIN occupation o ON o.id = mo.occupation_id " +
            "WHERE mo.major_id = #{majorId} " +
            "ORDER BY mo.relevance DESC")
    List<OccupationItemVO> selectOccupations(@Param("majorId") Long majorId);

    /**
     * 该专业对口职业覆盖的去重技能数。
     * 与「技能需求总条数」不同：多门职业都要求 Java 时只算一次。
     */
    @Select("SELECT COUNT(DISTINCT os.skill_id) FROM major_occupation mo " +
            "JOIN occupation_skill os ON os.occupation_id = mo.occupation_id " +
            "WHERE mo.major_id = #{majorId}")
    int countSkills(@Param("majorId") Long majorId);

    /** 专业库卡片分页：带对口职业数 */
    @Select(MAJOR_PAGE_SQL)
    IPage<MajorCardVO> selectCardPage(IPage<MajorCardVO> page,
                                      @Param("keyword") String keyword,
                                      @Param("category") String category,
                                      @Param("subCategory") String subCategory);

    /** 管理端专业列表：带对口职业数（与卡片列表同一条 SQL） */
    @Select(MAJOR_PAGE_SQL)
    IPage<MajorRowVO> selectRowPage(IPage<MajorRowVO> page,
                                    @Param("keyword") String keyword,
                                    @Param("category") String category,
                                    @Param("subCategory") String subCategory);
}
