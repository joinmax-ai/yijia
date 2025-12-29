package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.dao.h5.ProductMessageDao;
import com.yijia.shopping.entity.h5.mysql.Product;
import com.yijia.shopping.entity.h5.mysql.ProductMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品服务
 */
@Service
@RequiredArgsConstructor
public class ProductService extends ServiceImpl<ProductDao, Product> {

    private final ProductMessageDao messageDao;

    public Product getBySku(String sku) {
        return lambdaQuery().eq(Product::getSku, sku).one();
    }

    public List<ProductMessage> getMessages(Long lastId, Integer pageSize) {
        LambdaQueryWrapper<ProductMessage> wrapper = new LambdaQueryWrapper<>();
        if (lastId != null && lastId > 0) {
            wrapper.gt(ProductMessage::getId, lastId);
        }
        wrapper.orderByAsc(ProductMessage::getId).last("LIMIT " + pageSize);
        return messageDao.selectList(wrapper);
    }

    public Page<Product> listProducts(String categoryCode, Integer status, int pageNo, int pageSize) {
        Page<Product> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryCode != null && !categoryCode.isEmpty()) {
            wrapper.eq(Product::getCategoryCode, categoryCode);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return page(page, wrapper);
    }

    public List<Product> getBySkus(List<String> skus) {
        return lambdaQuery().in(Product::getSku, skus).list();
    }
}
