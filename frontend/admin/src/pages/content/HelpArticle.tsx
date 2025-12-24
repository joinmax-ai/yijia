import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Modal, Form, Input, Card, Space, Select, Tag, message, InputNumber } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { helpApi } from '../../services/api';
import { motion } from 'framer-motion';

interface HelpCategoryType {
  id: number;
  name: string;
}

interface HelpArticleType {
  id: number;
  categoryId: number;
  title: string;
  content: string;
  sort: number;
  viewCount: number;
  status: number;
  createTime: string;
}

const HelpArticle = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<HelpArticleType[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [categories, setCategories] = useState<HelpCategoryType[]>([]);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchCategoryId, setSearchCategoryId] = useState<number | undefined>(undefined);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingArticle, setEditingArticle] = useState<HelpArticleType | null>(null);
  const [form] = Form.useForm();

  const fetchCategories = async () => {
    const res = await helpApi.categoryList();
    if (res.success) {
      setCategories(res.result || []);
    }
  };

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await helpApi.articleList({
        pageNo: current,
        pageSize,
        keyword: searchKeyword || undefined,
        categoryId: searchCategoryId,
      });
      if (res.success) {
        const result = res.result || {};
        setData(result.records || res.result || []);
        setTotal(result.total || (res.result?.length || 0));
      }
    } catch (error) {
      console.error('获取帮助文章列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchKeyword, searchCategoryId]);

  useEffect(() => {
    fetchCategories();
    fetchData();
  }, [fetchData]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchKeyword('');
    setSearchCategoryId(undefined);
    setCurrent(1);
  };

  const handleAdd = () => {
    setEditingArticle(null);
    form.resetFields();
    form.setFieldsValue({ sort: 0, status: 1 });
    setModalVisible(true);
  };

  const handleEdit = (record: HelpArticleType) => {
    setEditingArticle(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这篇帮助文章吗？',
      onOk: async () => {
        try {
          const res = await helpApi.deleteArticle(id);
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
      if (editingArticle) {
        res = await helpApi.updateArticle({ ...values, id: editingArticle.id });
      } else {
        res = await helpApi.createArticle(values);
      }
      
      if (res.success) {
        message.success(editingArticle ? '更新成功' : '创建成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
  };

  const getCategoryName = (categoryId: number) => {
    return categories.find(c => c.id === categoryId)?.name || categoryId;
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 70,
    },
    {
      title: '标题',
      dataIndex: 'title',
      width: 200,
      ellipsis: true,
    },
    {
      title: '分类',
      dataIndex: 'categoryId',
      width: 120,
      render: (categoryId: number) => getCategoryName(categoryId),
    },
    {
      title: '阅读量',
      dataIndex: 'viewCount',
      width: 80,
      render: (v: number) => v || 0,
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
      render: (_: unknown, record: HelpArticleType) => (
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
            placeholder="文章标题"
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            style={{ width: 180 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="选择分类"
            value={searchCategoryId}
            onChange={(v) => setSearchCategoryId(v)}
            style={{ width: 150 }}
            allowClear
          >
            {categories.map(c => (
              <Select.Option key={c.id} value={c.id}>{c.name}</Select.Option>
            ))}
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增文章</Button>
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
        title={editingArticle ? '编辑文章' : '新增文章'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={700}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="title" label="文章标题" rules={[{ required: true, message: '请输入文章标题' }]}>
            <Input placeholder="请输入文章标题" />
          </Form.Item>
          <Form.Item name="categoryId" label="所属分类" rules={[{ required: true, message: '请选择分类' }]}>
            <Select placeholder="请选择分类">
              {categories.map(c => (
                <Select.Option key={c.id} value={c.id}>{c.name}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="content" label="文章内容" rules={[{ required: true, message: '请输入文章内容' }]}>
            <Input.TextArea rows={8} placeholder="请输入文章内容" />
          </Form.Item>
          <Space style={{ width: '100%' }}>
            <Form.Item name="sort" label="排序">
              <InputNumber min={0} style={{ width: 120 }} placeholder="排序" />
            </Form.Item>
            <Form.Item name="status" label="状态">
              <Select style={{ width: 120 }}>
                <Select.Option value={1}>启用</Select.Option>
                <Select.Option value={0}>禁用</Select.Option>
              </Select>
            </Form.Item>
          </Space>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default HelpArticle;
