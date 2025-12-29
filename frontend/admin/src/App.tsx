import type { ReactElement } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import BasicLayout from './layouts/BasicLayout';
import Dashboard from './pages/Dashboard';
import ConfigList from './pages/system/ConfigList';
import SiteSettings from './pages/system/SiteSettings';
import UserList from './pages/system/UserList';
import RoleList from './pages/system/RoleList';
import MenuList from './pages/system/MenuList';
import DictList from './pages/system/DictList';
import NoticeList from './pages/system/NoticeList';
import ProductList from './pages/product/ProductList';
import CategoryList from './pages/product/CategoryList';
import BrandList from './pages/product/BrandList';
import OrderList from './pages/order/OrderList';
import MemberList from './pages/member/MemberList';
import CouponList from './pages/marketing/CouponList';
import AdList from './pages/marketing/AdList';
import PromotionList from './pages/marketing/PromotionList';
import SeckillList from './pages/marketing/SeckillList';
import MemberLevelList from './pages/member/MemberLevelList';
import HelpCategory from './pages/content/HelpCategory';
import HelpArticle from './pages/content/HelpArticle';
import MessageList from './pages/content/MessageList';
import FinanceList from './pages/finance/FinanceList';
import FinanceStats from './pages/finance/FinanceStats';
import StatsSales from './pages/stats/StatsSales';
import StatsProducts from './pages/stats/StatsProducts';
import StatsMembers from './pages/stats/StatsMembers';
import Profile from './pages/Profile';
import OnlineUser from './pages/monitor/OnlineUser';
import AccessLogList from './pages/monitor/AccessLogList';
import ChatManagement from './pages/ChatManagement';
import CacheManagement from './pages/system/CacheManagement';
import SmsRecordList from './pages/SmsRecordList';


// Simple wrapper to check authentication on every render
const RequireAuth = ({ children }: { children: ReactElement }) => {
  const token = localStorage.getItem('token');
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return children;
};

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        
        <Route path="/" element={
          <RequireAuth>
            <BasicLayout />
          </RequireAuth>
        }>
           {/* 首页仪表盘 */}
           <Route index element={<Dashboard />} />
           
           {/* 商品管理 */}
           <Route path="product/list" element={<ProductList />} />
           <Route path="product/category" element={<CategoryList />} />
           <Route path="product/brand" element={<BrandList />} />
           
           {/* 订单管理 */}
           <Route path="order/list" element={<OrderList />} />
           
           {/* 会员管理 */}
           <Route path="member/list" element={<MemberList />} />
           
           {/* 营销管理 */}
           <Route path="marketing/coupon" element={<CouponList />} />
           <Route path="marketing/ad" element={<AdList />} />
           
           {/* 系统管理 */}
           <Route path="system/site" element={<SiteSettings />} />
           <Route path="system/config" element={<ConfigList />} />
           <Route path="system/user" element={<UserList />} />
           <Route path="system/role" element={<RoleList />} />
           <Route path="system/menu" element={<MenuList />} />
           <Route path="system/dict" element={<DictList />} />
           <Route path="system/notice" element={<NoticeList />} />
           
           {/* 营销管理 */}
           <Route path="marketing/promotion" element={<PromotionList />} />
           <Route path="marketing/seckill" element={<SeckillList />} />
           <Route path="marketing/ad" element={<AdList />} />
           <Route path="marketing/advertisement" element={<AdList />} />
           <Route path="marketing/coupon" element={<CouponList />} />

           {/* 会员等级 */}
           <Route path="member/level" element={<MemberLevelList />} />
           
           {/* 内容管理 */}
           <Route path="content/help" element={<Navigate to="/content/help/category" replace />} />
           <Route path="content/help/category" element={<HelpCategory />} />
           <Route path="content/help/article" element={<HelpArticle />} />
           <Route path="content/message" element={<MessageList />} />
           
           {/* 财务管理 */}
           <Route path="finance" element={<Navigate to="/finance/list" replace />} />
           <Route path="finance/record" element={<Navigate to="/finance/list" replace />} />
           <Route path="finance/list" element={<FinanceList />} />
           <Route path="finance/stats" element={<FinanceStats />} />
           
           {/* 数据统计 */}
           <Route path="stats/sales" element={<StatsSales />} />
           <Route path="stats/products" element={<StatsProducts />} />
           <Route path="stats/members" element={<StatsMembers />} />
           
           <Route path="profile" element={<Profile />} />
           
           {/* 系统监控 */}
           <Route path="monitor/online" element={<OnlineUser />} />
           <Route path="monitor/log" element={<AccessLogList />} />
           <Route path="monitor/cache" element={<CacheManagement />} />
           <Route path="monitor/sms" element={<SmsRecordList />} />
           
           {/* 客服管理 */}
           <Route path="chat" element={<ChatManagement />} />
           <Route path="chat/list" element={<ChatManagement />} />
        </Route>
      </Routes>
    </Router>
  );
}

export default App;
