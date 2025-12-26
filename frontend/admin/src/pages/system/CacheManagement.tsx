import { useState, useEffect } from 'react';
import { Card, Button, Table, message, Space, Tag, Modal } from 'antd';
import { ReloadOutlined, DeleteOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import request from '../../utils/request';
import { motion } from 'framer-motion';

interface CacheItem {
  key: string;
  name: string;
  description: string;
}

const CacheManagement = () => {
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState<string | null>(null);
  const [cacheList, setCacheList] = useState<CacheItem[]>([]);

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

  useEffect(() => {
    fetchCacheList();
  }, []);

  const handleRefresh = async (type: string, name: string) => {
    if (type === 'all') {
      Modal.confirm({
        title: '确认清除全部缓存?',
        icon: <ExclamationCircleOutlined />,
        content: '这将清除所有缓存数据，可能会导致短暂的性能下降。',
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
      } else {
        message.error(res.desc || '刷新失败');
      }
    } catch (e) {
      message.error('刷新失败');
    }
    setRefreshing(null);
  };

  const columns: ColumnsType<CacheItem> = [
    {
      title: '缓存类型',
      dataIndex: 'name',
      width: 150,
      render: (name, record) => (
        <Space>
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

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      <Card 
        title="缓存管理"
        extra={
          <Button 
            type="primary" 
            icon={<ReloadOutlined />} 
            onClick={fetchCacheList}
            loading={loading}
          >
            刷新列表
          </Button>
        }
      >
        <div style={{ marginBottom: 16, padding: 12, background: 'rgba(24, 144, 255, 0.1)', borderRadius: 8 }}>
          <p style={{ margin: 0, color: '#1890ff' }}>
            💡 提示：刷新缓存后，下次访问相关页面时会重新从数据库加载最新数据。
          </p>
        </div>
        
        <Table
          columns={columns}
          dataSource={cacheList}
          rowKey="key"
          loading={loading}
          pagination={false}
        />
      </Card>
    </motion.div>
  );
};

export default CacheManagement;
