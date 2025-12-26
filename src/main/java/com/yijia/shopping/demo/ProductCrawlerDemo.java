package com.yijia.shopping.demo;

// TODO: 后续删除 - 删除整个 demo 包及 pom.xml 中的 jsoup 依赖

import cn.hutool.core.util.IdUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 商品数据爬虫 Demo（多线程版）
 * 
 * 表关联关系:
 * - product.brand_id (String) -> brand.id (品牌主键)
 * - product.category_code (String) -> category.code (品目代码)
 * 
 * 删除: 直接删除 demo 包
 */
public class ProductCrawlerDemo {

    // ==================== 数据库配置 ====================
    private static final String DB_URL = "jdbc:mysql://localhost:3306/shopping?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&rewriteBatchedStatements=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "123456";

    // ==================== 爬虫配置 ====================
    private static final int THREAD_COUNT = 10;
    private static final int PRODUCT_COUNT = 100000; // 商品数量
    private static final int CATEGORY_COUNT = 100;
    private static final int BRAND_COUNT = 100;
    private static final int BATCH_SIZE = 2000; // 增大批量大小提升性能

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ==================== 统计 ====================
    private static final AtomicInteger productSaved = new AtomicInteger(0);
    private static final AtomicInteger categorySaved = new AtomicInteger(0);
    private static final AtomicInteger brandSaved = new AtomicInteger(0);
    private static final AtomicInteger failedCount = new AtomicInteger(0);

    // 品目数据: code -> name 映射
    private static final List<CategoryInfo> CATEGORIES = new ArrayList<>();

    // 品牌数据: name -> id 映射 (从数据库获取真实ID)
    private static final Map<String, Long> BRAND_ID_MAP = new ConcurrentHashMap<>();
    private static final List<String> BRAND_NAMES = new ArrayList<>();

    static class CategoryInfo {
        String code;
        String name;

        CategoryInfo(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // ==================== 主入口 ====================
    public static void main(String[] args) {
        log("INFO", "========== 多线程商品爬虫 Demo 启动 ==========");
        log("INFO", "目标: " + PRODUCT_COUNT + " 商品, " + CATEGORY_COUNT + " 品目, " + BRAND_COUNT + " 品牌");

        long startTime = System.currentTimeMillis();

        try {
            // 1. 初始化数据
            initMasterData();

            // 2. 保存品目
            saveCategories();

            // 3. 保存品牌并获取ID（关键！）
            saveBrandsAndLoadIds();

            // 4. 多线程保存商品
            saveProductsMultiThread();

            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            log("INFO", "========== 完成 ==========");
            log("INFO", "耗时: " + elapsed + "s, 商品: " + productSaved.get() + ", 品目: " + categorySaved.get() + ", 品牌: "
                    + brandSaved.get());
        } catch (Exception e) {
            log("ERROR", "异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== 初始化数据 ====================
    private static void initMasterData() {
        log("INFO", "初始化数据...");

        // 100个品目
        String[][] cats = {
                { "DN", "电脑整机" }, { "BJ", "笔记本" }, { "SJ", "手机" }, { "PB", "平板" }, { "EJ", "耳机" },
                { "JP", "键盘" }, { "SB", "鼠标" }, { "XSQ", "显示器" }, { "YX", "音响" }, { "SXT", "摄像头" },
                { "LYJ", "路由器" }, { "DY", "打印机" }, { "SMJ", "扫描仪" }, { "TYJ", "投影仪" }, { "FWQ", "服务器" },
                { "JHQ", "交换机" }, { "CDC", "硬盘" }, { "NHY", "内存" }, { "GTP", "固态" }, { "XK", "显卡" },
                { "ZB", "主板" }, { "DYQ", "电源" }, { "JX", "机箱" }, { "SRQ", "散热器" }, { "WK", "网卡" }
        };
        for (int i = 0; i < CATEGORY_COUNT; i++) {
            String[] c = cats[i % cats.length];
            String code = c[0] + String.format("%03d", i + 1);
            String name = c[1] + (i >= cats.length ? (i / cats.length + 1) + "代" : "");
            CATEGORIES.add(new CategoryInfo(code, name));
        }

        // 100个品牌
        String[] brands = {
                "华为", "小米", "联想", "戴尔", "苹果", "华硕", "惠普", "三星", "索尼", "微软",
                "荣耀", "OPPO", "vivo", "一加", "魅族", "中兴", "酷派", "金立", "努比亚", "锤子",
                "宏碁", "神舟", "雷神", "机械革命", "微星", "技嘉", "七彩虹", "影驰", "铭瑄", "昂达",
                "罗技", "雷蛇", "赛睿", "海盗船", "雷柏", "达尔优", "双飞燕", "樱桃", "宜博", "魔炼者",
                "JBL", "Bose", "森海塞尔", "铁三角", "漫步者", "惠威", "飞利浦", "先锋", "山灵", "乂度",
                "佳能", "尼康", "富士", "松下", "奥林巴斯", "徕卡", "哈苏", "大疆", "GoPro", "Insta360",
                "TP-Link", "华三", "锐捷", "D-Link", "Netgear", "Linksys", "Ubiquiti", "Aruba", "思科", "极路由",
                "西部数据", "希捷", "东芝", "金士顿", "闪迪", "英特尔", "致钛", "雷克沙", "朗科", "光威",
                "AOC", "明基", "优派", "LG", "飞利浦显示", "戴尔显示", "华硕显示", "三星显示", "小米显示", "红米",
                "爱普生", "兄弟", "惠普打印", "佳能打印", "联想打印", "得力", "柯尼卡", "理光", "京瓷", "施乐"
        };
        for (int i = 0; i < BRAND_COUNT && i < brands.length; i++) {
            BRAND_NAMES.add(brands[i]);
        }

        log("INFO", "准备 " + CATEGORIES.size() + " 品目, " + BRAND_NAMES.size() + " 品牌");
    }

    // ==================== 保存品目 ====================
    private static void saveCategories() throws SQLException {
        log("INFO", "保存品目...");
        String sql = "INSERT IGNORE INTO t_category (code, name, parent_code, level, has_child, create_by, create_time, update_by, update_time) VALUES (?, ?, NULL, 1, 0, 'crawler', NOW(), 'crawler', NOW())";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (CategoryInfo cat : CATEGORIES) {
                ps.setString(1, cat.code);
                ps.setString(2, cat.name);
                ps.addBatch();
            }
            int[] r = ps.executeBatch();
            conn.commit();
            categorySaved.set(countSuccess(r));
            log("INFO", "品目完成: " + categorySaved.get());
        }
    }

    // ==================== 保存品牌并加载ID ====================
    private static void saveBrandsAndLoadIds() throws SQLException {
        log("INFO", "保存品牌...");

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // 先插入
            String insertSql = "INSERT IGNORE INTO t_brand (name, first_letter, sort, status, create_by, create_time, update_by, update_time) VALUES (?, ?, 0, 1, 'crawler', NOW(), 'crawler', NOW())";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                conn.setAutoCommit(false);
                for (String name : BRAND_NAMES) {
                    ps.setString(1, name);
                    ps.setString(2, name.substring(0, 1));
                    ps.addBatch();
                }
                int[] r = ps.executeBatch();
                conn.commit();
                brandSaved.set(countSuccess(r));
            }

            // 再查询所有品牌ID（包括之前已存在的）
            String selectSql = "SELECT id, name FROM t_brand";
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(selectSql)) {
                while (rs.next()) {
                    BRAND_ID_MAP.put(rs.getString("name"), rs.getLong("id"));
                }
            }

            log("INFO", "品牌完成: " + brandSaved.get() + ", 加载ID: " + BRAND_ID_MAP.size());

            // 验证
            for (String name : BRAND_NAMES) {
                if (!BRAND_ID_MAP.containsKey(name)) {
                    log("WARN", "品牌ID未找到: " + name);
                }
            }
        }
    }

