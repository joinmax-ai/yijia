package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.SearchHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 搜索历史 Mapper
 */
@Mapper
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {

    /**
     * 获取热搜词列表（最近7天，按搜索次数排序）
     */
    @Select("SELECT keyword, COUNT(*) as search_count " +
            "FROM t_search_history " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY keyword " +
            "ORDER BY search_count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getHotKeywords(int limit);
}
