package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品变更消息实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_message")
public class SysProductMessage extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商品编码 */
    private String productCode;

    /** 变更类型 1新增 2价格变更 3库存变更 4状态变更 5信息变更 */
    private Integer changeType;

    /** 变更前数据（JSON） */
    private String beforeData;

    /** 变更后数据（JSON） */
    private String afterData;

    /** 处理状态：0待处理 1已处理 2处理失败 */
    private Integer status;

    /** 处理结果 */
    private String result;
}
