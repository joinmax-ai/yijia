import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Card, DatePicker, Space, Tag, Row, Col, Statistic, Select, Input, message } from 'antd';
import { DownloadOutlined, ReloadOutlined, SearchOutlined, DollarOutlined, ArrowUpOutlined, ArrowDownOutlined, SwapOutlined } from '@ant-design/icons';
import { financeApi } from '../../services/api';
import { motion } from 'framer-motion';
import dayjs from 'dayjs';

interface FinanceRecord {
  id: number;
  tradeNo: string;
  orderId?: string;
  type: number;
  amount: number;
  balance: number;
  payMethod: number;
  counterAccount?: string;
  remark?: string;
  status: number;
  operator?: string;
  createTime: string;
}

interface FinanceStats {
  totalIncome: number;
  totalExpense: number;
  totalRefund: number;
  balance: number;
}

const typeMap: Record<number, { label: string; color: string; icon: React.ReactNode }> = {
  1: { label: '收入', color: 'green', icon: <ArrowUpOutlined /> },
  2: { label: '支出', color: 'red', icon: <ArrowDownOutlined /> },
  3: { label: '退款', color: 'orange', icon: <SwapOutlined /> },
};

const payMethodMap: Record<number, string> = {
  1: '支付宝',
  2: '微信支付',
  3: '银行卡',
  4: '线下支付',
};

const statusMap: Record<number, { label: string; color: string }> = {
  0: { label: '待确认', color: 'orange' },
  1: { label: '已确认', color: 'green' },
  2: { label: '已取消', color: 'default' },
};

