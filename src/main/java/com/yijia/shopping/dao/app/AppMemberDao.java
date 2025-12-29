package com.yijia.shopping.dao.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.app.mysql.AppMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * App会员DAO
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Mapper
public interface AppMemberDao extends BaseMapper<AppMember> {
    
    AppMember selectByUsername(String username);
    
    AppMember selectByPhone(String phone);
    
    AppMember selectByDeviceId(String deviceId);
}
