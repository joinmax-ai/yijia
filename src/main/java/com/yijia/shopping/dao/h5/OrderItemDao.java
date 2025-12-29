package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemDao extends BaseMapper<OrderItem> {

    @Select("SELECT * FROM t_order_item WHERE order_id = #{orderId}")
    List<OrderItem> selectByOrderId(String orderId);
}