const FinanceList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<FinanceRecord[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(15);
  const [stats, setStats] = useState<FinanceStats>({ totalIncome: 0, totalExpense: 0, totalRefund: 0, balance: 0 });
  
  // 筛选条件
  const [searchTradeNo, setSearchTradeNo] = useState('');
  const [searchType, setSearchType] = useState<number | undefined>(undefined);
  const [dateRange, setDateRange] = useState<[dayjs.Dayjs | null, dayjs.Dayjs | null]>([null, null]);

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const params: Record<string, unknown> = {
        pageNo: current,
        pageSize,
      };
      if (searchTradeNo) params.tradeNo = searchTradeNo;
      if (searchType !== undefined) params.type = searchType;
      if (dateRange[0]) params.startDate = dateRange[0].format('YYYY-MM-DD');
      if (dateRange[1]) params.endDate = dateRange[1].format('YYYY-MM-DD');
      
      const res = await financeApi.list(params);
      if (res.success) {
        const result = res.result || {};
        setData(result.records || res.result || []);
        setTotal(result.total || (res.result?.length || 0));
      }
    } catch {
      console.error('获取财务流水失败');
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchTradeNo, searchType, dateRange]);

  const fetchStats = async () => {
    try {
      const res = await financeApi.stats();
      if (res.success && res.result) {
        setStats(res.result);
      }
    } catch {
      console.error('获取财务统计失败');
    }
  };

  useEffect(() => {
    fetchData();
    fetchStats();
  }, [fetchData]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchTradeNo('');
    setSearchType(undefined);
    setDateRange([null, null]);
    setCurrent(1);
  };

  const handleExport = async () => {
    try {
      message.loading('正在导出...');
      const params: Record<string, unknown> = {};
      if (dateRange[0]) params.startDate = dateRange[0].format('YYYY-MM-DD');
      if (dateRange[1]) params.endDate = dateRange[1].format('YYYY-MM-DD');
      
      const res = await financeApi.export(params);
      const blob = new Blob([res as unknown as BlobPart], { type: 'application/vnd.ms-excel' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `财务流水_${dayjs().format('YYYYMMDD')}.xlsx`;
      link.click();
      window.URL.revokeObjectURL(url);
      message.success('导出成功');
    } catch {
      message.error('导出失败');
    }
  };

  // 计算统计数据 - 基于当前页数据或API返回的汇总
  const currentIncome = data.filter(r => r.type === 1).reduce((s, r) => s + (r.amount || 0), 0);
  const currentExpense = data.filter(r => r.type === 2).reduce((s, r) => s + (r.amount || 0), 0);
  const currentRefund = data.filter(r => r.type === 3).reduce((s, r) => s + (r.amount || 0), 0);

  const columns = [
    {
      title: '流水号',
      dataIndex: 'tradeNo',
      width: 180,
      ellipsis: true,
    },
    {
      title: '类型',
      dataIndex: 'type',
      width: 90,
      render: (type: number) => {
        const item = typeMap[type] || { label: '未知', color: 'default', icon: null };
        return (
          <Tag color={item.color} icon={item.icon}>
            {item.label}
          </Tag>
        );
      },
    },
    {
      title: '金额',
      dataIndex: 'amount',
      width: 120,
      render: (amount: number, record: FinanceRecord) => (
        <span style={{ 
          color: record.type === 1 ? '#10b981' : record.type === 2 ? '#ef4444' : '#f59e0b',
          fontWeight: 500 
        }}>
          {record.type === 1 ? '+' : '-'}¥{(amount || 0).toFixed(2)}
        </span>
      ),
    },
    {
      title: '余额',
      dataIndex: 'balance',
      width: 100,
      render: (v: number) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      title: '支付方式',
      dataIndex: 'payMethod',
      width: 100,
      render: (v: number) => payMethodMap[v] || '-',
    },
    {
      title: '关联订单',
      dataIndex: 'orderId',
      width: 120,
      ellipsis: true,
      render: (v: string) => v || <span style={{ color: '#64748b' }}>-</span>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 90,
      render: (status: number) => {
        const item = statusMap[status] || { label: '未知', color: 'default' };
        return <Tag color={item.color}>{item.label}</Tag>;
      },
    },
    {
      title: '操作人',
      dataIndex: 'operator',
      width: 80,
      render: (v: string) => v || '-',
    },
    {
      title: '时间',
      dataIndex: 'createTime',
      width: 160,
      render: (v: string) => v ? dayjs(v).format('YYYY-MM-DD HH:mm') : '-',
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      {/* 统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={6}>
          <Card hoverable>
            <Statistic
              title="总收入"
              value={stats.totalIncome || currentIncome}
              precision={2}
              prefix={<DollarOutlined style={{ color: '#10b981' }} />}
              suffix="元"
              valueStyle={{ color: '#10b981' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card hoverable>
            <Statistic
              title="总支出"
              value={stats.totalExpense || currentExpense}
              precision={2}
              prefix={<ArrowDownOutlined style={{ color: '#ef4444' }} />}
              suffix="元"
              valueStyle={{ color: '#ef4444' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card hoverable>
            <Statistic
              title="总退款"
              value={stats.totalRefund || currentRefund}
              precision={2}
              prefix={<SwapOutlined style={{ color: '#f59e0b' }} />}
              suffix="元"
              valueStyle={{ color: '#f59e0b' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={6}>
          <Card hoverable>
            <Statistic
              title="账户余额"
              value={stats.balance || 0}
              precision={2}
              prefix={<DollarOutlined style={{ color: '#7c3aed' }} />}
              suffix="元"
              valueStyle={{ color: '#7c3aed' }}
            />
          </Card>
        </Col>
      </Row>

      {/* 搜索和操作栏 */}
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input
            placeholder="流水号"
            value={searchTradeNo}
            onChange={(e) => setSearchTradeNo(e.target.value)}
            style={{ width: 180 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="类型"
            value={searchType}
            onChange={(v) => setSearchType(v)}
            style={{ width: 120 }}
            allowClear
          >
            <Select.Option value={1}>收入</Select.Option>
            <Select.Option value={2}>支出</Select.Option>
            <Select.Option value={3}>退款</Select.Option>
          </Select>
          <DatePicker.RangePicker
            value={dateRange as [dayjs.Dayjs | null, dayjs.Dayjs | null]}
            onChange={(v) => setDateRange(v || [null, null])}
          />
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          <Button type="primary" icon={<DownloadOutlined />} onClick={handleExport}>导出报表</Button>
        </Space>
      </Card>

      {/* 数据表格 */}
      <Card title="财务流水">
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          size="middle"
          pagination={{
            current,
            pageSize,
            total,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (t) => `共 ${t} 条`,
            onChange: (page, size) => {
              setCurrent(page);
              setPageSize(size);
            },
          }}
          scroll={{ x: 1200 }}
        />
      </Card>
    </motion.div>
  );
};

export default FinanceList;
