package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.MemberLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MemberLevelDao extends BaseMapper<MemberLevel> {

    @Select("SELECT * FROM t_member_level WHERE status = 1 AND growth_value <= #{growthValue} ORDER BY growth_value DESC LIMIT 1")
    MemberLevel findLevelByGrowthValue(Integer growthValue);
}
