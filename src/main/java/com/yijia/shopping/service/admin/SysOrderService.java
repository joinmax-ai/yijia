package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.dao.h5.RegionDao;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import com.yijia.shopping.entity.h5.mysql.Region;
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
public class SysOrderService extends ServiceImpl<OrderDao, Order> {

    private final OrderItemDao orderItemDao;
    private final RegionDao regionDao;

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
     * 
     * @return [0]=错误信息(null表示成功), [1]=结果数据
     */
    public Object[] getOrderDetail(String orderId) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            return new Object[] { "订单不存在", null };
        }

        // 计算完整地址
        StringBuilder fullAddress = new StringBuilder();
        if (StringUtils.hasText(order.getProvinceCode())) {
            Region province = regionDao.selectOne(
                new LambdaQueryWrapper<Region>().eq(Region::getCode, order.getProvinceCode()));
            if (province != null) fullAddress.append(province.getName());
        }
        if (StringUtils.hasText(order.getCityCode())) {
            Region city = regionDao.selectOne(
                new LambdaQueryWrapper<Region>().eq(Region::getCode, order.getCityCode()));
            if (city != null) fullAddress.append(city.getName());
        }
        if (StringUtils.hasText(order.getDistrictCode())) {
            Region district = regionDao.selectOne(
                new LambdaQueryWrapper<Region>().eq(Region::getCode, order.getDistrictCode()));
            if (district != null) fullAddress.append(district.getName());
        }
        if (StringUtils.hasText(order.getAddress())) {
            fullAddress.append(order.getAddress());
        }
        order.setFullAddress(fullAddress.toString());

        List<OrderItem> items = orderItemDao.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        return new Object[] { null, result };
    }

    /**
     * 发货
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String shipOrder(String orderId, String logisticsCompany, String logisticsNo) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            return "订单不存在";
        }

        // 只有待发货状态可以发货
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            return "订单状态不允许发货";
        }

        order.setStatus(3); // 已发货
        order.setLogisticsCompany(logisticsCompany);
        order.setLogisticsTrackingNo(logisticsNo);
        order.setShipTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);

        log.info("订单发货成功: orderId={}, logisticsNo={}", orderId, logisticsNo);
        return null;
    }

    /**
     * 接单
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String acceptOrder(String orderId) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            return "订单不存在";
        }

        if (order.getStatus() != 1) {
            return "订单状态不允许接单";
        }

        order.setStatus(2); // 已接单
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
        return null;
    }

    /**
     * 取消订单
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String cancelOrder(String orderId, String reason) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            return "订单不存在";
        }

        if (order.getStatus() >= 3) {
            return "已发货订单不能取消";
        }

        order.setStatus(5); // 已取消
        order.setRemark(reason);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);

        log.info("订单取消成功: orderId={}, reason={}", orderId, reason);
        return null;
    }

    /**
     * 更新备注
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String updateRemark(String orderId, String remark) {
        Order order = lambdaQuery().eq(Order::getOrderId, orderId).one();
        if (order == null) {
            return "订单不存在";
        }

        order.setRemark(remark);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
        return null;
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

        // 今日订单总数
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
