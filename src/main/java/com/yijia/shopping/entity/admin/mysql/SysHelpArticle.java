package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帮助中心文章实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_help_article")
public class SysHelpArticle extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 排序 */
    private Integer sort;

    /** 浏览量 */
    private Integer viewCount;

    /** 状态,0禁用 1启用 */
    private Integer status;
}
