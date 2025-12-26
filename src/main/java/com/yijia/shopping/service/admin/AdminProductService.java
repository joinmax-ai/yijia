package com.yijia.shopping.service.admin;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.common.service.StockService;
import com.yijia.shopping.common.service.FileStorageService;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.dao.h5.BrandDao;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.dao.h5.ProductSkuDao;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.admin.Brand;
import com.yijia.shopping.entity.admin.Category;
import com.yijia.shopping.entity.admin.ProductSku;
import com.yijia.shopping.entity.h5.dto.ProductDTO;
import com.yijia.shopping.dao.h5.mongo.ProductDetailRepository;
import com.yijia.shopping.entity.mongo.ProductDetailDoc;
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
    private final BrandDao brandDao;
    private final CategoryDao categoryDao;
    private final ProductSkuDao productSkuDao;
    private final ProductDetailRepository productDetailRepository;

    /**
     * 分页查询商品（带关联数据）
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
        Page<Product> result = page(page, wrapper);

        // 补充品牌名称和分类名称
        for (Product product : result.getRecords()) {
            // 补充品牌名称
            if (StringUtils.hasText(product.getBrandId())) {
                try {
                    Long brandIdNum = Long.parseLong(product.getBrandId());
                    Brand brand = brandDao.selectById(brandIdNum);
                    if (brand != null) {
                        product.setBrandName(brand.getName());
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            // 补充分类名称（如果categoryName为空）
            if (!StringUtils.hasText(product.getCategoryName()) && StringUtils.hasText(product.getCategoryCode())) {
                Category category = categoryDao.selectOne(
                        new LambdaQueryWrapper<Category>()
                                .eq(Category::getCode, product.getCategoryCode()));
                if (category != null) {
                    product.setCategoryName(category.getName());
                }
            }

            // 聚合SKU销量
            LambdaQueryWrapper<ProductSku> skuWrapper = new LambdaQueryWrapper<ProductSku>()
                    .eq(ProductSku::getProductId, product.getId());
            List<ProductSku> skuList = productSkuDao.selectList(skuWrapper);
            int totalSales = 0;
            for (ProductSku sku : skuList) {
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
     * 
     * @return [错误信息, 商品对象]
     */
    public Object[] getProductById(Long id) {
        Product product = getById(id);
        if (product == null) {
            return new Object[] { "商品不存在", null };
        }
        return new Object[] { null, product };
    }

    /**
     * 通过SKU获取商品
     */
    public Product getProductBySku(String sku) {
        return lambdaQuery().eq(Product::getSku, sku).one();
    }

    /**
     * 新增商品
     * 
     * @return [错误信息, 商品对象]
     */
    @Transactional
    public Object[] createProduct(ProductDTO.SaveRequest request) {
        // 如果没有传入SKU，自动生成
        if (!StringUtils.hasText(request.getSku())) {
            request.setSku(generateSku());
        }

        // 检查SKU是否已存在
        if (getProductBySku(request.getSku()) != null) {
            return new Object[] { "SKU已存在", null };
        }

        Product product = convertToEntity(request);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        save(product);

        // 初始化Redis库存
        if (product.getStock() != null && product.getStock() > 0) {
            stockService.initStock(product.getSku(), product.getStock());
        }

        return new Object[] { null, product };
    }

    /**
     * 自动生成商品SKU
     */
    private String generateSku() {
        return "SKU" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    /**
     * 修改商品
     * 
     * @return [错误信息, 商品对象]
     */
    @Transactional
    public Object[] updateProduct(ProductDTO.SaveRequest request) {
        Product existing = getById(request.getId());
        if (existing == null) {
            return new Object[] { "商品不存在", null };
        }

        // 如果修改了SKU，检查新SKU是否已存在
        if (!existing.getSku().equals(request.getSku())) {
            if (getProductBySku(request.getSku()) != null) {
                return new Object[] { "SKU已存在", null };
            }
        }

        Product product = convertToEntity(request);
        product.setId(existing.getId());
        product.setCreateTime(existing.getCreateTime());
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);

        // 更新Redis库存
        if (product.getStock() != null) {
            stockService.initStock(product.getSku(), product.getStock());
        }

        return new Object[] { null, product };
    }

    /**
     * 删除商品
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String deleteProduct(Long id) {
        Product product = getById(id);
        if (product == null) {
            return "商品不存在";
        }
        deleteProductImages(product);
        removeById(id);

        // 删除MongoDB中的商品详情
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
        List<Product> products = listByIds(ids);
        for (Product product : products) {
            deleteProductImages(product);
        }
        removeByIds(ids);

        // 删除MongoDB中的商品详情
        for (Long id : ids) {
            try {
                productDetailRepository.deleteByProductId(id);
            } catch (Exception e) {
                log.error("删除MongoDB商品详情失败: " + id, e);
            }
        }
    }

    /**
     * 删除商品关联的图片文件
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
        // 相册图片已迁移至MongoDB (ProductDetailDoc.images)，不在此处删除
    }

    /**
     * 更新商品状态（上下架）
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String updateStatus(Long id, Integer status) {
        Product product = getById(id);
        if (product == null) {
            return "商品不存在";
        }
        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        return null;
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
     * 更新库存
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String updateStock(String sku, Integer stock) {
        Product product = getProductBySku(sku);
        if (product == null) {
            return "商品不存在";
        }
        product.setStock(stock);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);

        // 同步Redis库存
        stockService.initStock(sku, stock);
        return null;
    }

    /**
     * 转换DTO到实现
     */
    /**
     * 获取商品详情（MongoDB）
     */
    public ProductDetailDoc getProductDetail(Long productId) {
        return productDetailRepository.findByProductId(productId)
                .orElse(new ProductDetailDoc());
    }

    /**
     * 更新商品详情（MongoDB）
     */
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

    private Product convertToEntity(ProductDTO.SaveRequest request) {
        Product product = new Product();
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
