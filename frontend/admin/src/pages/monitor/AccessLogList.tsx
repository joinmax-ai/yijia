import React, { useState, useCallback, useEffect } from 'react';
import { Table, Card, Button, Space, Input, Tag, Modal, message, Select, DatePicker, Descriptions, Popconfirm, Row, Col, Statistic } from 'antd';
import { SearchOutlined, ReloadOutlined, DeleteOutlined, EyeOutlined, ClearOutlined } from '@ant-design/icons';
import { accessLogApi } from '../../services/api';
import { motion } from 'framer-motion';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';

const { RangePicker } = DatePicker;

interface AccessLog {
  id: string;
  seqId: number;
  title: string;
  requestUrl: string;
  requestMethod: string;
  logType: string;
  userId: number;
  username: string;
  requestIp: string;
  operateTime: string;
  deviceName: string;
  osName: string;
  browserName: string;
  requestParams: string;
  responseResult: string;
  status: number;
  errorMsg: string;
  costTime: number;
  className: string;
  methodName: string;
}

const AccessLogList: React.FC = () => {
  const [data, setData] = useState<AccessLog[]>([]);
  const [loading, setLoading] = useState(false);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(20);
  const [selectedRowKeys, setSelectedRowKeys] = useState<string[]>([]);
  
  // 搜索条件
  const [searchTitle, setSearchTitle] = useState('');
  const [searchLogType, setSearchLogType] = useState<string | undefined>(undefined);
  const [searchUsername, setSearchUsername] = useState('');
  const [searchStatus, setSearchStatus] = useState<number | undefined>(undefined);
  const [searchDateRange, setSearchDateRange] = useState<[dayjs.Dayjs, dayjs.Dayjs] | null>(null);
  
  // 详情弹窗
  const [detailVisible, setDetailVisible] = useState(false);
  const [currentLog, setCurrentLog] = useState<AccessLog | null>(null);
  
  // 统计数据
  const [stats, setStats] = useState({ total: 0, success: 0, fail: 0, today: 0 });

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const params: Record<string, unknown> = {
        pageNo: current,
        pageSize,
        title: searchTitle || undefined,
        logType: searchLogType,
        username: searchUsername || undefined,
        status: searchStatus,
      };
      
      if (searchDateRange) {
        params.startDate = searchDateRange[0].format('YYYY-MM-DD');
        params.endDate = searchDateRange[1].format('YYYY-MM-DD');
      }
      
      const res = await accessLogApi.list(params);
      if (res.data?.success) {
        setData(res.data.result.records || []);
        setTotal(res.data.result.total || 0);
      }
    } catch (error) {
      message.error('获取日志列表失败');
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchTitle, searchLogType, searchUsername, searchStatus, searchDateRange]);

  const fetchStats = useCallback(async () => {
    try {
      const res = await accessLogApi.stats();
      if (res.data?.success) {
        setStats(res.data.result);
      }
    } catch {
      // ignore
    }
  }, []);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  useEffect(() => {
    fetchStats();
  }, [fetchStats]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchTitle('');
    setSearchLogType(undefined);
    setSearchUsername('');
    setSearchStatus(undefined);
    setSearchDateRange(null);
    setCurrent(1);
  };

  const handleViewDetail = async (record: AccessLog) => {
    try {
      const res = await accessLogApi.detail(record.id);
      if (res.data?.success) {
        setCurrentLog(res.data.result);
        setDetailVisible(true);
      }
    } catch {
      setCurrentLog(record);
      setDetailVisible(true);
    }
  };

  const handleDelete = async (id: string) => {
    try {
      await accessLogApi.delete(id);
      message.success('删除成功');
      fetchData();
      fetchStats();
    } catch {
      message.error('删除失败');
    }
  };

  const handleBatchDelete = async () => {
    if (selectedRowKeys.length === 0) {
      message.warning('请选择要删除的日志');
      return;
    }
    try {
      await accessLogApi.batchDelete(selectedRowKeys);
      message.success('批量删除成功');
      setSelectedRowKeys([]);
      fetchData();
      fetchStats();
    } catch {
      message.error('批量删除失败');
    }
  };

  const handleClear = async () => {
    try {
      await accessLogApi.clear();
      message.success('日志已清空');
      fetchData();
      fetchStats();
    } catch {
      message.error('清空失败');
    }
  };

  const logTypeOptions = [
    { value: 'CREATE', label: '新增' },
    { value: 'UPDATE', label: '修改' },
    { value: 'DELETE', label: '删除' },
    { value: 'QUERY', label: '查询' },
    { value: 'EXPORT', label: '导出' },
    { value: 'LOGIN', label: '登录' },
    { value: 'LOGOUT', label: '登出' },
    { value: 'OTHER', label: '其他' },
  ];

  const getLogTypeTag = (type: string) => {
    const colorMap: Record<string, string> = {
      CREATE: 'green',
      UPDATE: 'blue',
      DELETE: 'red',
      QUERY: 'default',
      EXPORT: 'purple',
      LOGIN: 'cyan',
      LOGOUT: 'orange',
      OTHER: 'default',
    };
    const nameMap: Record<string, string> = {
      CREATE: '新增',
      UPDATE: '修改',
      DELETE: '删除',
      QUERY: '查询',
      EXPORT: '导出',
      LOGIN: '登录',
      LOGOUT: '登出',
      OTHER: '其他',
    };
    return <Tag color={colorMap[type] || 'default'}>{nameMap[type] || type}</Tag>;
  };

  const columns: ColumnsType<AccessLog> = [
    {
      title: '序号',
      dataIndex: 'seqId',
      width: 80,
    },
    {
      title: '日志标题',
      dataIndex: 'title',
      width: 150,
      ellipsis: true,
    },
    {
      title: '操作类型',
      dataIndex: 'logType',
      width: 90,
      render: (type: string) => getLogTypeTag(type),
    },
    {
      title: '请求地址',
      dataIndex: 'requestUrl',
      width: 200,
      ellipsis: true,
    },
    {
      title: '请求方式',
      dataIndex: 'requestMethod',
      width: 80,
      render: (method: string) => {
        const colorMap: Record<string, string> = {
          GET: 'blue',
          POST: 'green',
          PUT: 'orange',
          DELETE: 'red',
        };
        return <Tag color={colorMap[method] || 'default'}>{method}</Tag>;
      },
    },
    {
      title: '操作人员',
      dataIndex: 'username',
      width: 100,
    },
    {
      title: '请求IP',
      dataIndex: 'requestIp',
      width: 120,
    },
    {
      title: '设备/浏览器',
      width: 150,
      render: (_: unknown, record: AccessLog) => (
        <span>{record.deviceName} / {record.browserName}</span>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <Tag color={status === 1 ? 'success' : 'error'}>
          {status === 1 ? '成功' : '失败'}
        </Tag>
      ),
    },
    {
      title: '耗时',
      dataIndex: 'costTime',
      width: 80,
      render: (time: number) => `${time}ms`,
    },
    {
      title: '操作时间',
      dataIndex: 'operateTime',
      width: 170,
    },
    {
      title: '操作',
      key: 'action',
      width: 120,
      fixed: 'right',
      render: (_: unknown, record: AccessLog) => (
        <Space size="small">
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
          <Popconfirm
            title="确定删除该日志吗？"
            onConfirm={() => handleDelete(record.id)}
          >
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      {/* 统计卡片 */}
      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={6}>
          <Card>
            <Statistic title="总日志数" value={stats.total} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="成功" value={stats.success} valueStyle={{ color: '#52c41a' }} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="失败" value={stats.fail} valueStyle={{ color: '#ff4d4f' }} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="今日" value={stats.today} valueStyle={{ color: '#1677ff' }} />
          </Card>
        </Col>
      </Row>

      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input
            placeholder="日志标题"
            value={searchTitle}
            onChange={(e) => setSearchTitle(e.target.value)}
            style={{ width: 150 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="操作类型"
            value={searchLogType}
            onChange={setSearchLogType}
            allowClear
            style={{ width: 120 }}
            options={logTypeOptions}
          />
          <Input
            placeholder="操作人员"
            value={searchUsername}
            onChange={(e) => setSearchUsername(e.target.value)}
            style={{ width: 120 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="状态"
            value={searchStatus}
            onChange={setSearchStatus}
            allowClear
            style={{ width: 100 }}
            options={[
              { value: 1, label: '成功' },
              { value: 0, label: '失败' },
            ]}
          />
          <RangePicker
            value={searchDateRange}
            onChange={(dates) => setSearchDateRange(dates as [dayjs.Dayjs, dayjs.Dayjs] | null)}
          />
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
            搜索
          </Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>
            重置
          </Button>
        </Space>
      </Card>

      <Card
        title="访问日志"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={() => { fetchData(); fetchStats(); }}>
              刷新
            </Button>
            <Popconfirm
              title="确定批量删除选中的日志吗？"
              onConfirm={handleBatchDelete}
              disabled={selectedRowKeys.length === 0}
            >
              <Button 
                danger 
                icon={<DeleteOutlined />}
                disabled={selectedRowKeys.length === 0}
              >
                批量删除
              </Button>
            </Popconfirm>
            <Popconfirm
              title="确定清空所有日志吗？此操作不可恢复！"
              onConfirm={handleClear}
            >
              <Button danger icon={<ClearOutlined />}>
                清空日志
              </Button>
            </Popconfirm>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          scroll={{ x: 1500 }}
          rowSelection={{
            selectedRowKeys,
            onChange: (keys) => setSelectedRowKeys(keys as string[]),
          }}
          pagination={{
            current,
            pageSize,
            total,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (t) => `共 ${t} 条记录`,
            onChange: (page, size) => {
              setCurrent(page);
              setPageSize(size);
            },
          }}
        />
      </Card>

      {/* 详情弹窗 */}
      <Modal
        title="日志详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={800}
      >
        {currentLog && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="序号">{currentLog.seqId}</Descriptions.Item>
            <Descriptions.Item label="日志标题">{currentLog.title}</Descriptions.Item>
            <Descriptions.Item label="操作类型">{getLogTypeTag(currentLog.logType)}</Descriptions.Item>
            <Descriptions.Item label="请求方式">
              <Tag>{currentLog.requestMethod}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="请求地址" span={2}>{currentLog.requestUrl}</Descriptions.Item>
            <Descriptions.Item label="操作人员">{currentLog.username || '-'}</Descriptions.Item>
            <Descriptions.Item label="请求IP">{currentLog.requestIp}</Descriptions.Item>
            <Descriptions.Item label="设备">{currentLog.deviceName}</Descriptions.Item>
            <Descriptions.Item label="操作系统">{currentLog.osName}</Descriptions.Item>
            <Descriptions.Item label="浏览器">{currentLog.browserName}</Descriptions.Item>
            <Descriptions.Item label="操作状态">
              <Tag color={currentLog.status === 1 ? 'success' : 'error'}>
                {currentLog.status === 1 ? '成功' : '失败'}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="耗时">{currentLog.costTime}ms</Descriptions.Item>
            <Descriptions.Item label="操作时间">{currentLog.operateTime}</Descriptions.Item>
            <Descriptions.Item label="类名" span={2}>
              <code style={{ fontSize: 12 }}>{currentLog.className}</code>
            </Descriptions.Item>
            <Descriptions.Item label="方法名" span={2}>
              <code>{currentLog.methodName}</code>
            </Descriptions.Item>
            {currentLog.requestParams && (
              <Descriptions.Item label="请求参数" span={2}>
                <pre style={{ maxHeight: 200, overflow: 'auto', background: '#1e293b', padding: 10, borderRadius: 4, fontSize: 12 }}>
                  {currentLog.requestParams}
                </pre>
              </Descriptions.Item>
            )}
            {currentLog.responseResult && (
              <Descriptions.Item label="响应结果" span={2}>
                <pre style={{ maxHeight: 200, overflow: 'auto', background: '#1e293b', padding: 10, borderRadius: 4, fontSize: 12 }}>
                  {currentLog.responseResult}
                </pre>
              </Descriptions.Item>
            )}
            {currentLog.errorMsg && (
              <Descriptions.Item label="错误信息" span={2}>
                <span style={{ color: '#ff4d4f' }}>{currentLog.errorMsg}</span>
              </Descriptions.Item>
            )}
          </Descriptions>
        )}
      </Modal>
    </motion.div>
  );
};

export default AccessLogList;
