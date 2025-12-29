package com.yijia.shopping;

import com.yijia.shopping.dao.h5.BrandDao;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.dao.h5.mongo.ProductDetailRepository;
import com.yijia.shopping.entity.h5.mysql.Brand;
import com.yijia.shopping.entity.h5.mysql.Category;
import com.yijia.shopping.entity.h5.mysql.Product;
import com.yijia.shopping.entity.common.mongo.ProductDetailDoc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 商品数据生成演示类
 * 
 * 使用方法：
 * 1. 直接运行此类的 main 方法即可
 * 2. 数据生成后程序会自动退出
 * 3. 用完后记得删除整个文件
 */
@SpringBootApplication
public class ProductCrawlerDemo {

    public static void main(String[] args) {
        // 设置profile并以非Web模式运行（避免端口冲突）
        new SpringApplicationBuilder(ProductCrawlerDemo.class)
                .web(WebApplicationType.NONE) // 禁用Web服务器
                .profiles("crawler")
                .run(args);
    }

    @Component
    @Profile("crawler")
    public static class DataGeneratorRunner implements CommandLineRunner {

        @Autowired
        private CategoryDao categoryDao;
        @Autowired
        private BrandDao brandDao;
        @Autowired
        private ProductDao productDao;
        @Autowired
        private ProductDetailRepository productDetailRepository;

        private final Random random = new Random();
        private final AtomicLong skuCounter = new AtomicLong(10000);

        // ==================== 品目数据 ====================
        private static final Map<String, List<String>> CATEGORY_TREE = new LinkedHashMap<>();
        static {
            CATEGORY_TREE.put("电子产品", Arrays.asList(
                    "智能手机", "平板电脑", "笔记本电脑", "台式电脑", "智能手表",
                    "耳机耳麦", "音响音箱", "摄影摄像", "游戏设备", "网络设备"));
            CATEGORY_TREE.put("办公用品", Arrays.asList(
                    "打印设备", "复印机", "扫描仪", "投影仪", "办公文具",
                    "办公家具", "办公耗材", "考勤设备", "保险柜", "碎纸机"));
            CATEGORY_TREE.put("家用电器", Arrays.asList(
                    "空调", "冰箱", "洗衣机", "电视机", "热水器",
                    "微波炉", "电饭煲", "吸尘器", "净水器", "空气净化器"));
            CATEGORY_TREE.put("服装鞋帽", Arrays.asList(
                    "男装", "女装", "童装", "运动服", "职业装",
                    "男鞋", "女鞋", "运动鞋", "帽子", "配饰"));
            CATEGORY_TREE.put("食品饮料", Arrays.asList(
                    "休闲零食", "饮料冲调", "粮油调味", "方便速食", "生鲜食品",
                    "进口食品", "茶叶", "咖啡", "酒类", "保健食品"));
        }

        // ==================== 品牌数据 ====================
        private static final Map<String, List<String>> BRANDS_BY_CATEGORY = new LinkedHashMap<>();
        static {
            BRANDS_BY_CATEGORY.put("电子产品", Arrays.asList(
                    "华为", "小米", "苹果", "三星", "OPPO", "vivo", "联想", "戴尔", "惠普", "华硕",
                    "索尼", "佳能", "尼康", "大疆", "雷蛇", "罗技", "博士", "JBL", "漫步者", "飞利浦"));
            BRANDS_BY_CATEGORY.put("办公用品", Arrays.asList(
                    "惠普", "佳能", "爱普生", "兄弟", "理光", "震旦", "得力", "晨光", "齐心", "广博",
                    "富士施乐", "柯尼卡美能达", "夏普", "明基", "松下", "爱国者", "优派", "NEC", "科密", "三木"));
            BRANDS_BY_CATEGORY.put("家用电器", Arrays.asList(
                    "美的", "格力", "海尔", "海信", "TCL", "小米", "创维", "长虹", "康佳", "奥克斯",
                    "苏泊尔", "九阳", "西门子", "博世", "松下", "东芝", "LG", "三星", "戴森", "飞利浦"));
            BRANDS_BY_CATEGORY.put("服装鞋帽", Arrays.asList(
                    "耐克", "阿迪达斯", "李宁", "安踏", "匹克", "361度", "特步", "鸿星尔克", "优衣库", "ZARA",
                    "H&M", "GAP", "美特斯邦威", "森马", "以纯", "太平鸟", "波司登", "海澜之家", "七匹狼", "劲霸"));
            BRANDS_BY_CATEGORY.put("食品饮料", Arrays.asList(
                    "伊利", "蒙牛", "农夫山泉", "怡宝", "康师傅", "统一", "娃哈哈", "可口可乐", "百事可乐", "雀巢",
                    "三只松鼠", "良品铺子", "百草味", "洽洽", "旺旺", "达利园", "盼盼", "徐福记", "金龙鱼", "福临门"));
        }

