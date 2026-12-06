import { Outlet } from 'react-router-dom';
import NavBar from './NavBar.jsx';

/**
 * 共用版面元件。
 * NavBar 永遠顯示，<Outlet /> 的位置會被巢狀路由對應的頁面取代。
 * @returns {JSX.Element} 包含導覽列與當前路由對應頁面的版面
 */
function Layout() {
  return (
    <div>
      <NavBar />
      <Outlet />
    </div>
  );
}

export default Layout;
