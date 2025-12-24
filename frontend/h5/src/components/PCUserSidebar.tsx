import { Menu } from 'antd';
import { UserOutlined, UnorderedListOutlined, EnvironmentOutlined, GiftOutlined, QuestionCircleOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

interface Props {
    activeKey?: string;
}

const PCUserSidebar = ({ activeKey }: Props) => {
    const navigate = useNavigate();

    const menuItems = [
        {
            key: 'me',
            icon: <UserOutlined />,
            label: '个人中心',
            onClick: () => navigate('/me')
        },
        {
            key: 'order',
            icon: <UnorderedListOutlined />,
            label: '我的订单',
            onClick: () => navigate('/order/list')
        },
        {
            key: 'address',
            icon: <EnvironmentOutlined />,
            label: '收货地址',
            onClick: () => navigate('/address/list')
        },
        {
            key: 'coupon',
            icon: <GiftOutlined />,
            label: '我的优惠券',
            onClick: () => navigate('/coupon/mine')
        },
        {
            key: 'help',
            icon: <QuestionCircleOutlined />,
            label: '帮助中心',
            onClick: () => navigate('/help')
        },
    ];

    return (
        <div style={{ width: 250, background: '#fff', borderRadius: 8, marginRight: 20, minHeight: 600 }}>
             <div style={{ padding: '20px 24px', borderBottom: '1px solid #f0f0f0', fontSize: 16, fontWeight: 'bold' }}>
                 我的商城
             </div>
             <Menu
                mode="inline"
                selectedKeys={[activeKey || 'me']}
                style={{ borderRight: 0, padding: '8px 0' }}
                items={menuItems}
             />
        </div>
    );
};

export default PCUserSidebar;
