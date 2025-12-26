import { useState, useEffect } from 'react';
import { Button, Space, Modal, Form, Input, message, Card, Tree, Row, Col, Popconfirm } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, FolderOutlined, ReloadOutlined } from '@ant-design/icons';
import type { DataNode } from 'antd/es/tree';
import { categoryApi } from '../../services/api';
import { motion } from 'framer-motion';
import ImageUpload from '../../components/ImageUpload';

interface CategoryTreeNode {
  code: string;
  name: string;
  parentCode: string | null;
  icon?: string;
  children?: CategoryTreeNode[];
}

const CategoryList = () => {
  const [loading, setLoading] = useState(false);
  const [treeData, setTreeData] = useState<DataNode[]>([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingCode, setEditingCode] = useState<string | null>(null);
  const [selectedCategory, setSelectedCategory] = useState<CategoryTreeNode | null>(null);
  const [form] = Form.useForm();

  // 转换树形数据为Antd Tree格式
  const convertToTreeData = (nodes: CategoryTreeNode[]): DataNode[] => {
    return nodes.map(node => ({
      key: node.code,
      title: (
        <Space>
          <FolderOutlined style={{ color: '#7c3aed' }} />
          <span>{node.name}</span>
          <span style={{ color: '#64748b', fontSize: 12 }}>({node.code})</span>
        </Space>
      ),
      children: node.children ? convertToTreeData(node.children) : undefined,
      data: node,
    }));
  };

  const fetchData = async () => {
    setLoading(true);
    try {
      const res: any = await categoryApi.tree();
      if (res.success) {
        setTreeData(convertToTreeData(res.result || []));
      }
    } catch (e) {
      console.error(e);
    }
    setLoading(false);
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleAdd = (parentCode?: string) => {
    setEditingCode(null);
    form.resetFields();
    if (parentCode) {
      form.setFieldsValue({ parentCode });
    }
    setModalVisible(true);
  };

  const handleEdit = (node: CategoryTreeNode) => {
    setEditingCode(node.code);
    form.setFieldsValue({
      code: node.code,
      name: node.name,
      parentCode: node.parentCode || '',
      icon: node.icon || '',
    });
    setModalVisible(true);
  };

  const handleDelete = async (code: string) => {
    try {
      const res: any = await categoryApi.delete(code as any);
      if (res.success) {
        message.success('删除成功');
        fetchData();
        setSelectedCategory(null);
      } else {
        message.error(res.desc || '删除失败');
      }
    } catch (e) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      let res: any;
      if (editingCode) {
        res = await categoryApi.update(values.code, values);
      } else {
        res = await categoryApi.create(values);
      }
      if (res.success) {
        message.success(editingCode ? '修改成功' : '添加成功');
        setModalVisible(false);
        setSelectedCategory(null); // 清空选中，刷新后重新选择
        fetchData();
      } else {
        message.error(res.desc || (editingCode ? '修改失败' : '添加失败'));
      }
    } catch (e) {
      console.error(e);
    }
  };

  const onSelect = (selectedKeys: React.Key[], info: any) => {
    if (info.node?.data) {
      setSelectedCategory(info.node.data);
    }
  };

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      <Row gutter={16}>
        <Col span={10}>
          <Card 
            title="品目分类树"
            extra={
              <Space>
                <Button icon={<ReloadOutlined />} onClick={fetchData}>刷新</Button>
                <Button type="primary" icon={<PlusOutlined />} onClick={() => handleAdd()}>新增顶级分类</Button>
              </Space>
            }
          >
            {loading ? (
              <div style={{ textAlign: 'center', padding: 40 }}>加载中...</div>
            ) : (
              <Tree
                showLine={{ showLeafIcon: false }}
                defaultExpandAll
                treeData={treeData}
                onSelect={onSelect}
                style={{ background: 'transparent' }}
              />
            )}
          </Card>
        </Col>
        <Col span={14}>
          <Card title="分类详情">
            {selectedCategory ? (
              <div>
                <div style={{ marginBottom: 24 }}>
                  <p><strong>分类编码：</strong>{selectedCategory.code}</p>
                  <p><strong>分类名称：</strong>{selectedCategory.name}</p>
                  <p><strong>父级编码：</strong>{selectedCategory.parentCode || '无 (顶级分类)'}</p>
                  <p><strong>分类图标：</strong>
                    {selectedCategory.icon ? 
                      <img src={selectedCategory.icon} alt="icon" style={{ width: 48, height: 48, objectFit: 'contain', marginLeft: 8, verticalAlign: 'middle' }} /> 
                      : <span style={{ color: '#999' }}>未设置</span>}
                  </p>
                </div>
                <Space>
                  <Button type="primary" icon={<PlusOutlined />} onClick={() => handleAdd(selectedCategory.code)}>
                    添加子分类
                  </Button>
                  <Button icon={<EditOutlined />} onClick={() => handleEdit(selectedCategory)}>
                    编辑
                  </Button>
                  <Popconfirm
                    title="确认删除该分类？"
                    description="删除后不可恢复，子分类需先删除"
                    onConfirm={() => handleDelete(selectedCategory.code)}
                    okText="确认"
                    cancelText="取消"
                  >
                    <Button danger icon={<DeleteOutlined />}>删除</Button>
                  </Popconfirm>
                </Space>
              </div>
            ) : (
              <div style={{ textAlign: 'center', color: '#64748b', padding: 40 }}>
                请从左侧选择一个分类查看详情
              </div>
            )}
          </Card>
        </Col>
      </Row>

      <Modal
        title={editingCode ? '编辑分类' : '新增分类'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
      >
        <Form form={form} layout="vertical">
          <Form.Item 
            name="code" 
            label="分类编码" 
            rules={[{ required: true, message: '请输入分类编码' }]}
          >
            <Input placeholder="请输入分类编码" disabled={!!editingCode} />
          </Form.Item>
          <Form.Item 
            name="name" 
            label="分类名称" 
            rules={[{ required: true, message: '请输入分类名称' }]}
          >
            <Input placeholder="请输入分类名称" />
          </Form.Item>
          <Form.Item name="parentCode" label="父级编码">
            <Input placeholder="请输入父级编码（顶级分类留空）" />
          </Form.Item>
          <Form.Item name="icon" label="分类图标">
            <ImageUpload />
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default CategoryList;
