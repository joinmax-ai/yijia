import React, { useEffect, useState } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Card, Tag, Checkbox, Upload, Avatar, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, UserOutlined, LoadingOutlined, LockOutlined, SearchOutlined } from '@ant-design/icons';
import { getUserList, addUser, updateUser, deleteUser, getAllRoles, getUserRoleIds, assignRoles } from '../../services/system';
import type { SysUser, SysRole } from '../../services/system';
import { motion } from 'framer-motion';

const UserList: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<SysUser[]>([]);
    const [total, setTotal] = useState(0);
    const [pagination, setPagination] = useState({ current: 1, pageSize: 10 });
    
    const [isModalVisible, setIsModalVisible] = useState(false);
    const [modalLoading, setModalLoading] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);
    const [form] = Form.useForm();
    const [searchForm] = Form.useForm();
    const [loadingUpload, setLoadingUpload] = useState(false);
    const [avatarUrl, setAvatarUrl] = useState<string>('');
    const token = localStorage.getItem('token');
    const [searchParams, setSearchParams] = useState<{ keyword?: string; status?: number }>({});

    // Role assignment state
    const [roleModalVisible, setRoleModalVisible] = useState(false);
    const [roleLoading, setRoleLoading] = useState(false);
    const [roleList, setRoleList] = useState<SysRole[]>([]);
    const [selectedRoleIds, setSelectedRoleIds] = useState<number[]>([]);
    const [currentUserId, setCurrentUserId] = useState<number | null>(null);

    const fetchUserList = async (current = 1, pageSize = 10) => {
        setLoading(true);
        try {
            const res = await getUserList({ pageNo: current, pageSize, ...searchParams });
            if (res.success) {
                const result = res.result || {};
                setData(result.records || []);
                setTotal(result.total || 0);
                setPagination({ ...pagination, current, pageSize });
            }
        } catch {
            message.error('获取用户列表失败');
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = () => {
        setSearchParams(searchForm.getFieldsValue());
        fetchUserList(1, pagination.pageSize);
    };

    const handleReset = () => {
        searchForm.resetFields();
        setSearchParams({});
        fetchUserList(1, pagination.pageSize);
    };

    useEffect(() => {
        fetchUserList();
    }, []);

    const handleTableChange = (page: any) => {
        fetchUserList(page.current, page.pageSize);
    };

    const handleAdd = () => {
        setEditingId(null);
        form.resetFields();
        form.setFieldsValue({ status: 1 });
        setAvatarUrl('');
        setIsModalVisible(true);
    };

    const handleEdit = (record: SysUser) => {
        setEditingId(record.id);
        form.setFieldsValue(record);
        setAvatarUrl(record.avatar || '');
        setIsModalVisible(true);
    };

    const handleDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个用户吗？',
            onOk: async () => {
                try {
                    const res: any = await deleteUser(id);
                    if (res.success) {
                        message.success('删除成功');
                        fetchUserList(pagination.current, pagination.pageSize);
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
            setModalLoading(true);
            let res: any;
            if (editingId) {
                res = await updateUser({ ...values, id: editingId });
            } else {
                res = await addUser(values);
            }

            if (res.success) {
                message.success(editingId ? '修改成功' : '添加成功');
                setIsModalVisible(false);
                fetchUserList(pagination.current, pagination.pageSize);
            } else {
                message.error(res.desc || (editingId ? '修改失败' : '添加失败'));
            }
        } catch (error) {
            console.error(error);
        } finally {
            setModalLoading(false);
        }
    };

    const handleAssignRoles = async (record: SysUser) => {
        setCurrentUserId(record.id);
        setRoleModalVisible(true);
        // fetch roles
        if (roleList.length === 0) {
            const res = await getAllRoles();
            if (res.success) {
               setRoleList(res.result || []);
            }
        }
        // fetch user roles
        const res = await getUserRoleIds(record.id);
        if (res.success) {
            setSelectedRoleIds(res.result || []);
        } else {
            setSelectedRoleIds([]);
        }
    };

    const handleRoleOk = async () => {
        if (!currentUserId) return;
        setRoleLoading(true);
        try {
            const res: any = await assignRoles(currentUserId, selectedRoleIds);
            if (res.success) {
                message.success('分配成功');
                setRoleModalVisible(false);
            } else {
                message.error(res.desc || '分配失败');
            }
        } catch (e) {
             message.error('分配失败');
        } finally {
            setRoleLoading(false);
        }
    };

    const [resetPwdModalVisible, setResetPwdModalVisible] = useState(false);
    const [resetPwdLoading, setResetPwdLoading] = useState(false);
    const [pwdForm] = Form.useForm();

    const handleResetPwd = (record: SysUser) => {
        setCurrentUserId(record.id);
        pwdForm.resetFields();
        setResetPwdModalVisible(true);
    };

    const handleResetPwdOk = async () => {
        if (!currentUserId) return;
        try {
            const values = await pwdForm.validateFields();
            setResetPwdLoading(true);
            const { resetUserPassword } = await import('../../services/system');
            const res: any = await resetUserPassword(currentUserId, values.password);
            
            if (res.success) {
                message.success('密码重置成功');
                setResetPwdModalVisible(false);
            } else {
                message.error(res.desc || '密码重置失败');
            }
        } catch (error) {
            console.error(error);
        } finally {
            setResetPwdLoading(false);
        }
    };

    const handleUploadChange = (info: any) => {
        if (info.file.status === 'uploading') {
            setLoadingUpload(true);
            return;
        }
        if (info.file.status === 'done') {
            setLoadingUpload(false);
            const newUrl = info.file.response.result.url;
            form.setFieldsValue({ avatar: newUrl });
            setAvatarUrl(newUrl);
            message.success('上传成功');
        } else if (info.file.status === 'error') {
            setLoadingUpload(false);
            message.error('上传失败');
        }
    };

    const uploadButton = (
        <div>
            {loadingUpload ? <LoadingOutlined /> : <PlusOutlined />}
            <div style={{ marginTop: 8 }}>上传头像</div>
        </div>
    );

    const columns = [
        {
            title: '头像',
            dataIndex: 'avatar',
            key: 'avatar',
            render: (avatar: string) => avatar ? <Avatar src={avatar} /> : <Avatar icon={<UserOutlined />} />,
        },
        {
            title: '用户名',
            dataIndex: 'username',
            key: 'username', // Unchanged lines
        },
        {
            title: '昵称',
            dataIndex: 'nickname',
            key: 'nickname',
        },
        {
            title: '手机号',
            dataIndex: 'phone',
            key: 'phone', // Unchanged lines
        },
        {
            title: '邮箱',
            dataIndex: 'email',
            key: 'email',
        },
        {
            title: '状态',
            dataIndex: 'status',
            key: 'status',
            width: 100,
            render: (status: number) => (
                <span className={`badge ${status === 1 ? 'badge-success' : 'badge-danger'}`}>
                    {status === 1 ? '正常' : '禁用'}
                </span>
            ),
        },
        {
            title: '创建时间',
            dataIndex: 'createTime',
            key: 'createTime',
            width: 180,
        },
        {
            title: '操作',
            key: 'action',
            render: (_: any, record: SysUser) => (
                <Space size="middle">
                    <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>编辑</Button>
                    <Button type="link" size="small" icon={<UserOutlined />} onClick={() => handleAssignRoles(record)}>分配角色</Button>
                    <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>删除</Button>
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
                title="用户管理"
                extra={
                    <Space>
                        <Button className="header-icon-btn" icon={<ReloadOutlined />} onClick={() => fetchUserList(pagination.current, pagination.pageSize)} />
                        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增用户</Button>
                    </Space>
                }
            >
                {/* 搜索表单 */}
                <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
                    <Form.Item name="keyword" style={{ marginBottom: 8 }}>
                        <Input placeholder="用户名/手机号/昵称" allowClear style={{ width: 180 }} />
                    </Form.Item>
                    <Form.Item name="status" style={{ marginBottom: 8 }}>
                        <Select placeholder="状态" allowClear style={{ width: 100 }}>
                            <Select.Option value={1}>正常</Select.Option>
                            <Select.Option value={0}>禁用</Select.Option>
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
                    pagination={{
                        ...pagination,
                        total,
                        showSizeChanger: true,
                        showTotal: (total) => `共 ${total} 条`,
                    }}
                    onChange={handleTableChange}
                />

                <Modal
                    title={editingId ? '编辑用户' : '新增用户'}
                    open={isModalVisible}
                    onOk={handleModalOk}
                    onCancel={() => setIsModalVisible(false)}
                    confirmLoading={modalLoading}
                    width={700}
                    maskClosable={false}
                >
                    <Form form={form} layout="vertical">
                        <Row gutter={24}>
                            <Col span={24} style={{ display: 'flex', justifyContent: 'center', marginBottom: 20 }}>
                                <Form.Item name="avatar" noStyle>
                                    <Upload
                                        name="file"
                                        listType="picture-card"
                                        className="avatar-uploader"
                                        showUploadList={false}
                                        action="/admin/common/upload?path=avatar"
                                        headers={{ Authorization: token ? `Bearer ${token}` : '' }}
                                        onChange={handleUploadChange}
                                    >
                                        {avatarUrl ? 
                                            <img src={avatarUrl} alt="avatar" style={{ width: '100%', height: '100%', objectFit: 'cover', borderRadius: '50%' }} /> : 
                                            uploadButton
                                        }
                                    </Upload>
                                </Form.Item>
                            </Col>

                            <Col span={12}>
                                <Form.Item
                                    name="username"
                                    label="用户名"
                                    rules={[{ required: true, message: '请输入用户名' }]}
                                >
                                    <Input disabled={!!editingId} prefix={<UserOutlined style={{ color: '#bfbfbf' }} />} />
                                </Form.Item>
                            </Col>
                            
                            <Col span={12}>
                                <Form.Item
                                    name="nickname"
                                    label="昵称"
                                    rules={[{ required: true, message: '请输入昵称' }]}
                                >
                                    <Input />
                                </Form.Item>
                            </Col>

                            {!editingId && (
                                <Col span={12}>
                                    <Form.Item
                                        name="password"
                                        label="密码"
                                        rules={[{ required: true, message: '请输入密码' }]}
                                    >
                                        <Input.Password prefix={<LockOutlined style={{ color: '#bfbfbf' }} />} />
                                    </Form.Item>
                                </Col>
                            )}
                            
                            <Col span={12}>
                                <Form.Item name="phone" label="手机号">
                                    <Input />
                                </Form.Item>
                            </Col>

                            <Col span={12}>
                                <Form.Item name="email" label="邮箱">
                                    <Input />
                                </Form.Item>
                            </Col>

                            <Col span={12}>
                                <Form.Item name="status" label="状态">
                                    <Select>
                                        <Select.Option value={1}>正常</Select.Option>
                                        <Select.Option value={0}>禁用</Select.Option>
                                    </Select>
                                </Form.Item>
                            </Col>
                        </Row>
                    </Form>
                </Modal>

                <Modal
                    title="分配角色"
                    open={roleModalVisible}
                    onOk={handleRoleOk}
                    onCancel={() => setRoleModalVisible(false)}
                    confirmLoading={roleLoading}
                    maskClosable={false}
                >
                    <Checkbox.Group 
                        style={{ width: '100%' }}
                        options={roleList.map(r => ({ label: r.roleName, value: r.id }))} 
                        value={selectedRoleIds} 
                        onChange={(checkedValues) => setSelectedRoleIds(checkedValues as number[])}
                    />
                </Modal>

                <Modal
                    title="重置密码"
                    open={resetPwdModalVisible}
                    onOk={handleResetPwdOk}
                    onCancel={() => setResetPwdModalVisible(false)}
                    confirmLoading={resetPwdLoading}
                    maskClosable={false}
                >
                    <Form form={pwdForm} layout="vertical">
                        <Form.Item
                            name="password"
                            label="新密码"
                            rules={[{ required: true, message: '请输入新密码' }]}
                        >
                            <Input.Password prefix={<LockOutlined style={{ color: '#bfbfbf' }} />} />
                        </Form.Item>
                    </Form>
                </Modal>
            </Card>
        </motion.div>
    );
};

export default UserList;
