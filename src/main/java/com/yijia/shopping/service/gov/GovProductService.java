package com.yijia.shopping.service.gov;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.gov.GovProductDao;
import com.yijia.shopping.dao.gov.GovProductMessageDao;
import com.yijia.shopping.entity.admin.mysql.SysProduct;
import com.yijia.shopping.entity.admin.mysql.SysProductMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 政府对接商品服务
 * 提供给政府电子卖场的商品查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GovProductService {

    private final GovProductDao govProductDao;
    private final GovProductMessageDao govProductMessageDao;

    /**
     * 根据SKU获取商品
     */
    public SysProduct getBySku(String sku) {
        return govProductDao.selectOne(new LambdaQueryWrapper<SysProduct>().eq(SysProduct::getSku, sku));
    }

    /**
     * 获取商品变更消息
     */
    public List<SysProductMessage> getMessages(Long lastId, Integer pageSize) {
        return govProductMessageDao.selectList(
                new LambdaQueryWrapper<SysProductMessage>()
                        .gt(SysProductMessage::getId, lastId)
                        .orderByAsc(SysProductMessage::getId)
                        .last("LIMIT " + pageSize));
    }

    /**
     * 分页查询商品列表
     */
    public Page<SysProduct> listProducts(String categoryCode, Integer status, Integer pageNo, Integer pageSize) {
        Page<SysProduct> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysProduct> wrapper = new LambdaQueryWrapper<>();

        if (categoryCode != null && !categoryCode.isEmpty()) {
            wrapper.eq(SysProduct::getCategoryCode, categoryCode);
        }
        if (status != null) {
            wrapper.eq(SysProduct::getStatus, status);
        }
        wrapper.orderByDesc(SysProduct::getUpdateTime);

        return govProductDao.selectPage(page, wrapper);
    }

    /**
     * 记录商品变更消息
     */
    public void recordProductMessage(String sku, Integer type, String beforeData, String afterData) {
        SysProductMessage message = new SysProductMessage();
        message.setProductCode(sku);
        message.setChangeType(type);
        message.setBeforeData(beforeData);
        message.setAfterData(afterData);
        message.setStatus(0); // 待处理
        message.setCreateTime(LocalDateTime.now());
        govProductMessageDao.insert(message);
        log.info("记录商品变更消息: sku={}, type={}", sku, type);
    }

    /**
     * 记录价格变更
     */
    public void recordPriceChange(String sku, BigDecimal oldPrice, BigDecimal newPrice) {
        Map<String, Object> before = new HashMap<>();
        before.put("price", oldPrice);
        Map<String, Object> after = new HashMap<>();
        after.put("price", newPrice);
        recordProductMessage(sku, 2, JSON.toJSONString(before), JSON.toJSONString(after));
    }

    /**
     * 记录库存变更
     */
    public void recordStockChange(String sku, Integer oldStock, Integer newStock) {
        Map<String, Object> before = new HashMap<>();
        before.put("stock", oldStock);
        Map<String, Object> after = new HashMap<>();
        after.put("stock", newStock);
        recordProductMessage(sku, 3, JSON.toJSONString(before), JSON.toJSONString(after));
    }

    /**
     * 记录状态变更
     */
    public void recordStatusChange(String sku, Integer oldStatus, Integer newStatus) {
        Map<String, Object> before = new HashMap<>();
        before.put("status", oldStatus);
        Map<String, Object> after = new HashMap<>();
        after.put("status", newStatus);
        recordProductMessage(sku, 4, JSON.toJSONString(before), JSON.toJSONString(after));
    }
}
