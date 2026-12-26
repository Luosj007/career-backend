package com.careerguide.service;

import com.careerguide.common.AdminGuard;
import com.careerguide.dto.AdminStatsVO;
import com.careerguide.dto.DailyPointVO;
import com.careerguide.mapper.AdminStatsMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理端数据总览。
 *
 * 把整页指标合成一次查询：各表 COUNT、近 7 日按天分组、最近 5 条提交。
 * 7 日趋势在服务端补齐没有提交的日期，前端拿到的永远是 7 项，不用自己补。
 */
@Service
public class AdminStatsService {

    /** 最近提交取几条 */
    private static final int RECENT_SIZE = 5;
    /** 图表横轴格式，只服务最近 7 天 */
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MM-dd");

    private final AdminStatsMapper statsMapper;
    private final AdminSubmissionService adminSubmissionService;

    public AdminStatsService(AdminStatsMapper statsMapper,
                             AdminSubmissionService adminSubmissionService) {
        this.statsMapper = statsMapper;
        this.adminSubmissionService = adminSubmissionService;
    }

    public AdminStatsVO overview() {
        AdminGuard.require();

        AdminStatsVO vo = new AdminStatsVO();

        // ---------- 数据规模 ----------
        vo.setMajorCount(statsMapper.countMajors());
        vo.setMajorCategoryCount(statsMapper.countMajorCategories());
        vo.setOccupationCount(statsMapper.countOccupations());
        vo.setOccupationCategoryCount(statsMapper.countOccupationCategories());
        vo.setSkillCount(statsMapper.countSkills());
        vo.setSkillCategoryCount(statsMapper.countSkillCategories());

        // ---------- 待办 ----------
        vo.setPendingCount(statsMapper.countPending());
        vo.setPendingOver24h(statsMapper.countPendingBefore(LocalDateTime.now().minusHours(24)));
        vo.setOrphanOccupationCount(statsMapper.countOrphanOccupations());
        vo.setNoSkillOccupationCount(statsMapper.countNoSkillOccupations());

        // ---------- 近 7 日 ----------
        LocalDate start = LocalDate.now().minusDays(6);
        LocalDateTime from = start.atStartOfDay();

        Map<String, Long> byDay = statsMapper.countDailySince(from).stream()
                .collect(Collectors.toMap(DailyPointVO::getDay, DailyPointVO::getTotal));

        List<DailyPointVO> trend = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            String key = start.plusDays(i).format(DAY);
            trend.add(new DailyPointVO(key, byDay.getOrDefault(key, 0L)));
        }
        vo.setWeeklyTrend(trend);
        vo.setWeeklyTotal(statsMapper.countSince(from));

        // 通过率分母只算已审核的（通过 + 驳回），待审核的不该拉低它
        long reviewed = statsMapper.countReviewedSince(from);
        vo.setWeeklyApprovalRate(reviewed == 0
                ? null
                : (int) Math.round(statsMapper.countApprovedSince(from) * 100.0 / reviewed));

        // ---------- 最近提交 ----------
        vo.setRecent(adminSubmissionService.pageForAdmin(1, RECENT_SIZE, null).getList());

        return vo;
    }
}
