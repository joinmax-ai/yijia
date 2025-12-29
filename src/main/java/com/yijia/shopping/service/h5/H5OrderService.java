package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.service.DistributedLockService;
import com.yijia.shopping.common.service.StockService;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.entity.h5.dto.OrderDTO;
import com.yijia.shopping.entity.h5.mysql.CartItem;
import com.yijia.shopping.entity.h5.mysql.MemberAddress;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * H5订单服务
 * 用于前台用户下单流程
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class H5OrderService {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final CartService cartService;
    private final AddressService addressService;
    private final StockService stockService;
    private final DistributedLockService lockService;

    private static final DateTimeFormatter ORDER_ID_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicLong ORDER_SEQUENCE = new AtomicLong(0);

    /**
     * 确认订单页
     * 
     * @return [错误信息, 结果数据]
     */
    public Object[] confirmOrder(Long memberId, List<Long> cartIds) {
        // 获取购物车项
        List<CartItem> cartItems;
        if (cartIds != null && !cartIds.isEmpty()) {
            cartItems = cartService.getCartItems(memberId).stream()
                    .filter(item -> cartIds.contains(item.getId()))
                    .toList();
        } else {
            cartItems = cartService.getCheckedItems(memberId);
        }

        if (cartItems.isEmpty()) {
            return new Object[] { "购物车为空", null };
        }

        // 获取默认地址
        MemberAddress defaultAddress = addressService.getDefaultAddress(memberId);

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            totalAmount = totalAmount.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("items", cartItems);
        result.put("defaultAddress", defaultAddress);
        result.put("totalAmount", totalAmount);
        result.put("freight", BigDecimal.ZERO); // 运费
        result.put("availableCoupons", Collections.emptyList()); // 可用优惠

        return new Object[] { null, result };
    }

    /**
     * 提交订单
     * 
     * @return [错误信息, 结果数据]
     */
    @Transactional
    public Object[] submitOrder(Long memberId, OrderDTO.SubmitRequest request) {
        // 获取购物车项
        List<CartItem> cartItems;
        if (request.getCartIds() != null && !request.getCartIds().isEmpty()) {
            cartItems = cartService.getCartItems(memberId).stream()
                    .filter(item -> request.getCartIds().contains(item.getId()))
                    .toList();
        } else {
            cartItems = cartService.getCheckedItems(memberId);
        }

        if (cartItems.isEmpty()) {
            return new Object[] { "购物车为空", null };
        }

        // 获取收货地址
        Object[] addressResult = addressService.getById(memberId, request.getAddressId());
        if (addressResult[0] != null) {
            return new Object[] { (String) addressResult[0], null };
        }
        MemberAddress address = (MemberAddress) addressResult[1];

        // 使用分布式锁防止超卖
        String lockKey = "order_submit:" + memberId;
        return lockService.executeWithLock(lockKey, () -> {
            // 扣减库存
            Map<String, Integer> skuQuantityMap = new HashMap<>();
            for (CartItem item : cartItems) {
                skuQuantityMap.put(item.getSku(), item.getQuantity());
            }
            String stockError = stockService.deductStockBatch(skuQuantityMap);
            if (stockError != null) {
                return new Object[] { stockError, null };
            }

            // 计算金额
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (CartItem item : cartItems) {
                totalAmount = totalAmount.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }

            // 创建订单
            Order order = new Order();
            order.setOrderId(generateOrderId());
            order.setStatus(1); // 待发
            order.setOrderTime(LocalDateTime.now());
            order.setTotalAmount(totalAmount);
            order.setPayAmount(totalAmount);
            order.setFreight(BigDecimal.ZERO);

            // 收货信息
            order.setConsigneeName(address.getName());
            order.setConsigneePhone(address.getPhone());
            order.setProvinceCode(address.getProvinceCode());
            order.setProvinceName(address.getProvinceName());
            order.setCityCode(address.getCityCode());
            order.setCityName(address.getCityName());
            order.setDistrictCode(address.getDistrictCode());
            order.setDistrictName(address.getDistrictName());
            order.setAddress(address.getAddress());

            // 发票信息
            order.setInvoiceType(request.getInvoiceType());
            order.setInvoiceTitle(request.getInvoiceTitle());
            order.setInvoiceTaxNo(request.getInvoiceTaxNo());
            order.setRemark(request.getRemark());

            order.setCreateTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            orderDao.insert(order);

            // 创建订单号
            for (CartItem item : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getOrderId());
                orderItem.setSku(item.getSku());
                orderItem.setName(item.getName());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setPrice(item.getPrice());
                orderItem.setAmount(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                orderItem.setCreateTime(LocalDateTime.now());
                orderItem.setUpdateTime(LocalDateTime.now());
                orderItemDao.insert(orderItem);
            }

            // 清空购物车中的已购买商品
            List<Long> cartItemIds = cartItems.stream().map(CartItem::getId).toList();
            cartService.removeByIds(memberId, cartItemIds);

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", order.getOrderId());
            result.put("totalAmount", order.getTotalAmount());
            result.put("payAmount", order.getPayAmount());

            return new Object[] { null, result };
        });
    }

    /**
     * 获取订单列表
     */
    public Page<Order> getOrderList(Long memberId, Integer status, Integer pageNo, Integer pageSize) {
        Page<Order> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreateTime);

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        // 只查询当前用户的订单
        wrapper.eq(Order::getMemberId, memberId);

        return orderDao.selectPage(page, wrapper);
    }

    /**
     * 获取订单详情
     * 
     * @return [错误信息, 结果数据]
     */
    public Object[] getOrderDetail(Long memberId, String orderId) {
        Order order = orderDao.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderId, orderId));
        if (order == null) {
            return new Object[] { "订单不存在", null };
        }

        // 验证订单是否属于当前用户
        if (!memberId.equals(order.getMemberId())) {
            return new Object[] { "订单不存在", null };
        }

        List<OrderItem> items = orderItemDao.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);

        return new Object[] { null, result };
    }

    /**
     * 取消订单
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String cancelOrder(Long memberId, String orderId, String reason) {
        Order order = orderDao.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderId, orderId));
        if (order == null) {
            return "订单不存在";
        }

        // 验证订单是否属于当前用户
        if (!memberId.equals(order.getMemberId())) {
            return "订单不存在";
        }

        // 只有待发货状态可以取消
        if (order.getStatus() >= 3) {
            return "已发货订单不能取消";
        }

        // 恢复库存
        List<OrderItem> items = orderItemDao.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            try {
                stockService.increaseStock(item.getSku(), item.getQuantity());
            } catch (Exception e) {
                log.error("恢复库存失败: sku={}, quantity={}", item.getSku(), item.getQuantity(), e);
            }
        }

        order.setStatus(5); // 已取消
        order.setRemark(reason);
        order.setUpdateTime(LocalDateTime.now());
        orderDao.updateById(order);
        return null;
    }

    /**
     * 确认收货
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String confirmReceive(Long memberId, String orderId) {
        Order order = orderDao.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderId, orderId));
        if (order == null) {
            return "订单不存在";
        }

        // 验证订单是否属于当前用户
        if (!memberId.equals(order.getMemberId())) {
            return "订单不存在";
        }

        // 只有已发货状态可以确认收货
        if (order.getStatus() != 3) {
            return "订单状态不允许确认收货";
        }

        order.setStatus(4); // 已签收
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderDao.updateById(order);
        return null;
    }

    /**
     * 生成订单号
     */
    private String generateOrderId() {
        String timestamp = LocalDateTime.now().format(ORDER_ID_FORMAT);
        long sequence = ORDER_SEQUENCE.incrementAndGet() % 10000;
        return "EC" + timestamp + String.format("%04d", sequence);
    }
}

