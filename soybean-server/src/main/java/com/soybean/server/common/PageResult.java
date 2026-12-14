package com.soybean.server.common;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 分页结果，结构与前端 Api.Common.PaginatingQueryRecord 保持一致
 */
@Data
public class PageResult<T> {

    /** 当前页数据 */
    private List<T> records;

    /** 当前页码，从 1 开始 */
    private long current;

    /** 每页条数 */
    private long size;

    /** 总条数 */
    private long total;

    public PageResult() {
        this.records = Collections.emptyList();
    }

    public PageResult(List<T> records, long current, long size, long total) {
        this.records = records;
        this.current = current;
        this.size = size;
        this.total = total;
    }
}
