package com.yijia.shopping.entity.common;

import lombok.Data;
import java.io.Serializable;

/**
 * 网站配置信息
 */
@Data
public class SiteConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 网站名称 */
    private String siteName;

    /** 网站Logo */
    private String logo;

    /** 网站副标题/描述 */
    private String siteDesc;

    /** 版权信息 */
    private String copyright;

    /** ICP备案号 */
    private String icp;

    /** 客服电话 */
    private String servicePhone;

    /** 客服邮箱 */
    private String serviceEmail;

    /** 验证码有效期（秒） */
    private Integer smsCodeExpireSeconds;

    /** 验证码发送间隔（秒） */
    private Integer smsCodeIntervalSeconds;

    /** 隐私政策 (富文本) */
    private String privacyPolicy;

    /** 用户协议 (富文本) */
    private String userAgreement;
}
