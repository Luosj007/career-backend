package com.careerguide.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.careerguide.dto.MajorOccupationRowVO;
import com.careerguide.entity.MajorOccupation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 专业-职业关联表的数据访问层。
 */
@Mapper
public interface MajorOccupationMapper extends BaseMapper<MajorOccupation> {

    /**
     * 管理端关联列表：带上专业名 / 职业名，按相关度降序。
     * 三个筛选条件都可空，空表示不限。
     */
    @Select("<script>" +
            "SELECT mo.id, mo.major_id AS majorId, m.name AS majorName, m.category AS majorCategory, " +
            "       mo.occupation_id AS occupationId, o.name AS occupationName, o.barrier AS occupationBarrier, " +
            "       mo.relevance, mo.remark, mo.source_type AS sourceType " +
            "FROM major_occupation mo " +
            "JOIN major m ON m.id = mo.major_id " +
            "JOIN occupation o ON o.id = mo.occupation_id " +
            "WHERE 1 = 1 " +
            "<if test=\"majorId != null\">AND mo.major_id = #{majorId} </if>" +
            "<if test=\"occupationId != null\">AND mo.occupation_id = #{occupationId} </if>" +
            "<if test=\"sourceType != null and sourceType != ''\">AND mo.source_type = #{sourceType} </if>" +
            "ORDER BY mo.relevance DESC, mo.id " +
            "</script>")
    IPage<MajorOccupationRowVO> selectRowPage(IPage<MajorOccupationRowVO> page,
                                              @Param("majorId") Long majorId,
                                              @Param("occupationId") Long occupationId,
                                              @Param("sourceType") String sourceType);
}