        // ==================== 商品名称模板 ====================
        private static final Map<String, List<String>> PRODUCT_TEMPLATES = new LinkedHashMap<>();
        static {
            PRODUCT_TEMPLATES.put("智能手机", Arrays.asList(
                    "%s 5G智能手机 %s版", "%s 折叠屏手机 %s", "%s 游戏手机 %s",
                    "%s 拍照手机 %s版", "%s 全网通手机 %s"));
            PRODUCT_TEMPLATES.put("笔记本电脑", Arrays.asList(
                    "%s 轻薄本 %s英寸", "%s 游戏本 %s", "%s 商务本 %s版",
                    "%s 二合一笔记本 %s", "%s 创意设计本 %s"));
            PRODUCT_TEMPLATES.put("空调", Arrays.asList(
                    "%s 变频空调 %s匹", "%s 柜式空调 %s匹", "%s 中央空调 %s",
                    "%s 新风空调 %s", "%s 智能空调 %s匹"));
            PRODUCT_TEMPLATES.put("default", Arrays.asList(
                    "%s %s 专业版", "%s %s 标准版", "%s %s 旗舰版",
                    "%s %s 尊享版", "%s %s 经典款"));
        }

        private static final String[] SPECS = { "128GB", "256GB", "512GB", "1TB", "8+128", "12+256", "16+512",
                "i5", "i7", "i9", "R5", "R7", "14英寸", "15.6英寸", "16英寸", "1.5匹", "2匹", "3匹",
                "Pro", "Plus", "Max", "Ultra", "SE", "青春版", "至尊版" };

        @Override
        public void run(String... args) throws Exception {
            System.out.println("========================================");
            System.out.println("  商品数据生成工具 - 开始执行");
            System.out.println("========================================");

            int productCount = 1000; // 默认生成1000个商品

            // 从命令行参数获取数量
            for (String arg : args) {
                if (arg.startsWith("--count=")) {
                    productCount = Integer.parseInt(arg.substring(8));
                }
            }

            System.out.println("目标商品数量: " + productCount);

            try {
                // 1. 生成品目
                System.out.println("\n[1/4] 生成品目...");
                List<Category> categories = generateCategories();
                System.out.println("  ✓ 生成品目 " + categories.size() + " 个");

                // 2. 生成品牌
                System.out.println("\n[2/4] 生成品牌...");
                List<Brand> brands = generateBrands();
                System.out.println("  ✓ 生成品牌 " + brands.size() + " 个");

                // 3. 生成商品
                System.out.println("\n[3/4] 生成商品...");
                List<Product> products = generateProducts(categories, brands, productCount);
                System.out.println("  ✓ 生成商品 " + products.size() + " 个");

                // 4. 生成MongoDB商品详情
                System.out.println("\n[4/4] 生成商品详情(MongoDB)...");
                int detailCount = generateProductDetails(products);
                System.out.println("  ✓ 生成商品详情 " + detailCount + " 个");

                System.out.println("\n========================================");
                System.out.println("  数据生成完成！");
                System.out.println("  - 品目: " + categories.size());
                System.out.println("  - 品牌: " + brands.size());
                System.out.println("  - 商品: " + products.size());
                System.out.println("  - 详情: " + detailCount);
                System.out.println("========================================");

            } catch (Exception e) {
                System.err.println("数据生成失败: " + e.getMessage());
                e.printStackTrace();
            }

            System.out.println("\n程序即将退出...");
            System.exit(0);
        }

