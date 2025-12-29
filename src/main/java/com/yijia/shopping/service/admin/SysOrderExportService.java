package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订单导出服务
 * 使用CSV格式导出，无额外依赖
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOrderExportService {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;

    /**
     * 导出订单为CSV
     */
    public void exportOrdersToCsv(HttpServletResponse response, Integer status,
            String startDate, String endDate) throws IOException {

        // 查询订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (startDate != null && !startDate.isEmpty()) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            wrapper.ge(Order::getCreateTime, start);
        }
        if (endDate != null && !endDate.isEmpty()) {
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            wrapper.le(Order::getCreateTime, end);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        List<Order> orders = orderDao.selectList(wrapper);

        // 设置响应头
        String filename = "orders_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        response.setCharacterEncoding("UTF-8");

        // 写入BOM以支持Excel正确识别UTF-8
        response.getOutputStream().write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8))) {

            // 写入表头
            writer.println("订单号,会员ID,收货人,手机号,地址,商品总额,运费,实现付金额,状态,下单时间");

            // 写入数据
            for (Order order : orders) {
                StringBuilder sb = new StringBuilder();
                sb.append(escapeCsv(order.getOrderId())).append(",");
                sb.append(order.getMemberId()).append(",");
                sb.append(escapeCsv(order.getConsigneeName())).append(",");
                sb.append(escapeCsv(order.getConsigneePhone())).append(",");
                sb.append(escapeCsv(order.getAddress())).append(",");
                sb.append(order.getTotalAmount()).append(",");
                sb.append(order.getFreight()).append(",");
                sb.append(order.getPayAmount()).append(",");
                sb.append(getStatusText(order.getStatus())).append(",");
                sb.append(formatDateTime(order.getCreateTime()));
                writer.println(sb.toString());
            }

            writer.flush();
        }

        log.info("导出订单CSV完成，共{}条", orders.size());
    }

    /**
     * 导出订单明细为CSV
     */
    public void exportOrderDetailsToCsv(HttpServletResponse response, String orderId) throws IOException {
        Order order = orderDao.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        List<OrderItem> items = orderItemDao.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));

        // 设置响应头
        String filename = "order_" + orderId + "_details.csv";
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        response.setCharacterEncoding("UTF-8");

        response.getOutputStream().write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8))) {

            // 订单基本信息
            writer.println("订单信息");
            writer.println("订单号," + order.getOrderId());
            writer.println("收货人," + order.getConsigneeName());
            writer.println("手机号," + order.getConsigneePhone());
            writer.println("地址," + escapeCsv(order.getAddress()));
            writer.println("下单时间," + formatDateTime(order.getCreateTime()));
            writer.println("实现付金额," + order.getPayAmount());
            writer.println();

            // 商品明细
            writer.println("商品明细");
            writer.println("SKU,商品名称,单价,数量,小计");

            for (OrderItem item : items) {
                StringBuilder sb = new StringBuilder();
                sb.append(escapeCsv(item.getSku())).append(",");
                sb.append(escapeCsv(item.getName())).append(",");
                sb.append(item.getPrice()).append(",");
                sb.append(item.getQuantity()).append(",");
                sb.append(item.getAmount());
                writer.println(sb.toString());
            }

            writer.flush();
        }
    }

    /**
     * CSV转义
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null)
            return "";
        return switch (status) {
            case 0 -> "待付款";
            case 1 -> "待发货";
            case 2 -> "待接单";
            case 3 -> "已发货";
            case 4 -> "已签收收";
            case 5 -> "已取消";
            case 6 -> "款款中";
            case 7 -> "已款款";
            default -> "未知";
        };
    }

    /**
     * 格式化时间隔
     */
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
