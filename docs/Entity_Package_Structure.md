# 后端完整包结构设计

> **目标**: 按模块 + 数据库类型进行统一隔离，各端独立开发，共用数据库表

---

## 🎯 命名规范

> [!IMPORTANT]
> 各端使用统一的命名前缀规范，便于代码隔离和维护

| 端        | 前缀   | Entity 示例 | DAO 示例       | Service 示例       | Controller 示例       |
| --------- | ------ | ----------- | -------------- | ------------------ | --------------------- |
| **admin** | `Sys`  | `SysMember` | `SysMemberDao` | `SysMemberService` | `SysMemberController` |
| **h5**    | _(无)_ | `Member`    | `MemberDao`    | `MemberService`    | `MemberController`    |
| **app**   | `App`  | `AppMember` | `AppMemberDao` | `AppMemberService` | `AppMemberController` |
| **gov**   | `Gov`  | `GovMember` | `GovMemberDao` | `GovMemberService` | `GovMemberController` |

> [!NOTE]
> 各端可以共用同一张数据库表（如 `member` 表），通过不同的 Entity 类映射，实现业务隔离

---

## 📁 完整目录结构

```
com.yijia.shopping/
│
├── entity/                           # 实体层
│   ├── admin/                        # 后台管理 (Sys 前缀)
│   │   ├── mysql/                    # MySQL 实体
│   │   │   ├── SysUser.java          # 系统用户
│   │   │   ├── SysRole.java          # 系统角色
│   │   │   ├── SysMenu.java          # 系统菜单
│   │   │   ├── SysRoleMenu.java
│   │   │   ├── SysUserRole.java
│   │   │   ├── SysConfig.java        # 系统配置
│   │   │   ├── SysDictType.java      # 字典类型
│   │   │   ├── SysDictData.java      # 字典数据
│   │   │   ├── SysNotice.java        # 系统通知
│   │   │   ├── SysMember.java        # 会员管理 (后台视角)
│   │   │   ├── SysProduct.java       # 商品管理
│   │   │   ├── SysOrder.java         # 订单管理
│   │   │   ├── SysCategory.java      # 分类管理
│   │   │   ├── SysBrand.java         # 品牌管理
│   │   │   ├── SysAdvertisement.java # 广告管理
│   │   │   ├── SysCoupon.java        # 优惠券管理
│   │   │   ├── SysPromotion.java     # 促销管理
│   │   │   └── ...
│   │   └── mongo/                    # MongoDB 文档 (Sys 前缀)
│   │       ├── SysAccessLog.java     # 访问日志
│   │       └── SysOperationLog.java  # 操作日志
│   │
│   ├── h5/                           # H5端 (无前缀，直接表名)
│   │   ├── mysql/                    # MySQL 实体
│   │   │   ├── Member.java           # 会员
│   │   │   ├── MemberAddress.java    # 收货地址
│   │   │   ├── MemberCoupon.java     # 会员优惠券
│   │   │   ├── MemberFavorite.java   # 收藏
│   │   │   ├── MemberPoints.java     # 积分
│   │   │   ├── CartItem.java         # 购物车
│   │   │   ├── Order.java            # 订单
│   │   │   ├── OrderItem.java        # 订单明细
│   │   │   ├── ReturnApply.java      # 退货申请
│   │   │   ├── Product.java          # 商品
│   │   │   ├── Category.java         # 分类
│   │   │   └── ...
│   │   ├── mongo/                    # MongoDB 文档 (无前缀)
│   │   │   ├── ChatMessageDoc.java
│   │   │   ├── ProductReviewDoc.java
│   │   │   ├── NotificationDoc.java
│   │   │   └── ...
│   │   └── dto/
│   │       └── OrderDTO.java
│   │
│   ├── app/                          # App端 (App 前缀)
│   │   ├── mysql/                    # MySQL 实体
│   │   │   ├── AppMember.java        # App会员
│   │   │   ├── AppMemberAddress.java # App收货地址
│   │   │   ├── AppOrder.java         # App订单
│   │   │   ├── AppCartItem.java      # App购物车
│   │   │   └── ...
│   │   └── mongo/                    # MongoDB 文档 (App 前缀)
│   │       ├── AppPushToken.java     # 推送令牌
│   │       ├── AppDeviceInfo.java    # 设备信息
│   │       └── ...
│   │
│   ├── gov/                          # 政府端 (Gov 前缀)
│   │   ├── mysql/                    # MySQL 实体
│   │   │   ├── GovMember.java        # 政府用户
│   │   │   ├── GovOrder.java         # 政府订单
│   │   │   ├── GovAuditRecord.java   # 审核记录
│   │   │   └── ...
│   │   └── mongo/                    # MongoDB 文档 (Gov 前缀)
│   │       ├── GovAuditLog.java      # 审核日志
│   │       └── ...
│   │
│   └── common/                       # 公共实体 (跨端共用)
│       ├── BaseEntity.java           # 基类
│       ├── dto/
│       │   ├── LoginRequest.java
│       │   └── RegisterRequest.java
│       ├── ProductDetailDoc.java
│       └── SequenceId.java
│
├── dao/                              # 数据访问层
│   ├── admin/                        # 后台 DAO (Sys 前缀)
│   │   ├── mysql/
│   │   │   ├── SysUserDao.java
│   │   │   ├── SysRoleDao.java
│   │   │   ├── SysMenuDao.java
│   │   │   ├── SysMemberDao.java
│   │   │   ├── SysOrderDao.java
│   │   │   └── ...
│   │   └── mongo/
│   │       ├── SysAccessLogRepository.java
│   │       └── SysOperationLogRepository.java
│   │
│   ├── h5/                           # H5 DAO (无前缀)
│   │   ├── mysql/
│   │   │   ├── MemberDao.java
│   │   │   ├── OrderDao.java
│   │   │   ├── CartItemDao.java
│   │   │   ├── ProductDao.java
│   │   │   └── ...
│   │   └── mongo/
│   │       ├── ChatMessageRepository.java
│   │       ├── ProductReviewRepository.java
│   │       └── ...
│   │
│   ├── app/                          # App DAO (App 前缀)
│   │   ├── mysql/
│   │   │   ├── AppMemberDao.java
│   │   │   ├── AppOrderDao.java
│   │   │   ├── AppCartItemDao.java
│   │   │   └── ...
│   │   └── mongo/
│   │       ├── AppPushTokenRepository.java
│   │       └── ...
│   │
│   ├── gov/                          # 政府 DAO (Gov 前缀)
│   │   ├── mysql/
│   │   │   ├── GovMemberDao.java
│   │   │   ├── GovOrderDao.java
│   │   │   ├── GovAuditRecordDao.java
│   │   │   └── ...
│   │   └── mongo/
│   │       └── GovAuditLogRepository.java
│   │
│   └── common/                       # 公共 DAO
│       └── mongo/
│           ├── ProductDetailDocRepository.java
│           └── HotKeywordDocRepository.java
│
├── service/                          # 服务层
│   ├── admin/                        # 后台服务 (Sys 前缀)
│   │   ├── SysUserService.java
│   │   ├── SysRoleService.java
│   │   ├── SysMenuService.java
│   │   ├── SysMemberService.java     # 后台会员管理
│   │   ├── SysOrderService.java      # 后台订单管理
│   │   ├── SysProductService.java    # 后台商品管理
│   │   └── ...
│   │
│   ├── h5/                           # H5 服务 (无前缀)
│   │   ├── MemberService.java
│   │   ├── OrderService.java
│   │   ├── CartService.java
│   │   ├── ProductService.java
│   │   └── ...
│   │
│   ├── app/                          # App 服务 (App 前缀)
│   │   ├── AppMemberService.java
│   │   ├── AppOrderService.java
│   │   ├── AppCartService.java
│   │   ├── AppPushService.java       # App推送服务
│   │   └── ...
│   │
│   └── gov/                          # 政府服务 (Gov 前缀)
│       ├── GovMemberService.java
│       ├── GovOrderService.java
│       ├── GovAuditService.java
│       └── ...
│
├── controller/                       # 控制器层
│   ├── admin/                        # 后台接口 (Sys 前缀)
│   │   ├── SysUserController.java
│   │   ├── SysRoleController.java
│   │   ├── SysMenuController.java
│   │   ├── SysMemberController.java  # /api/admin/member/*
│   │   ├── SysOrderController.java   # /api/admin/order/*
│   │   ├── SysProductController.java # /api/admin/product/*
│   │   └── ...
│   │
│   ├── h5/                           # H5 接口 (无前缀)
│   │   ├── MemberController.java     # /api/h5/member/*
│   │   ├── OrderController.java      # /api/h5/order/*
│   │   ├── CartController.java       # /api/h5/cart/*
│   │   ├── ProductController.java    # /api/h5/product/*
│   │   └── ...
│   │
│   ├── app/                          # App 接口 (App 前缀)
│   │   ├── AppMemberController.java  # /api/app/member/*
│   │   ├── AppOrderController.java   # /api/app/order/*
│   │   ├── AppCartController.java    # /api/app/cart/*
│   │   ├── AppPushController.java    # /api/app/push/*
│   │   └── ...
│   │
│   └── gov/                          # 政府接口 (Gov 前缀)
│       ├── GovMemberController.java  # /api/gov/member/*
│       ├── GovOrderController.java   # /api/gov/order/*
│       ├── GovAuditController.java   # /api/gov/audit/*
│       └── ...
│
└── common/                           # 公共模块
    ├── annotation/
    ├── aspect/
    ├── config/
    ├── enums/
    ├── exception/
    ├── handler/
    ├── listener/
    ├── model/
    ├── scheduler/
    ├── security/
    ├── service/                      # 公共服务 (跨端共用)
    ├── util/
    └── websocket/
```

