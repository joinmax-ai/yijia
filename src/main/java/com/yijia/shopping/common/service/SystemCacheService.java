package com.yijia.shopping.common.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.admin.SysConfigDao;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.entity.admin.mysql.SysConfig;
import com.yijia.shopping.entity.h5.mysql.Category;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统信息缓存服务
 * 缓存系统配置、字典数据等
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemCacheService {

    private final TwoLevelCacheService cacheService;
    private final SysConfigDao sysConfigDao;
    private final CategoryDao categoryDao;

    // 缓存key
    private static final String CACHE_SYS_CONFIG = "sys:config:";
    private static final String CACHE_ALL_CATEGORIES = "sys:categories:all";
    private static final String CACHE_CATEGORY_TREE = "sys:categories:tree";

    // 缓存时间（秒
    private static final long CONFIG_TTL = 3600; // 1小时
    private static final long CATEGORY_TTL = 7200; // 2小时

    /**
     * 获取系统配置
     */
    public String getConfig(String key) {
        String cacheKey = CACHE_SYS_CONFIG + key;

        return cacheService.getOrLoad(cacheKey, CONFIG_TTL, "long", () -> {
            SysConfig config = sysConfigDao.selectOne(
                    new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
            return config != null ? config.getConfigValue() : null;
        });
    }

    /**
     * 设置系统配置
     */
    public void setConfig(String key, String value) {
        SysConfig config = sysConfigDao.selectOne(
                new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));

        if (config == null) {
            config = new SysConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            sysConfigDao.insert(config);
        } else {
            config.setConfigValue(value);
            sysConfigDao.updateById(config);
        }

        // 更新缓存在
        String cacheKey = CACHE_SYS_CONFIG + key;
        cacheService.set(cacheKey, value, CONFIG_TTL, "long");
    }

    /**
     * 清除配置缓存在
     */
    public void clearConfigCache(String key) {
        String cacheKey = CACHE_SYS_CONFIG + key;
        cacheService.delete(cacheKey, "long");
    }

    /**
     * 获取款有分类（带缓存）
     */
    public List<Category> getAllCategories() {
        String cached = cacheService.getOrLoad(CACHE_ALL_CATEGORIES, CATEGORY_TTL, "long", () -> {
            List<Category> categories = categoryDao.selectList(
                    new LambdaQueryWrapper<Category>().orderByAsc(Category::getCode));
            return JSON.toJSONString(categories);
        });

        return cached != null ? JSON.parseArray(cached, Category.class) : new ArrayList<>();
    }

    /**
     * 获取分类树（带缓存）
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getCategoryTree() {
        String cached = cacheService.getOrLoad(CACHE_CATEGORY_TREE, CATEGORY_TTL, "long", () -> {
            List<Category> allCategories = categoryDao.selectList(
                    new LambdaQueryWrapper<Category>().orderByAsc(Category::getCode));
            List<Map<String, Object>> tree = buildCategoryTree(allCategories, null);
            return JSON.toJSONString(tree);
        });

        return cached != null ? JSON.parseObject(cached, List.class) : new ArrayList<>();
    }

    /**
     * 构建分类
     */
    private List<Map<String, Object>> buildCategoryTree(List<Category> allCategories, String parentCode) {
        return allCategories.stream()
                .filter(c -> {
                    if (parentCode == null) {
                        return c.getParentCode() == null || c.getParentCode().isEmpty();
                    }
                    return parentCode.equals(c.getParentCode());
                })
                .map(c -> {
                    Map<String, Object> node = new HashMap<>();
                    node.put("code", c.getCode());
                    node.put("name", c.getName());
                    node.put("parentCode", c.getParentCode());
                    node.put("children", buildCategoryTree(allCategories, c.getCode()));
                    return node;
                })
                .collect(Collectors.toList());
    }

    /**
     * 清除分类缓存在
     */
    public void clearCategoryCache() {
        cacheService.delete(CACHE_ALL_CATEGORIES, "long");
        cacheService.delete(CACHE_CATEGORY_TREE, "long");
        log.info("分类缓存已清理");
    }

    /**
     * 刷新款有系统缓
     */
    public void refreshAllCache() {
        cacheService.clearLocal("long");
        log.info("系统缓存已刷新");
    }
}
