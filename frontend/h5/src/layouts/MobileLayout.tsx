import { TabBar } from 'antd-mobile';
import {
  AppOutline,
  ShopbagOutline,
  UnorderedListOutline,
  UserOutline,
} from 'antd-mobile-icons';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';

const MobileLayout = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { pathname } = location;

  const setRouteActive = (value: string) => {
    navigate(value);
  };

  const tabs = [
    {
      key: '/',
      title: '首页',
      icon: <AppOutline />,
    },
    {
      key: '/category',
      title: '分类',
      icon: <UnorderedListOutline />,
    },
    {
      key: '/cart',
      title: '购物车',
      icon: <ShopbagOutline />,
    },
    {
      key: '/me',
      title: '我的',
      icon: <UserOutline />,
    },
  ];

  return (
    <div className="app">
      <div className="top">
        <Outlet />
      </div>
      {tabs.some(tab => tab.key === pathname) && (
        <div className="bottom">
          <TabBar activeKey={pathname} onChange={value => setRouteActive(value)}>
            {tabs.map(item => (
              <TabBar.Item key={item.key} icon={item.icon} title={item.title} />
            ))}
          </TabBar>
        </div>
      )}
      <style>{`
        .app {
          height: 100vh;
          display: flex;
          flex-direction: column;
          background: #f5f5f5;
          max-width: 500px;
          margin: 0 auto;
          box-shadow: 0 0 20px rgba(0,0,0,0.1);
          position: relative;
        }
        .top {
          flex: 1;
          overflow-y: scroll;
          background: #fff;
        }
        .bottom {
          border-top: solid 1px var(--adm-color-border);
          background: #fff;
        }
        body {
            background-color: #f0f2f5;
        }
      `}</style>
    </div>
  );
};

export default MobileLayout;
