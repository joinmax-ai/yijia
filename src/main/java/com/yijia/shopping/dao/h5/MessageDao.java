package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MessageDao extends BaseMapper<Message> {

    @Select("SELECT COUNT(*) FROM t_message WHERE receiver_id = #{memberId} AND read_status = 0")
    int countUnread(Long memberId);

    @Update("UPDATE t_message SET read_status = 1, read_time = NOW() WHERE receiver_id = #{memberId} AND read_status = 0")
    int markAllRead(Long memberId);
}
