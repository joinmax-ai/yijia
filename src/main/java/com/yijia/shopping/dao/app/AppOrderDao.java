package com.yijia.shopping.dao.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.app.mysql.AppOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * App订单DAO
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Mapper
public interface AppOrderDao extends BaseMapper<AppOrder> {
}
