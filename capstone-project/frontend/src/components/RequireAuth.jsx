import { Link, Navigate, useLocation } from 'react-router-dom';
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
  if (admin && !isAdmin) {
    return (
      <section className="empty text-center py-5" role="alert">
        <h1 className="h3 fw-bold">403：你沒有管理員權限</h1>
        <p className="text-secondary">這個頁面只開放給管理員。你目前以一般會員登入，如需使用請改用管理員帳號。</p>
        <Link to="/" className="btn btn-primary">回商品列表</Link>
      </section>
    );
  }
  return children;
}
