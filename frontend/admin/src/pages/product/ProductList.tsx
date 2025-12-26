import { useState, useEffect } from 'react';
import { Table, Button, Space, Modal, Form, Input, InputNumber, Select, Switch, message, Card, Image, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { productApi, categoryApi, brandApi } from '../../services/api';
import ImageUpload from '../../components/ImageUpload';
import MultiImageUpload from '../../components/MultiImageUpload';
import KeyValueEditor from '../../components/KeyValueEditor';
import RichTextEditor from '../../components/RichTextEditor';
import { motion } from 'framer-motion';

interface Product {
  id: number;
  name: string;
  categoryId: number;
  categoryName?: string;
  brandId: number;
  brandName?: string;
  mainImage: string;
  price: number;
  stock: number;
  sales: number;
  status: number;
  createTime: string;
}

const ProductList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Product[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [categories, setCategories] = useState<any[]>([]);
  const [brands, setBrands] = useState<any[]>([]);
  const [form] = Form.useForm();
  const [searchForm] = Form.useForm();
  
  // 详情编辑
  const [detailVisible, setDetailVisible] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailId, setDetailId] = useState<number | null>(null);
  const [detailForm] = Form.useForm();
  
  // 搜索条件
  const [searchParams, setSearchParams] = useState<{
    keyword?: string;
    categoryCode?: string;
    status?: number;
  }>({});

  const fetchData = async () => {
    setLoading(true);
    try {
      const res: any = await productApi.list({ 
        pageNo: current, 
        pageSize,
        ...searchParams 
      });
      if (res.success) {
        setData(res.result.records || []);
        setTotal(res.result.total || 0);
      }
    } catch (e) {
      console.error(e);
    }
    setLoading(false);
  };

  // 将树形分类数据扁平化
  const flattenCategories = (nodes: any[], prefix = ''): any[] => {
    let result: any[] = [];
    for (const node of nodes) {
      const label = prefix ? `${prefix} / ${node.name}` : node.name;
      result.push({ code: node.code, name: node.name, label });
      if (node.children && node.children.length > 0) {
        result = result.concat(flattenCategories(node.children, label));
      }
    }
    return result;
  };

  const fetchCategories = async () => {
    try {
      const res: any = await categoryApi.tree();
      if (res.success) {
        const flatList = flattenCategories(res.result || []);
        setCategories(flatList);
      }
    } catch { /* ignore */ }
  };

  const fetchBrands = async () => {
    try {
      const res: any = await brandApi.all();
      if (res.success) {
        setBrands(res.result || []);
      }
    } catch { /* ignore */ }
  };

  useEffect(() => {
    fetchData();
  }, [current, pageSize, searchParams]);
  
  useEffect(() => {
    fetchCategories();
    fetchBrands();
  }, []);

  const handleSearch = () => {
    const values = searchForm.getFieldsValue();
    setSearchParams(values);
    setCurrent(1); // 重置到第一页
  };

  const handleReset = () => {
    searchForm.resetFields();
    setSearchParams({});
    setCurrent(1);
  };

  const handleAdd = () => {
    setEditingId(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record: Product) => {
    setEditingId(record.id);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id: number) => {
    Modal.confirm({
      title: '确认删除该商品？',
      onOk: async () => {
        const res: any = await productApi.delete(id);
        if (res.success) {
          message.success('删除成功');
          fetchData();
        } else {
            message.error(res.desc || '删除失败');
        }
      },
    });
  };

  const handleStatusChange = async (id: number, checked: boolean) => {
    await productApi.updateStatus(id, checked ? 1 : 0);
    message.success(checked ? '已上架' : '已下架');
    fetchData();
  };

  const handleDetail = async (record: Product) => {
      setDetailId(record.id);
      setDetailVisible(true);
      setDetailLoading(true);
      try {
          const res: any = await productApi.getDetail(record.id);
          if (res.success) {
              const data = res.result || {};
              // Ensure images is array
              if (data.images && typeof data.images === 'string') {
                  // If backend returns JSON string (legacy), parse it. But backend is updated?
                  // Mongo stores List<String>.
              }
              detailForm.setFieldsValue(data);
          }
      } catch (e) {
          console.error(e);
      }
      setDetailLoading(false);
  };

  const handleDetailSubmit = async () => {
      try {
          const values = await detailForm.validateFields();
          setDetailLoading(true);
          const res: any = await productApi.updateDetail({
              productId: detailId,
              ...values
          });
          if (res.success) {
              message.success('详情更新成功');
              setDetailVisible(false);
          } else {
              message.error(res.desc || '更新失败');
          }
      } catch (e) {
          console.error(e);
      } finally {
          setDetailLoading(false);
      }
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setModalLoading(true);
      let res: any;
      if (editingId) {
        res = await productApi.update(editingId, values);
      } else {
        res = await productApi.create(values);
      }
      if (res.success) {
        message.success(editingId ? '修改成功' : '添加成功');
        setModalVisible(false);
        fetchData();
      } else {
         message.error(res.desc || (editingId ? '修改失败' : '添加失败'));
      }
    } catch (e) {
      console.error(e);
    } finally {
      setModalLoading(false);
    }
  };

  const columns: ColumnsType<Product> = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 80,
    },
    {
      title: '商品图片',
      dataIndex: 'mainImage',
      width: 120,
      render: (url) => (
        <div style={{ background: '#f5f5f5', padding: 4, borderRadius: 8, display: 'inline-block' }}>
          <Image src={url} width={80} height={80} style={{ objectFit: 'cover', borderRadius: 4 }} fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=" />
        </div>
      ),
    },
    {
      title: '商品名称',
      dataIndex: 'name',
      width: 200,
      ellipsis: true,
      render: (name) => <span style={{ fontWeight: 500 }}>{name || '-'}</span>,
    },
    {
      title: '分类',
      dataIndex: 'categoryName',
      width: 120,
    },
    {
      title: '品牌',
      dataIndex: 'brandName',
      width: 100,
    },
    {
      title: '价格',
      dataIndex: 'price',
      width: 100,
      render: (v) => `¥${v?.toFixed(2)}`,
    },
    {
      title: '库存',
      dataIndex: 'stock',
      width: 80,
    },
    {
      title: '销量',
      dataIndex: 'sales',
      width: 80,
      render: (v) => v ?? 0,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status, record) => (
        <Switch
          checked={status === 1}
          checkedChildren="上架"
          unCheckedChildren="下架"
          onChange={(checked) => handleStatusChange(record.id, checked)}
        />
      ),
    },
    {
      title: '操作',
      width: 150,
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" onClick={() => handleDetail(record)}>
            详情
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>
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
        title="商品管理"
        extra={<Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增商品</Button>}
      >
        {/* 搜索表单 */}
        <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
          <Form.Item name="keyword" style={{ marginBottom: 8 }}>
            <Input placeholder="商品名称/SKU" allowClear style={{ width: 180 }} />
          </Form.Item>
          <Form.Item name="categoryCode" style={{ marginBottom: 8 }}>
            <Select placeholder="选择分类" allowClear style={{ width: 150 }} showSearch optionFilterProp="children">
              {categories.map((c) => (
                <Select.Option key={c.code} value={c.code}>{c.label || c.name}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="status" style={{ marginBottom: 8 }}>
            <Select placeholder="状态" allowClear style={{ width: 100 }}>
              <Select.Option value={1}>上架</Select.Option>
              <Select.Option value={0}>下架</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item style={{ marginBottom: 8 }}>
            <Space>
              <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
              <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
            </Space>
          </Form.Item>
        </Form>
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          scroll={{ x: 1200 }}
          pagination={{
            current,
            pageSize,
            total,
            showSizeChanger: true,
            showTotal: (t) => `共 ${t} 条`,
            onChange: (page, size) => {
              setCurrent(page);
              setPageSize(size);
            },
          }}
        />

        <Modal
          title={editingId ? '编辑商品' : '新增商品'}
          open={modalVisible}
          onOk={handleSubmit}
          onCancel={() => setModalVisible(false)}
          confirmLoading={modalLoading}
          width={800}
          maskClosable={false}
        >
          <Form form={form} layout="vertical">
            <Row gutter={16}>
              <Col span={12}>
                <Form.Item name="name" label="商品名称" rules={[{ required: true, message: '请输入商品名称' }]}>
                  <Input placeholder="请输入商品名称" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="categoryCode" label="分类" rules={[{ required: true, message: '请选择分类' }]}>
                  <Select placeholder="请选择分类" showSearch optionFilterProp="children">
                    {categories.map((c) => (
                      <Select.Option key={c.code} value={c.code}>{c.label || c.name}</Select.Option>
                    ))}
                  </Select>
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="brandId" label="品牌">
                  <Select placeholder="请选择品牌" allowClear>
                    {brands.map((b) => (
                      <Select.Option key={b.id} value={b.id}>{b.name}</Select.Option>
                    ))}
                  </Select>
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="price" label="价格" rules={[{ required: true, message: '请输入价格' }]}>
                  <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入价格" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="stock" label="库存">
                  <InputNumber min={0} style={{ width: '100%' }} placeholder="请输入库存" />
                </Form.Item>
              </Col>
              <Col span={24}>
                <Form.Item name="mainImage" label="主图">
                  <ImageUpload />
                </Form.Item>
              </Col>
            </Row>
            
            <div style={{ marginBottom: 24, padding: 16, background: 'rgba(15, 23, 42, 0.6)', borderRadius: 12, border: '1px solid rgba(148, 163, 184, 0.15)' }}>
              <h4 style={{ marginTop: 0, color: '#f1f5f9' }}>SKU 规格配置</h4>
              <Form.List name="skus">
                {(fields, { add, remove }) => (
                  <>
                    {fields.map(({ key, name, ...restField }) => (
                      <Space key={key} style={{ display: 'flex', marginBottom: 8 }} align="baseline">
                        <Form.Item
                          {...restField}
                          name={[name, 'specs']}
                          rules={[{ required: true, message: '请输入规格' }]}
                        >
                          <Input placeholder="规格 (如: 红色, XL)" />
                        </Form.Item>
                        <Form.Item
                          {...restField}
                          name={[name, 'price']}
                          rules={[{ required: true, message: '请输入价格' }]}
                        >
                          <InputNumber placeholder="价格" />
                        </Form.Item>
                        <Form.Item
                          {...restField}
                          name={[name, 'stock']}
                          rules={[{ required: true, message: '请输入库存' }]}
                        >
                          <InputNumber placeholder="库存" />
                        </Form.Item>
                        <Button type="text" danger icon={<DeleteOutlined />} onClick={() => remove(name)} />
                      </Space>
                    ))}
                    <Form.Item>
                      <Button type="dashed" onClick={() => add()} block icon={<PlusOutlined />}>
                        添加 SKU
                      </Button>
                    </Form.Item>
                  </>
                )}
              </Form.List>
            </div>
          </Form>
        </Modal>

        <Modal
            title="编辑商品详情"
            open={detailVisible}
            onOk={handleDetailSubmit}
            onCancel={() => setDetailVisible(false)}
            confirmLoading={detailLoading}
            width={1000}
            maskClosable={false}
        >
            <Form form={detailForm} layout="vertical">
                <Form.Item name="images" label="商品相册(移动端轮播图)">
                    <MultiImageUpload maxCount={10} />
                </Form.Item>
                <Form.Item name="parameters" label="技术参数">
                    <KeyValueEditor />
                </Form.Item>
                <Form.Item name="detailHtml" label="商品图文详情">
                    <RichTextEditor />
                </Form.Item>
                <Form.Item name="deliveryMode" label="配送模式" initialValue="exclude">
                    <Select>
                        <Select.Option value="exclude">排除模式（不配送到以下地区）</Select.Option>
                        <Select.Option value="include">限定模式（仅配送到以下地区）</Select.Option>
                    </Select>
                </Form.Item>
                <Form.Item
                    noStyle
                    shouldUpdate={(prev, cur) => prev.deliveryMode !== cur.deliveryMode}
                >
                    {({ getFieldValue }) => 
                        getFieldValue('deliveryMode') === 'exclude' ? (
                            <Form.Item name="excludedRegions" label="不配送区域" help="新疆、西藏等偏远地区">
                                <Input.TextArea rows={2} placeholder="例如：新疆, 西藏, 港澳台" />
                            </Form.Item>
                        ) : (
                            <Form.Item name="deliveryRegions" label="可配送区域" help="仅配送到这些地区">
                                <Input.TextArea rows={2} placeholder="例如：北京, 上海, 广东" />
                            </Form.Item>
                        )
                    }
                </Form.Item>
            </Form>
        </Modal>
      </Card>
    </motion.div>
  );
};

export default ProductList;
