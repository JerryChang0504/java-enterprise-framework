import { Outlet } from 'react-router-dom';
import NavBar from './NavBar.jsx';

// 共用版面：NavBar 永遠顯示，<Outlet /> 的位置會被巢狀路由對應的頁面取代。
function Layout() {
  return (
    <div>
      <NavBar />
      <Outlet />
    </div>
  );
}

export default Layout;