---

## � 数据库表共用示例

> [!TIP]
> 各端 Entity 可以映射到同一张数据库表，实现数据共享

| 数据库表    | Admin Entity | H5 Entity  | App Entity    | Gov Entity   |
| ----------- | ------------ | ---------- | ------------- | ------------ |
| `member`    | `SysMember`  | `Member`   | `AppMember`   | `GovMember`  |
| `order`     | `SysOrder`   | `Order`    | `AppOrder`    | `GovOrder`   |
| `product`   | `SysProduct` | `Product`  | `AppProduct`  | `GovProduct` |
| `cart_item` | _(无)_       | `CartItem` | `AppCartItem` | _(无)_       |

### 映射示例

```java
// H5端 - 直接使用表名
@TableName("member")
public class Member extends BaseEntity {
    private Long id;
    private String nickname;
    // ...
}

// Admin端 - Sys前缀
@TableName("member")
public class SysMember extends BaseEntity {
    private Long id;
    private String nickname;
    private Integer status;  // 后台可能需要更多管理字段
    // ...
}

// App端 - App前缀
@TableName("member")
public class AppMember extends BaseEntity {
    private Long id;
    private String nickname;
    private String deviceId;  // App特有字段
    // ...
}

// Gov端 - Gov前缀
@TableName("member")
public class GovMember extends BaseEntity {
    private Long id;
    private String nickname;
    private String govVerifyStatus;  // 政府端特有字段
    // ...
}
```

---

## 📝 API 路径规范

| 端    | URL 前缀      | 示例                     |
| ----- | ------------- | ------------------------ |
| admin | `/api/admin/` | `/api/admin/member/list` |
| h5    | `/api/h5/`    | `/api/h5/member/info`    |
| app   | `/api/app/`   | `/api/app/member/info`   |
| gov   | `/api/gov/`   | `/api/gov/member/verify` |

---

## ✅ 规范总结

1. **命名前缀**: admin=`Sys`, h5=_(无)_, app=`App`, gov=`Gov`
2. **数据库共用**: 各端可映射同一张表，按需暴露不同字段
3. **包隔离**: 各端代码完全隔离，互不依赖
4. **API 隔离**: 各端使用独立的 URL 前缀
5. **公共模块**: `common` 包下的代码可跨端共用
