import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { shopApi } from '../api/shopApi.js';
import { TOKEN_KEY } from '../api/http.js';
import { isExpired } from '../utils/jwt.js';

/** 登入使用者資料存放 key（token 另存於 TOKEN_KEY）。 */
const USER_KEY = 'shop.user';

const AuthContext = createContext(null);

/**
 * 讀出 localStorage 中仍有效的登入狀態；token 過期就一併清掉。
 * @returns {{token:string|null,user:object|null}} 初始登入狀態
 */
function loadSession() {
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token || isExpired(token)) {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    return { token: null, user: null };
  }
  return { token, user: JSON.parse(localStorage.getItem(USER_KEY) || 'null') };
}

/**
 * 登入狀態 Provider：提供 user、login、logout、register，
 * 並監聽 http.js 在收到 401 時發出的 auth:expired 事件自動登出。
 * @param {{children: React.ReactNode}} props 子元件
 * @returns {JSX.Element} Provider
 */
export function AuthProvider({ children }) {
  const [session, setSession] = useState(loadSession);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setSession({ token: null, user: null });
  }, []);

  const login = useCallback(async (email, password) => {
    const { token, user } = await shopApi.login({ email, password });
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    setSession({ token, user });
    return user;
  }, []);

  useEffect(() => {
    window.addEventListener('auth:expired', logout);
    return () => window.removeEventListener('auth:expired', logout);
  }, [logout]);

  const value = useMemo(
    () => ({ ...session, isAdmin: session.user?.role === 'ADMIN', login, logout, register: shopApi.register }),
    [session, login, logout]
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

/**
 * 取得登入狀態的 Hook。
 * @returns {{user:object|null,token:string|null,isAdmin:boolean,login:Function,logout:Function,register:Function}} 登入狀態與動作
 */
export function useAuth() {
  return useContext(AuthContext);
}
