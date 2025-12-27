# 商城系统深度重构方案 (V3)

> **文档版本**: V3.0  
> **生成时间**: 2025-12-27  
> **分析范围**: 宜家商城完整代码库

---

## 1. 架构现状侦查

### 1.1 技术栈识别

| 层级             | 技术栈                                             | 版本                      |
| ---------------- | -------------------------------------------------- | ------------------------- |
| **后端框架**     | Spring Boot + MyBatis-Plus + Sa-Token              | -                         |
| **MySQL 实体**   | 商品、订单、用户、优惠券、系统管理等 25+ 业务表    | -                         |
| **MongoDB 实体** | 聊天消息、评论、行为日志、搜索历史等 11 个文档集合 | -                         |
| **缓存架构**     | Caffeine (L1 本地) + Redis (L2 分布式)             | -                         |
| **Admin 前端**   | Vite + React 19 + **Ant Design 6**                 | `antd@6.1.1`              |
| **H5 前端**      | Vite + React 19 + **antd-mobile 5**                | `antd-mobile@5.41.1`      |
| **小程序**       | **uni-app + Vue 3** + Pinia                        | `@dcloudio/uni-app@3.0.0` |

### 1.2 代码健康度

```diff
+ ✅ Controller/Service/DAO 已按四模块拆分 (admin/h5/app/gov)
+ ✅ DAO 层使用 `dao` 包名而非 `mapper`
+ ✅ Entity 已按 `mysql` 和 `mongo` 物理隔离
+ ✅ Admin 接口广泛使用 @SaCheckPermission 注解
+ ✅ Caffeine 已配置三级缓存管理器 (短期/默认/长期)
- ⚠️ 缺少 Caffeine + Redis 联动失效机制 (Pub/Sub 广播)
- ⚠️ 缓存手动刷新接口尚未发现
- ⚠️ 部分控制器可能缺少权限注解
```

---

## 2. 后端重构实施细则 (Java)

### 2.1 目标包结构图 (已实现)

```
com.yijia.shopping/
├── common/
│   ├── annotation/        # 自定义注解 (@Log 等)
│   ├── aspect/            # 切面 (日志、权限)
│   ├── config/            # 配置类 (Redis, Caffeine, Sa-Token)
│   ├── entity/            # 基础实体 (BaseEntity)
│   ├── exception/         # 全局异常处理
│   ├── listener/          # 事件监听器
│   ├── scheduler/         # 定时任务
│   ├── service/           # 公共服务
│   └── util/              # 工具类 (RedisUtil 等)
├── controller/
│   ├── admin/             # 🔐 管理端接口 (27个)
│   ├── h5/                # 📱 H5商城接口 (25个)
│   ├── app/               # 📲 小程序接口 (9个)
│   └── gov/               # 🏛️ 政务对接接口 (3个)
├── service/
│   ├── admin/             # 管理端业务逻辑 (11个)
│   ├── h5/                # H5业务逻辑 (22个)
│   ├── app/               # 小程序业务 (空)
│   └── gov/               # 政务业务 (4个)
├── dao/                   # ✅ 使用 dao 而非 mapper
│   ├── admin/             # 管理端 DAO (9个)
│   ├── h5/                # H5 DAO (30个)
│   ├── app/               # 小程序 DAO (空)
│   └── gov/               # 政务 DAO (4个)
└── entity/
    ├── admin/             # 管理端实体 (25个)
    ├── h5/                # H5实体 (11个)
    ├── common/            # 公共实体 (2个)
    ├── mysql/             # MySQL 实体 (按业务模块)
    │   ├── admin/
    │   └── h5/
    └── mongo/             # MongoDB 文档 (11个)
```

### 2.2 MyBatis-Plus 的 DAO 封装模式 (已实现)

```java
package com.yijia.shopping.dao.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.admin.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserDao extends BaseMapper<SysUser> {
    // 自定义查询方法
}
```

> ✅ **当前状态**: 已按规范实现，DAO 层使用 `dao` 包名。

### 2.3 实体隔离方案 (已实现)

#### MySQL 实体 (`entity.admin` / `entity.h5`)

