import React, { useEffect, useState } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Tag, Typography } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, SoundOutlined, BellOutlined, SearchOutlined } from '@ant-design/icons';
import { getNoticeList, addNotice, updateNotice, deleteNotice } from '../../services/system';
import type { SysNotice } from '../../services/system';
import dayjs from 'dayjs';
import { motion } from 'framer-motion';

const { Title } = Typography;

const NoticeList: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<SysNotice[]>([]);
    
    const [isModalVisible, setIsModalVisible] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);
    const [form] = Form.useForm();
    const [searchForm] = Form.useForm();
    const [searchParams, setSearchParams] = useState<{ title?: string; noticeType?: number; status?: number }>({});

    const fetchList = async () => {
        setLoading(true);
        try {
            const res: any = await getNoticeList(searchParams);
            if (res.success) {
                const result = res.result || {};
                setData(result.records || []);
            }
        } catch {
            message.error('获取公告列表失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchList();
    }, [searchParams]);

    const handleSearch = () => {
        setSearchParams(searchForm.getFieldsValue());
    };

    const handleReset = () => {
        searchForm.resetFields();
        setSearchParams({});
    };

    const handleAdd = () => {
        setEditingId(null);
        form.resetFields();
        form.setFieldsValue({ status: 1, noticeType: 1 });
        setIsModalVisible(true);
    };

    const handleEdit = (record: SysNotice) => {
        setEditingId(record.id);
        form.setFieldsValue(record);
        setIsModalVisible(true);
    };

    const handleDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个公告吗？',
            okText: '删除',
            okType: 'danger',
            cancelText: '取消',
            onOk: async () => {
                try {
                    const res: any = await deleteNotice(id);
                    if (res.success) {
                        message.success('删除成功');
                        fetchList();
                    } else {
                        message.error(res.desc || '删除失败');
                    }
                } catch {
                    message.error('删除失败');
                }
            },
        });
    };

    const handleModalOk = async () => {
        try {
            const values = await form.validateFields();
            let res: any;
            if (editingId) {
                res = await updateNotice({ ...values, id: editingId });
            } else {
                res = await addNotice(values);
            }

            if (res.success) {
                message.success(editingId ? '修改成功' : '添加成功');
                setIsModalVisible(false);
                fetchList();
            } else {
                 message.error(res.desc || (editingId ? '修改失败' : '添加失败'));
            }
        } catch (error) {
            console.error(error);
        }
    };

    const columns = [
        {
            title: '公告标题',
            dataIndex: 'noticeTitle',
            key: 'noticeTitle',
            render: (text: string) => <span style={{ fontWeight: 600 }}>{text}</span>
        },
        {
            title: '公告类型',
            dataIndex: 'noticeType',
            key: 'noticeType',
            render: (type: number) => (
                <Tag icon={type === 1 ? <BellOutlined /> : <SoundOutlined />} color={type === 1 ? 'geekblue' : 'orange'}>
                    {type === 1 ? '通知' : '公告'}
                </Tag>
            ),
        },
        {
            title: '状态',
            dataIndex: 'status',
            key: 'status',
            render: (status: number) => (
                <Tag color={status === 1 ? 'success' : 'error'}>
                    {status === 1 ? '正常' : '关闭'}
                </Tag>
            ),
        },
        {
            title: '创建时间',
            dataIndex: 'createTime',
            key: 'createTime',
            render: (text: string) => text ? dayjs(text).format('YYYY-MM-DD HH:mm:ss') : '-'
        },
        {
            title: '操作',
            key: 'action',
            render: (_: any, record: SysNotice) => (
                <Space size="small">
                    <Button type="primary" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>编辑</Button>
                    <Button danger size="small" icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>删除</Button>
                </Space>
            ),
        },
    ];

    return (
        <motion.div 
            initial={{ opacity: 0, y: 20 }} 
            animate={{ opacity: 1, y: 0 }} 
            transition={{ duration: 0.5 }}
        >
            <div className="glass-card">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
                    <Title level={4} style={{ margin: 0 }}>
                        <SoundOutlined style={{ marginRight: 8, color: 'var(--primary-color)' }} />
                        通知公告管理
                    </Title>
                    <Space>
                        <Button icon={<ReloadOutlined />} onClick={fetchList}>刷新</Button>
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增公告</Button>
                    </Space>
                </div>

                {/* 搜索表单 */}
                <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
                    <Form.Item name="title" style={{ marginBottom: 8 }}>
                        <Input placeholder="公告标题" allowClear style={{ width: 180 }} />
                    </Form.Item>
                    <Form.Item name="noticeType" style={{ marginBottom: 8 }}>
                        <Select placeholder="类型" allowClear style={{ width: 100 }}>
                            <Select.Option value={1}>通知</Select.Option>
                            <Select.Option value={2}>公告</Select.Option>
                        </Select>
                    </Form.Item>
                    <Form.Item name="status" style={{ marginBottom: 8 }}>
                        <Select placeholder="状态" allowClear style={{ width: 100 }}>
                            <Select.Option value={1}>正常</Select.Option>
                            <Select.Option value={0}>关闭</Select.Option>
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
                    pagination={{ pageSize: 10, showSizeChanger: true }}
                />

                <Modal
                    title={<span style={{ display: 'flex', alignItems: 'center' }}>
                         {editingId ? <EditOutlined style={{ marginRight: 8 }}/> : <PlusOutlined style={{ marginRight: 8 }}/>}
                         {editingId ? '编辑公告' : '新增公告'}
                    </span>}
                    open={isModalVisible}
                    onOk={handleModalOk}
                    onCancel={() => setIsModalVisible(false)}
                    width={800}
                    centered
                >
                    <Form form={form} layout="vertical" className="glass-form">
                        <Form.Item
                            name="noticeTitle"
                            label="公告标题"
                            rules={[{ required: true, message: '请输入公告标题' }]}
                        >
                            <Input placeholder="请输入标题" />
                        </Form.Item>
                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                            <Form.Item name="noticeType" label="公告类型">
                                <Select>
                                    <Select.Option value={1}>通知</Select.Option>
                                    <Select.Option value={2}>公告</Select.Option>
                                </Select>
                            </Form.Item>
                            <Form.Item name="status" label="状态">
                                <Select>
                                    <Select.Option value={1}>正常</Select.Option>
                                    <Select.Option value={0}>关闭</Select.Option>
                                </Select>
                            </Form.Item>
                        </div>
                        <Form.Item name="noticeContent" label="内容">
                            <Input.TextArea rows={8} placeholder="请输入公告内容..." showCount maxLength={2000} />
                        </Form.Item>
                    </Form>
                </Modal>
            </div>
        </motion.div>
    );
};

export default NoticeList;
