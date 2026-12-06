import { Link, useNavigate } from 'react-router-dom';

function NavBar() {
  // useNavigate：在程式邏輯裡（不是點擊 <Link>）觸發跳頁，例如這裡的「登出」按鈕
  const navigate = useNavigate();
  const isLoggedIn = Boolean(localStorage.getItem('mockUser'));

  function handleLogout() {
    localStorage.removeItem('mockUser');
    navigate('/login');
  }

  return (
    <nav style={{ display: 'flex', gap: '1rem', padding: '1rem', background: '#2d3436' }}>
      {/* <Link> 不會整頁刷新，交給前端路由處理畫面切換 */}
      <Link to="/" style={{ color: 'white' }}>待辦清單</Link>
      {isLoggedIn ? (
        <button onClick={handleLogout} style={{ marginLeft: 'auto' }}>登出</button>
      ) : (
        <Link to="/login" style={{ color: 'white', marginLeft: 'auto' }}>登入</Link>
      )}
    </nav>
  );
}

export default NavBar;
