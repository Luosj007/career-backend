package com.careerguide.util;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.careerguide.common.BizException;

import java.io.Serializable;

/**
 * 查库结果的小断言，收敛「查不到抛 404」「查到重复抛 409」的重复样板。
 */
public final class DbChecks {

    private DbChecks() {
    }

    /** 按主键查实体，查不到直接抛 404 */
    public static <T> T requireById(BaseMapper<T> mapper, Serializable id, String notFoundMessage) {
        T entity = mapper.selectById(id);
        if (entity == null) {
            throw new BizException(404, notFoundMessage);
        }
        return entity;
    }

    /** 指定条件下必须不存在记录（如名称唯一校验），存在则抛 409 */
    public static <T> void mustBeAbsent(BaseMapper<T> mapper, Wrapper<T> wrapper, String conflictMessage) {
        Long count = mapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BizException(409, conflictMessage);
        }
    }
}
