package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.MemberFavoriteMapper;
import com.yijia.shopping.entity.h5.mysql.Product;
import com.yijia.shopping.entity.h5.mysql.MemberFavorite;
import com.yijia.shopping.dao.h5.ProductDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品收藏服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final MemberFavoriteMapper favoriteMapper;
    private final ProductDao productDao;

    /**
     * 添加收藏
     */
    @Transactional
    public MemberFavorite addFavorite(Long memberId, Long productId) {
        // 检查是否已收藏
        MemberFavorite existing = favoriteMapper.selectOne(
                new LambdaQueryWrapper<MemberFavorite>()
                        .eq(MemberFavorite::getMemberId, memberId)
                        .eq(MemberFavorite::getProductId, productId));

        if (existing != null) {
            return existing; // 已收藏，直接返回
        }

        // 获取商品信息
        Product product = productDao.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        // 创建收藏记录
        MemberFavorite favorite = new MemberFavorite();
        favorite.setMemberId(memberId);
        favorite.setProductId(productId);
        favorite.setProductSku(product.getSku());
        favorite.setProductName(product.getName());
        favorite.setProductImage(product.getMainImage());
        favorite.setProductPrice(product.getPrice());

        favoriteMapper.insert(favorite);
        log.info("会员 {} 收藏商品 {}", memberId, productId);

        return favorite;
    }

    /**
     * 取消收藏
     */
    @Transactional
    public void removeFavorite(Long memberId, Long productId) {
        int deleted = favoriteMapper.delete(
                new LambdaQueryWrapper<MemberFavorite>()
                        .eq(MemberFavorite::getMemberId, memberId)
                        .eq(MemberFavorite::getProductId, productId));

        if (deleted > 0) {
            log.info("会员 {} 取消收藏商品 {}", memberId, productId);
        }
    }

    /**
     * 批量取消收藏
     */
    @Transactional
    public void removeFavorites(Long memberId, java.util.List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }

        favoriteMapper.delete(
                new LambdaQueryWrapper<MemberFavorite>()
                        .eq(MemberFavorite::getMemberId, memberId)
                        .in(MemberFavorite::getProductId, productIds));

        log.info("会员 {} 批量取消收藏 {} 个商品", memberId, productIds.size());
    }

    /**
     * 检查是否已收藏
     */
    public boolean isFavorite(Long memberId, Long productId) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<MemberFavorite>()
                        .eq(MemberFavorite::getMemberId, memberId)
                        .eq(MemberFavorite::getProductId, productId));
        return count != null && count > 0;
    }

    /**
     * 获取收藏列表（分页）
     */
    public Page<MemberFavorite> getFavoriteList(Long memberId, Integer pageNo, Integer pageSize) {
        Page<MemberFavorite> page = new Page<>(pageNo, pageSize);

        LambdaQueryWrapper<MemberFavorite> wrapper = new LambdaQueryWrapper<MemberFavorite>()
                .eq(MemberFavorite::getMemberId, memberId)
                .orderByDesc(MemberFavorite::getCreateTime);

        return favoriteMapper.selectPage(page, wrapper);
    }

    /**
     * 获取收藏数量
     */
    public long getFavoriteCount(Long memberId) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<MemberFavorite>()
                        .eq(MemberFavorite::getMemberId, memberId));
        return count != null ? count : 0;
    }
}