    // ==================== 多线程保存商品 ====================
    private static void saveProductsMultiThread() throws Exception {
        log("INFO", "多线程生成商品...");

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        int perThread = PRODUCT_COUNT / THREAD_COUNT;
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < THREAD_COUNT; t++) {
            int start = t * perThread;
            int end = (t == THREAD_COUNT - 1) ? PRODUCT_COUNT : start + perThread;
            int tid = t;
            futures.add(executor.submit(() -> saveProductBatch(tid, start, end)));
        }

        for (Future<?> f : futures)
            f.get();
        executor.shutdown();

        log("INFO", "商品完成: " + productSaved.get());
    }

    private static void saveProductBatch(int tid, int start, int end) {
        String sql = "INSERT IGNORE INTO t_product (sku, name, brand, brand_id, model, category_code, category_name, " +
                "price, market_price, tax_rate, stock, unit, weight, status, main_image, description, " +
                "create_by, create_time, update_by, update_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0.13, ?, '件', ?, 1, ?, ?, 'crawler', NOW(), 'crawler', NOW())";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            Random rand = new Random();
            int count = 0;

            for (int i = start; i < end; i++) {
                CategoryInfo cat = CATEGORIES.get(rand.nextInt(CATEGORIES.size()));
                String brandName = BRAND_NAMES.get(rand.nextInt(BRAND_NAMES.size()));
                Long brandId = BRAND_ID_MAP.get(brandName); // 获取真实ID

                String uuid = IdUtil.fastSimpleUUID().substring(0, 10).toUpperCase();
                String sku = "PRD-" + uuid;
                String name = brandName + " " + cat.name + " " + uuid;
                BigDecimal price = new BigDecimal(rand.nextInt(9900) + 100);

                ps.setString(1, sku);
                ps.setString(2, name);
                ps.setString(3, brandName);
                ps.setString(4, brandId != null ? String.valueOf(brandId) : null); // brand_id 是 String
                ps.setString(5, "M-" + uuid.substring(0, 6));
                ps.setString(6, cat.code); // category_code -> category.code
                ps.setString(7, cat.name);
                ps.setBigDecimal(8, price);
                ps.setBigDecimal(9, price.multiply(new BigDecimal("1.2")));
                ps.setInt(10, rand.nextInt(990) + 10);
                ps.setBigDecimal(11, new BigDecimal(String.format("%.2f", rand.nextDouble() * 10)));
                ps.setString(12, "https://via.placeholder.com/400?text=" + uuid);
                ps.setString(13, "<p>" + name + "</p>");
                ps.addBatch();
                count++;

                if (count % BATCH_SIZE == 0) {
                    productSaved.addAndGet(countSuccess(ps.executeBatch()));
                }
            }
            if (count % BATCH_SIZE != 0) {
                productSaved.addAndGet(countSuccess(ps.executeBatch()));
            }
            conn.commit();
            log("INFO", "线程" + tid + "完成");
        } catch (SQLException e) {
            log("ERROR", "线程" + tid + "失败: " + e.getMessage());
            failedCount.addAndGet(end - start);
        }
    }

    private static int countSuccess(int[] r) {
        int c = 0;
        for (int v : r)
            if (v >= 0 || v == Statement.SUCCESS_NO_INFO)
                c++;
        return c;
    }

    private static void log(String level, String msg) {
        System.out.printf("[%s] %s %s%n", LocalDateTime.now().format(DATE_FMT),
                level.equals("ERROR") ? "❌" : "📋", msg);
    }
}
