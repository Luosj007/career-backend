package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.careerguide.dto.AdminOccupationRowVO;
import com.careerguide.dto.CategoryCountVO;
import com.careerguide.dto.MajorItemVO;
import com.careerguide.dto.OccupationRowVO;
import com.careerguide.dto.SkillItemVO;
import com.careerguide.entity.Occupation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 职业表的数据访问层。
 */
@Mapper
public interface OccupationMapper extends BaseMapper<Occupation> {

    /** 学生端与管理端列表共用的基础筛选条件（keyword + category），外层自行拼 <where> 和附加条件 */
    String OCC_FILTER_BASE =
            "  <if test=\"keyword != null and keyword != ''\">" +
            "    AND o.name LIKE CONCAT('%', #{keyword}, '%')" +
            "  </if>" +
            "  <if test=\"category != null and category != ''\">" +
            "    AND o.category = #{category}" +
            "  </if>";

    /**
     * 职业列表分页：带技能数、关联专业数，支持按名称模糊、大类、门槛筛选与按专业数排序。
     *
     * 两个统计值用子查询算，比列表查完再逐行 count 少 N 次往返。
     * sort 只认 majors（相关专业数降序），其余一律按 id 升序。
     */
    @Select("<script>" +
            "SELECT o.id, o.code, o.name, o.category, o.barrier, " +
            "       o.source_type AS sourceType, " +
            "       (SELECT COUNT(*) FROM occupation_skill os WHERE os.occupation_id = o.id) AS skillCount, " +
            "       (SELECT COUNT(*) FROM major_occupation mo WHERE mo.occupation_id = o.id) AS majorCount " +
            "FROM occupation o " +
            "<where>" + OCC_FILTER_BASE +
            "  <if test=\"barrier != null and barrier != ''\">" +
            "    AND o.barrier = #{barrier}" +
            "  </if>" +
            "</where>" +
            "<choose>" +
            "  <when test=\"'majors'.equals(sort)\">" +
            "    ORDER BY majorCount DESC, o.id ASC" +
            "  </when>" +
            "  <otherwise>ORDER BY o.id ASC</otherwise>" +
            "</choose>" +
            "</script>")
    IPage<OccupationRowVO> selectRowPage(IPage<OccupationRowVO> page,
                                         @Param("keyword") String keyword,
                                         @Param("category") String category,
                                         @Param("barrier") String barrier,
                                         @Param("sort") String sort);

    /**
     * 管理端职业列表：在学生端字段基础上多带 definition / duties（编辑回填用），
     * 并支持按「是否已关联专业」筛选（linked = yes / no）。
     */
    @Select("<script>" +
            "SELECT o.id, o.code, o.name, o.category, o.barrier, o.definition, o.duties, " +
            "       o.source_type AS sourceType, o.created_at AS createdAt, " +
            "       (SELECT COUNT(*) FROM occupation_skill os WHERE os.occupation_id = o.id) AS skillCount, " +
            "       (SELECT COUNT(*) FROM major_occupation mo WHERE mo.occupation_id = o.id) AS majorCount " +
            "FROM occupation o " +
            "<where>" + OCC_FILTER_BASE +
            "  <if test=\"'yes'.equals(linked)\">" +
            "    AND EXISTS (SELECT 1 FROM major_occupation m2 WHERE m2.occupation_id = o.id)" +
            "  </if>" +
            "  <if test=\"'no'.equals(linked)\">" +
            "    AND NOT EXISTS (SELECT 1 FROM major_occupation m2 WHERE m2.occupation_id = o.id)" +
            "  </if>" +
            "</where>" +
            "ORDER BY o.id" +
            "</script>")
    IPage<AdminOccupationRowVO> selectAdminRowPage(IPage<AdminOccupationRowVO> page,
                                                   @Param("keyword") String keyword,
                                                   @Param("category") String category,
                                                   @Param("linked") String linked);

    /**
     * 职业大类清单 + 每类职业数，给列表页的「按大类浏览」和「全部大类」下拉用。
     * 按拼音排，不处理会按 Unicode 码点乱序。
     */
    @Select("SELECT category AS name, COUNT(*) AS `count` FROM occupation " +
            "GROUP BY category ORDER BY CONVERT(category USING gbk)")
    List<CategoryCountVO> selectCategories();

    /**
     * 查某职业的技能清单，排序：必备优先 → 权重降序 → 名称拼音序。
     * CONVERT(name USING gbk) 让中文按拼音排，不处理会按 Unicode 码点乱序。
     */
    @Select("SELECT os.skill_id AS skillId, s.name, s.category, os.requirement, os.weight, os.remark " +
            "FROM occupation_skill os JOIN skill s ON s.id = os.skill_id " +
            "WHERE os.occupation_id = #{occupationId} " +
            "ORDER BY (os.requirement = 'REQUIRED') DESC, os.weight DESC, CONVERT(s.name USING gbk)")
    List<SkillItemVO> selectSkills(@Param("occupationId") Long occupationId);

    /**
     * 查某职业的关联专业，按相关度降序。
     */
    @Select("SELECT mo.major_id AS majorId, m.name, mo.relevance " +
            "FROM major_occupation mo JOIN major m ON m.id = mo.major_id " +
            "WHERE mo.occupation_id = #{occupationId} " +
            "ORDER BY mo.relevance DESC")
    List<MajorItemVO> selectRelatedMajors(@Param("occupationId") Long occupationId);
}
