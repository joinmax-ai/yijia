import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Statistic, Segmented } from 'antd';
import { DollarOutlined, RiseOutlined, FallOutlined } from '@ant-design/icons';
import { Line, Column } from '@ant-design/charts';
import { financeApi, statsApi } from '../../services/api';

interface FinanceStatsData {
    totalIncome: number;
    todayIncome: number;
    monthIncome: number;
    totalExpense?: number;
    todayExpense?: number;
}

interface TrendItem {
    date: string;
    sales: number;
    orders: number;
}

const FinanceStats: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [stats, setStats] = useState<FinanceStatsData>({
        totalIncome: 0,
        todayIncome: 0,
        monthIncome: 0
    });
    const [trendData, setTrendData] = useState<TrendItem[]>([]);
    const [trendDays, setTrendDays] = useState<number>(7);

    const fetchStats = async () => {
        setLoading(true);
        try {
            const res = await financeApi.stats();
            if (res.success) {
                setStats(res.result);
            }
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    const fetchTrend = async () => {
        try {
            const res = await statsApi.salesTrend(trendDays);
            if (res.success) {
                setTrendData(res.result || []);
            }
        } catch (error) {
            console.error(error);
        }
    };

    useEffect(() => {
        fetchStats();
    }, []);

    useEffect(() => {
        fetchTrend();
    }, [trendDays]);

    // 收入趋势折线图配置
    const lineConfig = {
        data: trendData,
        xField: 'date',
        yField: 'sales',
        point: { size: 4, shape: 'circle', style: { fill: '#10b981' } },
        line: { style: { stroke: '#10b981', lineWidth: 2 } },
        area: {
            style: {
                fill: 'linear-gradient(-90deg, rgba(16, 185, 129, 0.4) 0%, rgba(16, 185, 129, 0.05) 100%)',
            }
        },
        axis: { 
            y: { title: false, labelFormatter: (v: number) => `¥${v}` },
            x: { title: false }
        },
        animate: { enter: { type: 'fadeIn' } },
        theme: 'classicDark',
        height: 300,
    };

    // 订单量柱状图配置
    const columnConfig = {
        data: trendData,
        xField: 'date',
        yField: 'orders',
        colorField: 'date',
        label: {
            text: (d: { orders: number }) => d.orders.toString(),
            position: 'top' as const,
            style: { fill: 'rgba(255,255,255,0.7)' }
        },
        axis: { 
            y: { title: false },
            x: { title: false }
        },
        animate: { enter: { type: 'fadeIn' } },
        theme: 'classicDark',
        height: 300,
        legend: false as const,
    };

    return (
        <div>
            {/* 统计卡片 */}
            <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
                <Col xs={24} sm={8}>
                    <Card hoverable loading={loading}>
                        <Statistic 
                            title="总收入" 
                            value={stats.totalIncome || 0} 
                            precision={2} 
                            prefix={<DollarOutlined style={{ color: '#10b981' }} />}
                            suffix="元"
                            valueStyle={{ color: '#10b981' }}
                        />
                    </Card>
                </Col>
                <Col xs={24} sm={8}>
                    <Card hoverable loading={loading}>
                        <Statistic 
                            title="今日收入" 
                            value={stats.todayIncome || 0} 
                            precision={2} 
                            prefix={<RiseOutlined style={{ color: '#7c3aed' }} />}
                            suffix="元"
                            valueStyle={{ color: '#7c3aed' }}
                        />
                    </Card>
                </Col>
                <Col xs={24} sm={8}>
                    <Card hoverable loading={loading}>
                        <Statistic 
                            title="本月收入" 
                            value={stats.monthIncome || 0} 
                            precision={2} 
                            prefix={<FallOutlined style={{ color: '#f59e0b' }} />}
                            suffix="元"
                            valueStyle={{ color: '#f59e0b' }}
                        />
                    </Card>
                </Col>
            </Row>

            {/* 图表区域 */}
            <Row gutter={[16, 16]}>
                <Col xs={24} lg={14}>
                    <Card 
                        title="收入趋势" 
                        extra={
                            <Segmented 
                                options={[
                                    { label: '近7天', value: 7 },
                                    { label: '近30天', value: 30 }
                                ]} 
                                value={trendDays}
                                onChange={(v) => setTrendDays(v as number)}
                                size="small"
                            />
                        }
                        hoverable
                    >
                        {trendData.length > 0 ? (
                            <Line {...lineConfig} />
                        ) : (
                            <div style={{ height: 300, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                                暂无数据
                            </div>
                        )}
                    </Card>
                </Col>
                <Col xs={24} lg={10}>
                    <Card title="订单量统计" hoverable>
                        {trendData.length > 0 ? (
                            <Column {...columnConfig} />
                        ) : (
                            <div style={{ height: 300, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                                暂无数据
                            </div>
                        )}
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

export default FinanceStats;
