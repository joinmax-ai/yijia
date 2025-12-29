import { useState, useEffect, useRef, useCallback } from 'react';
import { Card, Row, Col, Statistic, Table, Tag, Segmented } from 'antd';
import { ShoppingCartOutlined, UserOutlined, DollarOutlined, ShoppingOutlined, RiseOutlined, TeamOutlined } from '@ant-design/icons';
import { Line, Pie, Bar, Area } from '@ant-design/charts';
import { statsApi, orderApi } from '../services/api';
import { useOutletContext } from 'react-router-dom';

interface OverviewData {
  todayOrders: number;
  todaySales: number;
  totalMembers: number;
  totalProducts: number;
  monthOrders?: number;
  monthSales?: number;
  pendingOrders?: number;
  todayNewMembers?: number;
}

interface OrderRecord {
  id: string;
  orderNo: string;
  payAmount: number;
  status: number;
  createTime: string;
}

interface TrendItem {
  date: string;
  orders: number;
  sales: number;
}

interface MemberTrendItem {
  date: string;
  count: number;
}

interface ProductItem {
  sku: string;
  name: string;
  price: number;
  stock: number;
}

const Dashboard = () => {
  // 从父组件获取用户信息加载状态
  const { userInfoLoaded } = useOutletContext<{ userInfoLoaded: boolean }>();
  
  const [overview, setOverview] = useState<OverviewData>({
    todayOrders: 0,
    todaySales: 0,
    totalMembers: 0,
    totalProducts: 0,
  });
  const [recentOrders, setRecentOrders] = useState<OrderRecord[]>([]);
  const [loading, setLoading] = useState(false);
  const [salesTrend, setSalesTrend] = useState<TrendItem[]>([]);
  const [orderStatus, setOrderStatus] = useState<{name: string; value: number}[]>([]);
  const [memberTrend, setMemberTrend] = useState<MemberTrendItem[]>([]);
  const [topProducts, setTopProducts] = useState<ProductItem[]>([]);
  const [trendDays, setTrendDays] = useState<number>(7);
  
  // 用于防止重复请求
  const hasFetched = useRef(false);
  const trendDaysRef = useRef(trendDays);

  const fetchData = useCallback(async (days: number) => {
    setLoading(true);
    try {
      const [overviewRes, orderRes, statusRes, productsRes, salesRes, memberRes] = await Promise.all([
        statsApi.overview(),
        orderApi.list({ page: 1, pageSize: 3 }),
        statsApi.orderStatus(),
        statsApi.products({}),
        statsApi.salesTrend(days),
        statsApi.memberTrend(days)
      ]);

      if (overviewRes.success) {
        setOverview(overviewRes.result);
      }
      if (orderRes.success) {
        setRecentOrders(orderRes.result.records || []);
      }
      if (statusRes.success) {
        const statusData = statusRes.result;
        const statusNames: Record<string, string> = {
          unpaid: '待支付',
          pending: '待发货',
          shipped: '已发货',
          received: '已签收',
          completed: '已完成',
          cancelled: '已取消',
          refunding: '退款中'
        };
        setOrderStatus(Object.entries(statusData).map(([key, value]) => ({
          name: statusNames[key] || key,
          value: value as number
        })));
      }
      if (productsRes.success) {
        setTopProducts((productsRes.result || []).slice(0, 5));
      }
      if (salesRes.success) {
        setSalesTrend(salesRes.result || []);
      }
      if (memberRes.success) {
        setMemberTrend(memberRes.result || []);
      }
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  }, []);

  // 仅在趋势天数变化时获取趋势数据
  const fetchTrendOnly = useCallback(async (days: number) => {
    try {
      const [salesRes, memberRes] = await Promise.all([
        statsApi.salesTrend(days),
        statsApi.memberTrend(days)
      ]);

      if (salesRes.success) {
        setSalesTrend(salesRes.result || []);
      }
      if (memberRes.success) {
        setMemberTrend(memberRes.result || []);
      }
    } catch (e) {
      console.error(e);
    }
  }, []);

  // 初始加载 - 仅在用户信息加载完成后执行
  useEffect(() => {
    // 等待用户信息加载完成
    if (!userInfoLoaded) return;
    if (hasFetched.current) return;
    hasFetched.current = true;
    fetchData(trendDays);
  }, [userInfoLoaded, fetchData, trendDays]);

  // 监听天数变化 - 仅获取趋势数据
  useEffect(() => {
    // 跳过初始渲染
    if (trendDaysRef.current === trendDays) return;
    trendDaysRef.current = trendDays;
    fetchTrendOnly(trendDays);
  }, [trendDays, fetchTrendOnly]);

  const statusMap: Record<number, { text: string; color: string }> = {
    0: { text: '待支付', color: 'orange' },
    1: { text: '已支付', color: 'blue' },
    2: { text: '已发货', color: 'cyan' },
    3: { text: '已签收', color: 'green' },
    4: { text: '已完成', color: 'green' },
    5: { text: '已取消', color: 'default' },
    6: { text: '退款中', color: 'volcano' },
    7: { text: '已退款', color: 'red' },
  };

  const orderColumns = [
    { title: '订单号', dataIndex: 'orderId', width: 160 },
    { title: '金额', dataIndex: 'payAmount', width: 100, render: (v: number) => `¥${v?.toFixed(2)}` },
    { title: '状态', dataIndex: 'status', width: 80,
      render: (s: number) => <Tag color={statusMap[s]?.color || 'default'}>{statusMap[s]?.text || '未知'}</Tag> },
    { title: '时间', dataIndex: 'createTime', width: 160 },
  ];

  // 销售趋势折线图配置
  const salesLineConfig = {
    data: salesTrend.flatMap(item => [
      { date: item.date, value: item.orders, type: '订单量' },
      { date: item.date, value: Number(item.sales), type: '销售额' }
    ]),
    xField: 'date',
    yField: 'value',
    colorField: 'type',
    point: { size: 4, shape: 'circle' },
    style: { lineWidth: 2 },
    axis: { 
      y: { title: { text: '数量/金额' } }, 
      x: { title: { text: '日期' } } 
    },
    legend: { position: 'top-right' as const },
    animate: { enter: { type: 'fadeIn' } },
    height: 260,
  };

  // 订单状态饼图配置
  const pieConfig = {
    data: orderStatus,
    angleField: 'value',
    colorField: 'name',
    radius: 0.8,
    innerRadius: 0.5,
    label: {
      text: 'name',
      style: { fontSize: 12 },
    },
    legend: { position: 'right' as const },
    animate: { enter: { type: 'fadeIn' } },
    height: 260,
  };

  // 会员增长趋势面积图配置
  const memberAreaConfig = {
    data: memberTrend,
    xField: 'date',
    yField: 'count',
    style: {
      fill: 'linear-gradient(-90deg, rgba(124, 58, 237, 0.6) 0%, rgba(124, 58, 237, 0.1) 100%)',
    },
    line: { style: { stroke: '#7c3aed', lineWidth: 2 } },
    point: { size: 4, style: { fill: '#7c3aed' } },
    axis: { 
      y: { title: { text: '新增数量' } }, 
      x: { title: { text: '日期' } } 
    },
    animate: { enter: { type: 'fadeIn' } },
    height: 260,
  };

  // 热销商品条形图配置
  const barConfig = {
    data: topProducts.map(p => ({ name: p.name?.substring(0, 12) || p.sku, stock: p.stock, price: p.price })).reverse(),
    xField: 'stock',
    yField: 'name',
    colorField: 'name',
    label: {
      text: (d: { stock: number }) => `库存: ${d.stock}`,
      position: 'right' as const,
      style: { fill: '#666' }
    },
    axis: { 
      y: { title: { text: '商品名称' } }, 
      x: { title: { text: '销量/库存' } } 
    },
    legend: false as const,
    animate: { enter: { type: 'fadeIn' } },
    height: 260,
  };

  return (
    <div>
      {/* 顶部统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card" hoverable>
            <Statistic 
              title="今日订单" 
              value={overview.todayOrders || 0} 
              prefix={<ShoppingCartOutlined style={{ fontSize: 28, color: '#7c3aed' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card" hoverable>
            <Statistic 
              title="今日销售额" 
              value={overview.todaySales || 0} 
              prefix={<DollarOutlined style={{ fontSize: 28, color: '#10b981' }} />} 
              precision={2} 
              suffix="元" 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card" hoverable>
            <Statistic 
              title="会员总数" 
              value={overview.totalMembers || 0} 
              prefix={<UserOutlined style={{ fontSize: 28, color: '#f59e0b' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="stat-card" hoverable>
            <Statistic 
              title="商品总数" 
              value={overview.totalProducts || 0} 
              prefix={<ShoppingOutlined style={{ fontSize: 28, color: '#06b6d4' }} />} 
            />
          </Card>
        </Col>
      </Row>

      {/* 图表区域 - 第一行 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} lg={14}>
          <Card 
            title={<span><RiseOutlined /> 销售趋势</span>}
            extra={
              <Segmented 
                options={[
                  { label: '近7天', value: 7 },
                  { label: '近30天', value: 30 }
                ]} 
                value={trendDays}
                onChange={(v) => setTrendDays(v as number)}
                size="small"
              />
            }
            hoverable
          >
            {salesTrend.length > 0 ? (
              <Line {...salesLineConfig} />
            ) : (
              <div style={{ height: 260, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                暂无数据
              </div>
            )}
          </Card>
        </Col>
        <Col xs={24} lg={10}>
          <Card title={<span><ShoppingCartOutlined /> 订单状态分布</span>} hoverable>
            {orderStatus.length > 0 ? (
              <Pie {...pieConfig} />
            ) : (
              <div style={{ height: 260, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                暂无数据
              </div>
            )}
          </Card>
        </Col>
      </Row>

      {/* 图表区域 - 第二行 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} lg={12}>
          <Card title={<span><TeamOutlined /> 会员增长趋势</span>} hoverable>
            {memberTrend.length > 0 ? (
              <Area {...memberAreaConfig} />
            ) : (
              <div style={{ height: 260, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                暂无数据
              </div>
            )}
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title={<span><ShoppingOutlined /> 热销商品 TOP5</span>} hoverable>
            {topProducts.length > 0 ? (
              <Bar {...barConfig} />
            ) : (
              <div style={{ height: 260, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                暂无数据
              </div>
            )}
          </Card>
        </Col>
      </Row>

      {/* 最近订单 */}
      <Card title="最近订单" hoverable>
        <Table 
          columns={orderColumns} 
          dataSource={recentOrders} 
          rowKey="id" 
          loading={loading} 
          pagination={false} 
          size="small" 
        />
      </Card>
    </div>
  );
};

export default Dashboard;
