package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.Promotion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PromotionDao extends BaseMapper<Promotion> {

    @Select("SELECT * FROM t_promotion WHERE status = 1 AND start_time <= NOW() AND end_time >= NOW() ORDER BY create_time DESC")
    List<Promotion> findActivePromotions();
}
