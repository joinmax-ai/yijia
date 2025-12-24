import React, { useEffect, useState } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Card, Tag, InputNumber, TreeSelect, Row, Col, Popover } from 'antd';
import { 
    PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined,
    HomeOutlined, SettingOutlined, UserOutlined, TeamOutlined,
    FormOutlined, TableOutlined, ProfileOutlined, 
    DashboardOutlined, ShoppingOutlined, AppstoreOutlined, 
    BarsOutlined, FileOutlined, LockOutlined,
    PayCircleOutlined, ShopOutlined, CameraOutlined,
    MessageOutlined, MailOutlined, CalendarOutlined,
    CloudOutlined, MobileOutlined, DesktopOutlined,
    SoundOutlined, RocketOutlined, ToolOutlined,
    SafetyCertificateOutlined, AlertOutlined, ProjectOutlined,
    MoneyCollectOutlined, FieldTimeOutlined, PictureOutlined,
    StarOutlined, HeartOutlined, EnvironmentOutlined,
    EyeOutlined, SaveOutlined, SolutionOutlined,
    IdcardOutlined, CreditCardOutlined, WalletOutlined,
    GiftOutlined, CrownOutlined, TrophyOutlined,
    ThunderboltOutlined, FireOutlined, ExperimentOutlined,
    BuildOutlined, ApartmentOutlined, BankOutlined,
    GlobalOutlined, WifiOutlined, PoweroffOutlined,
    SearchOutlined, PartitionOutlined, BookOutlined, 
    ReadOutlined, QuestionCircleOutlined, AreaChartOutlined, 
    AppstoreAddOutlined, UnorderedListOutlined, TagsOutlined,
    FileTextOutlined, NodeIndexOutlined, CompassOutlined
} from '@ant-design/icons';
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '../../services/system';
import type { SysMenu } from '../../services/system';

// Icon list configuration
const ICON_LIST = [
    // System & Layout
    { label: '首页', value: 'dashboard', icon: <DashboardOutlined /> },
    { label: '系统', value: 'setting', icon: <SettingOutlined /> },
    { label: '菜单', value: 'tree-table', icon: <PartitionOutlined /> },
    { label: '角色', value: 'peoples', icon: <TeamOutlined /> },
    { label: '用户', value: 'user', icon: <UserOutlined /> },
    { label: '字典', value: 'dict', icon: <BookOutlined /> },
    { label: '编辑', value: 'edit', icon: <EditOutlined /> },
    { label: '列表', value: 'list', icon: <UnorderedListOutlined /> },
    { label: '树形', value: 'tree', icon: <NodeIndexOutlined /> },
    { label: '组件', value: 'component', icon: <AppstoreAddOutlined /> },
    
    // Business
    { label: '商品', value: 'shopping', icon: <ShoppingOutlined /> },
    { label: '店铺', value: 'shop', icon: <ShopOutlined /> },
    { label: '订单', value: 'documentation', icon: <FileTextOutlined /> },
    { label: '卡券', value: 'ticket', icon: <TagsOutlined /> },
    { label: '指南', value: 'guide', icon: <CompassOutlined /> },
    { label: '教育', value: 'education', icon: <ReadOutlined /> },
    { label: '帮助', value: 'question', icon: <QuestionCircleOutlined /> },
    { label: '图表', value: 'chart', icon: <AreaChartOutlined /> },
    
    // Generic
    { label: '团队', value: 'team', icon: <TeamOutlined /> },
    { label: '表单', value: 'form', icon: <FormOutlined /> },
    { label: '表格', value: 'table', icon: <TableOutlined /> },
    { label: '详情', value: 'profile', icon: <ProfileOutlined /> },
    { label: '商品', value: 'shopping', icon: <ShoppingOutlined /> },
    { label: '店铺', value: 'shop', icon: <ShopOutlined /> },
    { label: '支付', value: 'pay-circle', icon: <PayCircleOutlined /> },
    { label: '应用', value: 'appstore', icon: <AppstoreOutlined /> },
    { label: '菜单', value: 'bars', icon: <BarsOutlined /> },
    { label: '文件', value: 'file', icon: <FileOutlined /> },
    { label: '权限', value: 'lock', icon: <LockOutlined /> },
    { label: '主页', value: 'home', icon: <HomeOutlined /> },
    { label: '消息', value: 'message', icon: <MessageOutlined /> },
    { label: '邮件', value: 'mail', icon: <MailOutlined /> },
    { label: '日历', value: 'calendar', icon: <CalendarOutlined /> },
    { label: '云端', value: 'cloud', icon: <CloudOutlined /> },
    { label: '手机', value: 'mobile', icon: <MobileOutlined /> },
    { label: '桌面', value: 'desktop', icon: <DesktopOutlined /> },
    { label: '声音', value: 'sound', icon: <SoundOutlined /> },
    { label: '火箭', value: 'rocket', icon: <RocketOutlined /> },
    { label: '工具', value: 'tool', icon: <ToolOutlined /> },
    { label: '安全', value: 'safety', icon: <SafetyCertificateOutlined /> },
    { label: '警告', value: 'alert', icon: <AlertOutlined /> },
    { label: '项目', value: 'project', icon: <ProjectOutlined /> },
    { label: '资金', value: 'money', icon: <MoneyCollectOutlined /> },
    { label: '时间', value: 'time', icon: <FieldTimeOutlined /> },
    { label: '图片', value: 'picture', icon: <PictureOutlined /> },
    { label: '收藏', value: 'star', icon: <StarOutlined /> },
    { label: '喜欢', value: 'heart', icon: <HeartOutlined /> },
    { label: '地址', value: 'environment', icon: <EnvironmentOutlined /> },
    { label: '查看', value: 'eye', icon: <EyeOutlined /> },
    { label: '保存', value: 'save', icon: <SaveOutlined /> },
    { label: '方案', value: 'solution', icon: <SolutionOutlined /> },
    { label: '身份', value: 'idcard', icon: <IdcardOutlined /> },
    { label: '刷卡', value: 'credit-card', icon: <CreditCardOutlined /> },
    { label: '钱包', value: 'wallet', icon: <WalletOutlined /> },
    { label: '礼物', value: 'gift', icon: <GiftOutlined /> },
    { label: '皇冠', value: 'crown', icon: <CrownOutlined /> },
    { label: '奖杯', value: 'trophy', icon: <TrophyOutlined /> },
    { label: '闪电', value: 'thunderbolt', icon: <ThunderboltOutlined /> },
    { label: '火焰', value: 'fire', icon: <FireOutlined /> },
    { label: '实验', value: 'experiment', icon: <ExperimentOutlined /> },
    { label: '建筑', value: 'build', icon: <BuildOutlined /> },
    { label: '公寓', value: 'apartment', icon: <ApartmentOutlined /> },
    { label: '银行', value: 'bank', icon: <BankOutlined /> },
    { label: '全球', value: 'global', icon: <GlobalOutlined /> },
    { label: 'Wifi', value: 'wifi', icon: <WifiOutlined /> },
    { label: '电源', value: 'poweroff', icon: <PoweroffOutlined /> },
    { label: '监控', value: 'camera', icon: <CameraOutlined /> },
];

