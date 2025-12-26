package com.yijia.shopping.common.model;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * MongoDB 分页对象别名类，用于区分 MyBatis Plus 的 MpPage
 */
public class MongoPage<T> extends PageImpl<T> {

    public MongoPage(List<T> content, Pageable pageable, long total) {
        super(content, pageable, total);
    }

    public MongoPage(List<T> content) {
        super(content);
    }
}
