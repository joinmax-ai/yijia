import request from '../utils/request';

// 商品API
export const productApi = {
  // 商品列表
  list: (params: any) => request.get('/admin/product/list', { params }) as Promise<any>,
  // 商品详情
  get: (id: number) => request.get(`/admin/product/${id}`) as Promise<any>,
  // 新增商品
  create: (data: any) => request.post('/admin/product', data) as Promise<any>,
  // 修改商品
  update: (id: number, data: any) => request.put(`/admin/product/${id}`, data) as Promise<any>,
  // 删除商品
  delete: (id: number) => request.delete(`/admin/product/${id}`) as Promise<any>,
  // 上下架
  updateStatus: (id: number, status: number) => 
    request.put(`/admin/product/${id}/status`, { status }) as Promise<any>,
  // 设置推荐
  recommend: (id: number, recommend: number) =>
    request.put(`/admin/product/${id}/recommend`, { recommend }) as Promise<any>,
  // 获取详情(Mongo)
  getDetail: (id: number) => request.get(`/admin/product/detail/${id}`) as Promise<any>,
  // 更新详情(Mongo)
  updateDetail: (data: any) => request.post('/admin/product/detail/update', data) as Promise<any>,
};

// 分类API
export const categoryApi = {
  // 分类树
  tree: () => request.get('/admin/category/tree') as Promise<any>,
  // 分类列表
  list: (params?: any) => request.get('/admin/category/list', { params }) as Promise<any>,
  // 分类详情 (用code查询)
  get: (code: string) => request.get(`/admin/category/${code}`) as Promise<any>,
  // 新增分类
  create: (data: any) => request.post('/admin/category', data) as Promise<any>,
  // 修改分类 (后端用PUT不带code路径)
  update: (_code: string, data: any) => request.put('/admin/category', data) as Promise<any>,
  // 删除分类 (后端用code删除)
  delete: (code: string) => request.delete(`/admin/category/${code}`) as Promise<any>,
};

// 品牌API
export const brandApi = {
  // 品牌列表
  list: (params?: any) => request.get('/admin/brand/list', { params }) as Promise<any>,
  // 所有品牌（下拉用）
  all: () => request.get('/admin/brand/all') as Promise<any>,
  // 品牌详情
  get: (id: number) => request.get(`/admin/brand/${id}`) as Promise<any>,
  // 新增品牌
  create: (data: any) => request.post('/admin/brand', data) as Promise<any>,
  // 修改品牌 (后端用PUT不带id路径)
  update: (data: any) => request.put('/admin/brand', data) as Promise<any>,
  // 删除品牌
  delete: (id: number) => request.delete(`/admin/brand/${id}`) as Promise<any>,
  // 批量删除
  batchDelete: (ids: number[]) => request.delete('/admin/brand/batch', { data: ids }) as Promise<any>,
};

// 订单API
export const orderApi = {
  list: (params: any) => request.get('/admin/order/list', { params }) as Promise<any>,
  get: (id: string) => request.get(`/admin/order/${id}`) as Promise<any>,
  ship: (id: string, data: any) => request.post(`/admin/order/${id}/ship`, data) as Promise<any>,
  cancel: (id: string) => request.post(`/admin/order/${id}/cancel`) as Promise<any>,
  export: (params: any) => request.get('/admin/order/export', { params, responseType: 'blob' }) as Promise<any>,
  stats: () => request.get('/admin/order/stats') as Promise<any>,
};

// 会员API
export const memberApi = {
  // 会员列表
  list: (params: any) => request.get('/admin/member/list', { params }) as Promise<any>,
  // 会员详情
  get: (id: number) => request.get(`/admin/member/${id}`) as Promise<any>,
  // 修改会员 (后端用PUT无id路径)
  update: (data: any) => request.put('/admin/member', data) as Promise<any>,
  // 修改状态
  updateStatus: (id: number, status: number) => 
    request.put(`/admin/member/${id}/status`, null, { params: { status } }) as Promise<any>,
  // 删除会员
  delete: (id: number) => request.delete(`/admin/member/${id}`) as Promise<any>,
  // 会员统计
  stats: () => request.get('/admin/member/stats') as Promise<any>,
  // 会员订单
  orders: (id: number) => request.get(`/admin/member/${id}/orders`) as Promise<any>,
};

// 会员等级API
export const memberLevelApi = {
  list: () => request.get('/admin/member-level/list') as Promise<any>,
  create: (data: any) => request.post('/admin/member-level', data) as Promise<any>,
  update: (data: any) => request.put('/admin/member-level', data) as Promise<any>,
  delete: (id: number) => request.delete(`/admin/member-level/${id}`) as Promise<any>,
};

// 优惠券API
export const couponApi = {
  list: (params?: any) => request.get('/admin/coupon/list', { params }) as Promise<any>,
  get: (id: number) => request.get(`/admin/coupon/${id}`) as Promise<any>,
  create: (data: any) => request.post('/admin/coupon', data) as Promise<any>,
  update: (data: any) => request.put('/admin/coupon', data) as Promise<any>,
  delete: (id: number) => request.delete(`/admin/coupon/${id}`) as Promise<any>,
  batchDelete: (ids: number[]) => request.delete('/admin/coupon/batch', { data: ids }) as Promise<any>,
};

