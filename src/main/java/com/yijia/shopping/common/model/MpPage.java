package com.yijia.shopping.common.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * MyBatis Plus 分页对象别名类，用于解决与 Spring Data Page 的命名冲突
 */
public class MpPage<T> extends Page<T> {
    public MpPage(long current, long size) {
        super(current, size);
    }
}
