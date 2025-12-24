# H5 移动端接口文档

本文档描述 `controller/h5` 包下的接口，主要面向 H5 移动端用户。

## 基础信息

- **Base URL**: `/h5`
- **认证方式**: Sa-Token (Header: `satoken`)
- **需登录接口**: 标注 🔐 的接口需要登录

## 响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": {}
}
```

---

## 0. 认证接口 (`/h5/auth`)

### 0.1 会员登录

**POST** `/h5/auth/login`

```json
{
  "username": "user123",
  "password": "123456"
}
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "tokenName": "satoken",
    "tokenValue": "xxx-xxx-xxx",
    "userInfo": {
      "id": 1,
      "username": "user123",
      "nickname": "用户昵称",
      "avatar": "https://..."
    }
  }
}
```

---

### 0.2 会员注册

**POST** `/h5/auth/register`

```json
{
  "username": "newuser",
  "password": "123456",
  "nickname": "新用户",
  "phone": "13888888888",
  "email": "test@example.com"
}
```

---

### 0.3 会员登出 🔐

**POST** `/h5/auth/logout`

---

### 0.4 获取当前会员信息 🔐

**GET** `/h5/auth/info`

---

## 1. 首页 (`/h5/home`)

### 1.1 首页数据

**GET** `/h5/home/index`

获取首页所需的轮播图、分类、热销商品、新品推荐等数据。

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "banners": [{"id": 1, "title": "双12大促", "image": "...", "link": "..."}],
    "categories": [{"code": "001", "name": "办公用品"}],
    "hotProducts": [{"sku": "SKU001", "name": "...", "price": 99.00}],
    "newProducts": [...],
    "recommendProducts": [...]
  }
}
```

---

### 1.2 搜索建议

**GET** `/h5/home/search/suggest`

| 参数    | 类型   | 必填 | 说明       |
| ------- | ------ | ---- | ---------- |
| keyword | String | 是   | 搜索关键词 |

**响应示例**:

```json
{
  "code": 200,
  "data": ["办公桌椅", "办公文具", "办公电脑"]
}
```

---

## 2. 商品 (`/h5/product`)

### 2.1 商品详情 (MongoDB)

**GET** `/h5/product/detail/{productId}`

获取商品详情（存储在 MongoDB 的富文本详情）。

---

### 2.2 商品评论列表

**GET** `/h5/product/reviews/{productId}`

| 参数     | 类型    | 必填 | 说明              |
| -------- | ------- | ---- | ----------------- |
| pageNo   | Integer | 否   | 页码，默认 1      |
| pageSize | Integer | 否   | 每页条数，默认 10 |

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "records": [...],
    "total": 156,
    "stats": {"total": 156, "goodCount": 150, "goodRate": 96.2}
  }
}
```

---

### 2.3 提交评论 🔐

**POST** `/h5/product/review`

```json
{
  "productId": 123,
  "orderId": "ORDER001",
  "rating": 5,
  "content": "质量很好",
  "images": ["https://..."],
  "anonymous": false
}
```

---

### 2.4 点赞评论

**POST** `/h5/product/review/{reviewId}/like`

---

### 2.5 浏览历史 🔐

**GET** `/h5/product/history/viewed?limit=20`

---

### 2.6 搜索历史 🔐

**GET** `/h5/product/history/search?limit=10`

---

## 3. 购物车 (`/h5/cart`) 🔐

### 3.1 购物车列表

**GET** `/h5/cart/list`

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "items": [...],
    "totalCount": 5,
    "checkedCount": 3,
    "totalAmount": 299.00
  }
}
```

---

### 3.2 添加购物车

**POST** `/h5/cart/add`

```json
{
  "sku": "SKU001",
  "quantity": 2
}
```

---

### 3.3 更新数量

**PUT** `/h5/cart/update`

```json
{
  "id": 123,
  "quantity": 3
}
```

---

### 3.4 删除商品

**DELETE** `/h5/cart/remove`

