import React, { useEffect, useState } from 'react';
import { Table, Button, Modal, Form, Input, Radio, message, Space, Card } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, SearchOutlined } from '@ant-design/icons';
import { getConfigList, addConfig, updateConfig, deleteConfig } from '../../services/system';
import type { SysConfig } from '../../services/system';

const ConfigList: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<SysConfig[]>([]);
    const [isModalVisible, setIsModalVisible] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);
    const [form] = Form.useForm();
    const [searchForm] = Form.useForm();
    const [searchParams, setSearchParams] = useState<{ keyword?: string }>({});

    const fetchConfigList = async () => {
        setLoading(true);
        try {
            const res: any = await getConfigList(searchParams);
            if (res.success) {
                const result = res.result;
                setData(Array.isArray(result) ? result : (result?.records || []));
            }
        } catch (error) {
            console.error(error);
            message.error('获取参数列表失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchConfigList();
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
        // Default values
        form.setFieldsValue({
            configType: 0,
        });
        setIsModalVisible(true);
    };

    const handleEdit = (record: SysConfig) => {
        setEditingId(record.id);
        form.setFieldsValue(record);
        setIsModalVisible(true);
    };

    const handleDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个参数吗？',
            onOk: async () => {
                try {
                    const res: any = await deleteConfig(id);
                    if (res.success) {
                        message.success('删除成功');
                        fetchConfigList();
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
                res = await updateConfig({ ...values, id: editingId });
            } else {
                res = await addConfig(values);
            }

            if (res.success) {
                message.success(editingId ? '修改成功' : '添加成功');
                setIsModalVisible(false);
                fetchConfigList();
            } else {
                message.error(res.desc || (editingId ? '修改失败' : '添加失败'));
            }
        } catch (error) {
            console.error(error);
        }
    };

    const columns = [
        {
            title: '参数名称',
            dataIndex: 'configName',
            key: 'configName',
        },
        {
            title: '参数键名',
            dataIndex: 'configKey',
            key: 'configKey',
        },
        {
            title: '参数键值',
            dataIndex: 'configValue',
            key: 'configValue',
            ellipsis: true,
        },
        {
            title: '系统内置',
            dataIndex: 'configType',
            key: 'configType',
            render: (text: number) => text === 1 ? '是' : '否',
        },
        {
            title: '备注',
            dataIndex: 'remark',
            key: 'remark',
            ellipsis: true,
        },
        {
            title: '操作',
            key: 'action',
            render: (_: any, record: SysConfig) => (
                <Space size="middle">
                    <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>编辑</Button>
                    <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>删除</Button>
                </Space>
            ),
        },
    ];

    return (
        <Card title="参数设置" extra={
            <Space>
                <Button icon={<ReloadOutlined />} onClick={fetchConfigList}>刷新</Button>
                <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增</Button>
            </Space>
        }>
            {/* 搜索表单 */}
            <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
                <Form.Item name="keyword" style={{ marginBottom: 8 }}>
                    <Input placeholder="参数名称/键名" allowClear style={{ width: 200 }} />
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
                pagination={{ pageSize: 10 }}
            />

            <Modal
                title={editingId ? '编辑参数' : '新增参数'}
                open={isModalVisible}
                onOk={handleModalOk}
                onCancel={() => setIsModalVisible(false)}
            >
                <Form form={form} layout="vertical">
                    <Form.Item
                        name="configName"
                        label="参数名称"
                        rules={[{ required: true, message: '请输入参数名称' }]}
                    >
                        <Input />
                    </Form.Item>
                    <Form.Item
                        name="configKey"
                        label="参数键名"
                        rules={[{ required: true, message: '请输入参数键名' }]}
                    >
                        <Input disabled={!!editingId} />
                    </Form.Item>
                    <Form.Item
                        name="configValue"
                        label="参数键值"
                        rules={[{ required: true, message: '请输入参数键值' }]}
                    >
                        <Input.TextArea rows={3} />
                    </Form.Item>
                    <Form.Item
                        name="configType"
                        label="系统内置"
                    >
                        <Radio.Group disabled={!!editingId}>
                            <Radio value={1}>是</Radio>
                            <Radio value={0}>否</Radio>
                        </Radio.Group>
                    </Form.Item>
                    <Form.Item
                        name="remark"
                        label="备注"
                    >
                        <Input.TextArea />
                    </Form.Item>
                </Form>
            </Modal>
        </Card>
    );
};

export default ConfigList;
