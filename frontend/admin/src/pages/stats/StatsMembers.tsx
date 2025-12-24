import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Statistic, Segmented } from 'antd';
import { UserOutlined, TeamOutlined, UserAddOutlined } from '@ant-design/icons';
import { Area, Pie } from '@ant-design/charts';
import { statsApi } from '../../services/api';

interface MemberStatsData {
    yesterdayNew: number;
    monthNew: number;
    total: number;
}

interface TrendItem {
    date: string;
    count: number;
}

const StatsMembers: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [data, setData] = useState<MemberStatsData>({ yesterdayNew: 0, monthNew: 0, total: 0 });
    const [trendData, setTrendData] = useState<TrendItem[]>([]);
    const [trendDays, setTrendDays] = useState<number>(7);

    const fetchStats = async () => {
        setLoading(true);
        try {
            const res = await statsApi.members({});
            if (res.success) {
                setData(res.result);
            }
        } catch (e) {
            console.error(e);
        } finally {
            setLoading(false);
        }
    };

    const fetchTrend = async () => {
        try {
            const res = await statsApi.memberTrend(trendDays);
            if (res.success) {
                setTrendData(res.result || []);
            }
        } catch (e) {
            console.error(e);
        }
    };

    useEffect(() => {
        fetchStats();
    }, []);

    useEffect(() => {
        fetchTrend();
    }, [trendDays]);

    // 会员增长趋势面积图配置
    const areaConfig = {
        data: trendData,
        xField: 'date',
        yField: 'count',
        style: {
            fill: 'linear-gradient(-90deg, rgba(245, 158, 11, 0.6) 0%, rgba(245, 158, 11, 0.1) 100%)',
        },
        line: { style: { stroke: '#f59e0b', lineWidth: 2 } },
        point: { size: 4, style: { fill: '#f59e0b', stroke: '#fff', lineWidth: 1 } },
        axis: { 
            y: { title: false },
            x: { title: false }
        },
        animate: { enter: { type: 'fadeIn' } },
        theme: 'classicDark',
        height: 280,
    };

    // 计算趋势总量用于饼图
    const totalNewMembers = trendData.reduce((sum, item) => sum + item.count, 0);
    const pieData = [
        { type: '新增会员', value: totalNewMembers },
        { type: '存量会员', value: Math.max(0, (data.total || 0) - totalNewMembers) }
    ];

    // 会员构成饼图配置
    const pieConfig = {
        data: pieData,
        angleField: 'value',
        colorField: 'type',
        radius: 0.8,
        innerRadius: 0.5,
        label: {
            text: (d: { type: string; value: number }) => `${d.type}: ${d.value}`,
            style: { fontSize: 12 },
        },
        legend: { position: 'bottom' as const },
        animate: { enter: { type: 'fadeIn' } },
        theme: 'classicDark',
        height: 280,
    };

    return (
        <div>
            {/* 统计卡片 */}
            <Card title="会员统计" loading={loading} style={{ marginBottom: 16 }}>
                <Row gutter={[24, 16]}>
                    <Col xs={24} sm={8}>
                        <Statistic 
                            title="昨日新增会员" 
                            value={data.yesterdayNew || 0} 
                            prefix={<UserAddOutlined style={{ color: '#10b981' }} />}
                            valueStyle={{ color: '#10b981' }}
                        />
                    </Col>
                    <Col xs={24} sm={8}>
                        <Statistic 
                            title="本月新增会员" 
                            value={data.monthNew || 0} 
                            prefix={<TeamOutlined style={{ color: '#7c3aed' }} />}
                            valueStyle={{ color: '#7c3aed' }}
                        />
                    </Col>
                    <Col xs={24} sm={8}>
                        <Statistic 
                            title="会员总数" 
                            value={data.total || 0}
                            prefix={<UserOutlined style={{ color: '#f59e0b' }} />}
                            valueStyle={{ color: '#f59e0b' }}
                        />
                    </Col>
                </Row>
            </Card>

            {/* 图表区域 */}
            <Row gutter={[16, 16]}>
                <Col xs={24} lg={14}>
                    <Card 
                        title="会员增长趋势" 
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
                            <Area {...areaConfig} />
                        ) : (
                            <div style={{ height: 280, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                                暂无数据
                            </div>
                        )}
                    </Card>
                </Col>
                <Col xs={24} lg={10}>
                    <Card title="会员构成" hoverable>
                        {data.total > 0 ? (
                            <Pie {...pieConfig} />
                        ) : (
                            <div style={{ height: 280, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'rgba(255,255,255,0.5)' }}>
                                暂无数据
                            </div>
                        )}
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

export default StatsMembers;
