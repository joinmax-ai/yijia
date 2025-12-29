package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.h5.CartItemDao;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.h5.mysql.CartItem;
import com.yijia.shopping.entity.h5.mysql.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemDao cartItemDao;
    private final ProductDao productDao;

    private static final int MAX_CART_QUANTITY = 99;

    /**
     * 获取购物车列表
     */
    public List<CartItem> getCartItems(Long memberId) {
        return cartItemDao.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .orderByDesc(CartItem::getCreateTime));
    }

    /**
     * 获取购物车统计信息
     */
    public Map<String, Object> getCartSummary(Long memberId) {
        List<CartItem> items = getCartItems(memberId);

        int totalCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : items) {
            if (item.getChecked() == 1) {
                totalCount += item.getQuantity();
                totalAmount = totalAmount.add(
                        item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("items", items);
        summary.put("totalCount", totalCount);
        summary.put("totalAmount", totalAmount);
        return summary;
    }

    /**
     * 添加商品到购物车
     * 
     * @return [错误信息, CartItem对象]
     */
    @Transactional
    public Object[] addToCart(Long memberId, String sku, Integer quantity) {
        // 检查商品是否存在
        Product product = productDao.selectOne(
                new LambdaQueryWrapper<Product>().eq(Product::getSku, sku));
        if (product == null) {
            return new Object[] { "商品不存在", null };
        }
        if (product.getStatus() != 1) {
            return new Object[] { "商品已下架", null };
        }

        // 检查是否已在购物车
        CartItem existing = cartItemDao.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .eq(CartItem::getSku, sku));

        if (existing != null) {
            // 更新数量
            int newQuantity = existing.getQuantity() + quantity;
            if (newQuantity > MAX_CART_QUANTITY) {
                newQuantity = MAX_CART_QUANTITY;
            }
            existing.setQuantity(newQuantity);
            existing.setPrice(product.getPrice()); // 更新价格
            existing.setUpdateTime(LocalDateTime.now());
            cartItemDao.updateById(existing);
            return new Object[] { null, existing };
        } else {
            // 新增购物车项
            CartItem cartItem = new CartItem();
            cartItem.setMemberId(memberId);
            cartItem.setSku(sku);
            cartItem.setName(product.getName());
            cartItem.setPrice(product.getPrice());
            cartItem.setQuantity(Math.min(quantity, MAX_CART_QUANTITY));
            cartItem.setMainImage(product.getMainImage());
            cartItem.setChecked(1);
            cartItem.setCreateTime(LocalDateTime.now());
            cartItem.setUpdateTime(LocalDateTime.now());
            cartItemDao.insert(cartItem);
            return new Object[] { null, cartItem };
        }
    }

    /**
     * 更新购物车数量
     * 
     * @return [错误信息, CartItem对象]
     */
    @Transactional
    public Object[] updateQuantity(Long memberId, Long cartItemId, Integer quantity) {
        CartItem cartItem = cartItemDao.selectById(cartItemId);
        if (cartItem == null || !cartItem.getMemberId().equals(memberId)) {
            return new Object[] { "购物车商品不存在", null };
        }

        if (quantity <= 0) {
            cartItemDao.deleteById(cartItemId);
            return new Object[] { null, null };
        }

        if (quantity > MAX_CART_QUANTITY) {
            return new Object[] { "商品数量超过上限", null };
        }

        cartItem.setQuantity(quantity);
        cartItem.setUpdateTime(LocalDateTime.now());
        cartItemDao.updateById(cartItem);
        return new Object[] { null, cartItem };
    }

    /**
     * 删除购物车商
     */
    @Transactional
    public void removeFromCart(Long memberId, List<Long> cartItemIds) {
        cartItemDao.delete(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .in(CartItem::getId, cartItemIds));
    }

    /**
     * 更新选中状态
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String updateChecked(Long memberId, Long cartItemId, Boolean checked) {
        CartItem cartItem = cartItemDao.selectById(cartItemId);
        if (cartItem == null || !cartItem.getMemberId().equals(memberId)) {
            return "购物车商品不存在";
        }

        cartItem.setChecked(checked ? 1 : 0);
        cartItem.setUpdateTime(LocalDateTime.now());
        cartItemDao.updateById(cartItem);
        return null;
    }

    /**
     * 全1款取消全1款
     */
    @Transactional
    public void updateAllChecked(Long memberId, Boolean checked) {
        List<CartItem> items = getCartItems(memberId);
        for (CartItem item : items) {
            item.setChecked(checked ? 1 : 0);
            item.setUpdateTime(LocalDateTime.now());
            cartItemDao.updateById(item);
        }
    }

    /**
     * 获取选中的购物车
     */
    public List<CartItem> getCheckedItems(Long memberId) {
        return cartItemDao.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .eq(CartItem::getChecked, 1));
    }

    /**
     * 清空购物
     */
    @Transactional
    public void clearCart(Long memberId) {
        cartItemDao.delete(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId));
    }

    /**
     * 根据购物车ID列表删除
     */
    @Transactional
    public void removeByIds(Long memberId, List<Long> cartItemIds) {
        cartItemDao.delete(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .in(CartItem::getId, cartItemIds));
    }
}
