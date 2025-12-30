package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会员收货地址实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_address")
public class MemberAddress extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会员ID */
    private Long memberId;

    /** 收货人姓*/
    private String name;

    /** 手机号"*/
    private String phone;

    /** 省份代码 */
    private String provinceCode;

    /** 城市代码 */
    private String cityCode;

    /** 区县代码 */
    private String districtCode;

    /** 详细地址 */
    private String address;

    /** 完整地址 (transient, computed from codes) */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String fullAddress;

    /** 是否默认地址款1*/
    private Integer isDefault;
}
