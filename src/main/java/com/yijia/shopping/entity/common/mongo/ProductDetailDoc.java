package com.yijia.shopping.entity.common.mongo;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 商品详情 MongoDB文档
 * 存储商品富文本详情参数规格等非结构化数据
 */
@Data
@Document(collection = "product_detail")
public class ProductDetailDoc {

    @Id
    private String id;

    /** 商品ID（关联MySQL中的product_id */
    private Long productId;

    /** 商品详情HTML（富文本 */
    private String detailHtml;

    /** 移动端详情HTML */
    private String mobileDetailHtml;

    /** 技术参数JSON */
    private String parameters;

    /** 不配送地区（如：新疆, 西藏） */
    private String excludedRegions;

    /** 可配送地区（如果设置了此字段，则只配送到这些地区） */
    private String deliveryRegions;

    /** 配送模式：exclude=排除模式(excludedRegions), include=包含模式(deliveryRegions) */
    private String deliveryMode;

    private List<SpecParam> specParams;

    /** 商品属1款 */
    private Map<String, String> attributes;

    /** 商品图片列表 */
    private List<String> images;

    /** 商品视频URL */
    private String videoUrl;

    /** SKU规格信息 */
    private List<SkuSpec> skuSpecs;

    /** 更新时间 */
    private LocalDateTime updateTime;

    @Data
    public static class SpecParam {
        private String name; // 参数
        private String value; // 参数
        private String unit; // 单位
    }

    @Data
    public static class SkuSpec {
        private Long skuId;
        private String specs; // 规格值，"红色,256G"
        private List<String> images; // SKU图片
    }
}
