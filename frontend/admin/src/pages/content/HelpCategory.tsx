import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Modal, Form, Input, Card, Space, InputNumber, Tag, message, Select } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined } from '@ant-design/icons';
import { helpApi } from '../../services/api';
import { motion } from 'framer-motion';

interface HelpCategoryType {
  id: number;
  name: string;
  icon?: string;
  sort: number;
  status: number;
  createTime: string;
}

const HelpCategory = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<HelpCategoryType[]>([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingCategory, setEditingCategory] = useState<HelpCategoryType | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await helpApi.categoryList();
      if (res.success) {
        setData(res.result || []);
      }
    } catch (error) {
      console.error('获取帮助分类列表失败', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleAdd = () => {
    setEditingCategory(null);
    form.resetFields();
    form.setFieldsValue({ sort: 0, status: 1 });
    setModalVisible(true);
  };

  const handleEdit = (record: HelpCategoryType) => {
    setEditingCategory(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个帮助分类吗？删除后该分类下的文章将无法显示。',
      onOk: async () => {
        try {
          const res = await helpApi.deleteCategory(id);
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
      if (editingCategory) {
        res = await helpApi.updateCategory({ ...values, id: editingCategory.id });
      } else {
        res = await helpApi.createCategory(values);
      }
      
      if (res.success) {
        message.success(editingCategory ? '更新成功' : '创建成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 70,
    },
    {
      title: '分类名称',
      dataIndex: 'name',
      width: 180,
    },
    {
      title: '图标',
      dataIndex: 'icon',
      width: 80,
      render: (icon: string) => icon || <span style={{ color: '#64748b' }}>-</span>,
    },
    {
      title: '排序',
      dataIndex: 'sort',
      width: 80,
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
      title: '创建时间',
      dataIndex: 'createTime',
      width: 170,
    },
    {
      title: '操作',
      width: 150,
      render: (_: unknown, record: HelpCategoryType) => (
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
      <Card
        title="帮助分类"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchData}>刷新</Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增分类</Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={false}
        />
      </Card>

      <Modal
        title={editingCategory ? '编辑分类' : '新增分类'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="分类名称" rules={[{ required: true, message: '请输入分类名称' }]}>
            <Input placeholder="请输入分类名称" />
          </Form.Item>
          <Form.Item name="icon" label="图标">
            <Input placeholder="图标名称或图片URL" />
          </Form.Item>
          <Form.Item name="sort" label="排序">
            <InputNumber min={0} style={{ width: '100%' }} placeholder="数字越小越靠前" />
          </Form.Item>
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

export default HelpCategory;
