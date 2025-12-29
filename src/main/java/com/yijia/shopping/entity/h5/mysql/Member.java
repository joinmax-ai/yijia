package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * H5会员实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member")
public class Member extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 微信openId */
    private String openId;

    /** 微信unionId */
    private String unionId;

    /** 用户*/
    private String username;

    /** 密码 */
    private String password;

    /** 邮箱 */
    private String email;

    /** 手机号"*/
    private String phone;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 性别未知 12*/
    private Integer gender;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 生日 */
    private String birthday;

    /** 积分 */
    private Integer points;

    /** 成长*/
    private Integer growthValue;

    /** 会员等级ID */
    private Long levelId;

    /** 状态：0禁用 1启用用 */
    private Integer status;

    /** 款后登录时*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginTime;

    /** 款后登录IP */
    private String lastLoginIp;
}
