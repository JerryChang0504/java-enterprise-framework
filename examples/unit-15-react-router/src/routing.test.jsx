// 路由與路由保護測試（Vitest + React Testing Library + MemoryRouter）：流程說明見 ../TESTING.md
import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it } from 'vitest';
import RequireAuth from './components/RequireAuth.jsx';
import LoginPage from './pages/LoginPage.jsx';
import TodoDetailPage from './pages/TodoDetailPage.jsx';
import TodoListPage from './pages/TodoListPage.jsx';

/**
 * 用記憶體路由渲染一組和 router.jsx 相同結構的路由（不需要真的瀏覽器網址列）。
 *
 * @param {string} path 起始路徑
 */
function renderAt(path) {
  render(
    <MemoryRouter initialEntries={[path]}>
      <Routes>
        <Route path="/" element={<RequireAuth><TodoListPage /></RequireAuth>} />
        <Route path="/todos/:id" element={<RequireAuth><TodoDetailPage /></RequireAuth>} />
        <Route path="/login" element={<LoginPage />} />
      </Routes>
    </MemoryRouter>,
  );
}

beforeEach(() => {
  localStorage.clear();
});

describe('路由保護（RequireAuth）', () => {
  it('未登入進入首頁會被導向登入頁', () => {
    renderAt('/');
    expect(screen.getByRole('heading', { name: '登入' })).toBeInTheDocument();
  });

  it('已登入可以看到待辦清單', () => {
    localStorage.setItem('mockUser', 'tester');
    renderAt('/');
    expect(screen.getByRole('heading', { name: '待辦清單' })).toBeInTheDocument();
  });
});

describe('登入頁', () => {
  it('輸入帳號登入後，帳號存進 localStorage 並導回清單', () => {
    renderAt('/login');
    fireEvent.change(screen.getByPlaceholderText(/輸入任意帳號/), { target: { value: ' jerry ' } });
    fireEvent.click(screen.getByRole('button', { name: '登入' }));

    expect(localStorage.getItem('mockUser')).toBe('jerry');
    expect(screen.getByRole('heading', { name: '待辦清單' })).toBeInTheDocument();
  });

  it('帳號空白時不會登入（邊界情況）', () => {
    renderAt('/login');
    fireEvent.click(screen.getByRole('button', { name: '登入' }));
    expect(localStorage.getItem('mockUser')).toBeNull();
  });
});

describe('動態路由 /todos/:id', () => {
  it('依網址上的 id 顯示對應的待辦詳細內容', () => {
    localStorage.setItem('mockUser', 'tester');
    renderAt('/todos/2');
    expect(screen.getByRole('heading', { name: '練習動態路由參數' })).toBeInTheDocument();
  });

  it('id 不存在時顯示「找不到這筆待辦事項」', () => {
    localStorage.setItem('mockUser', 'tester');
    renderAt('/todos/999');
    expect(screen.getByText(/找不到這筆待辦事項/)).toBeInTheDocument();
  });
});
