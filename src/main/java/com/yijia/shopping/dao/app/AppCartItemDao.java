package com.yijia.shopping.dao.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.app.mysql.AppCartItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * App购物车DAO
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Mapper
public interface AppCartItemDao extends BaseMapper<AppCartItem> {
}