```json
{
  "ids": [1, 2, 3]
}
```

---

### 3.5 选中/取消选中

**PUT** `/h5/cart/check`

```json
{
  "id": 123,
  "checked": true
}
```

---

### 3.6 全选/取消全选

**PUT** `/h5/cart/checkAll`

```json
{
  "checked": true
}
```

---

## 4. 订单 (`/h5/order`) 🔐

### 4.1 确认订单

**POST** `/h5/order/confirm`

```json
{
  "cartIds": [1, 2, 3]
}
```

**响应**: 返回确认页所需数据（商品、地址、优惠券等）

---

### 4.2 提交订单

**POST** `/h5/order/submit`

> 防重复提交：5 秒内不可重复提交

```json
{
  "cartIds": [1, 2, 3],
  "addressId": 10,
  "couponId": 5,
  "remark": "请尽快发货"
}
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "orderId": "ORDER20240101001",
    "payAmount": 289.0
  }
}
```

---

### 4.3 订单列表

**GET** `/h5/order/list`

| 参数     | 类型    | 必填 | 说明              |
| -------- | ------- | ---- | ----------------- |
| status   | Integer | 否   | 订单状态          |
| pageNo   | Integer | 否   | 页码，默认 1      |
| pageSize | Integer | 否   | 每页条数，默认 10 |

---

### 4.4 订单详情

**GET** `/h5/order/{orderId}`

---

### 4.5 取消订单

**POST** `/h5/order/{orderId}/cancel`

```json
{
  "reason": "不想要了"
}
```

---

### 4.6 确认收货

**POST** `/h5/order/{orderId}/receive`

---

### 4.7 查看物流

**GET** `/h5/order/{orderId}/logistics`

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "company": "顺丰速运",
    "trackingNo": "SF1234567890",
    "status": "已签收",
    "traces": [
      { "time": "2024-01-05 14:30", "desc": "已签收" },
      { "time": "2024-01-05 09:00", "desc": "派送中" }
    ]
  }
}
```

---

## 5. 支付 (`/h5/pay`) 🔐

### 5.1 微信支付

**POST** `/h5/pay/wechat`

```json
{
  "orderId": "ORDER001",
  "openId": "oXXXX..."
}
```

**响应**: 返回微信支付参数

---

### 5.2 支付宝支付

**POST** `/h5/pay/alipay`

```json
{
  "orderId": "ORDER001",
  "payType": "h5"
}
```

**响应**: 返回支付宝支付链接/orderString

---

### 5.3 查询支付状态

**GET** `/h5/pay/status/{orderId}`

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "orderId": "ORDER001",
    "status": 1,
    "paid": true
  }
}
```

---

## 6. 收货地址 (`/h5/address`) 🔐

### 6.1 地址列表

**GET** `/h5/address/list`

---

### 6.2 地址详情

**GET** `/h5/address/{id}`

---

### 6.3 新增地址

**POST** `/h5/address`

```json
{
  "name": "张三",
  "phone": "13888888888",
  "provinceCode": "110000",
  "provinceName": "北京市",
  "cityCode": "110100",
  "cityName": "北京市",
  "districtCode": "110101",
  "districtName": "东城区",
  "address": "XX街道XX号",
  "isDefault": true
}
```

---

### 6.4 修改地址

**PUT** `/h5/address`

---

### 6.5 删除地址

**DELETE** `/h5/address/{id}`

---

### 6.6 设为默认地址

**PUT** `/h5/address/{id}/default`

---

## 7. 会员中心 (`/h5/member`) 🔐

### 7.1 会员信息

**GET** `/h5/member/info`

---

### 7.2 修改信息

**PUT** `/h5/member/info`

```json
{
  "nickname": "新昵称",
  "avatar": "https://...",
  "email": "test@example.com"
}
```

---

### 7.3 修改密码

**PUT** `/h5/member/password`

