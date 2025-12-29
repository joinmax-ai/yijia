package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 财务流水记录实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_finance_record")
public class SysFinanceRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 流水号 */
    private String tradeNo;

    /** 关联订单号 */
    private String orderId;

    /** 类型 1收入 2支出 3退款 */
    private Integer type;

    /** 金额 */
    private BigDecimal amount;

    /** 余额（流水后余额） */
    private BigDecimal balance;

    /** 支付方式 1支付宝 2微信 3银行卡 4线下 */
    private Integer payMethod;

    /** 对方账户 */
    private String counterAccount;

    /** 备注 */
    private String remark;

    /** 状态 0待确认 1已确认 2已取消 */
    private Integer status;

    /** 操作人 */
    private String operator;
}
