import React, { useState, useEffect } from 'react';
import { Layout, Menu, Button, Avatar, Dropdown, Space, ConfigProvider, theme, Breadcrumb } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import type { MenuProps } from 'antd';
import {
    MenuFoldOutlined,
    MenuUnfoldOutlined,
    DashboardOutlined,
    UserOutlined,
    ShoppingOutlined,
    FileTextOutlined,
    SettingOutlined,
    LogoutOutlined,
    AppstoreOutlined,
    TeamOutlined,
    ShopOutlined,
    SafetyCertificateOutlined,
    ToolOutlined,
    BarChartOutlined,
    WarningOutlined,
    MonitorOutlined // Added MonitorOutlined
} from '@ant-design/icons';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { logout, getAdminInfo } from '../services/auth';
import type { UserInfo } from '../services/auth';
import { motion, AnimatePresence } from 'framer-motion';

const { Header, Sider, Content } = Layout;

// 定义菜单数据类型
interface MenuData {
    id: number;
    parentId: number;
    menuName: string;
    menuType: string;
    path: string;
    icon?: string;
    children?: MenuData[];
}

const BasicLayout: React.FC = () => {
    const [collapsed, setCollapsed] = useState(false);
    const [userInfo, setUserInfo] = useState<UserInfo | null>(null);
    const [userInfoLoaded, setUserInfoLoaded] = useState(false); // 标记用户信息是否已加载
    const navigate = useNavigate();
    const location = useLocation();

    const [menuItems, setMenuItems] = useState<MenuProps['items']>([]);
    const [menuData, setMenuData] = useState<MenuData[]>([]); // 保存原始菜单数据
    const [openKeys, setOpenKeys] = useState<string[]>([]);
    
    // 根据路径查找菜单名称
    const getMenuNameByPath = (path: string, menus: MenuData[]): string | null => {
        for (const menu of menus) {
            if (menu.path === path) {
                return menu.menuName;
            }
            if (menu.children && menu.children.length > 0) {
                const found = getMenuNameByPath(path, menu.children);
                if (found) return found;
            }
        }
        return null;
    };
    
    // 生成面包屑项
    const getBreadcrumbItems = () => {
        const pathParts = location.pathname.split('/').filter(Boolean);
        const items = [{ title: '首页' }];
        
        let currentPath = '';
        for (const part of pathParts) {
            currentPath += '/' + part;
            // 优先从菜单数据中查找
            const menuName = getMenuNameByPath(currentPath, menuData);
            items.push({ title: menuName || part });
        }
        
        return items;
    };
    
    // 获取当前路径对应的选中key和需要展开的父级key
    const getSelectedAndOpenKeys = (pathname: string) => {
        const pathParts = pathname.split('/').filter(Boolean);
        const selectedKey = pathname;
        const openKeysList: string[] = [];
        
        // 构建所有可能的父级路径
        let currentPath = '';
        for (let i = 0; i < pathParts.length - 1; i++) {
            currentPath += '/' + pathParts[i];
            openKeysList.push(currentPath);
        }
        
        return { selectedKey, openKeys: openKeysList };
    };
    
    // 当路径变化时更新展开的菜单
    useEffect(() => {
        const { openKeys: newOpenKeys } = getSelectedAndOpenKeys(location.pathname);
        setOpenKeys(prev => {
            // 合并新的openKeys，保留已展开的
            const merged = [...new Set([...prev, ...newOpenKeys])];
            return merged;
        });
    }, [location.pathname]);
    
    // 处理菜单展开/收起
    const handleOpenChange = (keys: string[]) => {
        setOpenKeys(keys);
    };

    // 图标映射
    // eslint-disable-next-line react-hooks/exhaustive-deps
    const getIcon = (iconName: string) => {
        const icons: Record<string, React.ReactNode> = {
            'dashboard': <DashboardOutlined />,
            'user': <UserOutlined />,
            'shopping': <ShoppingOutlined />,
            'file': <FileTextOutlined />,
            'setting': <SettingOutlined />,
            'monitor': <MonitorOutlined />,
            'appstore': <AppstoreOutlined />,
            'team': <TeamOutlined />,
            'shop': <ShopOutlined />,
            'safety': <SafetyCertificateOutlined />,
            'tool': <ToolOutlined />,
            'bar-chart': <BarChartOutlined />,
            'warning': <WarningOutlined />
        };
        return icons[iconName] || <AppstoreOutlined />;
    };

    // 递归处理菜单
    // eslint-disable-next-line react-hooks/exhaustive-deps
    const renderMenu = (menus: any[]): MenuProps['items'] => {
        return menus
            .filter(item => item.menuType !== 'F') // 过滤掉按钮类型的菜单
            .map(item => {
                const menuItem: any = {
                    key: item.path || item.id,
                    icon: item.icon ? getIcon(item.icon) : undefined,
                    label: item.menuName || item.name,
                };
                if (item.children && item.children.length > 0) {
                    const children = renderMenu(item.children);
                    if (children && children.length > 0) {
                        menuItem.children = children;
                    } else {
                        menuItem.onClick = () => navigate(item.path);
                    }
                } else {
                    menuItem.onClick = () => navigate(item.path);
                }
                return menuItem;
            });
    };

    // 获取用户信息
    useEffect(() => {
        const fetchUserInfo = async () => {
            // 1. 先检查 token 是否存在
            const token = localStorage.getItem('token');
            if (!token) {
                console.log('未找到 token，跳转到登录页');
                navigate('/login', { replace: true });
                return;
            }

            // 2. 请求用户信息
            try {
                const res = await getAdminInfo();
                if (res.success && res.result) {
                    setUserInfo(res.result.userInfo);
                    localStorage.setItem('userInfo', JSON.stringify(res.result.userInfo));
                    
                    if (res.result.menus) {
                        setMenuData(res.result.menus); // 保存原始菜单数据
                        setMenuItems(renderMenu(res.result.menus));
                    }
                    // 3. 标记用户信息已加载完成
                    setUserInfoLoaded(true);
                } else {
                    // 请求失败，清除token并跳转登录
                    console.error('❌ getAdminInfo failed:', res);
                    localStorage.removeItem('token');
                    navigate('/login', { replace: true });
                }
            } catch (error) {
                console.error('❌ 获取用户信息失败', error);
                // 请求出错，清除token并跳转登录
                localStorage.removeItem('token');
                // 临时禁用跳转用于调试
                // navigate('/login', { replace: true });
            }
        };
        fetchUserInfo();
    }, [navigate]);

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    const userMenu: MenuProps = {
        items: [
            {
                key: 'profile',
                icon: <UserOutlined />,
                label: '个人中心',
                onClick: () => navigate('/profile'),
            },
            {
                type: 'divider',
            },
            {
                key: 'logout',
                icon: <LogoutOutlined />,
                label: '退出登录',
                onClick: handleLogout,
            },
        ],
    };

    return (
        <ConfigProvider
            locale={zhCN}
            theme={{
                algorithm: theme.darkAlgorithm,
                token: {
                    colorPrimary: '#7c3aed',
                    colorBgContainer: 'rgba(30, 41, 59, 0.8)',
                    colorBgElevated: 'rgba(30, 41, 59, 0.95)',
                    colorBorder: 'rgba(148, 163, 184, 0.15)',
                    colorText: '#f1f5f9',
                    colorTextSecondary: '#94a3b8',
                    borderRadius: 8,
                    fontFamily: 'Inter, -apple-system, Segoe UI, Roboto, Helvetica Neue, Arial, sans-serif',
                },
                components: {
                    Layout: {
                        siderBg: 'transparent',
                        headerBg: 'transparent',
                        bodyBg: 'transparent',
                    },
                    Menu: {
                        darkItemBg: 'transparent',
                        darkSubMenuItemBg: 'transparent',
                        darkItemSelectedBg: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)',
                        itemBorderRadius: 8,
                    },
                    Card: {
                        colorBgContainer: 'rgba(30, 41, 59, 0.8)',
                    },
                    Table: {
                        colorBgContainer: 'transparent',
                    }
                }
            }}
        >
            <Layout style={{ minHeight: '100vh', background: 'transparent' }}>
                <Sider 
                    trigger={null} 
                    collapsible 
                    collapsed={collapsed} 
                    width={256}
                    style={{ 
                        position: 'fixed',
                        height: '100vh',
                        left: 0,
                        zIndex: 100,
                        background: 'rgba(15, 23, 42, 0.98)',
                        borderRight: '1px solid rgba(148, 163, 184, 0.1)',
                    }}
                >
                    <div style={{ 
                        height: 64, 
                        display: 'flex', 
                        alignItems: 'center', 
                        justifyContent: 'center', 
                        fontSize: collapsed ? 16 : 20, 
                        fontWeight: 700, 
                        color: '#fff',
                        background: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)',
                        borderBottom: '1px solid rgba(148, 163, 184, 0.1)',
                        padding: '0 16px',
                        letterSpacing: '1px',
                    }}>
                        {collapsed ? '替换' : '替换'}
                    </div>
                    <div style={{ height: 'calc(100vh - 64px)', overflowY: 'auto', overflowX: 'hidden' }}>
                        <Menu
                            theme="dark"
                            mode="inline"
                            selectedKeys={[location.pathname]}
                            openKeys={openKeys}
                            onOpenChange={handleOpenChange}
                            style={{ background: 'transparent', border: 'none' }}
                            items={menuItems}
                        />
                    </div>
                </Sider>
                <Layout style={{ marginLeft: collapsed ? 80 : 256, transition: 'all 0.2s', background: 'transparent' }}>
                    <Header style={{ 
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        padding: '0 24px',
                        background: 'rgba(30, 41, 59, 0.95)',
                        backdropFilter: 'blur(15px)',
                        height: 64,
                        zIndex: 99,
                        borderBottom: '1px solid rgba(148, 163, 184, 0.1)',
                    }}>
                            <Space size={0}>
                                <Button
                                    type="text"
                                    icon={collapsed ? <MenuUnfoldOutlined style={{ color: '#94a3b8' }} /> : <MenuFoldOutlined style={{ color: '#94a3b8' }} />}
                                    onClick={() => setCollapsed(!collapsed)}
                                    className="header-icon-btn"
                                />
                                <div style={{ height: 24, width: 1, background: 'rgba(148, 163, 184, 0.3)', margin: '0 10px' }} />
                            </Space>

                            <Space size={15}>
                                <div style={{ height: 24, width: 1, background: 'rgba(148, 163, 184, 0.3)', margin: '0 5px' }} />
                                <Dropdown menu={userMenu}>
                                    <Space style={{ cursor: 'pointer', padding: '0 5px' }}>
                                        <Avatar 
                                            src={userInfo?.avatar} 
                                            icon={<UserOutlined />} 
                                            size="small"
                                            style={{ background: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)' }}
                                        />
                                        <span style={{ fontWeight: 500, color: '#f1f5f9' }}>{userInfo?.nickname || userInfo?.username}</span>
                                    </Space>
                                </Dropdown>
                            </Space>
                    </Header>
                    <Content style={{ margin: '24px 16px', minHeight: 280 }}>
                        <div style={{ marginBottom: 16 }}>
                             <Breadcrumb items={getBreadcrumbItems()} />
                        </div>
                        <AnimatePresence>
                            <motion.div
                                key={location.pathname}
                                initial={{ opacity: 0, y: 10 }}
                                animate={{ opacity: 1, y: 0 }}
                                transition={{ duration: 0.3 }}
                            >
                                {/* 传递 userInfoLoaded 状态给子组件 */}
                                <Outlet context={{ userInfoLoaded }} />
                            </motion.div>
                        </AnimatePresence>
                    </Content>
                </Layout>
            </Layout>
        </ConfigProvider>
    );
};

export default BasicLayout;
