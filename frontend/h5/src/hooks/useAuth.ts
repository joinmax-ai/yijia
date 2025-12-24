import { useState } from 'react';

interface UserInfo {
  id: number;
  username: string;
  nickname: string;
  avatar: string;
  [key: string]: any;
}

export const useAuth = () => {
  const [token, setToken] = useState<string | null>(localStorage.getItem('token'));
  const [user, setUser] = useState<UserInfo | null>(() => {
    const savedUser = localStorage.getItem('user');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const login = (token: string, userInfo: UserInfo) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(userInfo));
    setToken(token);
    setUser(userInfo);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToken(null);
    setUser(null);
    // Optional: Refresh or redirect logic could be handled here or by the caller
  };

  return {
    isLoggedIn: !!token,
    token,
    user,
    login,
    logout
  };
};
