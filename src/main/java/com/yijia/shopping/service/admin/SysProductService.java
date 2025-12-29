package com.yijia.shopping.service.admin;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.common.service.StockService;
import com.yijia.shopping.common.service.FileStorageService;
import com.yijia.shopping.dao.admin.SysProductDao;
import com.yijia.shopping.dao.admin.SysBrandDao;
import com.yijia.shopping.dao.admin.SysCategoryDao;
import com.yijia.shopping.dao.admin.SysProductSkuDao;
import com.yijia.shopping.entity.admin.mysql.SysProduct;
import com.yijia.shopping.entity.admin.mysql.SysBrand;
import com.yijia.shopping.entity.admin.mysql.SysCategory;
import com.yijia.shopping.entity.admin.mysql.SysProductSku;
import com.yijia.shopping.entity.h5.dto.ProductDTO;
import com.yijia.shopping.dao.h5.mongo.ProductDetailRepository;
import com.yijia.shopping.entity.common.mongo.ProductDetailDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台商品管理服务 (Admin端，使用Sys前缀实体)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysProductService extends ServiceImpl<SysProductDao, SysProduct> {

    private final StockService stockService;
    private final FileStorageService fileStorageService;
    private final SysBrandDao sysBrandDao;
    private final SysCategoryDao sysCategoryDao;
    private final SysProductSkuDao sysProductSkuDao;
    private final ProductDetailRepository productDetailRepository;

    /**
     * 分页查询商品（带关联数据）
     */
    public Page<SysProduct> queryProducts(ProductDTO.QueryRequest query) {
        Page<SysProduct> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<SysProduct> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(SysProduct::getName, query.getKeyword())
                    .or()
                    .like(SysProduct::getSku, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getCategoryCode())) {
            wrapper.eq(SysProduct::getCategoryCode, query.getCategoryCode());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysProduct::getStatus, query.getStatus());
        }

        wrapper.orderByDesc(SysProduct::getUpdateTime);
        Page<SysProduct> result = page(page, wrapper);

        // 补充品牌名称和分类名称
        for (SysProduct product : result.getRecords()) {
            // 补充品牌名称
            if (StringUtils.hasText(product.getBrandId())) {
                try {
                    Long brandIdNum = Long.parseLong(product.getBrandId());
                    SysBrand brand = sysBrandDao.selectById(brandIdNum);
                    if (brand != null) {
                        product.setBrandName(brand.getName());
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            // 补充分类名称（如果categoryName为空）
            if (!StringUtils.hasText(product.getCategoryName()) && StringUtils.hasText(product.getCategoryCode())) {
                SysCategory category = sysCategoryDao.selectOne(
                        new LambdaQueryWrapper<SysCategory>()
                                .eq(SysCategory::getCode, product.getCategoryCode()));
                if (category != null) {
                    product.setCategoryName(category.getName());
                }
            }

            // 聚合SKU销量
            LambdaQueryWrapper<SysProductSku> skuWrapper = new LambdaQueryWrapper<SysProductSku>()
                    .eq(SysProductSku::getProductId, product.getId());
            List<SysProductSku> skuList = sysProductSkuDao.selectList(skuWrapper);
            int totalSales = 0;
            for (SysProductSku sku : skuList) {
                if (sku.getSales() != null) {
                    totalSales += sku.getSales();
                }
            }
            product.setSales(totalSales);
        }

        return result;
    }

    /**
     * 获取商品详情
     */
    public Object[] getProductById(Long id) {
        SysProduct product = getById(id);
        if (product == null) {
            return new Object[] { "商品不存在", null };
        }
        return new Object[] { null, product };
    }

    /**
     * 通过SKU获取商品
     */
    public SysProduct getProductBySku(String sku) {
        return lambdaQuery().eq(SysProduct::getSku, sku).one();
    }

    /**
     * 新增商品
     */
    @Transactional
    public Object[] createProduct(ProductDTO.SaveRequest request) {
        if (!StringUtils.hasText(request.getSku())) {
            request.setSku(generateSku());
        }

        if (getProductBySku(request.getSku()) != null) {
            return new Object[] { "SKU已存在", null };
        }

        SysProduct product = convertToEntity(request);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        save(product);

        if (product.getStock() != null && product.getStock() > 0) {
            stockService.initStock(product.getSku(), product.getStock());
        }

        return new Object[] { null, product };
    }

    private String generateSku() {
        return "SKU" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    /**
     * 修改商品
     */
    @Transactional
    public Object[] updateProduct(ProductDTO.SaveRequest request) {
        SysProduct existing = getById(request.getId());
        if (existing == null) {
            return new Object[] { "商品不存在", null };
        }

        if (!existing.getSku().equals(request.getSku())) {
            if (getProductBySku(request.getSku()) != null) {
                return new Object[] { "SKU已存在", null };
            }
        }

        SysProduct product = convertToEntity(request);
        product.setId(existing.getId());
        product.setCreateTime(existing.getCreateTime());
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);

        if (product.getStock() != null) {
            stockService.initStock(product.getSku(), product.getStock());
        }

        return new Object[] { null, product };
    }

    /**
     * 删除商品
     */
    @Transactional
    public String deleteProduct(Long id) {
        SysProduct product = getById(id);
        if (product == null) {
            return "商品不存在";
        }
        deleteProductImages(product);
        removeById(id);

        try {
            productDetailRepository.deleteByProductId(id);
        } catch (Exception e) {
            log.error("删除MongoDB商品详情失败", e);
        }
        return null;
    }

    /**
     * 批量删除商品
     */
    @Transactional
    public void deleteProducts(List<Long> ids) {
        List<SysProduct> products = listByIds(ids);
        for (SysProduct product : products) {
            deleteProductImages(product);
        }
        removeByIds(ids);

        for (Long id : ids) {
            try {
                productDetailRepository.deleteByProductId(id);
            } catch (Exception e) {
                log.error("删除MongoDB商品详情失败: " + id, e);
            }
        }
    }

    private void deleteProductImages(SysProduct product) {
        if (StringUtils.hasText(product.getMainImage())) {
            try {
                fileStorageService.delete(product.getMainImage());
            } catch (Exception e) {
                log.error("删除商品主图失败: " + product.getMainImage(), e);
            }
        }
    }

    /**
     * 更新商品状态
     */
    @Transactional
    public String updateStatus(Long id, Integer status) {
        SysProduct product = getById(id);
        if (product == null) {
            return "商品不存在";
        }
        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        return null;
    }

    @Transactional
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        for (Long id : ids) {
            updateStatus(id, status);
        }
    }

    /**
     * 更新库存
     */
    @Transactional
    public String updateStock(String sku, Integer stock) {
        SysProduct product = getProductBySku(sku);
        if (product == null) {
            return "商品不存在";
        }
        product.setStock(stock);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        stockService.initStock(sku, stock);
        return null;
    }

    public ProductDetailDoc getProductDetail(Long productId) {
        return productDetailRepository.findByProductId(productId)
                .orElse(new ProductDetailDoc());
    }

    @Transactional
    public void updateProductDetail(Long productId, ProductDetailDoc detail) {
        if (productId == null) {
            throw new RuntimeException("商品ID不能为空");
        }

        ProductDetailDoc existing = productDetailRepository.findByProductId(productId)
                .orElse(new ProductDetailDoc());

        existing.setProductId(productId);
        if (StringUtils.hasText(detail.getDetailHtml())) {
            existing.setDetailHtml(detail.getDetailHtml());
        }
        if (detail.getImages() != null) {
            existing.setImages(detail.getImages());
        }
        if (StringUtils.hasText(detail.getParameters())) {
            existing.setParameters(detail.getParameters());
        }
        if (StringUtils.hasText(detail.getExcludedRegions())) {
            existing.setExcludedRegions(detail.getExcludedRegions());
        }
        if (StringUtils.hasText(detail.getDeliveryRegions())) {
            existing.setDeliveryRegions(detail.getDeliveryRegions());
        }
        if (StringUtils.hasText(detail.getDeliveryMode())) {
            existing.setDeliveryMode(detail.getDeliveryMode());
        }

        existing.setUpdateTime(LocalDateTime.now());
        productDetailRepository.save(existing);
    }

    private SysProduct convertToEntity(ProductDTO.SaveRequest request) {
        SysProduct product = new SysProduct();
        product.setSku(request.getSku());
        product.setName(request.getName());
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
        return product;
    }
}
