package com.yijia.shopping.dao.gov;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 政府订单DAO
 * 政府电子卖场推送的订单数据访问
 */
@Mapper
public interface GovOrderDao extends BaseMapper<Order> {

}
