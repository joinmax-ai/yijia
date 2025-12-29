package com.yijia.shopping.common.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.mongo.NotificationService;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.dao.h5.ProductSkuDao;
import com.yijia.shopping.dao.admin.SysConfigDao;
import com.yijia.shopping.entity.h5.mysql.Product;
import com.yijia.shopping.entity.h5.mysql.ProductSku;
import com.yijia.shopping.entity.admin.mysql.SysConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存预警定时任务
 * 定时检查库存低于阈值的商品，记录日志和发送通知
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockAlertScheduler {

    private final ProductDao productDao;
    private final ProductSkuDao productSkuDao;
    private final SysConfigDao sysConfigDao;
    private final NotificationService notificationService;

    /** 默认库存预警阈值 */
    private static final int DEFAULT_STOCK_THRESHOLD = 10;

    /** 配置键名 */
    private static final String CONFIG_KEY_STOCK_THRESHOLD = "stock.alert.threshold";
    private static final String CONFIG_KEY_STOCK_ALERT_ENABLED = "stock.alert.enabled";

    /**
     * 每小时检查库存预警
     * 可通过系统配置开启/关闭
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时整点执行
    public void checkStockAlert() {
        // 检查是否启用库存预警
        if (!isAlertEnabled()) {
            log.debug("库存预警功能已关闭");
            return;
        }

        int threshold = getStockThreshold();
        log.info("开始检查库存预警，阈值：{}", threshold);

        // 检查SKU库存
        List<ProductSku> lowStockSkus = checkSkuStock(threshold);

        // 检查商品库存（无SKU的商品）
        List<Product> lowStockProducts = checkProductStock(threshold);

        int totalAlerts = lowStockSkus.size() + lowStockProducts.size();

        if (totalAlerts > 0) {
            log.warn("发现{}个商品库存不足！", totalAlerts);

            // 记录预警详情
            for (ProductSku sku : lowStockSkus) {
                log.warn("SKU库存预警: skuId={}, skuCode={}, stock={}",
                        sku.getId(), sku.getSkuCode(), sku.getStock());
            }

            for (Product product : lowStockProducts) {
                log.warn("商品库存预警: productId={}, name={}, stock={}",
                        product.getId(), product.getName(), product.getStock());
            }

            // 发送库存告警通知
            for (Product product : lowStockProducts) {
                notificationService.sendStockAlert(
                        product.getSku(), product.getName(),
                        product.getStock(), threshold);
            }
        } else {
            log.info("库存检查完成，无预警商品");
        }
    }

    /**
     * 检查SKU库存
     */
    private List<ProductSku> checkSkuStock(int threshold) {
        LambdaQueryWrapper<ProductSku> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(ProductSku::getStock, threshold)
                .eq(ProductSku::getStatus, 1); // 只检查上架的SKU

        return productSkuDao.selectList(wrapper);
    }

    /**
     * 检查商品库存（无SKU的商品）
     */
    private List<Product> checkProductStock(int threshold) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(Product::getStock, threshold)
                .eq(Product::getStatus, 1); // 只检查上架的商品

        return productDao.selectList(wrapper);
    }

    /**
     * 获取库存预警阈值
     */
    private int getStockThreshold() {
        try {
            SysConfig config = sysConfigDao.selectOne(
                    new LambdaQueryWrapper<SysConfig>()
                            .eq(SysConfig::getConfigKey, CONFIG_KEY_STOCK_THRESHOLD));
            if (config != null && config.getConfigValue() != null) {
                return Integer.parseInt(config.getConfigValue());
            }
        } catch (Exception e) {
            log.warn("获取库存预警阈值配置失败，使用默认值：{}", DEFAULT_STOCK_THRESHOLD);
        }
        return DEFAULT_STOCK_THRESHOLD;
    }

    /**
     * 检查库存预警是否启用
     */
    private boolean isAlertEnabled() {
        try {
            SysConfig config = sysConfigDao.selectOne(
                    new LambdaQueryWrapper<SysConfig>()
                            .eq(SysConfig::getConfigKey, CONFIG_KEY_STOCK_ALERT_ENABLED));
            if (config != null && config.getConfigValue() != null) {
                return "true".equalsIgnoreCase(config.getConfigValue())
                        || "1".equals(config.getConfigValue());
            }
        } catch (Exception e) {
            log.warn("获取库存预警开关配置失败，默认开启");
        }
        return true; // 默认开启
    }

    /**
     * 手动触发库存检查（供管理端调用）
     * 
     * @return 预警商品数量
     */
    public int manualCheck() {
        int threshold = getStockThreshold();
        List<ProductSku> lowStockSkus = checkSkuStock(threshold);
        List<Product> lowStockProducts = checkProductStock(threshold);

        int total = lowStockSkus.size() + lowStockProducts.size();
        log.info("手动库存检查完成，发现{}个预警商品", total);
        return total;
    }

    /**
     * 获取预警商品列表
     * 
     * @return 预警商品信息
     */
    public List<StockAlertItem> getAlertItems() {
        int threshold = getStockThreshold();

        List<ProductSku> lowStockSkus = checkSkuStock(threshold);
        List<Product> lowStockProducts = checkProductStock(threshold);

        // 合并结果
        List<StockAlertItem> items = lowStockSkus.stream()
                .map(sku -> new StockAlertItem(
                        "SKU",
                        sku.getId(),
                        sku.getSkuCode(),
                        sku.getStock(),
                        threshold))
                .collect(Collectors.toList());

        items.addAll(lowStockProducts.stream()
                .map(p -> new StockAlertItem(
                        "PRODUCT",
                        p.getId(),
                        p.getName(),
                        p.getStock(),
                        threshold))
                .collect(Collectors.toList()));

        return items;
    }

    /**
     * 库存预警项
     */
    public record StockAlertItem(
            String type,
            Long id,
            String name,
            Integer stock,
            Integer threshold) {
    }
}
