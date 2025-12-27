import { useState, useEffect } from 'react';
import { Card, Button, Table, message, Space, Tag, Modal, Row, Col, Statistic, Progress, Input, Popconfirm } from 'antd';
import { ReloadOutlined, DeleteOutlined, ExclamationCircleOutlined, DatabaseOutlined, ThunderboltOutlined, CloudServerOutlined, SearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import request from '../../utils/request';
import { motion } from 'framer-motion';

interface CacheItem {
  key: string;
  name: string;
  description: string;
}

interface CacheStats {
  name: string;
  size: number;
  hitCount: number;
  missCount: number;
  hitRate: string;
  evictionCount: number;
  averageLoadPenalty: string;
}

const CacheManagement = () => {
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState<string | null>(null);
  const [cacheList, setCacheList] = useState<CacheItem[]>([]);
  const [cacheStats, setCacheStats] = useState<CacheStats[]>([]);
  const [redisKeys, setRedisKeys] = useState<string[]>([]);
  const [nodeId, setNodeId] = useState<string>('');
  const [searchPattern, setSearchPattern] = useState('cache:*');

  const fetchCacheList = async () => {
    setLoading(true);
    try {
      const res = await request.get('/admin/cache/list');
      if (res.success) {
        setCacheList(res.result || []);
      }
    } catch (e) {
      console.error(e);
    }
    setLoading(false);
  };

  const fetchCacheStats = async () => {
    try {
      const res = await request.get('/admin/cache/stats');
      if (res.success) {
        setCacheStats(res.result || []);
      }
    } catch (e) {
      console.error(e);
    }
  };

  const fetchRedisKeys = async (pattern: string = 'cache:*') => {
    try {
      const res = await request.get('/admin/cache/redis/keys', { params: { pattern } });
      if (res.success) {
        setRedisKeys(res.result || []);
      }
    } catch (e) {
      console.error(e);
    }
  };

  const fetchNodeId = async () => {
    try {
      const res = await request.get('/admin/cache/node');
      if (res.success) {
        setNodeId(res.result || '');
      }
    } catch (e) {
      console.error(e);
    }
  };

  useEffect(() => {
    fetchCacheList();
    fetchCacheStats();
    fetchRedisKeys();
    fetchNodeId();
  }, []);

  const handleRefresh = async (type: string, name: string) => {
    if (type === 'all') {
      Modal.confirm({
        title: '确认清除全部缓存?',
        icon: <ExclamationCircleOutlined />,
        content: '这将清除所有缓存数据并广播到集群所有节点，可能会导致短暂的性能下降。',
        onOk: async () => {
          await doRefresh(type, name);
        },
      });
    } else {
      await doRefresh(type, name);
    }
  };

  const doRefresh = async (type: string, name: string) => {
    setRefreshing(type);
    try {
      const res = await request.post(`/admin/cache/refresh/${type}`);
      if (res.success) {
        message.success(`${name} 已刷新`);
        fetchCacheStats();
      } else {
        message.error(res.desc || '刷新失败');
      }
    } catch (e) {
      message.error('刷新失败');
    }
    setRefreshing(null);
  };

  const clearAllCache = async () => {
    setRefreshing('clear-all');
    try {
      const res = await request.post('/admin/cache/clear/all');
      if (res.success) {
        message.success('所有缓存已清除（已广播到集群）');
        fetchCacheStats();
        fetchRedisKeys(searchPattern);
      } else {
        message.error(res.desc || '清除失败');
      }
    } catch (e) {
      message.error('清除失败');
    }
    setRefreshing(null);
  };

  const clearRedisCache = async () => {
    setRefreshing('redis');
    try {
      const res = await request.post('/admin/cache/redis/clear', null, { params: { pattern: searchPattern } });
      if (res.success) {
        message.success(res.result);
        fetchRedisKeys(searchPattern);
      } else {
        message.error(res.desc || '清除失败');
      }
    } catch (e) {
      message.error('清除失败');
    }
    setRefreshing(null);
  };

  // 计算总体统计
  const totalHits = cacheStats.reduce((sum, s) => sum + s.hitCount, 0);
  const totalMisses = cacheStats.reduce((sum, s) => sum + s.missCount, 0);
  const totalSize = cacheStats.reduce((sum, s) => sum + s.size, 0);
  const avgHitRate = totalHits + totalMisses > 0 
    ? ((totalHits / (totalHits + totalMisses)) * 100).toFixed(2) 
    : '0.00';

  const columns: ColumnsType<CacheItem> = [
    {
      title: '缓存类型',
      dataIndex: 'name',
      width: 150,
      render: (name, record) => (
        <Space>
          <DatabaseOutlined />
          <span style={{ fontWeight: 600 }}>{name}</span>
          {record.key === 'all' && <Tag color="red">危险</Tag>}
        </Space>
      ),
    },
    {
      title: '缓存标识',
      dataIndex: 'key',
      width: 120,
      render: (key) => <Tag color="blue">{key}</Tag>,
    },
    {
      title: '说明',
      dataIndex: 'description',
      ellipsis: true,
    },
    {
      title: '操作',
      width: 150,
      render: (_, record) => (
        <Button
          type={record.key === 'all' ? 'primary' : 'default'}
          danger={record.key === 'all'}
          icon={record.key === 'all' ? <DeleteOutlined /> : <ReloadOutlined />}
          loading={refreshing === record.key}
          onClick={() => handleRefresh(record.key, record.name)}
        >
          {record.key === 'all' ? '清除全部' : '刷新'}
        </Button>
      ),
    },
  ];

  const statsColumns: ColumnsType<CacheStats> = [
    {
      title: '缓存名称',
      dataIndex: 'name',
      render: (text) => (
        <Space>
          <ThunderboltOutlined style={{ color: '#3b82f6' }} />
          <span style={{ fontWeight: 500 }}>{text}</span>
        </Space>
      ),
    },
    { title: '条目数', dataIndex: 'size', render: (val) => <Tag color="blue">{val}</Tag> },
    {
      title: '命中率',
      dataIndex: 'hitRate',
      render: (val: string) => {
        const rate = parseFloat(val);
        return <Progress percent={rate} size="small" status={rate >= 80 ? 'success' : rate >= 50 ? 'normal' : 'exception'} format={() => val} />;
      },
    },
    { title: '命中', dataIndex: 'hitCount', render: (val) => <span style={{ color: '#10b981' }}>{val?.toLocaleString()}</span> },
    { title: '未命中', dataIndex: 'missCount', render: (val) => <span style={{ color: '#f59e0b' }}>{val?.toLocaleString()}</span> },
    { title: '平均加载耗时', dataIndex: 'averageLoadPenalty' },
  ];

  return (
    <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ duration: 0.3 }}>
      {/* 统计卡片 */}
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="缓存条目总数" value={totalSize} prefix={<DatabaseOutlined />} /></Card>
        </Col>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="总命中次数" value={totalHits} valueStyle={{ color: '#10b981' }} /></Card>
        </Col>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="总体命中率" value={avgHitRate} suffix="%" valueStyle={{ color: parseFloat(avgHitRate) >= 80 ? '#10b981' : '#f59e0b' }} /></Card>
        </Col>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="当前节点" value={nodeId ? nodeId.substring(0, 8) + '...' : '-'} prefix={<CloudServerOutlined />} /></Card>
        </Col>
      </Row>

      {/* Caffeine 缓存统计 */}
      <Card
        title={<Space><ThunderboltOutlined /><span>Caffeine 本地缓存 (L1)</span></Space>}
        extra={<Button icon={<ReloadOutlined />} onClick={fetchCacheStats}>刷新统计</Button>}
        style={{ marginBottom: 24 }}
      >
        <Table columns={statsColumns} dataSource={cacheStats} rowKey="name" pagination={false} size="middle" />
      </Card>

      {/* 业务缓存管理 */}
      <Card 
        title="业务缓存管理"
        extra={
          <Space>
            <Button type="primary" icon={<ReloadOutlined />} onClick={fetchCacheList} loading={loading}>刷新列表</Button>
            <Popconfirm title="确认清除所有缓存？此操作将广播到集群。" onConfirm={clearAllCache} okButtonProps={{ danger: true }}>
              <Button danger icon={<DeleteOutlined />} loading={refreshing === 'clear-all'}>集群清除</Button>
            </Popconfirm>
          </Space>
        }
        style={{ marginBottom: 24 }}
      >
        <div style={{ marginBottom: 16, padding: 12, background: 'rgba(24, 144, 255, 0.1)', borderRadius: 8 }}>
          <p style={{ margin: 0, color: '#1890ff' }}>💡 提示：刷新缓存后，下次访问相关页面时会重新从数据库加载最新数据。</p>
        </div>
        <Table columns={columns} dataSource={cacheList} rowKey="key" loading={loading} pagination={false} />
      </Card>

      {/* Redis 缓存管理 */}
      <Card
        title={<Space><CloudServerOutlined style={{ color: '#ef4444' }} /><span>Redis 分布式缓存 (L2)</span><Tag color="red">集群共享</Tag></Space>}
        extra={
          <Space>
            <Input.Search
              placeholder="Key 模式 (如 cache:*)"
              value={searchPattern}
              onChange={(e) => setSearchPattern(e.target.value)}
              onSearch={(val) => fetchRedisKeys(val)}
              style={{ width: 200 }}
              enterButton={<SearchOutlined />}
            />
            <Popconfirm title={`确认清除匹配 "${searchPattern}" 的 Redis 缓存？`} onConfirm={clearRedisCache} okButtonProps={{ danger: true }}>
              <Button danger icon={<DeleteOutlined />} loading={refreshing === 'redis'}>清除匹配项</Button>
            </Popconfirm>
          </Space>
        }
      >
        <div style={{ maxHeight: 200, overflow: 'auto' }}>
          {redisKeys.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 24, color: '#94a3b8' }}>暂无匹配的 Redis Key</div>
          ) : (
            <Space wrap>{redisKeys.map((key) => <Tag key={key} color="red">{key}</Tag>)}</Space>
          )}
        </div>
        <div style={{ marginTop: 12, color: '#94a3b8' }}>共 {redisKeys.length} 个 Key</div>
      </Card>
    </motion.div>
  );
};

export default CacheManagement;

