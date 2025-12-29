package com.yijia.shopping.entity.app.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * App端会员实体（映射member表）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member")
public class AppMember extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 性别：0未知 1男 2女 */
    private Integer gender;

    /** 生日 */
    private LocalDateTime birthday;

    /** 会员等级ID */
    private Long levelId;

    /** 积分余额 */
    private Integer points;

    /** 账户余额（单位：分）*/
    private Long balance;

    /** 状态：0禁用 1启用 */
    private Integer status;

    /** 推送设备ID（App特有）*/
    private String deviceId;

    /** 推送Token（App特有）*/
    private String pushToken;

    /** App版本号（App特有）*/
    private String appVersion;

    /** 最后登录IP */
    private String loginIp;

    /** 最后登录时间 */
    private LocalDateTime loginTime;
}
