import { render } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from './App.jsx';
import { AuthProvider } from './context/AuthContext.jsx';
import { CartProvider } from './context/CartContext.jsx';

/**
 * 測試用：把整個 App（含 Router/Auth/Cart）渲染在指定路徑。
 * @param {string} route 起始路徑
 * @returns {object} RTL render 結果
 */
export function renderApp(route = '/') {
  return render(
    <MemoryRouter initialEntries={[route]}>
      <AuthProvider><CartProvider><App /></CartProvider></AuthProvider>
    </MemoryRouter>
  );
}
