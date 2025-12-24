import React, { useEffect, useState } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Card, Tag, InputNumber } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { 
    getDictTypeList, addDictType, updateDictType, deleteDictType,
    getDictDataList, addDictData, updateDictData, deleteDictData
} from '../../services/system';
import type { SysDictType, SysDictData } from '../../services/system';

const DictList: React.FC = () => {
    // Type State
    const [loadingType, setLoadingType] = useState(false);
    const [typeData, setTypeData] = useState<SysDictType[]>([]);
    const [selectedType, setSelectedType] = useState<SysDictType | null>(null);
    const [isTypeModalVisible, setIsTypeModalVisible] = useState(false);
    const [editingTypeId, setEditingTypeId] = useState<number | null>(null);
    const [typeForm] = Form.useForm();

    // Data State
    const [loadingData, setLoadingData] = useState(false);
    const [dictData, setDictData] = useState<SysDictData[]>([]);
    const [isDataModalVisible, setIsDataModalVisible] = useState(false);
    const [editingDataId, setEditingDataId] = useState<number | null>(null);
    const [dataForm] = Form.useForm();

    // ================= Type Methods =================
    const fetchTypeList = async () => {
        setLoadingType(true);
        try {
            const res: any = await getDictTypeList();
            let list: SysDictType[] = [];
            if (res.success) {
                const result = res.result || {};
                list = result.records || [];
                setTypeData(list);
            }
            // If previously selected, keep selection if valid, else clear
            if (selectedType) {
                const exists = list.find((item: SysDictType) => item.id === selectedType.id);
                if (!exists) setSelectedType(null);
            }
        } catch {
            message.error('获取字典类型失败');
        } finally {
            setLoadingType(false);
        }
    };

    useEffect(() => {
        fetchTypeList();
    }, []);

    const handleTypeAdd = () => {
        setEditingTypeId(null);
        typeForm.resetFields();
        typeForm.setFieldsValue({ status: 1 });
        setIsTypeModalVisible(true);
    };

    const handleTypeEdit = (record: SysDictType) => {
        setEditingTypeId(record.id);
        typeForm.setFieldsValue(record);
        setIsTypeModalVisible(true);
    };

    const handleTypeDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个字典类型吗？这将同时删除其下的所有数据！',
            onOk: async () => {
                try {
                    const res: any = await deleteDictType(id);
                    if (res.success) {
                        message.success('删除成功');
                        fetchTypeList();
                        if (selectedType?.id === id) {
                            setSelectedType(null);
                            setDictData([]);
                        }
                    } else {
                        message.error(res.desc || '删除失败');
                    }
                } catch {
                    message.error('删除失败');
                }
            },
        });
    };

    const handleTypeModalOk = async () => {
        try {
            const values = await typeForm.validateFields();
            let res: any;
            if (editingTypeId) {
                res = await updateDictType({ ...values, id: editingTypeId });
            } else {
                res = await addDictType(values);
            }
            if (res.success) {
                message.success(editingTypeId ? '修改成功' : '添加成功');
                setIsTypeModalVisible(false);
                fetchTypeList();
            } else {
                message.error(res.desc || (editingTypeId ? '修改失败' : '添加失败'));
            }
        } catch (error) { console.error(error); }
    };

    // ================= Data Methods =================
    const fetchDataList = async (dictType: string) => {
        if (!dictType) return;
        setLoadingData(true);
        try {
            const res: any = await getDictDataList({ dictType });
            if (res.success) {
                 setDictData(res.result || []);
            }
        } catch {
            message.error('获取字典数据失败');
        } finally {
            setLoadingData(false);
        }
    };

    useEffect(() => {
        if (selectedType) {
            fetchDataList(selectedType.dictType);
        } else {
            setDictData([]);
        }
    }, [selectedType]);

    const handleDataAdd = () => {
        if (!selectedType) {
            message.warning('请先选择左侧字典类型');
            return;
        }
        setEditingDataId(null);
        dataForm.resetFields();
        dataForm.setFieldsValue({ 
            status: 1, 
            dictType: selectedType.dictType, 
            sort: 0,
            isDefault: 0 
        });
        setIsDataModalVisible(true);
    };

    const handleDataEdit = (record: SysDictData) => {
        setEditingDataId(record.id);
        dataForm.setFieldsValue(record);
        setIsDataModalVisible(true);
    };

    const handleDataDelete = (id: number) => {
        Modal.confirm({
            title: '确认删除',
            content: '确定要删除这个字典数据吗？',
            onOk: async () => {
                try {
                    const res: any = await deleteDictData(id);
                    if (res.success) {
                        message.success('删除成功');
                        if (selectedType) fetchDataList(selectedType.dictType);
                    } else {
                        message.error(res.desc || '删除失败');
                    }
                } catch {
                    message.error('删除失败');
                }
            },
        });
    };

    const handleDataModalOk = async () => {
        try {
            const values = await dataForm.validateFields();
            let res: any;
            if (editingDataId) {
                res = await updateDictData({ ...values, id: editingDataId });
            } else {
                res = await addDictData(values);
            }
            if (res.success) {
                message.success(editingDataId ? '修改成功' : '添加成功');
                setIsDataModalVisible(false);
                if (selectedType) fetchDataList(selectedType.dictType);
            } else {
                message.error(res.desc || (editingDataId ? '修改失败' : '添加失败'));
            }
        } catch (error) { console.error(error); }
    };

    // ================= Columns =================
    const typeColumns = [
        { title: '字典名称', dataIndex: 'dictName', key: 'dictName' },
        { title: '字典类型', dataIndex: 'dictType', key: 'dictType' },
        { 
            title: '操作', key: 'action', width: 100,
            render: (_: any, record: SysDictType) => (
                <Space size="small">
                    <Button type="link" size="small" icon={<EditOutlined />} onClick={(e) => { e.stopPropagation(); handleTypeEdit(record); }} />
                    <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={(e) => { e.stopPropagation(); handleTypeDelete(record.id); }} />
                </Space>
            )
        }
    ];

    const dataColumns = [
        { title: '字典标签', dataIndex: 'dictLabel', key: 'dictLabel' },
        { title: '字典键值', dataIndex: 'dictValue', key: 'dictValue' },
        { title: '排序', dataIndex: 'sort', key: 'sort' },
        { 
            title: '状态', dataIndex: 'status', key: 'status',
            render: (status: number) => <Tag color={status===1?'success':'error'}>{status===1?'正常':'禁用'}</Tag>
        },
        { 
            title: '操作', key: 'action',
            render: (_: any, record: SysDictData) => (
                <Space size="small">
                    <Button type="link" icon={<EditOutlined />} onClick={() => handleDataEdit(record)}>编辑</Button>
                    <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDataDelete(record.id)}>删除</Button>
                </Space>
            )
        }
    ];

    return (
        <div style={{ display: 'flex', gap: 16, height: '100%', alignItems: 'start' }}>
            <Card title="字典类型" style={{ width: 400 }} extra={
                <Button type="primary" size="small" icon={<PlusOutlined />} onClick={handleTypeAdd}>新增</Button>
            }>
                <Table
                    columns={typeColumns}
                    dataSource={typeData}
                    rowKey="id"
                    loading={loadingType}
                    pagination={false}
                    size="small"
                    onRow={(record) => ({
                        onClick: () => setSelectedType(record),
                        style: { cursor: 'pointer', background: selectedType?.id === record.id ? '#e6f7ff' : '' }
                    })}
                />
            </Card>

            <Card title={selectedType ? `数据列表 - ${selectedType.dictName}` : "字典数据"} style={{ flex: 1 }} extra={
                <Button type="primary" size="small" icon={<PlusOutlined />} onClick={handleDataAdd} disabled={!selectedType}>新增数据</Button>
            }>
                <Table
                    columns={dataColumns}
                    dataSource={dictData}
                    rowKey="id"
                    loading={loadingData}
                    pagination={false}
                />
            </Card>

            {/* Type Modal */}
            <Modal title={editingTypeId ? "编辑类型" : "新增类型"} open={isTypeModalVisible} onOk={handleTypeModalOk} onCancel={() => setIsTypeModalVisible(false)}>
                <Form form={typeForm} layout="vertical">
                    <Form.Item name="dictName" label="字典名称" rules={[{ required: true }]}> <Input /> </Form.Item>
                    <Form.Item name="dictType" label="字典类型" rules={[{ required: true }]}> <Input /> </Form.Item>
                    <Form.Item name="status" label="状态">
                        <Select><Select.Option value={1}>正常</Select.Option><Select.Option value={0}>禁用</Select.Option></Select>
                    </Form.Item>
                    <Form.Item name="remark" label="备注"> <Input.TextArea /> </Form.Item>
                </Form>
            </Modal>

            {/* Data Modal */}
            <Modal title={editingDataId ? "编辑数据" : "新增数据"} open={isDataModalVisible} onOk={handleDataModalOk} onCancel={() => setIsDataModalVisible(false)}>
                 <Form form={dataForm} layout="vertical">
                    <Form.Item name="dictType" label="字典类型"> <Input disabled /> </Form.Item>
                    <Form.Item name="dictLabel" label="字典标签" rules={[{ required: true }]}> <Input /> </Form.Item>
                    <Form.Item name="dictValue" label="字典键值" rules={[{ required: true }]}> <Input /> </Form.Item>
                    <Form.Item name="sort" label="排序" rules={[{ required: true }]}> <InputNumber min={0} style={{width:'100%'}}/> </Form.Item>
                    <Form.Item name="status" label="状态">
                        <Select><Select.Option value={1}>正常</Select.Option><Select.Option value={0}>禁用</Select.Option></Select>
                    </Form.Item>
                    <Form.Item name="isDefault" label="是否默认">
                        <Select><Select.Option value={1}>是</Select.Option><Select.Option value={0}>否</Select.Option></Select>
                    </Form.Item>
                    <Form.Item name="remark" label="备注"> <Input.TextArea /> </Form.Item>
                </Form>
            </Modal>
        </div>
    );
};

export default DictList;
