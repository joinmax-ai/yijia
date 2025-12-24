# App 接口文档

本文档描述 `controller/app` 包下的接口，主要用于小程序和第三方平台对接。

## 基础信息

- **Base URL**: `/mp` (小程序) 或 `/api` (第三方对接)
- **认证方式**:
  - 小程序接口: Sa-Token
  - 第三方对接: `access_token` + `sign` 签名验证

## 响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": {}
}
```

---

## 1. 小程序接口 (`/mp`)

### 1.1 登录

**POST** `/mp/login`

小程序登录，使用微信 code 换取用户信息和 token。

**请求参数**:

```json
{
  "code": "微信登录code"
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "token": "xxx-xxx-xxx",
    "memberId": 12345,
    "nickname": "微信用户",
    "avatar": "https://...",
    "phone": "138****8888",
    "isNew": false
  }
}
```

---

### 1.2 获取手机号

**POST** `/mp/phone`

获取用户授权的手机号（需登录）。

**请求头**:

```
satoken: xxx-xxx-xxx
```

**请求参数**:

```json
{
  "encryptedData": "加密数据",
  "iv": "初始向量"
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "phone": "13888888888"
  }
}
```

---

### 1.3 获取用户信息

**POST** `/mp/userinfo`

获取用户授权的头像昵称（需登录）。

**请求参数**:

```json
{
  "encryptedData": "加密数据",
  "iv": "初始向量"
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "nickname": "张三",
    "avatar": "https://..."
  }
}
```

---

## 2. 商品接口 (`/api/product`)

> 用于第三方平台对接，需要 `access_token` 认证

### 2.1 商品变更消息

**POST** `/api/product/messages`

获取商品变更消息列表。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| lastId | Long | 否 | 上次获取的最后一条 ID，默认 0 |
| pageSize | Integer | 否 | 每页条数，默认 100，最大 500 |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "messages": [
      {
        "id": 101,
        "productCode": "SKU001",
        "changeType": 2,
        "beforeData": "{\"price\": 100}",
        "afterData": "{\"price\": 90}"
      }
    ],
    "hasMore": true,
    "lastId": 101
  }
}
```

**变更类型 (changeType)**:

- 1: 新增
- 2: 价格变更
- 3: 库存变更
- 4: 状态变更
- 5: 信息变更

---

### 2.2 商品详情

**POST** `/api/product/detail`

获取单个商品详情。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| sku | String | 是 | 商品 SKU 编码 |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "sku": "SKU001",
    "name": "商品名称",
    "price": 99.0,
    "stock": 100,
    "status": 1,
    "mainImage": "https://...",
    "images": ["https://..."],
    "description": "商品描述"
  }
}
```

---

### 2.3 商品列表

**POST** `/api/product/list`

分页查询商品列表。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| categoryCode | String | 否 | 品目编码 |
| status | Integer | 否 | 状态 (0 下架/1 上架) |
| pageNo | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页条数，默认 20 |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 100,
    "pageNo": 1,
    "pageSize": 20,
    "list": [
      {
        "sku": "SKU001",
        "name": "商品名称",
        "price": 99.0,
        "stock": 100,
        "status": 1
      }
    ]
  }
}
```

---

### 2.4 实时价格库存

**POST** `/api/product/price-stock`

批量查询商品实时价格和库存。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| skus | String | 是 | SKU 列表，逗号分隔，最多 50 个 |
| regionCode | String | 否 | 区域编码 |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "items": [
      {
        "sku": "SKU001",
        "price": 99.0,
        "stock": 100,
        "available": true
      }
    ]
  }
}
```

---

## 3. 订单接口 (`/api/order`)

> 用于第三方平台对接，需要 `access_token` 认证

### 3.1 订单推送

**POST** `/api/order/push`

接收第三方平台推送的订单。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| orderData | String | 是 | 订单数据 JSON |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**orderData 结构**:

```json
{
  "mallOrderId": "卖场订单号",
  "orderTime": "2024-01-01 12:00:00",
  "payTime": "2024-01-01 12:01:00",
  "totalAmount": 299.0,
  "payAmount": 289.0,
  "freight": 10.0,
  "buyerName": "采购单位",
  "buyerCode": "采购单位编码",
  "consignee": {
    "name": "收货人",
    "phone": "13888888888",
    "provinceCode": "110000",
    "provinceName": "北京市",
    "cityCode": "110100",
    "cityName": "北京市",
    "districtCode": "110101",
    "districtName": "东城区",
    "address": "详细地址"
  },
  "invoice": {
    "type": 1,
    "title": "发票抬头",
    "taxNo": "税号"
  },
  "items": [
    {
      "sku": "SKU001",
      "name": "商品名称",
      "quantity": 2,
      "price": 99.0,
      "amount": 198.0,
      "taxRate": 0.13
    }
  ]
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "orderId": "EC20240101120000ABCD",
    "mallOrderId": "MALL20240101001",
    "status": 1,
    "acceptTime": "2024-01-01 12:02:00"
  }
}
```

---

### 3.2 订单详情

**POST** `/api/order/detail`

查询订单详情。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| orderId | String | 否 | 电商订单号 (与 mallOrderId 二选一) |
| mallOrderId | String | 否 | 卖场订单号 |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "orderId": "EC20240101120000ABCD",
    "mallOrderId": "MALL20240101001",
    "status": 1,
    "totalAmount": 299.0,
    "items": [
      {
        "sku": "SKU001",
        "name": "商品名称",
        "quantity": 2,
        "price": 99.0
      }
    ]
  }
}
```

---

### 3.3 取消订单

**POST** `/api/order/cancel`

取消订单（仅限已发货前）。

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| access_token | String | 是 | 访问令牌 |
| orderId | String | 是 | 电商订单号 |
| mallOrderId | String | 是 | 卖场订单号 |
| reason | String | 是 | 取消原因 |
| timestamp | String | 是 | 时间戳 |
| sign | String | 是 | 签名 |

**响应示例**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "orderId": "EC20240101120000ABCD",
    "cancelled": true,
    "cancelTime": "2024-01-01 13:00:00"
  }
}
```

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

## 错误码

| 错误码 | 说明               |
| ------ | ------------------ |
| 200    | 成功               |
| 400    | 参数错误           |
| 401    | Token 无效或已过期 |
| 404    | 资源不存在         |
| 4041   | 订单不存在         |
| 4042   | 商品不存在         |
| 4050   | 已发货订单不可取消 |
| 500    | 服务器错误         |

---

## 签名规则

1. 将所有请求参数（除 `sign` 外）按参数名 ASCII 码升序排序
2. 拼接成 `key1=value1&key2=value2...` 格式
3. 在末尾拼接 `&key=密钥`
4. 对拼接后的字符串进行 MD5 加密，转为大写
