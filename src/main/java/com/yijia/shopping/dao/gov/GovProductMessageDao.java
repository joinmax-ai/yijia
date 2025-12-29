package com.yijia.shopping.dao.gov;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.admin.mysql.SysProductMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 政府商品变更消息DAO
 */
@Mapper
public interface GovProductMessageDao extends BaseMapper<SysProductMessage> {

}
