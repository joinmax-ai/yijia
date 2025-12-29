package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.CartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartItemDao extends BaseMapper<CartItem> {
}
