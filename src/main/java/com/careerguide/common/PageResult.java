package com.careerguide.common;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 统一分页结构：列表页接口都返回这个结构，前端分页组件直接读 total。
 * 不可变对象，Jackson 序列化只读 getter。
 */
public class PageResult<T> {

    private final List<T> list;
    private final long total;
    private final long page;
    private final long size;

    private PageResult(List<T> list, long total, long page, long size) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    /** 直接从 MyBatis-Plus 分页结果构造，省去各 Service 重复传 page / size */
    public static <T> PageResult<T> of(IPage<T> result) {
        return new PageResult<>(result.getRecords(), result.getTotal(),
                result.getCurrent(), result.getSize());
    }

    /** 分页记录经过转换（如实体转 VO）后，仍复用原分页的总数和页码 */
    public static <T> PageResult<T> ofList(List<T> list, IPage<?> source) {
        return new PageResult<>(list, source.getTotal(), source.getCurrent(), source.getSize());
    }

    public List<T> getList() {
        return list;
    }

    public long getTotal() {
        return total;
    }

    public long getPage() {
        return page;
    }

    public long getSize() {
        return size;
    }
}