        private List<Category> generateCategories() {
            List<Category> allCategories = new ArrayList<>();
            int codeIndex = 1;

            for (Map.Entry<String, List<String>> entry : CATEGORY_TREE.entrySet()) {
                String parentName = entry.getKey();
                String parentCode = String.format("%02d", codeIndex);

                Category parent = new Category();
                parent.setCode(parentCode);
                parent.setName(parentName);
                parent.setParentCode("0");
                parent.setLevel(1);
                parent.setSort(codeIndex);
                parent.setStatus(1);
                parent.setIcon("https://picsum.photos/seed/cat" + parentCode + "/100/100");
                parent.setCreateTime(LocalDateTime.now());
                parent.setUpdateTime(LocalDateTime.now());
                categoryDao.insert(parent);
                allCategories.add(parent);

                int childIndex = 1;
                for (String childName : entry.getValue()) {
                    String childCode = parentCode + String.format("%02d", childIndex);

                    Category child = new Category();
                    child.setCode(childCode);
                    child.setName(childName);
                    child.setParentCode(parentCode);
                    child.setLevel(2);
                    child.setSort(childIndex);
                    child.setStatus(1);
                    child.setIcon("https://picsum.photos/seed/cat" + childCode + "/100/100");
                    child.setCreateTime(LocalDateTime.now());
                    child.setUpdateTime(LocalDateTime.now());
                    categoryDao.insert(child);
                    allCategories.add(child);
                    childIndex++;
                }
                codeIndex++;
            }

            return allCategories;
        }

        private List<Brand> generateBrands() {
            Set<String> addedBrands = new HashSet<>();
            List<Brand> allBrands = new ArrayList<>();

            for (List<String> brandList : BRANDS_BY_CATEGORY.values()) {
                for (String brandName : brandList) {
                    if (addedBrands.contains(brandName))
                        continue;
                    addedBrands.add(brandName);

                    Brand brand = new Brand();
                    brand.setName(brandName);
                    brand.setLogo("/upload/brands/" + brandName + ".png");
                    brand.setStatus(1);
                    brand.setSort(allBrands.size() + 1);
                    brand.setCreateTime(LocalDateTime.now());
                    brand.setUpdateTime(LocalDateTime.now());
                    brandDao.insert(brand);
                    allBrands.add(brand);
                }
            }

            return allBrands;
        }

        private List<Product> generateProducts(List<Category> categories, List<Brand> brands, int count) {
            List<Product> products = new ArrayList<>();
            List<Category> leafCategories = new ArrayList<>();

            for (Category cat : categories) {
                if (cat.getLevel() == 2) {
                    leafCategories.add(cat);
                }
            }

            int perCategoryCount = count / leafCategories.size();
            int remainder = count % leafCategories.size();

            for (int i = 0; i < leafCategories.size(); i++) {
                Category category = leafCategories.get(i);
                int toGenerate = perCategoryCount + (i < remainder ? 1 : 0);

                String parentName = getCategoryParentName(category, categories);
                List<String> categoryBrands = BRANDS_BY_CATEGORY.getOrDefault(parentName,
                        BRANDS_BY_CATEGORY.get("电子产品"));

                for (int j = 0; j < toGenerate && products.size() < count; j++) {
                    Product product = createProduct(category, brands, categoryBrands);
                    productDao.insert(product);
                    products.add(product);

                    // 打印进度
                    if (products.size() % 100 == 0) {
                        System.out.println("    已生成 " + products.size() + "/" + count + " 个商品...");
                    }
                }
            }

            return products;
        }

