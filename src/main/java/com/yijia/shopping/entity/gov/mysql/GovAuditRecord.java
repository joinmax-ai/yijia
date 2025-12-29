package com.yijia.shopping.entity.gov.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 政府审核记录实体
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_audit_record")
public class GovAuditRecord extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型：1会员认证 2订单审核 3商品审核 */
    private Integer businessType;

    /** 业务ID */
    private Long businessId;

    /** 审核人ID */
    private Long auditorId;

    /** 审核人姓名 */
    private String auditorName;

    /** 审核状态：0待审核 1审核通过 2审核拒绝 */
    private Integer auditStatus;

    /** 审核意见 */
    private String auditComment;

    /** 审核附件（JSON数组）*/
    private String auditAttachments;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 备注 */
    private String remark;
}
