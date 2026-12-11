import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { renderApp } from './testUtils.jsx';
import { resetMockDb } from './api/mockAdapter.js';
import { errorMessage } from './api/http.js';
import ErrorBoundary from './components/ErrorBoundary.jsx';

beforeEach(() => resetMockDb());

describe('errorMessage：各種失敗轉成使用者看得懂的一句話', () => {
  it('連不到伺服器（沒有 response）', () => {
    expect(errorMessage(new Error('Network Error'))).toContain('無法連線到伺服器');
  });
  it('5xx 顯示通用訊息與追蹤碼，不顯示內部細節', () => {
    const msg = errorMessage({ response: { status: 500, data: { traceId: 'abc12345', message: 'NullPointer...' }, headers: {} } });
    expect(msg).toContain('追蹤碼 abc12345');
    expect(msg).not.toContain('NullPointer');
  });
  it('4xx 顯示後端的 message', () => {
    expect(errorMessage({ response: { status: 409, data: { message: '庫存不足' }, headers: {} } })).toBe('庫存不足');
  });
});

describe('頁面上的錯誤畫面', () => {
  it('連不到伺服器：商品列表顯示錯誤提示', async () => {
    localStorage.setItem('mock.fail', 'network');
    renderApp('/');
    expect(await screen.findByRole('alert')).toHaveTextContent('無法連線到伺服器');
  });
  it('後端 500：登入頁顯示追蹤碼', async () => {
    localStorage.setItem('mock.fail', '500');
    renderApp('/login');
    const user = userEvent.setup();
    await user.type(screen.getByLabelText('Email'), 'user@demo.com');
    await user.type(screen.getByLabelText('密碼'), 'user1234');
    await user.click(screen.getByRole('button', { name: '登入' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('追蹤碼 a1b2c3d4');
  });
});

describe('ErrorBoundary', () => {
  it('子元件渲染時丟出例外 → 顯示備援畫面而不是整頁空白', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    function Bomb() {
      throw new Error('boom');
    }
    render(<ErrorBoundary><Bomb /></ErrorBoundary>);
    expect(screen.getByRole('alert')).toHaveTextContent('糟糕，畫面出錯了');
    expect(screen.getByRole('button', { name: '重新整理' })).toBeInTheDocument();
    vi.restoreAllMocks();
  });
  it('沒有錯誤時照常顯示子畫面', () => {
    render(<ErrorBoundary><p>正常內容</p></ErrorBoundary>);
    expect(screen.getByText('正常內容')).toBeInTheDocument();
  });
});

describe('版本資訊', () => {
  it('頁尾顯示前端版本與（假）後端版本', async () => {
    renderApp('/');
    const box = await screen.findByTestId('version-info');
    expect(box).toHaveTextContent(/前端 v\d+\.\d+\.\d+/);
    expect(await screen.findByText(/後端 vmock/)).toBeInTheDocument();
  });
  it('後端連不上時頁尾顯示「無法取得」，頁面不受影響', async () => {
    localStorage.setItem('mock.fail', 'network');
    renderApp('/');
    expect(await screen.findByText(/後端 無法取得/)).toBeInTheDocument();
  });
});
