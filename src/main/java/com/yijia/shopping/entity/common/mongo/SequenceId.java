package com.yijia.shopping.entity.common.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB自增序列实体类
 * 用于管理各集合的自增ID
 */
@Data
@Document(collection = "sequence_id")
public class SequenceId {

    @Id
    private String id;

    /** 集合名称 */
    private String collectionName;

    /** 当前序列*/
    private Long seqValue;
}
