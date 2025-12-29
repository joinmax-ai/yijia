package com.yijia.shopping.dao.gov;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.gov.mysql.GovAuditRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 政府审核记录DAO
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Mapper
public interface GovAuditRecordDao extends BaseMapper<GovAuditRecord> {
}
