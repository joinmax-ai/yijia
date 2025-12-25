import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import PCLayout from './layouts/PCLayout';
import MobileLayout from './layouts/MobileLayout';
import Home from './pages/Home';
import Login from './pages/Login';
import Category from './pages/Category';
import Cart from './pages/Cart';
import User from './pages/User';
import ProductDetail from './pages/ProductDetail';
import AddressList from './pages/AddressList';
import AddressEdit from './pages/AddressEdit';
import OrderConfirm from './pages/OrderConfirm';
import Pay from './pages/Pay';
import Register from './pages/Register';
import OrderList from './pages/OrderList';
import Search from './pages/Search';
import FavoriteList from './pages/FavoriteList';
import Coupon from './pages/Coupon';
import MessageNotice from './pages/MessageNotice';
import Chat from './pages/Chat';
import { useState, useEffect } from 'react';

const getInitialIsMobile = () => {
    const userAgent = navigator.userAgent || navigator.vendor || (window as unknown as { opera: string }).opera;
    const isMobileDevice = /android|iPad|iPhone|iPod/i.test(userAgent);
    if (isMobileDevice) return true;
    return window.innerWidth < 768;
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
          <Route path="/address/list" element={<AddressList />} />
          <Route path="/address/add" element={<AddressEdit />} />
          <Route path="/address/edit/:id" element={<AddressEdit />} />
          <Route path="/order/confirm" element={<OrderConfirm />} />
          <Route path="/pay" element={<Pay />} />
          <Route path="/order/list" element={<OrderList />} />
          <Route path="/search" element={<Search />} />
          <Route path="/favorite" element={<FavoriteList />} />
          <Route path="/coupon" element={<Coupon />} />
          <Route path="/message" element={<MessageNotice />} />
          <Route path="/chat" element={<Chat />} />
        </Route>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        {/* Fallback or specific routes */}
      </Routes>
    </Router>
  );
}

export default App;
