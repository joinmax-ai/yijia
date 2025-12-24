package com.yijia.shopping.service.admin;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.common.service.StockService;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.h5.dto.ProductDTO;
import com.yijia.shopping.common.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台商品管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminProductService extends ServiceImpl<ProductDao, Product> {

    private final StockService stockService;
    private final FileStorageService fileStorageService;

    /**
     * 分页查询商品
     */
    public Page<Product> queryProducts(ProductDTO.QueryRequest query) {
        Page<Product> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Product::getName, query.getKeyword())
                    .or()
                    .like(Product::getSku, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getCategoryCode())) {
            wrapper.eq(Product::getCategoryCode, query.getCategoryCode());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Product::getStatus, query.getStatus());
        }

        wrapper.orderByDesc(Product::getUpdateTime);
        return page(page, wrapper);
    }

    /**
     * 获取商品详情
     */
    public Product getProductById(Long id) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    /**
     * 通过SKU获取商品
     */
    public Product getProductBySku(String sku) {
        return lambdaQuery().eq(Product::getSku, sku).one();
    }

    /**
     * 新增商品
     */
    @Transactional
    public Product createProduct(ProductDTO.SaveRequest request) {
        // 检查SKU是否已存在
        if (getProductBySku(request.getSku()) != null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "SKU已存在");
        }

        Product product = convertToEntity(request);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        save(product);

        // 初始化Redis库存在
        if (product.getStock() != null && product.getStock() > 0) {
            stockService.initStock(product.getSku(), product.getStock());
        }

        return product;
    }

    /**
     * 修改商品
     */
    @Transactional
    public Product updateProduct(ProductDTO.SaveRequest request) {
        Product existing = getById(request.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // 如果修改了SKU，检查新SKU是否已存在
        if (!existing.getSku().equals(request.getSku())) {
            if (getProductBySku(request.getSku()) != null) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "SKU已存在");
            }
        }

        Product product = convertToEntity(request);
        product.setId(existing.getId());
        product.setCreateTime(existing.getCreateTime());
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);

        // 更新Redis库存在
        if (product.getStock() != null) {
            stockService.initStock(product.getSku(), product.getStock());
        }

        return product;
    }

    /**
     * 删除商品
     */
    @Transactional
    public void deleteProduct(Long id) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        deleteProductImages(product);
        removeById(id);
    }

    /**
     * 批量删除商品
     */
    @Transactional
    public void deleteProducts(List<Long> ids) {
        List<Product> products = listByIds(ids);
        for (Product product : products) {
            deleteProductImages(product);
        }
        removeByIds(ids);
    }

    /**
     * 删除商品关联的图片文
     */
    private void deleteProductImages(Product product) {
        // 删除主图
        if (StringUtils.hasText(product.getMainImage())) {
            try {
                fileStorageService.delete(product.getMainImage());
            } catch (Exception e) {
                log.error("删除商品主图失败: " + product.getMainImage(), e);
            }
        }
        // 删除相册图片
        if (StringUtils.hasText(product.getImages())) {
            try {
                List<String> images = JSON.parseArray(product.getImages(), String.class);
                if (images != null) {
                    for (String img : images) {
                        try {
                            fileStorageService.delete(img);
                        } catch (Exception e) {
                            log.error("删除商品图片失败: " + img, e);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("解析或删除图片列表失败", e);
            }
        }
    }

    /**
     * 更新商品状态（上下架）
     */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
    }

    /**
     * 批量更新状态,
     */
    @Transactional
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        for (Long id : ids) {
            updateStatus(id, status);
        }
    }

    /**
     * 更新库存在
     */
    @Transactional
    public void updateStock(String sku, Integer stock) {
        Product product = getProductBySku(sku);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.setStock(stock);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);

        // 同步Redis库存在
        stockService.initStock(sku, stock);
    }

    /**
     * 转换DTO到实现
     */
    private Product convertToEntity(ProductDTO.SaveRequest request) {
        Product product = new Product();
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setBrand(request.getBrand());
        product.setBrandId(request.getBrandId());
        product.setModel(request.getModel());
        product.setCategoryCode(request.getCategoryCode());
        product.setCategoryName(request.getCategoryName());
        product.setPrice(request.getPrice());
        product.setMarketPrice(request.getMarketPrice());
        product.setTaxRate(request.getTaxRate());
        product.setStock(request.getStock());
        product.setUnit(request.getUnit());
        product.setWeight(request.getWeight());
        product.setStatus(request.getStatus() != null ? request.getStatus() : 0);
        product.setMainImage(request.getMainImage());
        if (request.getImages() != null) {
            product.setImages(JSON.toJSONString(request.getImages()));
        }
        product.setDescription(request.getDescription());
        product.setParameters(request.getParameters());
        if (request.getDeliveryRegions() != null) {
            product.setDeliveryRegions(JSON.toJSONString(request.getDeliveryRegions()));
        }
        return product;
    }
}
