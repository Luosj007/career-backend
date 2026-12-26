package com.careerguide.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.careerguide.common.AdminGuard;
import com.careerguide.common.BizException;
import com.careerguide.common.PageResult;
import com.careerguide.dto.AuditLogVO;
import com.careerguide.mapper.AuditLogMapper;
import com.careerguide.util.EnumCheck;
import com.careerguide.util.StringUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 管理端审核日志。
 *
 * 只读：日志表不提供修改和删除，是「谁在什么时候做了什么判断」的唯一凭据。
 * 时间筛选在前端是「近 7 天 / 近 30 天」，这里换算成 since 时间点交给 SQL，
 * 避免在 SQL 里对 created_at 做函数运算导致索引失效。
 */
@Service
public class AdminAuditLogService {

    private static final Set<String> ACTIONS = Set.of("APPROVE", "REJECT");

    private final AuditLogMapper auditLogMapper;

    public AdminAuditLogService(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    public PageResult<AuditLogVO> page(int page, int size, String keyword, String action, Integer days) {
        AdminGuard.require();
        String act = EnumCheck.optional(action, ACTIONS, "动作只能是 APPROVE / REJECT");
        if (days != null && days <= 0) {
            throw new BizException(400, "天数必须大于 0");
        }

        String kw = StringUtil.trimToNull(keyword);
        if (kw != null) {
            kw = kw.replace("#", "");
        }
        LocalDateTime since = days == null ? null : LocalDateTime.now().minusDays(days);

        IPage<AuditLogVO> result = auditLogMapper.selectLogPage(new Page<>(page, size), kw, act, since);
        return PageResult.of(result);
    }
}
