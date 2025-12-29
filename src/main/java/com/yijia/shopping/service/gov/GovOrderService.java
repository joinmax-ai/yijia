package com.yijia.shopping.service.gov;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.gov.GovOrderDao;
import com.yijia.shopping.dao.gov.GovOrderItemDao;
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
 * 政府对接订单服务
 * 处理从政府电子卖场推送的订单
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GovOrderService {

    private final GovOrderDao govOrderDao;
    private final GovOrderItemDao govOrderItemDao;
    private final MallApiService mallApiService;

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 接收政府平台推送的订单
     */
    @Transactional
    public Order receiveOrder(JSONObject orderJson) {
        String mallOrderId = orderJson.getString("mallOrderId");

        // 生成电商订单号
        String orderId = "EC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        Order order = new Order();
        order.setOrderId(orderId);
        order.setMallOrderId(mallOrderId);
        order.setStatus(1); // 待发货
        order.setOrderTime(parseDateTime(orderJson.getString("orderTime")));
        order.setPayTime(parseDateTime(orderJson.getString("payTime")));
        order.setTotalAmount(orderJson.getBigDecimal("totalAmount"));
        order.setPayAmount(orderJson.getBigDecimal("payAmount"));
        order.setFreight(orderJson.getBigDecimal("freight"));
        order.setBuyerName(orderJson.getString("buyerName"));
        order.setBuyerCode(orderJson.getString("buyerCode"));

        // 收货信息
        JSONObject consignee = orderJson.getJSONObject("consignee");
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
            order.setZipCode(consignee.getString("zipCode"));
        }

        // 发票信息
        JSONObject invoice = orderJson.getJSONObject("invoice");
        if (invoice != null) {
            order.setInvoiceType(invoice.getInteger("type"));
            order.setInvoiceTitle(invoice.getString("title"));
            order.setInvoiceTaxNo(invoice.getString("taxNo"));
        }

        order.setRemark(orderJson.getString("remark"));
        order.setCreateTime(LocalDateTime.now());

        govOrderDao.insert(order);

        // 保存订单明细
        JSONArray items = orderJson.getJSONArray("items");
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                JSONObject itemJson = items.getJSONObject(i);
                OrderItem item = new OrderItem();
                item.setOrderId(orderId);
                item.setSku(itemJson.getString("sku"));
                item.setName(itemJson.getString("name"));
                item.setQuantity(itemJson.getInteger("quantity"));
                item.setPrice(itemJson.getBigDecimal("price"));
                item.setAmount(itemJson.getBigDecimal("amount"));
                item.setTaxRate(itemJson.getBigDecimal("taxRate"));
                item.setCreateTime(LocalDateTime.now());
                govOrderItemDao.insert(item);
            }
        }

        log.info("接收政府订单成功: orderId={}, mallOrderId={}", orderId, mallOrderId);
        return order;
    }

    /**
     * 根据电商订单号查询
     */
    public Order getByOrderId(String orderId) {
        return govOrderDao.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderId, orderId));
    }

    /**
     * 根据卖场订单号查询
     */
    public Order getByMallOrderId(String mallOrderId) {
        return govOrderDao.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getMallOrderId, mallOrderId));
    }

    /**
     * 获取订单明细
     */
    public List<OrderItem> getOrderItems(String orderId) {
        return govOrderItemDao.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
    }

    /**
     * 取消订单
     */
    @Transactional
    public boolean cancelOrder(String orderId, String reason) {
        Order order = getByOrderId(orderId);
        if (order == null) {
            return false;
        }

        order.setStatus(5); // 已取消
        order.setRemark((order.getRemark() != null ? order.getRemark() + " " : "") + "取消原因: " + reason);
        order.setUpdateTime(LocalDateTime.now());
        govOrderDao.updateById(order);

        // 推送状态到政府平台
        mallApiService.notifyOrderStatus(orderId, order.getMallOrderId(), 5, null);

        log.info("订单取消成功: orderId={}", orderId);
        return true;
    }

    /**
     * 创建退货申请
     */
    public String createReturnRequest(String orderId, Integer returnType, String reason, String items) {
        String returnId = "RET" + System.currentTimeMillis();
        log.info("创建退货申请: orderId={}, returnId={}, reason={}", orderId, returnId, reason);
        // TODO: 保存退货申请记录
        return returnId;
    }

    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateStr, DATETIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
}
