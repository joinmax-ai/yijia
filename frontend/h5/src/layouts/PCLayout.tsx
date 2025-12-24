import { Layout, Input, Dropdown } from 'antd';
import { 
  AppstoreOutlined,
  ShoppingCartOutlined
} from '@ant-design/icons';
import { Outlet, useNavigate, Link } from 'react-router-dom';
import { useState, useEffect } from 'react';
import { getHomeIndex } from '../api/home';
import { getSiteInfo } from '../api/site';
import { getHotKeywords } from '../api/hotsearch';

const { Content, Footer } = Layout;
const { Search } = Input;

interface SiteInfo {
    siteName: string;
    logo: string;
    siteDesc: string;
    copyright: string;
}

const PCLayout = () => {
    const navigate = useNavigate();
    const token = localStorage.getItem('token');
    const [categories, setCategories] = useState<any[]>([]);
    const [siteInfo, setSiteInfo] = useState<SiteInfo>({
        siteName: '商城',
        logo: '',
        siteDesc: '',
        copyright: 'Copyright © 2024 All Rights Reserved.'
    });
    const [hotKeywords, setHotKeywords] = useState<string[]>([]);
    const [productCount, setProductCount] = useState<number>(0);

    useEffect(() => {
        // Fetch categories for the nav dropdown
        getHomeIndex().then((res: any) => {
            const data = res.result || res.data || res;
            if (data && data.categories) {
                setCategories(data.categories);
            }
        }).catch(err => console.error(err));

        // Fetch site info
        getSiteInfo().then((res: unknown) => {
            const data = (res as { result?: SiteInfo; data?: SiteInfo }).result || (res as { data?: SiteInfo }).data || res;
            if (data) {
                setSiteInfo(data as SiteInfo);
            }
        }).catch(err => console.error(err));

        // Fetch hot keywords and product count
        getHotKeywords(6).then((res: unknown) => {
            const data = res as { keywords?: string[]; productCount?: number };
            if (data.keywords) {
                setHotKeywords(data.keywords);
            }
            if (data.productCount) {
                setProductCount(data.productCount);
            }
        }).catch(err => console.error(err));
    }, []);

    const handleSearch = (value: string) => {
        navigate(`/search?q=${value}`);
    };

    const menuProps = {
        items: categories.map((c: any) => ({
            key: c.id || c.code,
            label: c.name,
            onClick: () => navigate(`/category?id=${c.id}`)
        }))
    };

    return (
        <Layout style={{ minHeight: '100vh', background: '#f5f5f5' }}>
            {/* Top Bar */}
            <div style={{ background: '#f5f5f5', borderBottom: '1px solid #eee', fontSize: 12, color: '#666' }}>
                <div style={{ width: 1200, margin: '0 auto', display: 'flex', justifyContent: 'space-between', padding: '6px 0' }}>
                    <div style={{ display: 'flex', gap: 16 }}>
                        {token ? (
                            <>
                                <span>欢迎回来，User</span>
                                <span style={{ cursor: 'pointer' }} onClick={() => {
                                    localStorage.removeItem('token');
                                    navigate('/login');
                                }}>退出</span>
                            </>
                        ) : (
                            <>
                                <Link to="/login" style={{ color: '#ff4400' }}>亲，请登录</Link>
                                <Link to="/register" style={{ color: '#666' }}>免费注册</Link>
                            </>
                        )}
                    </div>
                    <div style={{ display: 'flex', gap: 16 }}>
                        <Link to="/order/list" style={{ color: '#666' }}>我的订单</Link>
                        <Link to="/cart" style={{ color: '#666' }}>
                            <ShoppingCartOutlined /> 购物车
                        </Link>
                        <Link to="/help" style={{ color: '#666' }}>帮助中心</Link>
                    </div>
                </div>
            </div>

            {/* Header: Logo & Search */}
            <div style={{ background: '#fff', padding: '24px 0' }}>
                <div style={{ width: 1200, margin: '0 auto', display: 'flex', alignItems: 'center' }}>
                    {/* Logo */}
                    <div style={{ width: 240, fontSize: 32, fontWeight: 'bold', color: '#ff4400', cursor: 'pointer' }} onClick={() => navigate('/')}>
                        {siteInfo.logo ? <img src={siteInfo.logo} alt={siteInfo.siteName} style={{ height: 40 }} /> : siteInfo.siteName}
                    </div>
                    
                    {/* Search */}
                    <div style={{ flex: 1, paddingLeft: 60, paddingRight: 100 }}>
                        <Search
                            placeholder={`搜索商品，共${productCount > 10000 ? Math.floor(productCount/10000) + '万' : productCount}款好物`}
                            enterButton="搜索"
                            size="large"
                            onSearch={handleSearch}
                            style={{ 
                                '--ant-primary-color': '#ff4400',
                                '--ant-primary-color-hover': '#ff6600',
                            } as React.CSSProperties}
                        />
                         <div style={{ marginTop: 8, fontSize: 12, color: '#999', display: 'flex', gap: 12 }}>
                            {hotKeywords.length > 0 ? (
                                hotKeywords.slice(0, 6).map((kw, idx) => (
                                    <span 
                                        key={idx} 
                                        style={{ cursor: 'pointer' }}
                                        onClick={() => navigate(`/search?q=${encodeURIComponent(kw)}`)}
                                    >
                                        {kw}
                                    </span>
                                ))
                            ) : (
                                <>
                                    <span>新款连衣裙</span>
                                    <span>四件套</span>
                                    <span>潮流T恤</span>
                                </>
                            )}
                         </div>
                    </div>

                    {/* QR Code / Ad Placeholder */}
                    <div style={{ width: 100, textAlign: 'center' }}>
                         <div style={{ border: '1px solid #eee', padding: 4 }}>
                             <div style={{ width: 80, height: 80, background: '#eee', lineHeight: '80px', fontSize: 12 }}>手机逛</div>
                         </div>
                    </div>
                </div>
            </div>

            {/* Navigation */}
            <div style={{ background: '#fff', borderBottom: '2px solid #ff4400' }}>
                 <div style={{ width: 1200, margin: '0 auto', display: 'flex' }}>
                     <Dropdown menu={menuProps}>
                        <div style={{ 
                            width: 200, 
                            background: '#ff4400', 
                            color: '#fff', 
                            textAlign: 'center', 
                            height: 40, 
                            lineHeight: '40px',
                            fontWeight: 'bold',
                            fontSize: 16,
                            cursor: 'pointer'
                        }}>
                             <AppstoreOutlined style={{ marginRight: 8 }} />
                             全部分类
                        </div>
                     </Dropdown>
                     <div style={{ display: 'flex', flex: 1, height: 40, alignItems: 'center', paddingLeft: 20, gap: 32, fontSize: 16, fontWeight: 500 }}>
                         <Link to="/" style={{ color: '#ff4400' }}>首页</Link>
                         <Link to="/category" style={{ color: '#333' }}>分类</Link>
                         <Link to="/cart" style={{ color: '#333' }}>购物车</Link>
                         <Link to="/me" style={{ color: '#333' }}>我的</Link>
                     </div>
                 </div>
            </div>

            <Content style={{ width: 1200, margin: '20px auto', minHeight: 400 }}>
                <Outlet />
            </Content>

            <Footer style={{ textAlign: 'center', background: '#fff', marginTop: 40 }}>
                <div style={{ marginBottom: 16 }}>
                    <Link to="/about" style={{ margin: '0 10px', color: '#666' }}>关于我们要</Link> |
                    <Link to="/contact" style={{ margin: '0 10px', color: '#666' }}>联系我们</Link> |
                    <Link to="/jobs" style={{ margin: '0 10px', color: '#666' }}>人才招聘</Link> |
                    <Link to="/merchant" style={{ margin: '0 10px', color: '#666' }}>商家入驻</Link>
                </div>
                <div>
                     {siteInfo.copyright}
                </div>
            </Footer>
        </Layout>
    );
};

export default PCLayout;
