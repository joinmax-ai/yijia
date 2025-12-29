package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品收藏实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_favorite")
public class MemberFavorite extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会员ID */
    private Long memberId;

    /** 商品ID */
    private Long productId;

    /** 商品SKU */
    private String productSku;

    /** 商品名称(冗余) */
    private String productName;

    /** 商品图片(冗余) */
    private String productImage;

    /** 商品价格(冗余) */
    private java.math.BigDecimal productPrice;
}