        private Product createProduct(Category category, List<Brand> allBrands, List<String> categoryBrandNames) {
            String brandName = categoryBrandNames.get(random.nextInt(categoryBrandNames.size()));
            Brand brand = allBrands.stream()
                    .filter(b -> b.getName().equals(brandName))
                    .findFirst()
                    .orElse(allBrands.get(0));

            String spec = SPECS[random.nextInt(SPECS.length)];
            List<String> templates = PRODUCT_TEMPLATES.getOrDefault(category.getName(),
                    PRODUCT_TEMPLATES.get("default"));
            String template = templates.get(random.nextInt(templates.size()));
            String productName = String.format(template, brandName, spec);

            BigDecimal basePrice = BigDecimal.valueOf(500 + random.nextInt(9500));
            BigDecimal marketPrice = basePrice.multiply(BigDecimal.valueOf(1.2 + random.nextDouble() * 0.3));

            Product product = new Product();
            product.setSku("SKU" + skuCounter.incrementAndGet());
            product.setName(productName);
            product.setBrandId(brand.getId().toString());
            product.setModel(brandName + "-" + spec);
            product.setCategoryCode(category.getCode());
            product.setCategoryName(category.getName());
            product.setPrice(basePrice.setScale(2, RoundingMode.HALF_UP));
            product.setMarketPrice(marketPrice.setScale(2, RoundingMode.HALF_UP));
            product.setTaxRate(BigDecimal.valueOf(0.13));
            product.setStock(100 + random.nextInt(900));
            product.setUnit("件");
            product.setWeight(BigDecimal.valueOf(0.5 + random.nextDouble() * 10).setScale(2, RoundingMode.HALF_UP));
            product.setStatus(1);
            product.setMainImage(generatePlaceholderImage(product.getSku()));
            product.setDescription("优质正品 " + brandName + " " + category.getName() + "，品质保证，全国联保，售后无忧");
            product.setCreateTime(LocalDateTime.now());
            product.setUpdateTime(LocalDateTime.now());

            return product;
        }

        private String generatePlaceholderImage(String sku) {
            int seed = sku.hashCode();
            return "https://picsum.photos/seed/" + Math.abs(seed) + "/400/400";
        }

        private int generateProductDetails(List<Product> products) {
            int count = 0;
            for (Product product : products) {
                try {
                    ProductDetailDoc detail = new ProductDetailDoc();
                    detail.setProductId(product.getId());

                    List<String> images = new ArrayList<>();
                    for (int i = 0; i < 5 + random.nextInt(4); i++) {
                        int seed = (product.getSku() + i).hashCode();
                        images.add("https://picsum.photos/seed/" + Math.abs(seed) + "/800/800");
                    }
                    detail.setImages(images);
                    detail.setDetailHtml(generateDetailHtml(product));
                    detail.setParameters(generateParameters(product));
                    detail.setDeliveryMode("exclude");
                    detail.setExcludedRegions("新疆, 西藏, 港澳台");
                    detail.setUpdateTime(LocalDateTime.now());

                    productDetailRepository.save(detail);
                    count++;

                    if (count % 100 == 0) {
                        System.out.println("    已生成 " + count + "/" + products.size() + " 个详情...");
                    }
                } catch (Exception e) {
                    System.err.println("生成商品详情失败: productId=" + product.getId());
                }
            }
            return count;
        }

        private String generateDetailHtml(Product product) {
            StringBuilder html = new StringBuilder();
            html.append("<div class=\"product-detail\">");
            html.append("<h2>").append(product.getName()).append("</h2>");
            html.append("<p class=\"desc\">优质正品，品质保证，全国联保</p>");

            for (int i = 0; i < 3; i++) {
                int seed = (product.getSku() + "detail" + i).hashCode();
                html.append("<img src=\"https://picsum.photos/seed/")
                        .append(Math.abs(seed))
                        .append("/750/500\" alt=\"详情图").append(i + 1).append("\" />");
            }

            html.append("<div class=\"features\">");
            html.append("<h3>产品特点</h3>");
            html.append("<ul>");
            html.append("<li>高品质材料，耐用持久</li>");
            html.append("<li>人性化设计，使用便捷</li>");
            html.append("<li>专业售后，无忧购买</li>");
            html.append("</ul>");
            html.append("</div>");
            html.append("</div>");

            return html.toString();
        }

        private String generateParameters(Product product) {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("品牌", product.getModel().split("-")[0]);
            params.put("型号", product.getModel());
            params.put("产地", "中国");
            params.put("保修期", "1年");
            params.put("重量", product.getWeight() + "kg");

            StringBuilder json = new StringBuilder("{");
            int i = 0;
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (i > 0)
                    json.append(", ");
                json.append("\"").append(entry.getKey()).append("\": \"").append(entry.getValue()).append("\"");
                i++;
            }
            json.append("}");
            return json.toString();
        }

        private String getCategoryParentName(Category category, List<Category> allCategories) {
            for (Category cat : allCategories) {
                if (cat.getCode().equals(category.getParentCode())) {
                    return cat.getName();
                }
            }
            return "电子产品";
        }
    }
}
