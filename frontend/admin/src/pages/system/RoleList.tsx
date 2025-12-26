import React, { useEffect, useState } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Card, Tag, InputNumber, Tree } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, PartitionOutlined, SearchOutlined } from '@ant-design/icons';
import { getRoleList, addRole, updateRole, deleteRole, assignMenus, getMenuTree, getRoleMenuIds } from '../../services/system';
import type { SysRole, SysMenu } from '../../services/system';

const RoleList: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<SysRole[]>([]);
    
    const [isModalVisible, setIsModalVisible] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);

    const [form] = Form.useForm();
    const [searchForm] = Form.useForm();
    const [searchParams, setSearchParams] = useState<{ keyword?: string }>({});

    // Menu assignment state
    const [menuModalVisible, setMenuModalVisible] = useState(false);
    const [menuTree, setMenuTree] = useState<SysMenu[]>([]);
    const [checkedKeys, setCheckedKeys] = useState<React.Key[]>([]);
    const [halfCheckedKeys, setHalfCheckedKeys] = useState<React.Key[]>([]);
    const [currentRoleId, setCurrentRoleId] = useState<number | null>(null);
    const [touched, setTouched] = useState(false);
    const [originalIds, setOriginalIds] = useState<number[]>([]);

    const fetchList = async () => {
        setLoading(true);
        try {
            const res = await getRoleList(searchParams);
            if (res.success) {
                const result = res.result || {};
                setData(result.records || []);
            }
        } catch {
            message.error('获取角色列表失败');
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = () => {
        setSearchParams(searchForm.getFieldsValue());
    };

    const handleReset = () => {
        searchForm.resetFields();
        setSearchParams({});
    };



    const getLeafIds = (tree: SysMenu[], ids: number[]): number[] => {
        const leafIds: number[] = [];
        const idSet = new Set(ids);
        const traverse = (nodes: SysMenu[]) => {
            nodes.forEach(node => {
                if (!node.children || node.children.length === 0) {
                    if (idSet.has(node.id)) {
                        leafIds.push(node.id);
                    }
                } else {
                    traverse(node.children);
                }
            });
        };
        traverse(tree);
        return leafIds;
    };

    useEffect(() => {
        fetchList();
    }, [searchParams]);

    const handleAdd = () => {
        setEditingId(null);
        form.resetFields();
        form.setFieldsValue({ status: 1, sort: 0 });
        setIsModalVisible(true);
    };

    const handleEdit = (record: SysRole) => {
        setEditingId(record.id);
        form.setFieldsValue(record);
        setIsModalVisible(true);
    };

    const handleDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个角色吗？',
            onOk: async () => {
                try {
                    const res: any = await deleteRole(id);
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
                res = await updateRole({ ...values, id: editingId });
            } else {
                res = await addRole(values);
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

    const handleAssignMenus = async (record: SysRole) => {
        setCurrentRoleId(record.id);
        setMenuModalVisible(true);
        // fetch tree
        let treeData = menuTree;
        if (treeData.length === 0) {
             const res = await getMenuTree();
             if (res.success) {
                 treeData = res.result || [];
                 setMenuTree(treeData);
             }
        }
        
        // fetch role menus
        const res = await getRoleMenuIds(record.id);
        if (res.success) {
            const allIds = res.result || [];
            setOriginalIds(allIds);
            const leafIds = getLeafIds(treeData, allIds);
            setCheckedKeys(leafIds);
        } else {
             setCheckedKeys([]);
             setOriginalIds([]);
        }
        setHalfCheckedKeys([]); 
        setTouched(false);
    };



    const handleMenuOk = async () => {
        if (!currentRoleId) return;
        let finalIds: any[] = [];
        if (!touched) {
             // If not touched, we need the original IDs.
             // I'll re-fetch or store them. Store them!
             // Adding `originalIds` state.
             finalIds = originalIds;
        } else {
             finalIds = [...checkedKeys, ...halfCheckedKeys];
        }

        try {
            const res: any = await assignMenus(currentRoleId, finalIds);
            if (res.success) {
                message.success('分配成功');
                setMenuModalVisible(false);
            } else {
                message.error(res.desc || '分配失败');
            }
        } catch (e) {
             message.error('分配失败');
        }
    };
    
    // Need originalIds state


    const onCheck = (checkedKeysValue: any, info: any) => {
         setCheckedKeys(checkedKeysValue);
         setHalfCheckedKeys(info.halfCheckedKeys || []);
         setTouched(true);
    };

    const columns = [
        {
            title: '角色名称',
            dataIndex: 'roleName',
            key: 'roleName',
        },
        {
            title: '权限字符',
            dataIndex: 'roleKey',
            key: 'roleKey',
        },
        {
            title: '显示顺序',
            dataIndex: 'sort',
            key: 'sort',
        },
        {
            title: '状态',
            dataIndex: 'status',
            key: 'status',
            render: (status: number) => (
                <Tag color={status === 1 ? 'success' : 'error'}>
                    {status === 1 ? '正常' : '禁用'}
                </Tag>
            ),
        },
        {
            title: '创建时间',
            dataIndex: 'createTime',
            key: 'createTime',
        },
        {
            title: '操作',
            key: 'action',
            render: (_: any, record: SysRole) => (
                <Space size="middle">
                    <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>编辑</Button>
                    <Button type="link" icon={<PartitionOutlined />} onClick={() => handleAssignMenus(record)}>分配菜单</Button>
                    <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>删除</Button>
                </Space>
            ),
        },
    ];

    return (
        <Card title="角色管理" extra={
            <Space>
                <Button icon={<ReloadOutlined />} onClick={fetchList}>刷新</Button>
                <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增角色</Button>
            </Space>
        }>

            {/* 搜索表单 */}
            <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
                <Form.Item name="keyword" style={{ marginBottom: 8 }}>
                    <Input placeholder="角色名称/权限字符" allowClear style={{ width: 200 }} />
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
            />

            <Modal
                title={editingId ? '编辑角色' : '新增角色'}
                open={isModalVisible}
                onOk={handleModalOk}
                onCancel={() => setIsModalVisible(false)}
            >
                <Form form={form} layout="vertical">
                    <Form.Item
                        name="roleName"
                        label="角色名称"
                        rules={[{ required: true, message: '请输入角色名称' }]}
                    >
                        <Input />
                    </Form.Item>
                    <Form.Item
                        name="roleKey"
                        label="权限字符"
                        rules={[{ required: true, message: '请输入权限字符' }]}
                    >
                        <Input />
                    </Form.Item>
                    <Form.Item
                        name="sort"
                        label="显示顺序"
                        rules={[{ required: true, message: '请输入显示顺序' }]}
                    >
                        <InputNumber min={0} style={{ width: '100%' }} />
                    </Form.Item>
                    <Form.Item name="status" label="状态">
                        <Select>
                            <Select.Option value={1}>正常</Select.Option>
                            <Select.Option value={0}>禁用</Select.Option>
                        </Select>
                    </Form.Item>
                    <Form.Item name="remark" label="备注">
                        <Input.TextArea />
                    </Form.Item>
                </Form>
            </Modal>

            <Modal
                title="分配菜单"
                open={menuModalVisible}
                onOk={handleMenuOk}
                onCancel={() => setMenuModalVisible(false)}
            >
                {menuTree.length > 0 && (
                    <Tree
                        checkable
                        checkedKeys={checkedKeys}
                        onCheck={onCheck}
                        treeData={menuTree}
                        fieldNames={{ title: 'menuName', key: 'id', children: 'children' }}
                    />
                )}
            </Modal>
        </Card>
    );
};

export default RoleList;