```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

---

### 7.4 我的积分

**GET** `/h5/member/points`

---

### 7.5 积分记录

**GET** `/h5/member/points/history?pageNo=1&pageSize=10`

---

### 7.6 我的优惠券

**GET** `/h5/member/coupons?status=1&pageNo=1&pageSize=10`

| status | 说明   |
| ------ | ------ |
| 1      | 未使用 |
| 2      | 已使用 |
| 3      | 已过期 |

---

## 8. 优惠券 (`/h5/coupon`)

### 8.1 可领取的优惠券

**GET** `/h5/coupon/available`

---

### 8.2 领取优惠券 🔐

**POST** `/h5/coupon/receive`

```json
{
  "couponId": 123
}
```

---

### 8.3 我的优惠券 🔐

**GET** `/h5/coupon/mine?status=1&pageNo=1&pageSize=10`

---

## 9. 退货退款 (`/h5/return`) 🔐

### 9.1 申请退货

**POST** `/h5/return/apply`

```json
{
  "orderId": "ORDER001",
  "orderItemId": 123,
  "reason": "尺码不合适",
  "description": "详细描述",
  "images": ["https://..."]
}
```

---

### 9.2 退货列表

**GET** `/h5/return/list?status=1&pageNo=1&pageSize=10`

---

### 9.3 退货详情

**GET** `/h5/return/{id}`

---

### 9.4 取消退货

**POST** `/h5/return/{id}/cancel`

---

### 9.5 填写物流

**POST** `/h5/return/{id}/logistics`

```json
{
  "logisticsCompany": "顺丰速运",
  "logisticsNo": "SF1234567890"
}
```

---

## 10. 秒杀 (`/h5/seckill`)

### 10.1 进行中的秒杀活动

**GET** `/h5/seckill/activities`

---

### 10.2 活动秒杀商品

**GET** `/h5/seckill/products/{activityId}`

---

### 10.3 秒杀下单 🔐

**POST** `/h5/seckill/order`

```json
{
  "seckillProductId": 123,
  "quantity": 1
}
```

---

### 10.4 取消秒杀订单 🔐

**POST** `/h5/seckill/cancel/{orderId}`

---

## 11. 微信登录 (`/wechat`)

### 11.1 获取扫码登录 URL

**GET** `/wechat/login/url`

---

### 11.2 扫码登录回调

**GET** `/wechat/callback?code=xxx&state=xxx`

---

### 11.3 检查登录状态

**GET** `/wechat/login/check?state=xxx`

---

## 12. 短信 (`/h5/sms`)

### 12.1 发送验证码

**POST** `/h5/sms/send`

```json
{
  "phone": "13888888888",
  "type": "login"
}
```

| type     | 说明       |
| -------- | ---------- |
| login    | 登录验证码 |
| register | 注册验证码 |
| reset    | 重置密码   |

---

## 订单状态说明

| 状态码 | 说明          |
| ------ | ------------- |
| 0      | 待支付        |
| 1      | 已支付/待发货 |
| 2      | 已发货/待收货 |
| 3      | 已收货/待评价 |
| 4      | 已完成        |
| 5      | 已取消        |
| 6      | 已退款        |
| -1     | 已关闭        |

---

## 退货状态说明

| 状态码 | 说明   |
| ------ | ------ |
| 0      | 待审核 |
| 1      | 已通过 |
| 2      | 已拒绝 |
| 3      | 待寄回 |
| 4      | 待收货 |
| 5      | 已完成 |
| -1     | 已取消 |

---

## 错误码

| 错误码 | 说明               |
| ------ | ------------------ |
| 200    | 成功               |
| 400    | 参数错误           |
| 401    | 未登录             |
| 403    | 权限不足           |
| 404    | 资源不存在         |
| 4041   | 订单不存在         |
| 4042   | 商品不存在         |
| 4043   | 地址不存在         |
| 4050   | 订单已发货不可取消 |
| 4051   | 库存不足           |
| 4052   | 优惠券不可用       |
| 500    | 服务器错误         |
