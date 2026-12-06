import { Navigate } from 'react-router-dom';

/**
 * 簡易路由保護元件（Route Guard）。
 * 這裡先用 localStorage 模擬「有沒有登入」，若未登入則導回 /login；
 * 真正的登入驗證（跟後端串接、Token）會在 unit-17 進一步完善。
 * @param {Object} props
 * @param {React.ReactNode} props.children - 登入後才允許顯示的內容
 * @returns {JSX.Element} 已登入時回傳 children，未登入時導向 /login
 */
function RequireAuth({ children }) {
  const isLoggedIn = Boolean(localStorage.getItem('mockUser'));

  if (!isLoggedIn) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

export default RequireAuth;
