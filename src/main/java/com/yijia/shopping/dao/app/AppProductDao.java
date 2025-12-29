package com.yijia.shopping.dao.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.app.mysql.AppProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * App商品DAO
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Mapper
public interface AppProductDao extends BaseMapper<AppProduct> {
}
