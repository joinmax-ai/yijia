package com.yijia.shopping.dao.h5;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.h5.mysql.MemberFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品收藏Mapper
 */
@Mapper
public interface MemberFavoriteMapper extends BaseMapper<MemberFavorite> {

    /**
     * 根据会员ID和商品ID查询收藏
     */
    MemberFavorite selectByMemberIdAndProductId(@Param("memberId") Long memberId,
            @Param("productId") Long productId);

    /**
     * 获取会员的收藏列表
     */
    List<MemberFavorite> selectByMemberId(@Param("memberId") Long memberId);

    /**
     * 删除收藏
     */
    int deleteByMemberIdAndProductId(@Param("memberId") Long memberId,
            @Param("productId") Long productId);

    /**
     * 统计会员收藏数量
     */
    long countByMemberId(@Param("memberId") Long memberId);
}