// 促销活动API
export const promotionApi = {
  list: (params?: any) => request.get('/admin/promotion/list', { params }) as Promise<any>,
  get: (id: number) => request.get(`/admin/promotion/${id}`) as Promise<any>,
  create: (data: any) => request.post('/admin/promotion', data) as Promise<any>,
  update: (data: any) => request.put('/admin/promotion', data) as Promise<any>,
  delete: (id: number) => request.delete(`/admin/promotion/${id}`) as Promise<any>,
  updateStatus: (id: number, status: number) => 
    request.put(`/admin/promotion/${id}/status`, null, { params: { status } }) as Promise<any>,
};

// 秒杀API
export const seckillApi = {
  // 活动管理
  activityList: (params?: any) => request.get('/admin/seckill/activity/list', { params }) as Promise<any>,
  activityDetail: (id: number) => request.get(`/admin/seckill/activity/${id}`) as Promise<any>,
  createActivity: (data: any) => request.post('/admin/seckill/activity', data) as Promise<any>,
  updateActivity: (data: any) => request.put('/admin/seckill/activity', data) as Promise<any>,
  deleteActivity: (id: number) => request.delete(`/admin/seckill/activity/${id}`) as Promise<any>,
  updateActivityStatus: (id: number, status: number) => 
    request.put(`/admin/seckill/activity/${id}/status`, null, { params: { status } }) as Promise<any>,
  warmup: (id: number) => request.post(`/admin/seckill/activity/${id}/warmup`) as Promise<any>,
  // 商品管理
  productList: (activityId: number) => request.get(`/admin/seckill/product/list/${activityId}`) as Promise<any>,
  createProduct: (data: any) => request.post('/admin/seckill/product', data) as Promise<any>,
  updateProduct: (data: any) => request.put('/admin/seckill/product', data) as Promise<any>,
  deleteProduct: (id: number) => request.delete(`/admin/seckill/product/${id}`) as Promise<any>,
  updateProductStatus: (id: number, status: number) => 
    request.put(`/admin/seckill/product/${id}/status`, null, { params: { status } }) as Promise<any>,
};

// 广告API
export const adApi = {
  list: (params?: any) => request.get('/admin/advertisement/list', { params }) as Promise<any>,
  get: (id: number) => request.get(`/admin/advertisement/${id}`) as Promise<any>,
  create: (data: any) => request.post('/admin/advertisement', data) as Promise<any>,
  update: (data: any) => request.put('/admin/advertisement', data) as Promise<any>,
  delete: (id: number) => request.delete(`/admin/advertisement/${id}`) as Promise<any>,
  batchDelete: (ids: number[]) => request.delete('/admin/advertisement/batch', { data: ids }) as Promise<any>,
};

// 统计API
export const statsApi = {
  overview: () => request.get('/admin/stats/dashboard') as Promise<any>,
  sales: (params: any) => request.get('/admin/stats/sales/trend', { params }) as Promise<any>,
  products: (params: any) => request.get('/admin/stats/product/top', { params }) as Promise<any>,
  members: (params: any) => request.get('/admin/stats/member/trend', { params }) as Promise<any>,
  // 销售统计
  salesOverview: () => request.get('/admin/stats/sales/overview') as Promise<any>,
  salesTrend: (days?: number) => request.get('/admin/stats/sales/trend', { params: { days: days || 7 } }) as Promise<any>,
  topProducts: (params?: any) => request.get('/admin/stats/product/top', { params }) as Promise<any>,
  // 订单统计
  orderStatus: () => request.get('/admin/stats/order/status') as Promise<any>,
  // 会员统计
  memberTrend: (days?: number) => request.get('/admin/stats/member/trend', { params: { days: days || 7 } }) as Promise<any>,
};

// 帮助中心API
export const helpApi = {
  categoryList: (params?: any) => request.get('/admin/help/category/list', { params }),
  createCategory: (data: any) => request.post('/admin/help/category', data),
  updateCategory: (data: any) => request.put('/admin/help/category', data),
  deleteCategory: (id: number) => request.delete(`/admin/help/category/${id}`),
  articleList: (params?: any) => request.get('/admin/help/article/list', { params }),
  createArticle: (data: any) => request.post('/admin/help/article', data),
  updateArticle: (data: any) => request.put('/admin/help/article', data),
  deleteArticle: (id: number) => request.delete(`/admin/help/article/${id}`),
};

// 消息API
export const messageApi = {
  list: (params?: any) => request.get('/admin/message/list', { params }),
  send: (data: any) => request.post('/admin/message/send', data),
  broadcast: (data: any) => request.post('/admin/message/broadcast', data),
};

// 财务API
export const financeApi = {
    list: (params?: any) => request.get('/admin/finance/list', { params }),
    stats: () => request.get('/admin/finance/stats'),
    export: (params?: any) => request.get('/admin/finance/export', { params, responseType: 'blob' }),
};

// 访问日志API
export const accessLogApi = {
    list: (params?: any) => request.get('/admin/log/list', { params }),
    detail: (id: string) => request.get(`/admin/log/${id}`),
    delete: (id: string) => request.delete(`/admin/log/${id}`),
    batchDelete: (ids: string[]) => request.delete('/admin/log/batch', { data: ids }),
    clear: () => request.delete('/admin/log/clear'),
    stats: () => request.get('/admin/log/stats'),
};

// 通用API
export const commonApi = {
    upload: (file: File) => {
        const formData = new FormData();
        formData.append('file', file);
        return request.post('/admin/common/upload', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });
    }
};
