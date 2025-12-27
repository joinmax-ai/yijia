import { useState, useEffect } from 'react';
import { NavBar, List, Switch, Dialog, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { logout } from '../api/auth';

const Settings = () => {
  const navigate = useNavigate();
  const [pushEnabled, setPushEnabled] = useState(true);

  useEffect(() => {
    // Load saved settings
    const saved = localStorage.getItem('pushEnabled');
    if (saved !== null) {
      setPushEnabled(saved === 'true');
    }
  }, []);

  const handlePushChange = (checked: boolean) => {
    setPushEnabled(checked);
    localStorage.setItem('pushEnabled', String(checked));
    Toast.show(checked ? '已开启消息推送' : '已关闭消息推送');
  };

  const handleClearCache = async () => {
    const result = await Dialog.confirm({
      content: '确定要清除缓存吗？这将清除本地存储的部分数据。',
    });
    if (result) {
      // Clear specific cache, not auth
      localStorage.removeItem('searchHistory');
      localStorage.removeItem('viewHistory');
      Toast.show('缓存已清除');
    }
  };

  const handleLogout = async () => {
    const result = await Dialog.confirm({
      content: '确定要退出登录吗？',
    });
    if (result) {
      try {
        await logout();
      } catch {
        // ignore
      } finally {
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
        navigate('/login');
      }
    }
  };

  const handleAbout = () => {
    Dialog.alert({
      title: '关于宜家商城',
      content: (
        <div style={{ textAlign: 'center', padding: '20px 0' }}>
          <div style={{ fontSize: 18, fontWeight: 'bold', marginBottom: 8 }}>宜家商城</div>
          <div style={{ color: '#999', fontSize: 12 }}>版本 1.0.0</div>
          <div style={{ color: '#999', fontSize: 12, marginTop: 16 }}>
            © 2025 YiJia Shopping
          </div>
        </div>
      ),
    });
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)} style={{ background: '#fff' }}>
        设置
      </NavBar>

      <div style={{ padding: '16px 12px' }}>
        {/* Account Settings */}
        <List header="账户设置" style={{ marginBottom: 12, borderRadius: 8, overflow: 'hidden' }}>
          <List.Item 
            onClick={() => navigate('/profile/edit')}
            arrow
          >
            个人信息
          </List.Item>
          <List.Item 
            onClick={() => navigate('/password/change')}
            arrow
          >
            修改密码
          </List.Item>
          <List.Item 
            onClick={() => navigate('/phone/bind')}
            arrow
          >
            绑定手机号
          </List.Item>
        </List>

        {/* Notification Settings */}
        <List header="通知设置" style={{ marginBottom: 12, borderRadius: 8, overflow: 'hidden' }}>
          <List.Item 
            extra={<Switch checked={pushEnabled} onChange={handlePushChange} />}
          >
            消息推送
          </List.Item>
        </List>

        {/* Other Settings */}
        <List header="其他" style={{ marginBottom: 12, borderRadius: 8, overflow: 'hidden' }}>
          <List.Item 
            onClick={handleClearCache}
            arrow
          >
            清除缓存
          </List.Item>
          <List.Item 
            onClick={handleAbout}
            arrow
          >
            关于我们
          </List.Item>
          <List.Item 
            onClick={() => navigate('/help')}
            arrow
          >
            帮助中心
          </List.Item>
        </List>

        {/* Logout */}
        <List style={{ borderRadius: 8, overflow: 'hidden' }}>
          <List.Item 
            onClick={handleLogout}
            arrow={false}
            style={{ textAlign: 'center' }}
          >
            <span style={{ color: '#ff4d4f' }}>退出登录</span>
          </List.Item>
        </List>
      </div>
    </div>
  );
};

export default Settings;
