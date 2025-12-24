# 政府采购电子卖场电商对接规范 V1.3.3

## 目录

1. [概述](#1-概述)
2. [技术规范](#2-技术规范)
3. [认证机制](#3-认证机制)
4. [政府平台接口 7.1.x](#4-政府平台接口-71x)
5. [电商平台接口 7.2.x](#5-电商平台接口-72x)
6. [错误码](#6-错误码)
7. [注意事项](#7-注意事项)

---

## 1. 概述

### 1.1 文档说明

本规范用于电商平台与政府采购一体化平台电子卖场的系统对接。

### 1.2 角色定义

| 角色         | 说明                           |
| ------------ | ------------------------------ |
| **电子卖场** | 政府采购一体化平台（买方）     |
| **电商**     | 提供商品的电子商务平台（卖方） |

### 1.3 接口分类

| 分类         | 接口编号 | 提供方   | 调用方   |
| ------------ | -------- | -------- | -------- |
| 基础数据接口 | 7.1.x    | 电子卖场 | 电商     |
| 电商接口     | 7.2.x    | 电商     | 电子卖场 |

---

## 2. 技术规范

### 2.1 通信协议

| 项目         | 要求                                |
| ------------ | ----------------------------------- |
| 协议         | HTTPS                               |
| 方法         | POST                                |
| 编码         | UTF-8 (无 BOM)                      |
| 数据格式     | JSON                                |
| Content-Type | `application/x-www-form-urlencoded` |

### 2.2 响应格式

#### 成功响应

```json
{
  "success": true,
  "message": "操作成功",
  "result": {
    /* 业务数据 */
  }
}
```

#### 失败响应

```json
{
  "success": false,
  "code": 5001,
  "desc": "错误描述"
}
```

> ⚠️ **注意**: 所有响应必须严格按照此格式返回，字段名区分大小写。

---

## 3. 认证机制

### 3.1 签名规则

**签名算法**:

```
sign = MD5(param1Value + param2Value + ... + timestamp + secret).toUpperCase()
```

**步骤**:

1. 将参与签名的参数按 **参数名 ASCII 码升序** 排列
2. 拼接所有参数值（空值不参与）
3. 追加 `timestamp`（毫秒级时间戳）
4. 追加 `secret`（分配的密钥）
5. MD5 加密后转 **大写**

**示例**:

```
参数: username=test, password=123456
timestamp: 1703232000000
secret: abc123

签名原文: 123456test1703232000000abc123
sign = MD5("123456test1703232000000abc123").toUpperCase()
     = "A1B2C3D4E5F6..."
```

### 3.2 Token 有效期

| Token 类型     | 有效期  | 说明                    |
| -------------- | ------- | ----------------------- |
| 电子卖场 Token | 12 小时 | 电商调用 7.1.x 接口使用 |
| 电商 Token     | 12 小时 | 卖场调用 7.2.x 接口使用 |

> ⚠️ **注意**: Token 过期前需主动刷新，避免业务中断。

---

## 4. 政府平台接口 (7.1.x)

> 电商平台调用电子卖场提供的接口

### 4.1 获取访问令牌 (7.1.1)

**接口说明**: 电商获取电子卖场的访问令牌

| 项目   | 值                         |
| ------ | -------------------------- |
| URL    | `{baseUrl}/api/auth/token` |
| Method | POST                       |

**请求参数**:

| 参数      | 类型   | 必填 | 说明                   |
| --------- | ------ | :--: | ---------------------- |
| username  | String |  ✓   | 电子卖场分配的用户名   |
| password  | String |  ✓   | 密码（MD5 加密后传输） |
| timestamp | String |  ✓   | 时间戳（毫秒）         |
| sign      | String |  ✓   | 签名                   |

**返回参数**:

| 参数          | 类型    | 说明                       |
| ------------- | ------- | -------------------------- |
| access_token  | String  | 访问令牌                   |
| expires_in    | Integer | 过期时间（秒），默认 43200 |
| refresh_token | String  | 刷新令牌                   |

**返回示例**:

```json
{
  "success": true,
  "message": "获取令牌成功",
  "result": {
    "access_token": "eyJhbGciOiJIUzI1NiJ9...",
    "expires_in": 43200,
    "refresh_token": "refresh_xxx"
  }
}
```

> ⚠️ **注意**:
>
> - password 需先 MD5 加密再传输
> - 建议在过期前 30 分钟使用 refresh_token 刷新

---

### 4.2 刷新令牌 (7.1.2)

**接口说明**: 使用 refresh_token 获取新的 access_token

| 项目   | 值                           |
| ------ | ---------------------------- |
| URL    | `{baseUrl}/api/auth/refresh` |
| Method | POST                         |

**请求参数**:

| 参数          | 类型   | 必填 | 说明     |
| ------------- | ------ | :--: | -------- |
| refresh_token | String |  ✓   | 刷新令牌 |
| timestamp     | String |  ✓   | 时间戳   |
| sign          | String |  ✓   | 签名     |

---

### 4.3 品目信息查询 (7.1.3)

**接口说明**: 获取电子卖场的商品品目（分类）信息

| 项目   | 值                            |
| ------ | ----------------------------- |
| URL    | `{baseUrl}/api/category/list` |
| Method | POST                          |

**请求参数**:

| 参数         | 类型   | 必填 | 说明                       |
| ------------ | ------ | :--: | -------------------------- |
| access_token | String |  ✓   | 访问令牌                   |
| parentCode   | String |  ✗   | 父级品目代码，为空查询顶级 |
| timestamp    | String |  ✓   | 时间戳                     |
| sign         | String |  ✓   | 签名                       |

**返回参数**:

| 参数       | 类型    | 说明       |
| ---------- | ------- | ---------- |
| code       | String  | 品目代码   |
| name       | String  | 品目名称   |
| parentCode | String  | 父级代码   |
| level      | Integer | 层级       |
| hasChild   | Boolean | 是否有子级 |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "categories": [
      {
        "code": "A01",
        "name": "计算机设备及软件",
        "parentCode": "",
        "level": 1,
        "hasChild": true
      },
      {
        "code": "A0101",
        "name": "计算机设备",
        "parentCode": "A01",
        "level": 2,
        "hasChild": true
      }
    ]
  }
}
```

> ⚠️ **注意**:
>
> - 电商需将自有商品分类映射到电子卖场品目
> - 品目代码在商品上架时必填

---

### 4.4 地区信息查询 (7.1.6)

**接口说明**: 获取标准行政区划代码

| 项目   | 值                          |
| ------ | --------------------------- |
| URL    | `{baseUrl}/api/region/list` |
| Method | POST                        |

**请求参数**:

| 参数         | 类型   | 必填 | 说明                   |
| ------------ | ------ | :--: | ---------------------- |
| access_token | String |  ✓   | 访问令牌               |
| parentCode   | String |  ✗   | 父级代码，为空查询省级 |
| timestamp    | String |  ✓   | 时间戳                 |
| sign         | String |  ✓   | 签名                   |

**返回参数**:

| 参数       | 类型    | 说明                   |
| ---------- | ------- | ---------------------- |
| code       | String  | 地区代码               |
| name       | String  | 地区名称               |
| parentCode | String  | 父级代码               |
| level      | Integer | 层级(1 省/2 市/3 区县) |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "regions": [
      { "code": "110000", "name": "北京市", "parentCode": "", "level": 1 },
      {
        "code": "110100",
        "name": "市辖区",
        "parentCode": "110000",
        "level": 2
      },
      { "code": "110101", "name": "东城区", "parentCode": "110100", "level": 3 }
    ]
  }
}
```

---

### 4.5 订单状态推送 (7.1.8)

**接口说明**: 电商主动向电子卖场推送订单状态变更

| 项目   | 值                                 |
| ------ | ---------------------------------- |
| URL    | `{baseUrl}/api/order/statusNotify` |
| Method | POST                               |

**请求参数**:

| 参数         | 类型    | 必填 | 说明                        |
| ------------ | ------- | :--: | --------------------------- |
| access_token | String  |  ✓   | 访问令牌                    |
| orderId      | String  |  ✓   | 电商订单号                  |
| mallOrderId  | String  |  ✓   | 电子卖场订单号              |
| status       | Integer |  ✓   | 订单状态                    |
| statusTime   | String  |  ✓   | 状态变更时间                |
| logistics    | String  |  ✗   | 物流信息 JSON（发货时必填） |
| timestamp    | String  |  ✓   | 时间戳                      |
| sign         | String  |  ✓   | 签名                        |

**订单状态值**:

| 状态值 | 说明          |
| ------ | ------------- |
| 1      | 已下单/待发货 |
| 2      | 已接单        |
| 3      | 已发货        |
| 4      | 已签收        |
| 5      | 已取消        |
| 6      | 退货中        |
| 7      | 已退货        |

**logistics 物流信息结构**:

```json
{
  "company": "顺丰速运",
  "companyCode": "SF",
  "trackingNo": "SF1234567890",
  "shipTime": "2025-12-22 14:00:00"
}
```

> ⚠️ **注意**:
>
> - 状态变更后需在 **30 分钟内** 推送
> - 发货状态(3)必须带物流信息

---

## 5. 电商平台接口 (7.2.x)

> 电商平台需实现的接口，供电子卖场调用

### 5.1 授权访问令牌 (7.2.1)

**接口说明**: 电子卖场获取电商平台的访问令牌

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数      | 类型   | 必填 | 说明                        |
| --------- | ------ | :--: | --------------------------- |
| appKey    | String |  ✓   | 电子卖场分配给自己的 AppKey |
| appSecret | String |  ✓   | 密钥                        |
| timestamp | String |  ✓   | 时间戳                      |
| sign      | String |  ✓   | 签名                        |

**返回参数**:

| 参数         | 类型    | 说明           |
| ------------ | ------- | -------------- |
| access_token | String  | 访问令牌       |
| expires_in   | Integer | 过期时间（秒） |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "access_token": "ec_token_xxx",
    "expires_in": 43200
  }
}
```

---

### 5.2 商品变更消息 (7.2.2)

**接口说明**: 电子卖场轮询获取商品变更消息

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型    | 必填 | 说明                         |
| ------------ | ------- | :--: | ---------------------------- |
| access_token | String  |  ✓   | 访问令牌                     |
| lastId       | Long    |  ✗   | 上次消息 ID，首次传 0        |
| pageSize     | Integer |  ✗   | 每页条数，默认 100，最大 500 |
| timestamp    | String  |  ✓   | 时间戳                       |
| sign         | String  |  ✓   | 签名                         |

**返回参数**:

| 参数       | 类型    | 说明          |
| ---------- | ------- | ------------- |
| id         | Long    | 消息 ID       |
| sku        | String  | 商品编码      |
| type       | Integer | 变更类型      |
| content    | String  | 变更内容 JSON |
| createTime | String  | 创建时间      |

**变更类型**:

| 类型 | 说明                |
| ---- | ------------------- |
| 1    | 新增商品            |
| 2    | 价格变更            |
| 3    | 库存变更            |
| 4    | 状态变更(上架/下架) |
| 5    | 商品信息变更        |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "messages": [
      {
        "id": 1001,
        "sku": "SKU001",
        "type": 2,
        "content": "{\"oldPrice\":100.00,\"newPrice\":95.00}",
        "createTime": "2025-12-22 10:00:00"
      }
    ],
    "hasMore": false,
    "lastId": 1001
  }
}
```

> ⚠️ **注意**:
>
> - 消息已读后需记录 lastId，下次从该 ID 开始拉取
> - 消息保留时间为 7 天
> - 建议轮询间隔 5-10 分钟

---

### 5.3 商品详情 (7.2.3)

**接口说明**: 获取商品完整详情

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型   | 必填 | 说明     |
| ------------ | ------ | :--: | -------- |
| access_token | String |  ✓   | 访问令牌 |
| sku          | String |  ✓   | 商品编码 |
| timestamp    | String |  ✓   | 时间戳   |
| sign         | String |  ✓   | 签名     |

**返回参数**:

| 参数            | 类型    | 说明                     |
| --------------- | ------- | ------------------------ |
| sku             | String  | 商品编码(唯一)           |
| name            | String  | 商品名称                 |
| brand           | String  | 品牌                     |
| brandId         | String  | 品牌 ID                  |
| model           | String  | 型号                     |
| categoryCode    | String  | 电子卖场品目代码         |
| categoryName    | String  | 品目名称                 |
| price           | Decimal | 销售价(含税)             |
| marketPrice     | Decimal | 市场价                   |
| taxRate         | Decimal | 税率(如 0.13)            |
| stock           | Integer | 库存数量                 |
| unit            | String  | 计量单位                 |
| weight          | Decimal | 重量(kg)                 |
| status          | Integer | 状态(1 上架/0 下架)      |
| mainImage       | String  | 主图 URL                 |
| images          | Array   | 图片 URL 列表(最多 5 张) |
| description     | String  | 商品描述(HTML)           |
| parameters      | Array   | 技术参数列表             |
| deliveryRegions | Array   | 可配送地区代码列表       |

**parameters 技术参数结构**:

```json
[
  { "name": "处理器", "value": "Intel Core i5-1235U" },
  { "name": "内存", "value": "16GB DDR4" },
  { "name": "硬盘", "value": "512GB SSD" }
]
```

**返回示例**:

```json
{
  "success": true,
  "result": {
    "sku": "SKU001",
    "name": "联想ThinkPad E14笔记本电脑",
    "brand": "联想",
    "brandId": "LENOVO",
    "model": "E14-2024",
    "categoryCode": "A010102",
    "categoryName": "便携式计算机",
    "price": 4599.0,
    "marketPrice": 4999.0,
    "taxRate": 0.13,
    "stock": 100,
    "unit": "台",
    "weight": 1.5,
    "status": 1,
    "mainImage": "https://xxx.com/img/main.jpg",
    "images": ["https://xxx.com/img/1.jpg", "https://xxx.com/img/2.jpg"],
    "description": "<p>商品详细描述...</p>",
    "parameters": [
      { "name": "处理器", "value": "Intel Core i5-1235U" },
      { "name": "内存", "value": "16GB" }
    ],
    "deliveryRegions": ["110000", "120000", "130000"]
  }
}
```

> ⚠️ **注意**:
>
> - categoryCode 必须是电子卖场品目代码
> - 图片 URL 必须支持 HTTPS 访问
> - description 支持 HTML 但需过滤脚本

---

### 5.4 商品列表 (7.2.4)

**接口说明**: 分页获取商品列表

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型    | 必填 | 说明              |
| ------------ | ------- | :--: | ----------------- |
| access_token | String  |  ✓   | 访问令牌          |
| categoryCode | String  |  ✗   | 品目代码          |
| status       | Integer |  ✗   | 状态筛选          |
| pageNo       | Integer |  ✗   | 页码，默认 1      |
| pageSize     | Integer |  ✗   | 每页条数，默认 20 |
| timestamp    | String  |  ✓   | 时间戳            |
| sign         | String  |  ✓   | 签名              |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "total": 150,
    "pageNo": 1,
    "pageSize": 20,
    "pages": 8,
    "list": [
      {
        "sku": "SKU001",
        "name": "联想ThinkPad E14",
        "price": 4599.0,
        "stock": 100,
        "status": 1
      }
    ]
  }
}
```

---

### 5.5 实时价格库存 (7.2.8)

**接口说明**: 实时查询商品价格和库存（下单前调用）

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型   | 必填 | 说明                           |
| ------------ | ------ | :--: | ------------------------------ |
| access_token | String |  ✓   | 访问令牌                       |
| skus         | String |  ✓   | SKU 列表，逗号分隔，最多 50 个 |
| regionCode   | String |  ✗   | 配送地区代码                   |
| timestamp    | String |  ✓   | 时间戳                         |
| sign         | String |  ✓   | 签名                           |

**返回参数**:

| 参数        | 类型    | 说明             |
| ----------- | ------- | ---------------- |
| sku         | String  | 商品编码         |
| price       | Decimal | 当前价格         |
| stock       | Integer | 当前库存         |
| available   | Boolean | 是否可购买       |
| deliverable | Boolean | 该地区是否可配送 |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "items": [
      {
        "sku": "SKU001",
        "price": 4599.0,
        "stock": 100,
        "available": true,
        "deliverable": true
      },
      {
        "sku": "SKU002",
        "price": 3299.0,
        "stock": 0,
        "available": false,
        "deliverable": true
      }
    ]
  }
}
```

> ⚠️ **注意**:
>
> - 此接口需保证高可用，响应时间 < 500ms
> - 价格库存需实时准确

---

### 5.6 订单推送 (7.2.10)

**接口说明**: 接收电子卖场推送的订单

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型   | 必填 | 说明                  |
| ------------ | ------ | :--: | --------------------- |
| access_token | String |  ✓   | 访问令牌              |
| orderData    | String |  ✓   | 订单数据(JSON 字符串) |
| timestamp    | String |  ✓   | 时间戳                |
| sign         | String |  ✓   | 签名                  |

**orderData 结构**:

```json
{
  "mallOrderId": "MALL202512220001",
  "orderTime": "2025-12-22 10:30:00",
  "payTime": "2025-12-22 10:35:00",
  "totalAmount": 4599.0,
  "payAmount": 4599.0,
  "freight": 0.0,
  "buyerName": "XX采购单位",
  "buyerCode": "12110000123456789X",
  "consignee": {
    "name": "张三",
    "phone": "13800138000",
    "provinceCode": "110000",
    "provinceName": "北京市",
    "cityCode": "110100",
    "cityName": "市辖区",
    "districtCode": "110108",
    "districtName": "海淀区",
    "address": "中关村大街1号",
    "zipCode": "100080"
  },
  "invoice": {
    "type": 1,
    "title": "XX机关单位",
    "taxNo": "91110000XXXXXXXX",
    "bankName": "中国银行北京分行",
    "bankAccount": "1234567890123456",
    "address": "北京市XX区XX路XX号",
    "phone": "010-12345678",
    "email": "xxx@gov.cn"
  },
  "items": [
    {
      "sku": "SKU001",
      "name": "联想ThinkPad E14笔记本电脑",
      "quantity": 1,
      "price": 4599.0,
      "amount": 4599.0,
      "taxRate": 0.13
    }
  ],
  "remark": "请尽快发货",
  "requiredDeliveryDate": "2025-12-25"
}
```

**发票类型(invoice.type)**:

| 类型值 | 说明               |
| ------ | ------------------ |
| 1      | 增值税专用发票     |
| 2      | 增值税普通发票     |
| 3      | 增值税电子普通发票 |

**返回参数**:

| 参数        | 类型    | 说明           |
| ----------- | ------- | -------------- |
| orderId     | String  | 电商订单号     |
| mallOrderId | String  | 电子卖场订单号 |
| status      | Integer | 订单状态       |
| acceptTime  | String  | 接单时间       |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "orderId": "EC202512220001",
    "mallOrderId": "MALL202512220001",
    "status": 1,
    "acceptTime": "2025-12-22 10:36:00"
  }
}
```

> ⚠️ **注意**:
>
> - 接口需幂等，重复推送返回相同结果
> - 接收订单后需在 **2 小时内** 确认或拒绝
> - buyerCode 为采购单位的统一社会信用代码

---

### 5.7 订单详情 (7.2.11)

**接口说明**: 查询订单详情

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型   | 必填 | 说明               |
| ------------ | ------ | :--: | ------------------ |
| access_token | String |  ✓   | 访问令牌           |
| orderId      | String |  △   | 电商订单号(二选一) |
| mallOrderId  | String |  △   | 卖场订单号(二选一) |
| timestamp    | String |  ✓   | 时间戳             |
| sign         | String |  ✓   | 签名               |

**返回参数**:

| 参数          | 类型    | 说明         |
| ------------- | ------- | ------------ |
| orderId       | String  | 电商订单号   |
| mallOrderId   | String  | 卖场订单号   |
| status        | Integer | 订单状态     |
| totalAmount   | Decimal | 订单金额     |
| consignee     | Object  | 收货信息     |
| items         | Array   | 商品明细     |
| logistics     | Object  | 物流信息     |
| statusHistory | Array   | 状态变更历史 |

---

### 5.8 取消订单 (7.2.13)

**接口说明**: 电子卖场请求取消订单

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型   | 必填 | 说明       |
| ------------ | ------ | :--: | ---------- |
| access_token | String |  ✓   | 访问令牌   |
| orderId      | String |  ✓   | 电商订单号 |
| mallOrderId  | String |  ✓   | 卖场订单号 |
| reason       | String |  ✓   | 取消原因   |
| timestamp    | String |  ✓   | 时间戳     |
| sign         | String |  ✓   | 签名       |

**返回示例**:

```json
{
  "success": true,
  "result": {
    "orderId": "EC202512220001",
    "cancelled": true,
    "cancelTime": "2025-12-22 11:00:00"
  }
}
```

> ⚠️ **注意**:
>
> - 已发货订单不可取消，返回失败
> - 取消成功需同步推送状态

---

### 5.9 退货申请 (7.2.14)

**接口说明**: 电子卖场请求退货

| 项目   | 值       |
| ------ | -------- |
| URL    | 电商提供 |
| Method | POST     |

**请求参数**:

| 参数         | 类型    | 必填 | 说明                          |
| ------------ | ------- | :--: | ----------------------------- |
| access_token | String  |  ✓   | 访问令牌                      |
| orderId      | String  |  ✓   | 电商订单号                    |
| returnType   | Integer |  ✓   | 退货类型(1 退货退款/2 仅退款) |
| reason       | String  |  ✓   | 退货原因                      |
| items        | String  |  ✓   | 退货商品 JSON                 |
| timestamp    | String  |  ✓   | 时间戳                        |
| sign         | String  |  ✓   | 签名                          |

---

## 6. 错误码

### 6.1 通用错误码

| 错误码 | 说明               |
| ------ | ------------------ |
| 0      | 成功               |
| 5000   | 系统异常           |
| 5001   | 参数缺失或格式错误 |
| 5002   | 签名验证失败       |
| 5003   | 令牌无效或已过期   |
| 5004   | 令牌不能为空       |
| 5005   | 请求频率超限       |
| 5006   | IP 地址不在白名单  |

### 6.2 认证错误码

| 错误码 | 说明             |
| ------ | ---------------- |
| 5100   | 认证失败         |
| 5101   | 用户名或密码错误 |
| 5102   | 账号已禁用       |
| 5103   | 刷新令牌无效     |

### 6.3 商品错误码

| 错误码 | 说明             |
| ------ | ---------------- |
| 5200   | 商品不存在       |
| 5201   | 商品已下架       |
| 5202   | 库存不足         |
| 5203   | 该地区不支持配送 |
| 5204   | 品目代码不存在   |
| 5205   | 商品价格异常     |

### 6.4 订单错误码

| 错误码 | 说明                 |
| ------ | -------------------- |
| 5300   | 订单不存在           |
| 5301   | 订单状态不允许该操作 |
| 5302   | 订单创建失败         |
| 5303   | 订单已取消           |
| 5304   | 订单已完成，不可取消 |
| 5305   | 已发货，不可取消     |

---

## 7. 注意事项

### 7.1 接口调用注意事项

1. **签名必须正确**

   - 参数按 ASCII 码升序排序
   - 所有参与签名的值拼接成字符串
   - 空值不参与签名
   - 最终结果转大写

2. **时间戳要求**

   - 使用毫秒级时间戳
   - 时间戳与服务器时间偏差不超过 **5 分钟**

3. **Token 管理**

   - Token 有效期 12 小时
   - 建议 Token 过期前 30 分钟刷新
   - Token 失效时重新获取，不要频繁获取

4. **接口幂等性**

   - 订单推送接口需保证幂等
   - 重复调用返回相同结果

5. **响应时间要求**
   - 价格库存接口: < 500ms
   - 其他接口: < 3s

### 7.2 商品对接注意事项

1. **品目映射**

   - 电商商品分类需映射到电子卖场品目
   - 品目代码必须使用卖场提供的标准代码

2. **商品变更**

   - 价格/库存变更需及时写入消息池
   - 消息保留 7 天后自动清理

3. **图片要求**
   - 图片 URL 必须支持 HTTPS
   - 主图建议 800x800 像素以上
   - 最多 5 张商品图片

### 7.3 订单对接注意事项

1. **订单接收**

   - 2 小时内必须确认或拒绝订单
   - 超时未处理视为拒绝

2. **状态推送**

   - 状态变更后 30 分钟内必须推送
   - 发货时必须携带物流信息

3. **发票要求**
   - 增值税专用发票需完整税务信息
   - 发票抬头使用采购单位全称

### 7.4 安全要求

1. **传输安全**

   - 所有接口使用 HTTPS
   - 禁用 TLS 1.0/1.1

2. **IP 白名单**

   - 生产环境需配置 IP 白名单
   - 未在白名单的请求将被拒绝

3. **密钥保护**
   - appSecret 不可泄露
   - 定期更换密钥

---

_文档版本: V1.3.3_
_更新日期: 2025 年 12 月_

---

## 8. 技术实施方案

### 8.1 项目结构

**包名**: `com.yijia.shopping`

```
com.yijia.shopping
├── ShoppingApplication.java          # 启动类
├── common/                            # 通用模块
│   ├── Result.java                    # 统一响应结构
│   ├── ErrorCode.java                 # 错误码枚举
│   ├── SignUtils.java                 # 签名工具类
│   └── ApiClient.java                 # HTTP 客户端
├── entity/                            # 实体类
│   ├── Product.java                   # 商品
│   ├── ProductMessage.java            # 商品变更消息
│   ├── Category.java                  # 品目分类
│   ├── Region.java                    # 地区
│   ├── Order.java                     # 订单
│   └── OrderItem.java                 # 订单明细
├── dao/                               # 数据访问层
│   ├── ProductDao.java
│   ├── ProductMessageDao.java
│   ├── CategoryDao.java
│   ├── RegionDao.java
│   ├── OrderDao.java
│   └── OrderItemDao.java
├── service/                           # 业务服务层
│   ├── TokenService.java              # Token 管理服务
│   ├── ProductService.java            # 商品服务
│   ├── OrderService.java              # 订单服务
│   └── MallApiService.java            # 调用政府平台接口服务
└── controller/                        # 控制器层
    ├── AuthController.java            # 7.2.1 授权接口
    ├── ProductController.java         # 7.2.2/3/4/8 商品接口
    └── OrderController.java           # 7.2.10/11/13/14 订单接口