interface IconSelectorProps {
    value?: string;
    onChange?: (value: string) => void;
}

const IconSelector: React.FC<IconSelectorProps> = ({ value, onChange }) => {
    const [open, setOpen] = useState(false);
    const [searchValue, setSearchValue] = useState('');

    const filteredIcons = ICON_LIST.filter(item => 
        item.value.includes(searchValue) || item.label.includes(searchValue)
    );

    const handleSelect = (iconValue: string) => {
        onChange?.(iconValue);
        setOpen(false);
    };

    const content = (
        <div style={{ width: 400 }}>
            <Input 
                prefix={<SearchOutlined />} 
                placeholder="搜索图标" 
                value={searchValue}
                onChange={e => setSearchValue(e.target.value)} 
                style={{ marginBottom: 16 }}
            />
            <div style={{ maxHeight: 300, overflowY: 'auto' }}>
                {filteredIcons.length > 0 ? (
                    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: 8 }}>
                        {filteredIcons.map(item => (
                            <div 
                                key={item.value}
                                title={item.label}
                                onClick={() => handleSelect(item.value)}
                                style={{ 
                                    display: 'flex', 
                                    flexDirection: 'column', 
                                    alignItems: 'center', 
                                    justifyContent: 'center', 
                                    padding: '8px 4px',
                                    border: `1px solid ${value === item.value ? '#1890ff' : '#d9d9d9'}`,
                                    borderRadius: 4,
                                    cursor: 'pointer',
                                    background: value === item.value ? '#e6f7ff' : '#fff',
                                    transition: 'all 0.3s'
                                }}
                            >
                                <span style={{ fontSize: 24, marginBottom: 4 }}>{item.icon}</span>
                                <span style={{ fontSize: 12, color: '#666', transform: 'scale(0.8)' }}>{item.label}</span>
                            </div>
                        ))}
                    </div>
                ) : (
                    <div style={{ padding: '20px 0', textAlign: 'center', color: '#999' }}>未找到图标</div>
                )}
            </div>
        </div>
    );

    const selectedIcon = ICON_LIST.find(i => i.value === value);

    return (
        <Popover
            content={content}
            trigger="click"
            open={open}
            onOpenChange={setOpen}
            placement="bottomLeft"
            overlayStyle={{ padding: 0 }}
        >
            <Input 
                value={value} 
                readOnly 
                placeholder="点击选择图标"
                prefix={selectedIcon ? selectedIcon.icon : <SearchOutlined style={{ color: '#bfbfbf' }} />}
                suffix={value && <DeleteOutlined onClick={(e) => {
                    e.stopPropagation();
                    onChange?.('');
                }} style={{ color: '#bfbfbf', cursor: 'pointer' }} />}
                style={{ cursor: 'pointer' }}
            />
        </Popover>
    );
};

