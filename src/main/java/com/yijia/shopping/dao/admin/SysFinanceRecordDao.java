package com.yijia.shopping.dao.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.admin.mysql.SysFinanceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface SysFinanceRecordDao extends BaseMapper<SysFinanceRecord> {

    @Select("SELECT COALESCE(SUM(CASE WHEN type = 1 THEN amount ELSE 0 END), 0) FROM t_finance_record WHERE status = 1")
    BigDecimal getTotalIncome();

    @Select("SELECT COALESCE(SUM(CASE WHEN type = 2 THEN amount ELSE 0 END), 0) FROM t_finance_record WHERE status = 1")
    BigDecimal getTotalExpense();

    @Select("SELECT COALESCE(SUM(CASE WHEN type = 3 THEN amount ELSE 0 END), 0) FROM t_finance_record WHERE status = 1")
    BigDecimal getTotalRefund();
}
