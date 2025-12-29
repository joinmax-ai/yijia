package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 搜索历史记录（MongoDB）
 */
@Data
@Document(collection = "search_history")
public class SearchHistoryDoc {

    @Id
    private String id;

    /** 搜索关键词 */
    @Indexed
    private String keyword;

    /** 会员ID（游客为空） */
    private Long memberId;

    /** IP地址 */
    private String ipAddress;

    /** 搜索结果数量 */
    private Integer resultCount;

    /** 搜索时间 */
    @Indexed
    private LocalDateTime createTime;
}
