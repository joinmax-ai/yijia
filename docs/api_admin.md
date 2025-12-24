# Admin 后台管理接口文档

## 基础信息

- **Base URL**: `/api/admin` 或 `/admin`
- **认证方式**: Sa-Token (Header: `satoken`)
- **权限控制**: 基于 `@SaCheckPermission` 注解

## 响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": {}
}
```

---

## 0. 认证接口 (`/api/auth/admin`)

| 方法 | 路径        | 说明                 |
| ---- | ----------- | -------------------- |
| POST | `/login`    | 后台登录             |
| GET  | `/info`     | 获取当前用户信息     |
| POST | `/register` | 后台用户注册         |
| POST | `/logout`   | 后台登出             |
| POST | `/token`    | 获取访问令牌(第三方) |

### 登录请求

**POST** `/api/auth/admin/login`

```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "tokenName": "satoken",
    "tokenValue": "xxx-xxx-xxx"
  }
}
```

---

## 1. 系统管理

### 1.1 用户管理 (`/api/admin/user`)

| 方法   | 路径                 | 说明           | 权限                   |
| ------ | -------------------- | -------------- | ---------------------- |
| GET    | `/list`              | 用户列表(分页) | `system:user:list`     |
| GET    | `/{id}`              | 用户详情       | `system:user:list`     |
| POST   | `/`                  | 新增用户       | `system:user:add`      |
| PUT    | `/`                  | 修改用户       | `system:user:edit`     |
| DELETE | `/{id}`              | 删除用户       | `system:user:delete`   |
| POST   | `/{userId}/roles`    | 分配角色       | `system:user:edit`     |
| GET    | `/{userId}/roles`    | 获取用户角色   | `system:user:list`     |
| PUT    | `/{userId}/password` | 重置密码       | `system:user:resetPwd` |

### 1.2 角色管理 (`/api/admin/role`)

| 方法   | 路径              | 说明           | 权限                 |
| ------ | ----------------- | -------------- | -------------------- |
| GET    | `/list`           | 角色列表(分页) | `system:role:list`   |
| GET    | `/all`            | 获取所有角色   | `system:role:list`   |
| GET    | `/{id}`           | 角色详情       | `system:role:list`   |
| POST   | `/`               | 新增角色       | `system:role:add`    |
| PUT    | `/`               | 修改角色       | `system:role:edit`   |
| DELETE | `/{id}`           | 删除角色       | `system:role:delete` |
| POST   | `/{roleId}/menus` | 分配菜单       | `system:role:edit`   |
| GET    | `/{roleId}/menus` | 获取角色菜单   | `system:role:list`   |

### 1.3 菜单管理 (`/api/admin/menu`)

| 方法   | 路径    | 说明         | 权限                 |
| ------ | ------- | ------------ | -------------------- |
| GET    | `/tree` | 菜单树形结构 | `system:menu:list`   |
| GET    | `/list` | 菜单列表     | `system:menu:list`   |
| GET    | `/{id}` | 菜单详情     | `system:menu:list`   |
| POST   | `/`     | 新增菜单     | `system:menu:add`    |
| PUT    | `/`     | 修改菜单     | `system:menu:edit`   |
| DELETE | `/{id}` | 删除菜单     | `system:menu:delete` |

### 1.4 配置管理 (`/api/admin/config`)

| 方法 | 路径     | 说明     |
| ---- | -------- | -------- |
| GET  | `/list`  | 配置列表 |
| GET  | `/{key}` | 获取配置 |
| PUT  | `/`      | 更新配置 |

### 1.5 字典管理 (`/api/admin/dict`)

| 方法   | 路径      | 说明       |
| ------ | --------- | ---------- |
| GET    | `/list`   | 字典列表   |
| GET    | `/{type}` | 获取字典项 |
| POST   | `/`       | 新增字典   |
| PUT    | `/`       | 修改字典   |
| DELETE | `/{id}`   | 删除字典   |

### 1.6 系统通知 (`/api/admin/notice`)

| 方法   | 路径    | 说明     |
| ------ | ------- | -------- |
| GET    | `/list` | 通知列表 |
| GET    | `/{id}` | 通知详情 |
| POST   | `/`     | 新增通知 |
| PUT    | `/`     | 修改通知 |
| DELETE | `/{id}` | 删除通知 |

### 1.7 访问日志 (`/admin/log/access`)

| 方法   | 路径     | 说明         |
| ------ | -------- | ------------ |
| GET    | `/list`  | 访问日志列表 |
| GET    | `/stats` | 访问统计     |
| DELETE | `/clear` | 清理日志     |

### 1.8 在线用户 (`/admin/online`)

| 方法 | 路径                | 说明         |
| ---- | ------------------- | ------------ |
| GET  | `/list`             | 在线用户列表 |
| POST | `/{userId}/offline` | 强制下线     |

---

## 2. 商品管理

### 2.1 商品管理 (`/admin/product`)

| 方法   | 路径            | 说明           | 权限             |
| ------ | --------------- | -------------- | ---------------- |
| GET    | `/list`         | 商品列表(分页) | `product:list`   |
| GET    | `/{id}`         | 商品详情       | `product:list`   |
| POST   | `/`             | 新增商品       | `product:add`    |
| PUT    | `/`             | 修改商品       | `product:edit`   |
| DELETE | `/{id}`         | 删除商品       | `product:delete` |
| DELETE | `/batch`        | 批量删除商品   | `product:delete` |
| PUT    | `/{id}/status`  | 更新商品状态   | `product:edit`   |
| PUT    | `/batch/status` | 批量更新状态   | `product:edit`   |
| PUT    | `/stock`        | 更新库存       | `product:edit`   |

**请求参数 (商品列表)**:

```
keyword: 关键词
categoryCode: 品目代码
status: 状态 (0下架/1上架)
pageNo: 页码 (默认1)
pageSize: 每页数量 (默认10)
```

### 2.2 品目管理 (`/admin/category`)

| 方法   | 路径      | 说明           | 权限                    |
| ------ | --------- | -------------- | ----------------------- |
| GET    | `/list`   | 品目列表(分页) | `product:category:list` |
| GET    | `/tree`   | 品目树形结构   | -                       |
| GET    | `/{code}` | 品目详情       | -                       |
| POST   | `/`       | 新增品目       | -                       |
| PUT    | `/`       | 修改品目       | -                       |
| DELETE | `/{code}` | 删除品目       | -                       |

### 2.3 品牌管理 (`/admin/brand`)

| 方法   | 路径     | 说明               | 权限                   |
| ------ | -------- | ------------------ | ---------------------- |
| GET    | `/list`  | 品牌列表(分页)     | `product:brand:list`   |
| GET    | `/all`   | 全部品牌(下拉选择) | `product:brand:list`   |
| GET    | `/{id}`  | 品牌详情           | `product:brand:list`   |
| POST   | `/`      | 新增品牌           | `product:brand:add`    |
| PUT    | `/`      | 修改品牌           | `product:brand:edit`   |
| DELETE | `/{id}`  | 删除品牌           | `product:brand:delete` |
| DELETE | `/batch` | 批量删除品牌       | `product:brand:delete` |

---

## 3. 订单管理

### 3.1 订单管理 (`/admin/order`)

| 方法 | 路径                | 说明              | 权限         |
| ---- | ------------------- | ----------------- | ------------ |
| GET  | `/list`             | 订单列表(分页)    | `order:list` |
| GET  | `/{orderId}`        | 订单详情          | `order:list` |
| POST | `/{orderId}/ship`   | 发货              | `order:list` |
| POST | `/{orderId}/accept` | 接单              | `order:list` |
| POST | `/{orderId}/cancel` | 取消订单          | `order:list` |
| PUT  | `/{orderId}/remark` | 更新备注          | `order:list` |
| GET  | `/stats`            | 订单统计          | `order:list` |
| GET  | `/export`           | 导出订单(JSON)    | `order:list` |
| GET  | `/export/csv`       | 导出订单(CSV)     | `order:list` |
| GET  | `/{orderId}/export` | 导出订单明细(CSV) | `order:list` |

**请求参数 (订单列表)**:

```
orderId: 订单号
mallOrderId: 卖场订单号
status: 订单状态
consigneeName: 收货人姓名
consigneePhone: 收货人电话
startDate: 开始日期
endDate: 结束日期
pageNo/pageSize: 分页
```

---

## 4. 会员管理

### 4.1 会员管理 (`/admin/member`)

| 方法   | 路径           | 说明           | 权限            |
| ------ | -------------- | -------------- | --------------- |
| GET    | `/list`        | 会员列表(分页) | `member:list`   |
| GET    | `/{id}`        | 会员详情       | `member:list`   |
| PUT    | `/`            | 修改会员       | `member:edit`   |
| PUT    | `/{id}/status` | 修改会员状态   | `member:edit`   |
| DELETE | `/{id}`        | 删除会员       | `member:delete` |
| GET    | `/stats`       | 会员统计       | `member:list`   |

### 4.2 会员等级 (`/admin/member/level`)

| 方法   | 路径    | 说明     |
| ------ | ------- | -------- |
| GET    | `/list` | 等级列表 |
| POST   | `/`     | 新增等级 |
| PUT    | `/`     | 修改等级 |
| DELETE | `/{id}` | 删除等级 |

---

## 5. 营销管理

### 5.1 优惠券管理 (`/admin/coupon`)

| 方法   | 路径     | 说明             | 权限                    |
| ------ | -------- | ---------------- | ----------------------- |
| GET    | `/list`  | 优惠券列表(分页) | `marketing:coupon:list` |
| GET    | `/{id}`  | 优惠券详情       | `marketing:coupon:list` |
| POST   | `/`      | 新增优惠券       | `marketing:coupon:list` |
| PUT    | `/`      | 修改优惠券       | `marketing:coupon:list` |
| DELETE | `/{id}`  | 删除优惠券       | `marketing:coupon:list` |
| DELETE | `/batch` | 批量删除优惠券   | `marketing:coupon:list` |

### 5.2 促销活动 (`/admin/promotion`)

| 方法   | 路径    | 说明         |
| ------ | ------- | ------------ |
| GET    | `/list` | 促销活动列表 |
| GET    | `/{id}` | 活动详情     |
| POST   | `/`     | 新增活动     |
| PUT    | `/`     | 修改活动     |
| DELETE | `/{id}` | 删除活动     |

### 5.3 秒杀管理 (`/admin/seckill`)

| 方法   | 路径             | 说明         |
| ------ | ---------------- | ------------ |
| GET    | `/activity/list` | 秒杀活动列表 |
| POST   | `/activity`      | 创建秒杀活动 |
| PUT    | `/activity`      | 修改秒杀活动 |
| DELETE | `/activity/{id}` | 删除秒杀活动 |
| GET    | `/product/list`  | 秒杀商品列表 |
| POST   | `/product`       | 添加秒杀商品 |

---

## 6. 内容管理

### 6.1 广告管理 (`/admin/ad`)

| 方法   | 路径    | 说明     |
| ------ | ------- | -------- |
| GET    | `/list` | 广告列表 |
| GET    | `/{id}` | 广告详情 |
| POST   | `/`     | 新增广告 |
| PUT    | `/`     | 修改广告 |
| DELETE | `/{id}` | 删除广告 |

### 6.2 帮助中心 (`/admin/help`)

| 方法   | 路径             | 说明         |
| ------ | ---------------- | ------------ |
| GET    | `/category/list` | 帮助分类列表 |
| GET    | `/article/list`  | 帮助文章列表 |
| POST   | `/article`       | 新增文章     |
| PUT    | `/article`       | 修改文章     |
| DELETE | `/article/{id}`  | 删除文章     |

### 6.3 消息通知 (`/admin/message`)

| 方法   | 路径    | 说明     |
| ------ | ------- | -------- |
| GET    | `/list` | 消息列表 |
| POST   | `/`     | 发送消息 |
| DELETE | `/{id}` | 删除消息 |

---

## 7. 财务管理

### 7.1 财务统计 (`/admin/finance`)

| 方法 | 路径       | 说明         |
| ---- | ---------- | ------------ |
| GET  | `/stats`   | 财务统计     |
| GET  | `/records` | 交易记录列表 |
| GET  | `/export`  | 导出财务报表 |

---

## 8. 统计报表

### 8.1 数据统计 (`/admin/stats`)

| 方法 | 路径                  | 说明         |
| ---- | --------------------- | ------------ |
| GET  | `/dashboard`          | 仪表盘数据   |
| GET  | `/sales/trend`        | 销售趋势     |
| GET  | `/order/distribution` | 订单状态分布 |
| GET  | `/product/top`        | 热销商品 TOP |
| GET  | `/member/trend`       | 会员增长趋势 |

**仪表盘响应示例**:

```json
{
  "todayOrderCount": 150,
  "todayOrderAmount": 28500.0,
  "totalOrderCount": 12345,
  "totalOrderAmount": 1250000.0,
  "totalMemberCount": 5680,
  "todayNewMemberCount": 23,
  "productCount": 1200,
  "onlineProductCount": 980
}
```

---

## 9. 通用接口

### 9.1 通用接口 (`/admin/common`)

| 方法 | 路径      | 说明     |
| ---- | --------- | -------- |
| POST | `/upload` | 文件上传 |

---

## 错误码

| 错误码 | 说明       |
| ------ | ---------- |
| 200    | 成功       |
| 400    | 参数错误   |
| 401    | 未授权     |
| 403    | 权限不足   |
| 404    | 资源不存在 |
| 500    | 服务器错误 |
