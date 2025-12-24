package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.*;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.h5.Member;
import com.yijia.shopping.entity.h5.Order;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 后台统计报表控制器
 */
@RestController
@RequestMapping("/admin/stats")
@RequiredArgsConstructor
@Tag(name = "后台-统计报表", description = "数据统计报表")
@SaCheckPermission("stats:overview")
public class AdminStatsController {

        private final OrderDao orderDao;
        private final MemberDao memberDao;
        private final ProductDao productDao;
        private final OrderItemDao orderItemDao;

        @GetMapping("/dashboard")
        @Operation(summary = "仪表盘数据")
        @Log(title = "仪表盘数据", type = LogType.QUERY)
        public Result<Map<String, Object>> dashboard() {
                Map<String, Object> stats = new HashMap<>();

                LocalDateTime todayStart = LocalDate.now().atStartOfDay();
                LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

                // 今日订单数量
                Long todayOrders = orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, todayStart));
                stats.put("todayOrders", todayOrders);

                // 今日销售额 (已完成订单)
                List<Order> todayCompletedOrders = orderDao.selectList(
                                new LambdaQueryWrapper<Order>()
                                                .ge(Order::getCreateTime, todayStart)
                                                .eq(Order::getStatus, 4) // 已签收
                );
                BigDecimal todaySales = todayCompletedOrders.stream()
                                .map(Order::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("todaySales", todaySales);

                // 本月订单数
                Long monthOrders = orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, monthStart));
                stats.put("monthOrders", monthOrders);

                // 本月销售额
                List<Order> monthCompletedOrders = orderDao.selectList(
                                new LambdaQueryWrapper<Order>()
                                                .ge(Order::getCreateTime, monthStart)
                                                .eq(Order::getStatus, 4));
                BigDecimal monthSales = monthCompletedOrders.stream()
                                .map(Order::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.put("monthSales", monthSales);

                // 总订单数
                Long totalOrders = orderDao.selectCount(null);
                stats.put("totalOrders", totalOrders);

                // 总会员数
                Long totalMembers = memberDao.selectCount(null);
                stats.put("totalMembers", totalMembers);

                // 今日新增会员
                Long todayNewMembers = memberDao.selectCount(
                                new LambdaQueryWrapper<Member>().ge(Member::getCreateTime, todayStart));
                stats.put("todayNewMembers", todayNewMembers);

                // 商品总数
                Long totalProducts = productDao.selectCount(null);
                stats.put("totalProducts", totalProducts);

                // 上架商品
                Long onShelfProducts = productDao.selectCount(
                                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));
                stats.put("onShelfProducts", onShelfProducts);

                // 待处理订单数
                Long pendingOrders = orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().in(Order::getStatus, 0, 1) // 待发货待接单
                );
                stats.put("pendingOrders", pendingOrders);

                return Result.success(stats);
        }

        @GetMapping("/sales/trend")
        @Operation(summary = "销售趋势（近30天）")
        @Log(title = "销售趋势", type = LogType.QUERY)
        public Result<List<Map<String, Object>>> salesTrend(
                        @RequestParam(defaultValue = "7") Integer days) {
                List<Map<String, Object>> trend = new ArrayList<>();

                for (int i = days - 1; i >= 0; i--) {
                        LocalDate date = LocalDate.now().minusDays(i);
                        LocalDateTime dayStart = date.atStartOfDay();
                        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

                        // 当日订单数
                        Long orderCount = orderDao.selectCount(
                                        new LambdaQueryWrapper<Order>()
                                                        .ge(Order::getCreateTime, dayStart)
                                                        .lt(Order::getCreateTime, dayEnd));

                        // 当日销售额
                        List<Order> dayOrders = orderDao.selectList(
                                        new LambdaQueryWrapper<Order>()
                                                        .ge(Order::getCreateTime, dayStart)
                                                        .lt(Order::getCreateTime, dayEnd)
                                                        .eq(Order::getStatus, 4));
                        BigDecimal sales = dayOrders.stream()
                                        .map(Order::getTotalAmount)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        Map<String, Object> item = new HashMap<>();
                        item.put("date", date.format(DateTimeFormatter.ofPattern("MM-dd")));
                        item.put("orders", orderCount);
                        item.put("sales", sales);
                        trend.add(item);
                }

                return Result.success(trend);
        }

        @GetMapping("/order/status")
        @Operation(summary = "订单状态分布")
        @Log(title = "订单状态分布", type = LogType.QUERY)
        public Result<Map<String, Long>> orderStatusDistribution() {
                Map<String, Long> distribution = new HashMap<>();

                distribution.put("pending", orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0)));
                distribution.put("shipped", orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3)));
                distribution.put("completed", orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 4)));
                distribution.put("cancelled", orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 5)));
                distribution.put("refunding", orderDao.selectCount(
                                new LambdaQueryWrapper<Order>().in(Order::getStatus, 6, 7)));

                return Result.success(distribution);
        }

        @GetMapping("/product/top")
        @Operation(summary = "热销商品TOP10")
        @Log(title = "热销商品", type = LogType.QUERY)
        public Result<List<Map<String, Object>>> topProducts() {
                // 简化实现：按更新时间排序
                List<Product> products = productDao.selectList(
                                new LambdaQueryWrapper<Product>()
                                                .eq(Product::getStatus, 1)
                                                .orderByDesc(Product::getUpdateTime)
                                                .last("LIMIT 10"));

                List<Map<String, Object>> result = new ArrayList<>();
                for (Product p : products) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("sku", p.getSku());
                        item.put("name", p.getName());
                        item.put("price", p.getPrice());
                        item.put("stock", p.getStock());
                        item.put("mainImage", p.getMainImage());
                        result.add(item);
                }

                return Result.success(result);
        }

        @GetMapping("/member/trend")
        @Operation(summary = "会员增长趋势（近30天）")
        @Log(title = "会员增长趋势", type = LogType.QUERY)
        public Result<List<Map<String, Object>>> memberTrend(
                        @RequestParam(defaultValue = "7") Integer days) {
                List<Map<String, Object>> trend = new ArrayList<>();

                for (int i = days - 1; i >= 0; i--) {
                        LocalDate date = LocalDate.now().minusDays(i);
                        LocalDateTime dayStart = date.atStartOfDay();
                        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

                        Long newMembers = memberDao.selectCount(
                                        new LambdaQueryWrapper<Member>()
                                                        .ge(Member::getCreateTime, dayStart)
                                                        .lt(Member::getCreateTime, dayEnd));

                        Map<String, Object> item = new HashMap<>();
                        item.put("date", date.format(DateTimeFormatter.ofPattern("MM-dd")));
                        item.put("count", newMembers);
                        trend.add(item);
                }

                return Result.success(trend);
        }
}
