package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品评论 MongoDB文档
 */
@Data
@Document(collection = "product_review")
public class ProductReviewDoc {

    @Id
    private String id;

    /** 商品ID */
    private Long productId;

    /** 订单ID */
    private String orderId;

    /** 会员ID */
    private Long memberId;

    /** 会员昵称 */
    private String memberName;

    /** 会员头像 */
    private String memberAvatar;

    /** SKU规格 */
    private String skuSpecs;

    /** 评分 1-5 */
    private Integer rating;

    /** 评论内容 */
    private String content;

    /** 评论图片 */
    private List<String> images;

    /** 评论视频 */
    private String videoUrl;

    /** 是否匿名 */
    private Boolean anonymous;

    /** 商家回复 */
    private String reply;

    /** 回复时间 */
    private LocalDateTime replyTime;

    /** 点赞*/
    private Integer likeCount;

    /** 创建时间 */
    private LocalDateTime createTime;
}
