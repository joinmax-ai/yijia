import React, { useState, useEffect, useCallback } from 'react';
import { Card, Table, Button, Modal, message, Space, Tabs, Avatar } from 'antd';
import { UserOutlined, StopOutlined, ReloadOutlined } from '@ant-design/icons';
import request from '../../utils/request';
import type { ColumnsType } from 'antd/es/table';
import { motion } from 'framer-motion';

interface OnlineUser {
    id: number;
    username: string;
    nickname: string;
    avatar: string;
    phone: string;
    email: string;
    loginTime: string;
}

interface ApiResponse<T> {
    success: boolean;
    result: T;
    message?: string;
}

interface OnlineUserListResult {
    total: number;
    list: OnlineUser[];
}

const OnlineUser: React.FC = () => {
    const [adminList, setAdminList] = useState<OnlineUser[]>([]);
    const [memberList, setMemberList] = useState<OnlineUser[]>([]);
    const [loading, setLoading] = useState(false);
    const [activeTab, setActiveTab] = useState('admin');

    const fetchOnlineUsers = useCallback(async () => {
        setLoading(true);
        try {
            const endpoint = activeTab === 'admin' ? '/admin/online/admin/list' : '/admin/online/member/list';
            const res = await request.get(endpoint) as ApiResponse<OnlineUserListResult>;
            if (res.success) {
                if (activeTab === 'admin') {
                    setAdminList(res.result.list || []);
                } else {
                    setMemberList(res.result.list || []);
                }
            }
        } catch (error) {
            console.error('Fetch online users failed:', error);
            message.error('获取在线用户失败');
        } finally {
            setLoading(false);
        }
    }, [activeTab]);

    useEffect(() => {
        fetchOnlineUsers();
    }, [fetchOnlineUsers]);

    const handleKick = (record: OnlineUser) => {
        Modal.confirm({
            title: '确认踢出',
            content: `确认要踢出用户 "${record.nickname || record.username}" 吗？`,
            onOk: async () => {
                try {
                    const endpoint = activeTab === 'admin' 
                        ? `/admin/online/admin/kick/${record.id}` 
                        : `/admin/online/member/kick/${record.id}`;
                    const res = await request.post(endpoint) as ApiResponse<any>;
                    if (res.success) {
                        message.success('踢出成功');
                        fetchOnlineUsers();
                    } else {
                        message.error(res.message || '踢出失败');
                    }
                } catch (error) {
                    console.error('Kick user failed:', error);
                    message.error('踢出操作失败');
                }
            },
        });
    };

    const columns: ColumnsType<OnlineUser> = [
        {
            title: '头像',
            dataIndex: 'avatar',
            key: 'avatar',
            width: 80,
            render: (text) => <Avatar src={text} icon={<UserOutlined />} style={{ border: '2px solid var(--primary-color)' }} />,
        },
        {
            title: '用户名',
            dataIndex: 'username',
            key: 'username',
            render: (text) => <span style={{ fontWeight: 600 }}>{text}</span>
        },
        {
            title: '昵称',
            dataIndex: 'nickname',
            key: 'nickname',
        },
        {
            title: '手机号',
            dataIndex: 'phone',
            key: 'phone',
            render: (text) => text || '-',
        },
        {
            title: '登录时间',
            dataIndex: 'loginTime',
            key: 'loginTime',
            render: (text) => text ? new Date(text).toLocaleString() : '-',
        },
        {
            title: '操作',
            key: 'action',
            width: 120,
            render: (_, record) => (
                <Space size="middle">
                    <Button 
                        type="link" 
                        danger 
                        icon={<StopOutlined />} 
                        onClick={() => handleKick(record)}
                        disabled={activeTab === 'admin' && record.id === 1} // 无法踢出超级管理员
                    >
                        强退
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
                title="在线用户监控"
            >
                <Tabs 
                    activeKey={activeTab} 
                    onChange={setActiveTab}
                    tabBarExtraContent={
                        <Button icon={<ReloadOutlined />} onClick={fetchOnlineUsers} loading={loading} type="primary">
                            刷新
                        </Button>
                    }
                    items={[
                        {
                            key: 'admin',
                            label: '后台用户',
                            children: (
                                <Table 
                                    columns={columns} 
                                    dataSource={adminList} 
                                    rowKey="id" 
                                    loading={loading}
                                    pagination={{ pageSize: 10 }}
                                />
                            ),
                        },
                        {
                            key: 'member',
                            label: 'H5 会员',
                            children: (
                                <Table 
                                    columns={columns} 
                                    dataSource={memberList} 
                                    rowKey="id" 
                                    loading={loading}
                                    pagination={{ pageSize: 10 }}
                                />
                            ),
                        },
                    ]}
                />
            </Card>
        </motion.div>
    );
};

export default OnlineUser;