```

### 8.2 技术栈

| 组件        | 技术选型                |
| ----------- | ----------------------- |
| 框架        | Spring Boot 3.2.0       |
| ORM         | MyBatis-Plus 3.5.5      |
| 数据库      | MySQL                   |
| 缓存        | Redis                   |
| HTTP 客户端 | OkHttp 4.12.0           |
| JSON 处理   | FastJSON2               |
| 工具库      | Hutool 5.8.24           |
| API 文档    | SpringDoc OpenAPI 2.3.0 |

### 8.3 接口实现对照表

#### 电商提供的接口 (7.2.x)

| 接口编号 | 功能         | Controller                          |
| -------- | ------------ | ----------------------------------- |
| 7.2.1    | 授权访问令牌 | `AuthController.getToken()`         |
| 7.2.2    | 商品变更消息 | `ProductController.getMessages()`   |
| 7.2.3    | 商品详情     | `ProductController.getDetail()`     |
| 7.2.4    | 商品列表     | `ProductController.list()`          |
| 7.2.8    | 实时价格库存 | `ProductController.getPriceStock()` |
| 7.2.10   | 订单推送     | `OrderController.receiveOrder()`    |
| 7.2.11   | 订单详情     | `OrderController.getDetail()`       |
| 7.2.13   | 取消订单     | `OrderController.cancel()`          |
| 7.2.14   | 退货申请     | `OrderController.applyReturn()`     |

#### 调用政府平台接口 (7.1.x)

| 接口编号 | 功能         | Service                              |
| -------- | ------------ | ------------------------------------ |
| 7.1.1    | 获取访问令牌 | `MallApiService.getToken()`          |
| 7.1.2    | 刷新令牌     | `MallApiService.refreshToken()`      |
| 7.1.3    | 品目信息查询 | `MallApiService.getCategories()`     |
| 7.1.6    | 地区信息查询 | `MallApiService.getRegions()`        |
| 7.1.8    | 订单状态推送 | `MallApiService.notifyOrderStatus()` |

### 8.4 数据库表设计

```sql
-- 商品表
CREATE TABLE t_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(64) NOT NULL UNIQUE COMMENT '商品编码',
    name VARCHAR(255) NOT NULL COMMENT '商品名称',
    brand VARCHAR(100) COMMENT '品牌',
    brand_id VARCHAR(64) COMMENT '品牌ID',
    model VARCHAR(100) COMMENT '型号',
    category_code VARCHAR(32) COMMENT '品目代码',
    category_name VARCHAR(100) COMMENT '品目名称',
    price DECIMAL(12,2) COMMENT '销售价',
    market_price DECIMAL(12,2) COMMENT '市场价',
    tax_rate DECIMAL(5,4) COMMENT '税率',
    stock INT DEFAULT 0 COMMENT '库存',
    unit VARCHAR(20) COMMENT '计量单位',
    weight DECIMAL(10,3) COMMENT '重量kg',
    status TINYINT DEFAULT 0 COMMENT '状态:1上架0下架',
    main_image VARCHAR(500) COMMENT '主图URL',
    images TEXT COMMENT '图片列表JSON',
    description TEXT COMMENT '商品描述HTML',
    parameters TEXT COMMENT '技术参数JSON',
    delivery_regions TEXT COMMENT '配送地区JSON',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_sku (sku),
    INDEX idx_category (category_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 商品变更消息表
CREATE TABLE t_product_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(64) NOT NULL COMMENT '商品编码',
    type TINYINT NOT NULL COMMENT '变更类型:1新增2价格3库存4状态5信息',
    content TEXT COMMENT '变更内容JSON',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_id (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品变更消息表';

-- 品目分类表
CREATE TABLE t_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE COMMENT '品目代码',
    name VARCHAR(100) NOT NULL COMMENT '品目名称',
    parent_code VARCHAR(32) COMMENT '父级代码',
    level INT DEFAULT 1 COMMENT '层级',
    has_child TINYINT DEFAULT 0 COMMENT '是否有子级',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_code (code),
    INDEX idx_parent (parent_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品目分类表';

-- 地区表
CREATE TABLE t_region (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE COMMENT '地区代码',
    name VARCHAR(100) NOT NULL COMMENT '地区名称',
    parent_code VARCHAR(32) COMMENT '父级代码',
    level INT DEFAULT 1 COMMENT '层级:1省2市3区县',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_code (code),
    INDEX idx_parent (parent_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地区表';

-- 订单表
CREATE TABLE t_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL UNIQUE COMMENT '电商订单号',
    mall_order_id VARCHAR(64) NOT NULL COMMENT '卖场订单号',
    status TINYINT DEFAULT 1 COMMENT '状态:1待发货2已接单3已发货4已签收5已取消6退货中7已退货',
    order_time DATETIME COMMENT '下单时间',
    pay_time DATETIME COMMENT '支付时间',
    total_amount DECIMAL(12,2) COMMENT '订单金额',
    pay_amount DECIMAL(12,2) COMMENT '支付金额',
    freight DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
    buyer_name VARCHAR(200) COMMENT '采购单位名称',
    buyer_code VARCHAR(32) COMMENT '采购单位统一信用代码',
    consignee_name VARCHAR(50) COMMENT '收货人姓名',
    consignee_phone VARCHAR(20) COMMENT '收货人电话',
    consignee_province VARCHAR(32) COMMENT '省代码',
    consignee_city VARCHAR(32) COMMENT '市代码',
    consignee_district VARCHAR(32) COMMENT '区县代码',
    consignee_address VARCHAR(500) COMMENT '详细地址',
    invoice_type TINYINT COMMENT '发票类型',
    invoice_title VARCHAR(200) COMMENT '发票抬头',
    invoice_tax_no VARCHAR(32) COMMENT '税号',
    logistics_company VARCHAR(100) COMMENT '物流公司',
    logistics_no VARCHAR(64) COMMENT '物流单号',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_mall_order_id (mall_order_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE t_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL COMMENT '电商订单号',
    sku VARCHAR(64) NOT NULL COMMENT '商品编码',
    name VARCHAR(255) COMMENT '商品名称',
    quantity INT NOT NULL COMMENT '数量',
    price DECIMAL(12,2) NOT NULL COMMENT '单价',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    tax_rate DECIMAL(5,4) COMMENT '税率',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';
```

### 8.5 配置要求

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yijia_shopping?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379

# 电子卖场配置
mall:
  api:
    base-url: https://mall.example.gov.cn
    username: your_username
    password: your_password
    secret: your_secret

# 电商配置
ecommerce:
  app-key: your_app_key
  app-secret: your_app_secret

# 阿里云OSS配置（图片存储）
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your_access_key_id
    access-key-secret: your_access_key_secret
    bucket-name: your_bucket_name
    base-url: https://your_bucket_name.oss-cn-hangzhou.aliyuncs.com
```
