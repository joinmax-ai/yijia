import { useState, useEffect, useCallback } from 'react';
import { Table, Card, Button, Space, Input, Tag, Modal, Form, Select, message, Image, InputNumber, Row, Col } from 'antd';
import { SearchOutlined, PlusOutlined, ReloadOutlined, EditOutlined, DeleteOutlined, PictureOutlined } from '@ant-design/icons';
import { adApi } from '../../services/api';
import ImageUpload from '../../components/ImageUpload';
import { motion } from 'framer-motion';

interface Advertisement {
  id: number;
  name: string;
  image: string;
  link: string;
  linkType: number;
  linkValue: string;
  position: string;
  sort: number;
  status: number;
  startTime: string;
  endTime: string;
  createTime: string;
}

const AdList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Advertisement[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [searchName, setSearchName] = useState('');
  const [searchPosition, setSearchPosition] = useState<string | undefined>(undefined);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingAd, setEditingAd] = useState<Advertisement | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await adApi.list({
        pageNo: current,
        pageSize,
        keyword: searchName || undefined,
        position: searchPosition,
      });
      if (res.success) {
        const result = res.result || {};
        setData(result.records || []);
        setTotal(result.total || 0);
      }
    } catch (error) {
      console.error('获取广告列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchName, searchPosition]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchName('');
    setSearchPosition(undefined);
    setCurrent(1);
  };

  const handleAdd = () => {
    setEditingAd(null);
    form.resetFields();
    form.setFieldsValue({ position: 'home_banner', sort: 0, status: 1 });
    setModalVisible(true);
  };

  const handleEdit = (record: Advertisement) => {
    setEditingAd(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个广告吗？删除后不可恢复。',
      onOk: async () => {
        try {
          const res = await adApi.delete(id);
          if (res.success) {
            message.success('删除成功');
            fetchData();
          } else {
            message.error(res.desc || '删除失败');
          }
        } catch {
          message.error('删除失败');
        }
      },
    });
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setModalLoading(true);
      
      let res;
      if (editingAd) {
        res = await adApi.update({ ...values, id: editingAd.id });
      } else {
        res = await adApi.create(values);
      }
      
      if (res.success) {
        message.success(editingAd ? '更新成功' : '添加成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
  };

  const positionMap: Record<string, { text: string; color: string }> = {
    'home_banner': { text: '首页轮播', color: 'blue' },
    'home_ad': { text: '首页广告', color: 'purple' },
    'category_banner': { text: '分类轮播', color: 'cyan' },
    'product_detail': { text: '商品详情', color: 'orange' },
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 70,
    },
    {
      title: '广告图片',
      dataIndex: 'image',
      width: 140,
      render: (image: string) => image ? (
        <Image src={image} width={120} height={50} style={{ objectFit: 'cover', borderRadius: 4 }} />
      ) : (
        <div style={{ width: 120, height: 50, background: 'rgba(124, 58, 237, 0.1)', borderRadius: 4, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <PictureOutlined style={{ color: '#7c3aed', fontSize: 20 }} />
        </div>
      ),
    },
    {
      title: '标题',
      dataIndex: 'name',
      width: 180,
      ellipsis: true,
    },
    {
      title: '位置',
      dataIndex: 'position',
      width: 100,
      render: (position: string) => {
        const item = positionMap[position] || { text: position, color: 'default' };
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: '跳转链接',
      dataIndex: 'link',
      ellipsis: true,
      render: (link: string) => link || <span style={{ color: '#64748b' }}>无</span>,
    },
    {
      title: '排序',
      dataIndex: 'sort',
      width: 70,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <Tag color={status === 1 ? 'green' : 'red'}>
          {status === 1 ? '启用' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '操作',
      width: 120,
      render: (_: unknown, record: Advertisement) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input
            placeholder="广告标题"
            value={searchName}
            onChange={(e) => setSearchName(e.target.value)}
            style={{ width: 180 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="广告位置"
            value={searchPosition}
            onChange={(v) => setSearchPosition(v)}
            style={{ width: 130 }}
            allowClear
          >
            <Select.Option value="home_banner">首页轮播</Select.Option>
            <Select.Option value="home_ad">首页广告</Select.Option>
            <Select.Option value="category_banner">分类轮播</Select.Option>
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>添加广告</Button>
        </Space>
      </Card>

      <Card>
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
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
        />
      </Card>

      <Modal
        title={editingAd ? '编辑广告' : '添加广告'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={600}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="广告标题" rules={[{ required: true, message: '请输入广告标题' }]}>
            <Input placeholder="请输入广告标题" />
          </Form.Item>
          <Form.Item name="image" label="广告图片" rules={[{ required: true, message: '请上传广告图片' }]}>
            <ImageUpload />
          </Form.Item>
          <Form.Item name="link" label="跳转链接">
            <Input placeholder="点击广告跳转的链接（可选）" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="position" label="广告位置" rules={[{ required: true }]}>
                <Select>
                  <Select.Option value="home_banner">首页轮播</Select.Option>
                  <Select.Option value="home_ad">首页广告位</Select.Option>
                  <Select.Option value="category_banner">分类页轮播</Select.Option>
                  <Select.Option value="product_detail">商品详情页</Select.Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="sort" label="排序">
                <InputNumber min={0} style={{ width: '100%' }} placeholder="数字越小越靠前" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="status" label="状态">
            <Select>
              <Select.Option value={1}>启用</Select.Option>
              <Select.Option value={0}>禁用</Select.Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default AdList;
