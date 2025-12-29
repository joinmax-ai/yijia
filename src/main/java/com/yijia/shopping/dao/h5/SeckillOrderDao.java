package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.SeckillOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SeckillOrderDao extends BaseMapper<SeckillOrder> {

    @Select("SELECT COUNT(*) FROM t_seckill_order WHERE member_id = #{memberId} AND seckill_product_id = #{seckillProductId} AND status != 2")
    int countMemberOrders(Long memberId, Long seckillProductId);
}
