import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

/**
 * 路由守衛：未登入導向 /login（並記住原本要去的頁面）；
 * 指定 admin 時，非 ADMIN 顯示 403 畫面。
 * 注意：這只是 UX，真正的授權由後端判斷。
 * @param {{admin?: boolean, children: React.ReactNode}} props admin 為 true 需管理員
 * @returns {JSX.Element} 子元件、導向或 403 畫面
 */
export default function RequireAuth({ admin = false, children }) {
  const { user, isAdmin } = useAuth();
  const location = useLocation();
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (admin && !isAdmin) return <p className="alert error" role="alert">403：你沒有管理員權限</p>;
  return children;
}
