import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import PCLayout from './layouts/PCLayout';
import MobileLayout from './layouts/MobileLayout';
import Home from './pages/Home';
import Login from './pages/Login';
import Category from './pages/Category';
import Cart from './pages/Cart';
import User from './pages/User';
import ProductDetail from './pages/ProductDetail';
import ProductList from './pages/ProductList';
import AddressList from './pages/AddressList';
import AddressEdit from './pages/AddressEdit';
import OrderConfirm from './pages/OrderConfirm';
import Pay from './pages/Pay';
import Register from './pages/Register';
import OrderList from './pages/OrderList';
import OrderDetail from './pages/OrderDetail';
import Search from './pages/Search';
import FavoriteList from './pages/FavoriteList';
import Coupon from './pages/Coupon';
import MessageNotice from './pages/MessageNotice';
import Chat from './pages/Chat';
import ChatList from './pages/ChatList';
import ProfileEdit from './pages/ProfileEdit';
import HelpCenter from './pages/HelpCenter';
import Settings from './pages/Settings';
import ChangePassword from './pages/ChangePassword';
import BindPhone from './pages/BindPhone';
import ForgotPassword from './pages/ForgotPassword';
import { useState, useEffect } from 'react';

const getInitialIsMobile = () => {
    const userAgent = navigator.userAgent || navigator.vendor || (window as unknown as { opera: string }).opera;
    
    // 检测移动设备 User-Agent
    const isMobileUA = /android|iPad|iPhone|iPod|webOS|BlackBerry|IEMobile|Opera Mini/i.test(userAgent);
    
    // iOS 13+ Safari 默认请求桌面版网站，User-Agent 会伪装成 Mac
    // 需要通过其他方式检测：触摸事件、最大触摸点数、屏幕宽度
    const hasTouch = 'ontouchstart' in window || navigator.maxTouchPoints > 0;
    const isSmallScreen = window.innerWidth < 768;
    
    // MacOS 检测 (排除真正的 Mac 桌面)
    const isMacDesktop = /Macintosh/i.test(userAgent) && !hasTouch;
    
    // 如果 UA 表明是移动设备，直接返回 true
    if (isMobileUA) return true;
    
    // 如果是触摸设备且屏幕较小，认为是移动设备（包括 iOS 13+ iPad/iPhone）
    if (hasTouch && isSmallScreen && !isMacDesktop) return true;
    
    // 最后根据屏幕宽度判断
    return isSmallScreen;
};

function App() {
  const [isMobile, setIsMobile] = useState(getInitialIsMobile());

  useEffect(() => {
     const checkMobile = () => {
         setIsMobile(getInitialIsMobile());
     };
     window.addEventListener('resize', checkMobile);
     return () => window.removeEventListener('resize', checkMobile);
  }, []);

  return (
    <Router>
      <Routes>
        <Route path="/" element={isMobile ? <MobileLayout /> : <PCLayout />}>
          <Route index element={<Home />} />
          <Route path="category" element={<Category />} />
          <Route path="cart" element={<Cart />} />
          <Route path="me" element={<User />} />
          <Route path="/product/:id" element={<ProductDetail />} />
          <Route path="/product/list" element={<ProductList />} />
          <Route path="/address/list" element={<AddressList />} />
          <Route path="/address/add" element={<AddressEdit />} />
          <Route path="/address/edit/:id" element={<AddressEdit />} />
          <Route path="/order/confirm" element={<OrderConfirm />} />
          <Route path="/pay" element={<Pay />} />
          <Route path="/order/list" element={<OrderList />} />
          <Route path="/order/detail/:id" element={<OrderDetail />} />
          <Route path="/search" element={<Search />} />
          <Route path="/favorite" element={<FavoriteList />} />
          <Route path="/coupon" element={<Coupon />} />
          <Route path="/message" element={<MessageNotice />} />
          <Route path="/message" element={<MessageNotice />} />
          <Route path="/chat" element={<Chat />} />
          <Route path="/chat-list" element={<ChatList />} />
          <Route path="/profile/edit" element={<ProfileEdit />} />
          <Route path="/help" element={<HelpCenter />} />
          <Route path="/settings" element={<Settings />} />
          <Route path="/password/change" element={<ChangePassword />} />
          <Route path="/phone/bind" element={<BindPhone />} />
        </Route>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        {/* Fallback or specific routes */}
      </Routes>
    </Router>
  );
}

export default App;
