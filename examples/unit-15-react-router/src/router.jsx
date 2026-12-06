import { createBrowserRouter } from 'react-router-dom';
import Layout from './components/Layout.jsx';
import RequireAuth from './components/RequireAuth.jsx';
import TodoListPage from './pages/TodoListPage.jsx';
import TodoDetailPage from './pages/TodoDetailPage.jsx';
import LoginPage from './pages/LoginPage.jsx';

// 巢狀路由：Layout（共用 NavBar）是父層，底下的頁面透過 <Outlet /> 渲染。
// 清單頁／詳細頁包在 RequireAuth 裡，未登入會被導回 /login。
export const router = createBrowserRouter([
  {
    path: '/',
    element: <Layout />,
    children: [
      {
        index: true,
        element: (
          <RequireAuth>
            <TodoListPage />
          </RequireAuth>
        ),
      },
      {
        path: 'todos/:id',
        element: (
          <RequireAuth>
            <TodoDetailPage />
          </RequireAuth>
        ),
      },
      { path: 'login', element: <LoginPage /> },
    ],
  },
]);
