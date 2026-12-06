import { Navigate } from 'react-router-dom';

// 簡易路由保護：這裡先用 localStorage 模擬「有沒有登入」，
// 真正的登入驗證（跟後端串接、Token）會在 unit-17 進一步完善。
function RequireAuth({ children }) {
  const isLoggedIn = Boolean(localStorage.getItem('mockUser'));

  if (!isLoggedIn) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

export default RequireAuth;