| 模块    | 实体                                                  | 用途     |
| ------- | ----------------------------------------------------- | -------- |
| `admin` | `Product`, `Category`, `Brand`, `Coupon`, `Promotion` | 商品管理 |
| `admin` | `SysUser`, `SysRole`, `SysMenu`, `SysConfig`          | 系统管理 |
| `admin` | `Advertisement`, `Message`, `HelpArticle`             | 内容管理 |
| `h5`    | `Member`, `Order`, `CartItem`, `MemberAddress`        | 会员交易 |
| `h5`    | `MemberCoupon`, `MemberFavorite`, `ReturnApply`       | 会员权益 |

#### MongoDB 文档 (`entity.mongo`)

| 文档                                   | 用途          |
| -------------------------------------- | ------------- |
| `ChatMessageDoc`, `ChatSessionDoc`     | 客服聊天      |
| `ProductReviewDoc`, `ProductDetailDoc` | 商品评论/详情 |
| `SearchHistoryDoc`, `HotKeywordDoc`    | 搜索行为      |
| `UserBehaviorDoc`                      | 用户行为追踪  |
| `NotificationDoc`                      | 消息通知      |
| `SmsRecordDoc`                         | 短信记录      |
| `SysAccessLog`                         | 系统访问日志  |

---

## 3. 二级缓存与一致性设计

### 3.1 Caffeine + Redis 混合策略 (当前配置)

| 缓存层级      | 管理器名称              | TTL      | 容量 | 适用场景                     |
| ------------- | ----------------------- | -------- | ---- | ---------------------------- |
| **L1 短期**   | `shortTermCacheManager` | 1 分钟   | 500  | 实时性要求高：库存、在线用户 |
| **L1 默认**   | `caffeineCacheManager`  | 5 分钟   | 1000 | 一般业务：商品列表、购物车   |
| **L1 长期**   | `longTermCacheManager`  | 30 分钟  | 500  | 低频变化：分类、品牌、菜单   |
| **L2 分布式** | Redis                   | 按业务定 | -    | 需跨节点共享的数据           |

### 3.2 缓存联动失效机制 (待实现)

> ⚠️ **当前问题**: 系统缺少 Caffeine 与 Redis 的联动失效机制。当 Admin 修改权限/菜单时，只清除了当前节点的 Caffeine 缓存，其他节点的缓存依然存在，导致数据不一致。

#### 推荐方案: Redis Pub/Sub 广播

```java
// 1. 定义缓存失效消息
@Data
@AllArgsConstructor
public class CacheInvalidationMessage {
    private String cacheName;      // 缓存名称
    private String keyPattern;     // Key 模式 (可选)
    private boolean clearAll;      // 是否全量清除
}

// 2. 发布缓存失效消息
@Service
@RequiredArgsConstructor
public class CacheInvalidationPublisher {
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CHANNEL = "cache:invalidation";

    public void publishInvalidation(String cacheName, String keyPattern) {
        CacheInvalidationMessage msg = new CacheInvalidationMessage(
            cacheName, keyPattern, false
        );
        redisTemplate.convertAndSend(CHANNEL, msg);
    }
}

// 3. 订阅并处理消息
@Component
@RequiredArgsConstructor
@Slf4j
public class CacheInvalidationListener implements MessageListener {
    private final CacheManager caffeineCacheManager;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        CacheInvalidationMessage msg = /* 反序列化 */;
        Cache cache = caffeineCacheManager.getCache(msg.getCacheName());
        if (cache != null) {
            if (msg.isClearAll()) {
                cache.clear();
            } else {
                cache.evict(msg.getKeyPattern());
            }
            log.info("本地缓存已清除: {}", msg.getCacheName());
        }
    }
}

// 4. 在权限变更时触发
@Service
public class SysRoleService {
    @Autowired
    private CacheInvalidationPublisher publisher;

    public void updateRoleMenus(Long roleId, List<Long> menuIds) {
        // ... 更新数据库

        // 清除所有节点的权限缓存
        publisher.publishInvalidation("permissionCache", "role:" + roleId);
    }
}
```

### 3.3 手动刷新接口设计 (待实现)

