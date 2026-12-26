package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.careerguide.dto.AuditLogVO;
import com.careerguide.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 审核日志表的数据访问层。
 *
 * 日志只增不改不删，所以除了 BaseMapper 的 insert，只提供管理端列表查询。
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {

    /**
     * 管理端日志列表：join user 带出操作人用户名，按时间倒序。
     *
     * 三个筛选条件都可为空：keyword 同时匹配提交单号（精确）、操作人、理由；
     * since 用于「近 7 / 30 天」，由 Service 换算成时间点，SQL 不做日期函数运算。
     */
    @Select("<script>" +
            "SELECT l.id, l.submission_id, l.action, l.operator_id, " +
            "       u.username AS operator_name, l.comment, l.created_at " +
            "FROM audit_log l " +
            "LEFT JOIN user u ON u.id = l.operator_id " +
            "WHERE 1 = 1 " +
            "<if test=\"action != null and action != ''\">AND l.action = #{action} </if>" +
            "<if test=\"since != null\">AND l.created_at &gt;= #{since} </if>" +
            "<if test=\"keyword != null and keyword != ''\">" +
            "AND (u.username LIKE CONCAT('%', #{keyword}, '%') " +
            "     OR l.comment LIKE CONCAT('%', #{keyword}, '%') " +
            "     OR CAST(l.submission_id AS CHAR) = #{keyword}) " +
            "</if>" +
            "ORDER BY l.created_at DESC, l.id DESC" +
            "</script>")
    IPage<AuditLogVO> selectLogPage(IPage<AuditLogVO> page,
                                    @Param("keyword") String keyword,
                                    @Param("action") String action,
                                    @Param("since") LocalDateTime since);
}
