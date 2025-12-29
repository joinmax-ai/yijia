package com.yijia.shopping.entity.common.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 热搜词统计（MongoDB）
 * 定期从search_history聚合统计
 */
@Data
@Document(collection = "hot_keywords")
public class HotKeywordDoc {

    @Id
    private String id;

    /** 搜索关键词 */
    @Indexed(unique = true)
    private String keyword;

    /** 搜索次数 */
    private Long searchCount;

    /** 最后搜索时间 */
    private LocalDateTime lastSearchTime;

    /** 统计更新时间 */
    private LocalDateTime updateTime;
}
