package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.entity.h5.Order;
import com.yijia.shopping.entity.h5.OrderItem;
import com.yijia.shopping.entity.admin.dto.AdminOrderDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台订单管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminOrderService extends ServiceImpl<OrderDao, Order> {

    private final OrderItemDao orderItemDao;

    /**
     * 分页查询订单
     */
    public Page<Order> queryOrders(AdminOrderDTO.QueryRequest query) {
        Page<Order> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getOrderId())) {
            wrapper.eq(Order::getOrderId, query.getOrderId());
        }
        if (StringUtils.hasText(query.getMallOrderId())) {
            wrapper.eq(Order::getMallOrderId, query.getMallOrderId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Order::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getConsigneeName())) {
            wrapper.like(Order::getConsigneeName, query.getConsigneeName());
        }
        if (StringUtils.hasText(query.getConsigneePhone())) {
            wrapper.eq(Order::getConsigneePhone, query.getConsigneePhone());
        }
        if (StringUtils.hasText(query.getStartDate())) {
            LocalDate startDate = LocalDate.parse(query.getStartDate());
            wrapper.ge(Order::getOrderTime, LocalDateTime.of(startDate, LocalTime.MIN));
        }
        if (StringUtils.hasText(query.getEndDate())) {
            LocalDate endDate = LocalDate.parse(query.getEndDate());
            wrapper.le(Order::getOrderTime, LocalDateTime.of(endDate, LocalTime.MAX));
        }

        wrapper.orderByDesc(Order::getOrderTime);
        return page(page, wrapper);
    }

    /**
     * 获取订单详情
     */
    public Map<String, Object> getOrderDetail(String orderId) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        List<OrderItem> items = orderItemDao.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        return result;
    }

    /**
     * 发货
     */
    @Transactional
    public void shipOrder(String orderId, String logisticsCompany, String logisticsNo) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 只有待发货状态可以发
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单状态不允许发货");
        }

        order.setStatus(3); // 已发
        order.setLogisticsCompany(logisticsCompany);
        order.setLogisticsTrackingNo(logisticsNo);
        order.setShipTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);

        log.info("订单发货成功: orderId={}, logisticsNo={}", orderId, logisticsNo);
    }

    /**
     * 接单
     */
    @Transactional
    public void acceptOrder(String orderId) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() != 1) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单状态不允许接单");
        }

        order.setStatus(2); // 已接口"
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
    }

    /**
     * 取消订单
     */
    @Transactional
    public void cancelOrder(String orderId, String reason) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        if (order.getStatus() >= 3) {
            throw new BusinessException(ErrorCode.ORDER_SHIPPED, "已发货订单不能取消");
        }

        order.setStatus(5); // 已取
        order.setRemark(reason);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);

        log.info("订单取消成功: orderId={}, reason={}", orderId, reason);
    }

    /**
     * 更新备注
     */
    @Transactional
    public void updateRemark(String orderId, String remark) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        order.setRemark(remark);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
    }

    /**
     * 订单统计
     */
    public Map<String, Object> getOrderStats() {
        Map<String, Object> stats = new HashMap<>();

        // 各状态订单数
        stats.put("pendingShip", lambdaQuery().eq(Order::getStatus, 1).count());
        stats.put("accepted", lambdaQuery().eq(Order::getStatus, 2).count());
        stats.put("shipped", lambdaQuery().eq(Order::getStatus, 3).count());
        stats.put("completed", lambdaQuery().eq(Order::getStatus, 4).count());
        stats.put("cancelled", lambdaQuery().eq(Order::getStatus, 5).count());

        // 今日订单号总数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        stats.put("todayOrders", lambdaQuery().ge(Order::getOrderTime, todayStart).count());

        return stats;
    }

    /**
     * 导出订单（返回订单列表，实际导出由Controller处理
     */
    public List<Order> exportOrders(AdminOrderDTO.QueryRequest query) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (query.getStatus() != null) {
            wrapper.eq(Order::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getStartDate())) {
            LocalDate startDate = LocalDate.parse(query.getStartDate());
            wrapper.ge(Order::getOrderTime, LocalDateTime.of(startDate, LocalTime.MIN));
        }
        if (StringUtils.hasText(query.getEndDate())) {
            LocalDate endDate = LocalDate.parse(query.getEndDate());
            wrapper.le(Order::getOrderTime, LocalDateTime.of(endDate, LocalTime.MAX));
        }

        wrapper.orderByDesc(Order::getOrderTime);
        return list(wrapper);
    }
}
