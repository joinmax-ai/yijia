package com.yijia.shopping.entity.gov.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 政府端会员实体（映射member表）
 * 
 * @author YiJ ia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member")
public class GovMember extends BaseEntity {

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

    /** 政府认证状态：0未认证 1认证中 2已认证 3认证失败（Gov特有）*/
    private Integer govVerifyStatus;

    /** 政府机构名称（Gov特有）*/
    private String govOrgName;

    /** 政府机构代码（Gov特有）*/
    private String govOrgCode;

    /** 实名认证姓名（Gov特有）*/
    private String realName;

    /** 身份证号（Gov特有）*/
    private String idCardNo;

    /** 最后登录IP */
    private String loginIp;

    /** 最后登录时间 */
    private LocalDateTime loginTime;
}
