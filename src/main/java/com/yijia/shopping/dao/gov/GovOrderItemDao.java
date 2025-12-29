package com.yijia.shopping.dao.gov;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 政府订单明细DAO
 */
@Mapper
public interface GovOrderItemDao extends BaseMapper<OrderItem> {

}
