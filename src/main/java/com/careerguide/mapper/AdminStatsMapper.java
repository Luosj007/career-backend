package com.careerguide.mapper;

import com.careerguide.dto.DailyPointVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端数据总览用的聚合查询。
 *
 * 都是 COUNT 级查询，走的是各表的索引，单独放一个 Mapper 而不是塞进
 * OccupationMapper 之类——它不属于任何一张实体表。
 */
@Mapper
public interface AdminStatsMapper {

    // ---------- 数据规模 ----------

    @Select("SELECT COUNT(*) FROM major")
    long countMajors();

    @Select("SELECT COUNT(DISTINCT category) FROM major")
    long countMajorCategories();

    @Select("SELECT COUNT(*) FROM occupation")
    long countOccupations();

    @Select("SELECT COUNT(DISTINCT category) FROM occupation")
    long countOccupationCategories();

    @Select("SELECT COUNT(*) FROM skill")
    long countSkills();

    @Select("SELECT COUNT(DISTINCT category) FROM skill")
    long countSkillCategories();

    // ---------- 待办 ----------

    @Select("SELECT COUNT(*) FROM submission WHERE status = 'PENDING'")
    long countPending();

    @Select("SELECT COUNT(*) FROM submission WHERE status = 'PENDING' AND created_at < #{before}")
    long countPendingBefore(@Param("before") LocalDateTime before);

    /** 一个专业都没挂的职业：学生从任何专业都走不到它 */
    @Select("SELECT COUNT(*) FROM occupation o " +
            "WHERE NOT EXISTS (SELECT 1 FROM major_occupation mo WHERE mo.occupation_id = o.id)")
    long countOrphanOccupations();

    /** 一条技能都没要求的职业：详情页会空一块 */
    @Select("SELECT COUNT(*) FROM occupation o " +
            "WHERE NOT EXISTS (SELECT 1 FROM occupation_skill os WHERE os.occupation_id = o.id)")
    long countNoSkillOccupations();

    // ---------- 近 7 日 ----------

    /** 按天分组，只返回有提交的日期；缺的日期由 Service 补 0 */
    @Select("SELECT DATE_FORMAT(created_at, '%m-%d') AS day, COUNT(*) AS total " +
            "FROM submission WHERE created_at >= #{from} " +
            "GROUP BY DATE_FORMAT(created_at, '%m-%d')")
    List<DailyPointVO> countDailySince(@Param("from") LocalDateTime from);

    @Select("SELECT COUNT(*) FROM submission WHERE created_at >= #{from}")
    long countSince(@Param("from") LocalDateTime from);

    @Select("SELECT COUNT(*) FROM submission " +
            "WHERE created_at >= #{from} AND status = 'APPROVED'")
    long countApprovedSince(@Param("from") LocalDateTime from);

    /** 分母：已审核完的（通过 + 驳回），待审核的不该拉低通过率 */
    @Select("SELECT COUNT(*) FROM submission " +
            "WHERE created_at >= #{from} AND status <> 'PENDING'")
    long countReviewedSince(@Param("from") LocalDateTime from);
}