```java
@RestController
@RequestMapping("/admin/cache")
@SaCheckPermission("system:cache:manage")
public class AdminCacheController {

    @Autowired
    private CaffeineCacheManager caffeineCacheManager;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private CacheInvalidationPublisher publisher;

    @PostMapping("/clear/all")
    @Log(title = "缓存管理", type = "DELETE")
    public R<Void> clearAllCache() {
        // 1. 广播清除所有节点的 Caffeine
        publisher.publishInvalidation("*", null);

        // 2. 清除 Redis 业务缓存
        redisTemplate.delete(redisTemplate.keys("cache:*"));

        return R.ok("所有缓存已清除");
    }

    @PostMapping("/clear/{cacheName}")
    public R<Void> clearCacheByName(@PathVariable String cacheName) {
        publisher.publishInvalidation(cacheName, null);
        return R.ok("缓存 [" + cacheName + "] 已清除");
    }

    @GetMapping("/stats")
    public R<Map<String, Object>> getCacheStats() {
        // 返回各缓存的命中率、大小等统计信息
    }
}
```

---

## 4. Sa-Token 权限体系加固

### 4.1 当前实现分析

```java
// StpInterfaceImpl.java - 权限数据提供者
@Override
public List<String> getPermissionList(Object loginId, String loginType) {
    Long userId = Long.valueOf(loginId.toString());

    // ✅ 超级管理员返回 "*" 全权限
    if (userId == 1L || roleKeys.contains("admin")) {
        return Collections.singletonList("*");
    }

    // ✅ 普通用户从数据库查询权限
    return menuDao.selectPermsByUserId(userId);
}
```

### 4.2 M/C/F 菜单类型权限注解规范

| 菜单类型     | 代码 | 权限标识示例                           | 使用场景                 |
| ------------ | ---- | -------------------------------------- | ------------------------ |
| **目录 (M)** | `M`  | `system`                               | 一级菜单容器，不直接校验 |
| **菜单 (C)** | `C`  | `system:user:list`                     | 页面访问权限             |
| **按钮 (F)** | `F`  | `system:user:add` / `system:user:edit` | 操作级权限               |

```java
// 标准用法示例
@RestController
@RequestMapping("/admin/user")
public class SysUserController {

    @GetMapping("/list")
    @SaCheckPermission("system:user:list")     // C 类型
    public R<Page<SysUser>> list(...) { }

    @PostMapping
    @SaCheckPermission("system:user:add")      // F 类型
    public R<Void> add(...) { }

    @PutMapping
    @SaCheckPermission("system:user:edit")     // F 类型
    public R<Void> edit(...) { }

    @DeleteMapping("/{id}")
    @SaCheckPermission("system:user:delete")   // F 类型
    public R<Void> delete(...) { }
}
```

### 4.3 越权防护建议

> ⚠️ **风险点**: App/H5 端接口被恶意调用访问 Admin 数据。

#### 当前防护措施 (已实现)

```java
// SaTokenConfig.java - 路由拦截
SaRouter.match("/**")
    .notMatch(
        "/api/auth/**",        // 登录接口
        "/h5/home/**",         // H5 公开接口
        "/mp/product/**",      // 小程序公开接口
        // ...
    )
    .check(r -> StpUtil.checkLogin());
```

#### 增强建议

1. **接口前缀隔离**: Admin 接口统一使用 `/admin/**` 前缀
2. **双重校验**: 敏感操作同时校验 `@SaCheckPermission` + 数据归属
3. **审计日志**: 所有 Admin 操作记录 `@Log` 注解

---

## 5. UI/UX 与前端审计

### 5.1 界面框架与改进建议

| 前端       | UI 框架          | 当前状态                            | 改进建议                       |
| ---------- | ---------------- | ----------------------------------- | ------------------------------ |
| **Admin**  | Ant Design 6     | ✅ 使用最新版本，Glassmorphism 风格 | 保持现有设计，增加缓存管理页面 |
| **H5**     | antd-mobile 5    | ✅ 响应式设计，PC/Mobile 双模板     | 增加骨架屏提升感知速度         |
| **小程序** | uni-app 原生组件 | ⚠️ 无 UI 框架                       | 考虑引入 uView UI 统一风格     |

### 5.2 移动端适配与小程序盲审

#### 改进建议

1. **页面结构**: 当前 `pages/` 下有 14 个页面，覆盖核心功能
2. **API 层**: `api/` 目录已定义 5 个模块，建议统一错误处理
3. **状态管理**: 使用 Pinia，建议增加持久化插件
4. **无密钥设计**: ✅ 符合要求，所有敏感操作通过后端校验

---

> 📌 **文档更新记录**
>
> - 2025-12-27: 初始版本，基于代码自动分析生成
