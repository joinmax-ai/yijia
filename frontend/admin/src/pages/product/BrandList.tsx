import { useState, useEffect, useCallback } from 'react';
import { Table, Card, Button, Space, Input, Tag, Modal, Form, message, Image, Select, InputNumber, Row, Col } from 'antd';
import { SearchOutlined, PlusOutlined, ReloadOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { brandApi } from '../../services/api';
import ImageUpload from '../../components/ImageUpload';
import { motion } from 'framer-motion';

interface Brand {
  id: number;
  name: string;
  logo: string;
  firstLetter: string;
  sort: number;
  status: number;
  createTime: string;
}

const BrandList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Brand[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchStatus, setSearchStatus] = useState<number | undefined>(undefined);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingBrand, setEditingBrand] = useState<Brand | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await brandApi.list({
        pageNo: current,
        pageSize,
        keyword: searchKeyword || undefined,
        status: searchStatus,
      });
      if (res.success) {
        const result = res.result || {};
        setData(result.records || []);
        setTotal(result.total || 0);
      }
    } catch (error) {
      console.error('获取品牌列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchKeyword, searchStatus]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchKeyword('');
    setSearchStatus(undefined);
    setCurrent(1);
  };

  const handleAdd = () => {
    setEditingBrand(null);
    form.resetFields();
    form.setFieldsValue({ status: 1, sort: 0 });
    setModalVisible(true);
  };

  const handleEdit = (record: Brand) => {
    setEditingBrand(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个品牌吗？删除后不可恢复。',
      onOk: async () => {
        try {
          const res = await brandApi.delete(id);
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
      if (editingBrand) {
        // 修改时带上 id
        res = await brandApi.update({ ...values, id: editingBrand.id });
      } else {
        res = await brandApi.create(values);
      }

      if (res.success) {
        message.success(editingBrand ? '更新成功' : '添加成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch {
      // Form validation error
    } finally {
      setModalLoading(false);
    }
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 80,
    },
    {
      title: 'Logo',
      dataIndex: 'logo',
      width: 80,
      render: (logo: string) => logo ? (
        <Image src={logo} width={50} height={50} style={{ objectFit: 'contain', borderRadius: 4 }} />
      ) : (
        <div style={{ width: 50, height: 50, background: 'rgba(124, 58, 237, 0.1)', borderRadius: 4, display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#7c3aed' }}>
          无
        </div>
      ),
    },
    {
      title: '品牌名称',
      dataIndex: 'name',
      width: 150,
    },
    {
      title: '首字母',
      dataIndex: 'firstLetter',
      width: 80,
      render: (letter: string) => letter ? (
        <Tag color="purple">{letter}</Tag>
      ) : '-',
    },
    {
      title: '排序',
      dataIndex: 'sort',
      width: 80,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: number) => (
        <Tag color={status === 1 ? 'green' : 'red'}>
          {status === 1 ? '启用' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      width: 180,
    },
    {
      title: '操作',
      width: 150,
      render: (_: unknown, record: Brand) => (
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
            placeholder="品牌名称"
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            style={{ width: 200 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="状态"
            value={searchStatus}
            onChange={(v) => setSearchStatus(v)}
            style={{ width: 120 }}
            allowClear
          >
            <Select.Option value={1}>启用</Select.Option>
            <Select.Option value={0}>禁用</Select.Option>
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
            搜索
          </Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>
            重置
          </Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
            添加品牌
          </Button>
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
        title={editingBrand ? '编辑品牌' : '添加品牌'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={600}
      >
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="name"
                label="品牌名称"
                rules={[{ required: true, message: '请输入品牌名称' }]}
              >
                <Input placeholder="请输入品牌名称" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="firstLetter" label="首字母">
                <Input placeholder="如: A, B, C" maxLength={1} style={{ textTransform: 'uppercase' }} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="logo" label="Logo">
            <ImageUpload />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="sort" label="排序" initialValue={0}>
                <InputNumber min={0} style={{ width: '100%' }} placeholder="数字越小越靠前" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="status" label="状态" initialValue={1}>
                <Select>
                  <Select.Option value={1}>启用</Select.Option>
                  <Select.Option value={0}>禁用</Select.Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default BrandList;
