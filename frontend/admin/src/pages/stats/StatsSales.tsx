import { useState, useEffect, useCallback } from 'react';
import { Card, DatePicker, Row, Col, Statistic, Segmented, Table, Space } from 'antd';
import { DollarOutlined, ShoppingCartOutlined, RiseOutlined, PercentageOutlined } from '@ant-design/icons';
import { Line, Column } from '@ant-design/charts';
import { statsApi } from '../../services/api';
import { motion } from 'framer-motion';
import dayjs from 'dayjs';

interface SalesTrendItem {
  date: string;
  sales: number;
  orders: number;
  avgOrderValue?: number;
}

interface SalesOverview {
  totalSales: number;
  totalOrders: number;
  todaySales: number;
  todayOrders: number;
  monthSales: number;
  monthOrders: number;
  avgOrderValue: number;
}

interface TopProduct {
  sku: string;
  name: string;
  sales: number;
  quantity: number;
  mainImage?: string;
}

const StatsSales = () => {
  const [loading, setLoading] = useState(false);
  const [overview, setOverview] = useState<SalesOverview>({
    totalSales: 0, totalOrders: 0, todaySales: 0, todayOrders: 0, monthSales: 0, monthOrders: 0, avgOrderValue: 0
  });
  const [trendData, setTrendData] = useState<SalesTrendItem[]>([]);
  const [trendDays, setTrendDays] = useState<number>(7);
  const [topProducts, setTopProducts] = useState<TopProduct[]>([]);
  const [dateRange, setDateRange] = useState<[dayjs.Dayjs, dayjs.Dayjs]>([dayjs().subtract(7, 'day'), dayjs()]);

  const fetchOverview = useCallback(async () => {
    try {
      const res = await statsApi.salesOverview();
      if (res.success && res.result) {
        setOverview(res.result);
      }
    } catch {
      console.error('获取销售概览失败');
    }
  }, []);

  const fetchTrend = useCallback(async () => {
    setLoading(true);
    try {
      const res = await statsApi.salesTrend(trendDays);
      if (res.success) {
        const data = (res.result || []).map((item: SalesTrendItem) => ({
          ...item,
          avgOrderValue: item.orders > 0 ? item.sales / item.orders : 0
        }));
        setTrendData(data);
      }
    } catch {
      console.error('获取销售趋势失败');
    } finally {
      setLoading(false);
    }
  }, [trendDays]);

  const fetchTopProducts = async () => {
    try {
      const res = await statsApi.topProducts({
        startDate: dateRange[0].format('YYYY-MM-DD'),
        endDate: dateRange[1].format('YYYY-MM-DD'),
        limit: 10
      });
      if (res.success) {
        setTopProducts(res.result || []);
      }
    } catch {
      console.error('获取热销商品失败');
    }
  };

  useEffect(() => {
    fetchOverview();
  }, [fetchOverview]);

  useEffect(() => {
    fetchTrend();
  }, [fetchTrend]);

  useEffect(() => {
    fetchTopProducts();
  }, [dateRange]);

  // 销售趋势折线图配置
  const lineConfig = {
    data: trendData,
    xField: 'date',
    yField: 'sales',
    point: { size: 4, style: { fill: '#10b981', stroke: '#fff', lineWidth: 1 } },
    line: { style: { stroke: '#10b981', lineWidth: 2 } },
    area: {
      style: {
        fill: 'linear-gradient(-90deg, rgba(16, 185, 129, 0.4) 0%, rgba(16, 185, 129, 0.05) 100%)',
      }
    },
    axis: {
      y: { title: false, labelFormatter: (v: number) => `¥${v >= 10000 ? (v / 10000).toFixed(1) + '万' : v}` },
      x: { title: false }
    },
    animate: { enter: { type: 'fadeIn' } },
    theme: 'classicDark',
    height: 280,
    tooltip: {
      items: [
        { channel: 'y', name: '销售额', valueFormatter: (v: number) => `¥${v.toFixed(2)}` }
      ]
    }
  };

  // 订单趋势柱状图配置
  const columnConfig = {
    data: trendData,
    xField: 'date',
    yField: 'orders',
    colorField: 'date',
    label: {
      text: (d: SalesTrendItem) => d.orders.toString(),
      position: 'top' as const,
      style: { fill: 'rgba(255,255,255,0.7)', fontSize: 10 }
    },
    axis: {
      y: { title: false },
      x: { title: false }
    },
    animate: { enter: { type: 'fadeIn' } },
    theme: 'classicDark',
    height: 280,
    legend: false as const,
  };

  // 热销商品表格列
  const productColumns = [
    {
      title: '排名',
      width: 60,
      render: (_: unknown, __: unknown, index: number) => (
        <span style={{
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          width: 24,
          height: 24,
          borderRadius: '50%',
          background: index < 3 ? ['#f59e0b', '#94a3b8', '#d97706'][index] : 'transparent',
          color: index < 3 ? '#fff' : '#94a3b8',
          fontWeight: 500,
          fontSize: 12
        }}>
          {index + 1}
        </span>
      ),
    },
    {
      title: '商品',
      dataIndex: 'name',
      ellipsis: true,
      render: (name: string, record: TopProduct) => (
        <Space>
          {record.mainImage && (
            <img src={record.mainImage} alt="" style={{ width: 32, height: 32, objectFit: 'cover', borderRadius: 4 }} />
          )}
          <div>
            <div style={{ fontWeight: 500 }}>{name || record.sku}</div>
            <div style={{ fontSize: 12, color: '#64748b' }}>{record.sku}</div>
          </div>
        </Space>
      ),
    },
    {
      title: '销售额',
      dataIndex: 'sales',
      width: 100,
      render: (v: number) => <span style={{ color: '#10b981' }}>¥{(v || 0).toFixed(2)}</span>,
    },
    {
      title: '销量',
      dataIndex: 'quantity',
      width: 80,
      render: (v: number) => <span style={{ color: '#7c3aed' }}>{v || 0}</span>,
    },
  ];

  // 计算统计数据
  const totalTrendSales = trendData.reduce((sum, item) => sum + (item.sales || 0), 0);
  const totalTrendOrders = trendData.reduce((sum, item) => sum + (item.orders || 0), 0);
  const avgOrderValue = totalTrendOrders > 0 ? totalTrendSales / totalTrendOrders : 0;

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      {/* 统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={6}>
          <Card hoverable loading={loading}>
            <Statistic
              title="总销售额"
              value={overview.totalSales || 0}
              precision={2}
              prefix={<DollarOutlined style={{ color: '#10b981' }} />}
              suffix="元"
              valueStyle={{ color: '#10b981' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card hoverable loading={loading}>
            <Statistic
              title="今日销售"
              value={overview.todaySales || 0}
              precision={2}
              prefix={<RiseOutlined style={{ color: '#7c3aed' }} />}
              suffix="元"
              valueStyle={{ color: '#7c3aed' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card hoverable loading={loading}>
            <Statistic
              title="总订单数"
              value={overview.totalOrders || 0}
              prefix={<ShoppingCartOutlined style={{ color: '#f59e0b' }} />}
              valueStyle={{ color: '#f59e0b' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card hoverable loading={loading}>
            <Statistic
              title="客单价"
              value={overview.avgOrderValue || avgOrderValue}
              precision={2}
              prefix={<PercentageOutlined style={{ color: '#3b82f6' }} />}
              suffix="元"
              valueStyle={{ color: '#3b82f6' }}
            />
          </Card>
        </Col>
      </Row>

      {/* 趋势图表 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} lg={14}>
          <Card
            title="销售趋势"
            extra={
              <Segmented
                options={[
                  { label: '近7天', value: 7 },
                  { label: '近15天', value: 15 },
                  { label: '近30天', value: 30 }
                ]}
                value={trendDays}
                onChange={(v) => setTrendDays(v as number)}
                size="small"
              />
            }
            hoverable
          >
            {trendData.length > 0 ? (
              <Line {...lineConfig} />
            ) : (
              <div style={{ height: 280, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                暂无数据
              </div>
            )}
          </Card>
        </Col>
        <Col xs={24} lg={10}>
          <Card title="订单量趋势" hoverable>
            {trendData.length > 0 ? (
              <Column {...columnConfig} />
            ) : (
              <div style={{ height: 280, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                暂无数据
              </div>
            )}
          </Card>
        </Col>
      </Row>

      {/* 热销商品 */}
      <Card
        title="热销商品 TOP10"
        extra={
          <DatePicker.RangePicker
            value={dateRange}
            onChange={(v) => v && setDateRange(v as [dayjs.Dayjs, dayjs.Dayjs])}
            size="small"
          />
        }
        hoverable
      >
        <Table
          columns={productColumns}
          dataSource={topProducts}
          rowKey="sku"
          pagination={false}
          size="small"
        />
      </Card>
    </motion.div>
  );
};

export default StatsSales;
