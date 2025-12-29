package com.yijia.shopping.service.h5;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.client.ApiClient;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService extends ServiceImpl<OrderDao, Order> {

    private final OrderItemDao orderItemDao;
    private final ApiClient apiClient;
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Transactional
    public Order receiveOrder(JSONObject orderData) {
        String orderId = "EC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Order order = new Order();
        order.setOrderId(orderId);
        order.setMallOrderId(orderData.getString("mallOrderId"));
        order.setStatus(1);
        order.setOrderTime(parseDateTime(orderData.getString("orderTime")));
        order.setPayTime(parseDateTime(orderData.getString("payTime")));
        order.setTotalAmount(orderData.getBigDecimal("totalAmount"));
        order.setPayAmount(orderData.getBigDecimal("payAmount"));
        order.setFreight(orderData.getBigDecimal("freight"));
        order.setBuyerName(orderData.getString("buyerName"));
        order.setBuyerCode(orderData.getString("buyerCode"));

        JSONObject consignee = orderData.getJSONObject("consignee");
        if (consignee != null) {
            order.setConsigneeName(consignee.getString("name"));
            order.setConsigneePhone(consignee.getString("phone"));
            order.setProvinceCode(consignee.getString("provinceCode"));
            order.setProvinceName(consignee.getString("provinceName"));
            order.setCityCode(consignee.getString("cityCode"));
            order.setCityName(consignee.getString("cityName"));
            order.setDistrictCode(consignee.getString("districtCode"));
            order.setDistrictName(consignee.getString("districtName"));
            order.setAddress(consignee.getString("address"));
        }

        save(order);

        List<JSONObject> items = orderData.getList("items", JSONObject.class);
        if (items != null) {
            for (JSONObject itemData : items) {
                OrderItem item = new OrderItem();
                item.setOrderId(orderId);
                item.setSku(itemData.getString("sku"));
                item.setName(itemData.getString("name"));
                item.setQuantity(itemData.getInteger("quantity"));
                item.setPrice(itemData.getBigDecimal("price"));
                item.setAmount(itemData.getBigDecimal("amount"));
                orderItemDao.insert(item);
            }
        }
        return order;
    }

    public Order getByOrderId(String orderId) {
        return lambdaQuery().eq(Order::getOrderId, orderId).one();
    }

    public Order getByMallOrderId(String mallOrderId) {
        return lambdaQuery().eq(Order::getMallOrderId, mallOrderId).one();
    }

    public List<OrderItem> getOrderItems(String orderId) {
        return orderItemDao.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, orderId));
    }

    @Transactional
    public boolean cancelOrder(String orderId, String reason) {
        Order order = getByOrderId(orderId);
        if (order == null || order.getStatus() >= 3)
            return false;
        order.setStatus(5);
        updateById(order);
        String statusTime = LocalDateTime.now().format(DATETIME_FORMATTER);
        apiClient.pushOrderStatus(orderId, order.getMallOrderId(), 5, statusTime, null);
        return true;
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty())
            return null;
        try {
            return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
}

