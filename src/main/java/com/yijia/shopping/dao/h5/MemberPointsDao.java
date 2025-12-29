package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.MemberPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MemberPointsDao extends BaseMapper<MemberPoints> {

    @Select("SELECT COALESCE(SUM(CASE WHEN type = 1 THEN points ELSE -points END), 0) FROM t_member_points WHERE member_id = #{memberId}")
    Integer getMemberTotalPoints(Long memberId);

    @Select("SELECT COALESCE(balance, 0) FROM t_member_points WHERE member_id = #{memberId} ORDER BY id DESC LIMIT 1")
    Integer getMemberCurrentBalance(Long memberId);
}
