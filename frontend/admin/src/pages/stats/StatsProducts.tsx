import React, { useState, useEffect } from 'react';
import { Card, Table, Row, Col, Statistic } from 'antd';
import { ShoppingOutlined, RiseOutlined, DollarOutlined } from '@ant-design/icons';
import { Bar } from '@ant-design/charts';
import { statsApi } from '../../services/api';

interface ProductItem {
    sku: string;
    name: string;
    price: number;
    stock: number;
    mainImage?: string;
}

const StatsProducts: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<ProductItem[]>([]);

    const fetchStats = async () => {
        setLoading(true);
        try {
            const res = await statsApi.products({});
            if (res.success) {
                setData(res.result || []);
            }
        } catch (e) {
            console.error(e);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchStats();
    }, []);

    // 计算统计数据
    const totalStock = data.reduce((sum, item) => sum + (item.stock || 0), 0);
    const avgPrice = data.length > 0 
        ? data.reduce((sum, item) => sum + (item.price || 0), 0) / data.length 
        : 0;
    const totalValue = data.reduce((sum, item) => sum + ((item.price || 0) * (item.stock || 0)), 0);

    // 条形图配置
    const barConfig = {
        data: data.slice(0, 10).map(p => ({ 
            name: (p.name || p.sku || '').substring(0, 15), 
            stock: p.stock || 0,
            price: p.price || 0
        })).reverse(),
        xField: 'stock',
        yField: 'name',
        colorField: 'name',
        label: {
            text: (d: { stock: number; price: number }) => `库存: ${d.stock} | ¥${d.price}`,
            position: 'right' as const,
            style: { fill: 'rgba(255,255,255,0.8)', fontSize: 11 }
        },
        axis: { 
            y: { title: false, labelFontSize: 11 }, 
            x: { title: false }
        },
        legend: false as const,
        animate: { enter: { type: 'fadeIn' } },
        theme: 'classicDark',
        height: 400,
    };

    const columns = [
        { 
            title: '商品', 
            dataIndex: 'name', 
            key: 'name',
            render: (name: string, record: ProductItem) => (
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    {record.mainImage && (
                        <img 
                            src={record.mainImage} 
                            alt={name} 
                            style={{ width: 40, height: 40, objectFit: 'cover', borderRadius: 4 }}
                        />
                    )}
                    <span>{name || record.sku}</span>
                </div>
            )
        },
        { title: 'SKU', dataIndex: 'sku', key: 'sku', width: 120 },
        { 
            title: '价格', 
            dataIndex: 'price', 
            key: 'price', 
            width: 100,
            render: (val: number) => <span style={{ color: '#10b981' }}>¥{(val || 0).toFixed(2)}</span>,
            sorter: (a: ProductItem, b: ProductItem) => (a.price || 0) - (b.price || 0)
        },
        { 
            title: '库存', 
            dataIndex: 'stock', 
            key: 'stock', 
            width: 100,
            render: (val: number) => (
                <span style={{ color: val < 10 ? '#ef4444' : '#7c3aed' }}>
                    {val || 0}
                </span>
            ),
            sorter: (a: ProductItem, b: ProductItem) => (a.stock || 0) - (b.stock || 0)
        },
    ];

    return (
        <div>
            {/* 统计卡片 */}
            <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
                <Col xs={24} sm={8}>
                    <Card hoverable>
                        <Statistic 
                            title="商品数量" 
                            value={data.length} 
                            prefix={<ShoppingOutlined style={{ color: '#7c3aed' }} />}
                            valueStyle={{ color: '#7c3aed' }}
                        />
                    </Card>
                </Col>
                <Col xs={24} sm={8}>
                    <Card hoverable>
                        <Statistic 
                            title="总库存" 
                            value={totalStock} 
                            prefix={<RiseOutlined style={{ color: '#10b981' }} />}
                            valueStyle={{ color: '#10b981' }}
                        />
                    </Card>
                </Col>
                <Col xs={24} sm={8}>
                    <Card hoverable>
                        <Statistic 
                            title="库存总值" 
                            value={totalValue} 
                            precision={2}
                            prefix={<DollarOutlined style={{ color: '#f59e0b' }} />}
                            suffix="元"
                            valueStyle={{ color: '#f59e0b' }}
                        />
                    </Card>
                </Col>
            </Row>

            {/* 图表和表格 */}
            <Row gutter={[16, 16]}>
                <Col xs={24} lg={10}>
                    <Card title="库存排行 TOP10" hoverable>
                        {data.length > 0 ? (
                            <Bar {...barConfig} />
                        ) : (
                            <div style={{ height: 400, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                                暂无数据
                            </div>
                        )}
                    </Card>
                </Col>
                <Col xs={24} lg={14}>
                    <Card title="商品销量排行" hoverable>
                        <Table 
                            columns={columns} 
                            dataSource={data} 
                            rowKey="sku" 
                            loading={loading}
                            size="small"
                            pagination={{ pageSize: 8 }}
                        />
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

export default StatsProducts;
