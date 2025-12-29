package com.yijia.shopping.dao.gov;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.gov.mysql.GovMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 政府会员DAO
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Mapper
public interface GovMemberDao extends BaseMapper<GovMember> {
    
    GovMember selectByUsername(String username);
    
    GovMember selectByGovOrgCode(String govOrgCode);
}
