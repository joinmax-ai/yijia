package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MemberDao extends BaseMapper<Member> {

    @Select("SELECT * FROM t_member WHERE open_id = #{openId} LIMIT 1")
    Member selectByOpenId(String openId);

    @Select("SELECT * FROM t_member WHERE union_id = #{unionId} LIMIT 1")
    Member selectByUnionId(String unionId);

    @Select("SELECT * FROM t_member WHERE phone = #{phone} LIMIT 1")
    Member selectByPhone(String phone);
}
