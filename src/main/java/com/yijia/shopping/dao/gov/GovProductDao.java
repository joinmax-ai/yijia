package com.yijia.shopping.dao.gov;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.admin.mysql.SysProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 政府商品DAO
 * 提供给政府电子卖场的商品数据访问
 */
@Mapper
public interface GovProductDao extends BaseMapper<SysProduct> {

}
