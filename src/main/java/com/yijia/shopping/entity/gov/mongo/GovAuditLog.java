package com.yijia.shopping.entity.gov.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 政府审核日志文档（MongoDB）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@Document(collection = "gov_audit_log")
@CompoundIndexes({
        @CompoundIndex(name = "idx_business_create", def = "{'businessType': 1, 'businessId': 1, 'createTime': -1}")
})
public class GovAuditLog {

    @Id
    private String id;

    /** 业务类型：1会员认证 2订单审核 3商品审核 */
    @Indexed
    private Integer businessType;

    /** 业务ID */
    @Indexed
    private Long businessId;

    /** 审核人ID */
    @Indexed
    private Long auditorId;

    /** 审核人姓名 */
    private String auditorName;

    /** 操作类型：1提交审核 2审核通过 3审核拒绝 4补充材料 */
    private Integer operationType;

    /** 操作前状态 */
    private Integer beforeStatus;

    /** 操作后状态 */
    private Integer afterStatus;

    /** 操作说明 */
    private String operationDesc;

    /** 操作IP */
    private String operationIp;

    /** 附加数据（JSON）*/
    private String extraData;

    /** 创建时间 */
    private LocalDateTime createTime;
}