const MenuList: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<SysMenu[]>([]);
    
    const [isModalVisible, setIsModalVisible] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);
    const [form] = Form.useForm();

    // Transform menu data for TreeSelect
    const renderTreeSelectData = (menus: SysMenu[]): any[] => {
        return menus.map(item => ({
            value: item.id,
            title: item.menuName,
            children: item.children ? renderTreeSelectData(item.children) : [],
        }));
    };

    const fetchList = async () => {
        setLoading(true);
        try {
            const res: any = await getMenuTree();
            if (res.success) {
                setData(res.result || []);
            }
        } catch {
            message.error('获取菜单列表失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchList();
    }, []);

    const handleAdd = (parentId = 0) => {
        setEditingId(null);
        form.resetFields();
        form.setFieldsValue({ 
            parentId, 
            menuType: 'M', 
            status: 1, 
            sort: 0,
            visible: 1
        });
        setIsModalVisible(true);
    };

    const handleEdit = (record: SysMenu) => {
        setEditingId(record.id);
        form.setFieldsValue(record);
        setIsModalVisible(true);
    };

    const handleDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个菜单吗？',
            onOk: async () => {
                try {
                    const res: any = await deleteMenu(id);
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
                res = await updateMenu({ ...values, id: editingId });
            } else {
                res = await addMenu(values);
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

    const columns: any[] = [
        {
            title: '菜单名称',
            dataIndex: 'menuName',
            key: 'menuName',
            width: 250,
            fixed: 'left',
        },
        {
            title: '图标',
            dataIndex: 'icon',
            key: 'icon',
            width: 150,
        },
        {
            title: '排序',
            dataIndex: 'sort',
            key: 'sort',
            width: 80,
        },
        {
            title: '权限标识',
            dataIndex: 'perms',
            key: 'perms',
            width: 200,
            ellipsis: true,
        },
        {
            title: '组件路径',
            dataIndex: 'component',
            key: 'component',
            width: 200,
            ellipsis: true,
        },
        {
            title: '类型',
            dataIndex: 'menuType',
            key: 'menuType',
            width: 100,
            render: (type: string) => {
                if(type === 'M') return <Tag color="blue">目录</Tag>;
                if(type === 'C') return <Tag color="green">菜单</Tag>;
                if(type === 'F') return <Tag color="orange">按钮</Tag>;
                return type;
            }
        },
        {
            title: '操作',
            key: 'action',
            width: 250,
            fixed: 'right',
            render: (_: any, record: SysMenu) => (
                <Space size="middle">
                    <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>编辑</Button>
                    <Button type="link" icon={<PlusOutlined />} onClick={() => handleAdd(record.id)}>新增</Button>
                    <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>删除</Button>
                </Space>
            ),
        },
    ];

    return (
        <Card title="菜单管理" extra={
            <Space>
                <Button icon={<ReloadOutlined />} onClick={fetchList}>刷新</Button>
                <Button type="primary" icon={<PlusOutlined />} onClick={() => handleAdd(0)}>新增菜单</Button>
            </Space>
        }>
            <Table
                columns={columns}
                dataSource={data}
                rowKey="id"
                loading={loading}
                pagination={false}
                expandable={{ defaultExpandAllRows: true }}
                scroll={{ x: 1300 }}
            />

            <Modal
                title={editingId ? '编辑菜单' : '新增菜单'}
                open={isModalVisible}
                onOk={handleModalOk}
                onCancel={() => setIsModalVisible(false)}
                width={700}
            >
                <Form form={form} layout="vertical">
                    <Row gutter={24}>
                        <Col span={24}>
                            <Form.Item name="parentId" label="上级菜单">
                                <TreeSelect
                                    treeData={[{ value: 0, title: '主目录', children: renderTreeSelectData(data) }]}
                                    placeholder="选择上级菜单"
                                    treeDefaultExpandAll
                                />
                            </Form.Item>
                        </Col>
                        
                        <Col span={12}>
                            <Form.Item name="menuType" label="菜单类型">
                                <Select>
                                    <Select.Option value="M">目录</Select.Option>
                                    <Select.Option value="C">菜单</Select.Option>
                                    <Select.Option value="F">按钮</Select.Option>
                                </Select>
                            </Form.Item>
                        </Col>
                        <Col span={12}>
                            <Form.Item
                                name="menuName"
                                label="菜单名称"
                                rules={[{ required: true, message: '请输入菜单名称' }]}
                            >
                                <Input />
                            </Form.Item>
                        </Col>

                        <Col span={12}>
                            <Form.Item name="path" label="路由地址">
                                <Input />
                            </Form.Item>
                        </Col>
                        <Col span={12}>
                            <Form.Item name="component" label="组件路径">
                                <Input />
                            </Form.Item>
                        </Col>

                        <Col span={12}>
                            <Form.Item name="perms" label="权限标识">
                                <Input />
                            </Form.Item>
                        </Col>
                        <Col span={12}>
                            <Form.Item name="icon" label="图标">
                                <IconSelector />
                            </Form.Item>
                        </Col>

                        <Col span={12}>
                            <Form.Item
                                name="sort"
                                label="显示顺序"
                                rules={[{ required: true, message: '请输入显示顺序' }]}
                            >
                                <InputNumber min={0} style={{ width: '100%' }} />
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
        </Card>
    );
};

export default MenuList;
