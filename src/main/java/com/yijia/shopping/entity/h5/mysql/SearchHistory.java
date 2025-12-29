package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 搜索历史记录实体
 */
@Data
@TableName("t_search_history")
public class SearchHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 搜索关键词 */
    private String keyword;

    /** 会员ID（游客为空） */
    private Long memberId;

    /** IP地址 */
    private String ipAddress;

    /** 搜索结果数量 */
    private Integer resultCount;

    /** 搜索时间 */
    private LocalDateTime createTime;
}
