import { beforeEach, describe, expect, it } from 'vitest';
import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { renderApp } from './testUtils.jsx';
import { resetMockDb } from './api/mockAdapter.js';
import { shopApi } from './api/shopApi.js';
import { TOKEN_KEY } from './api/http.js';

/**
 * 在畫面上完成登入。
 * @param {string} email 帳號
 * @param {string} password 密碼
 */
async function loginViaUi(email, password) {
  const user = userEvent.setup();
  await user.type(screen.getByLabelText('Email'), email);
  await user.type(screen.getByLabelText('密碼'), password);
  await user.click(screen.getByRole('button', { name: '登入' }));
  return user;
}

beforeEach(() => resetMockDb());

describe('商品列表與詳情（公開頁面）', () => {
  it('列表只顯示上架商品，下架商品不出現', async () => {
    renderApp('/');
    expect(await screen.findByText('手沖咖啡豆 200g')).toBeInTheDocument();
    expect(screen.queryByText(/已下架/)).not.toBeInTheDocument();
  });
  it('關鍵字搜尋只留下符合的商品', async () => {
    renderApp('/');
    const user = userEvent.setup();
    await screen.findByText('手沖咖啡豆 200g');
    await user.type(screen.getByLabelText('搜尋商品'), '托特');
    await user.click(screen.getByRole('button', { name: '搜尋' }));
    expect(await screen.findByText('帆布托特包')).toBeInTheDocument();
    await waitFor(() => expect(screen.queryByText('手沖咖啡豆 200g')).not.toBeInTheDocument());
  });
  it('售完商品的「加入購物車」按鈕為 disabled', async () => {
    renderApp('/');
    await screen.findByText('限量聯名筆記本');
    const card = screen.getByText('限量聯名筆記本').closest('article');
    expect(card.querySelector('button')).toBeDisabled();
  });
  it('詳情頁找不到商品時顯示 404 訊息', async () => {
    renderApp('/products/999');
    expect(await screen.findByRole('alert')).toHaveTextContent('找不到商品');
  });
});

describe('登入與路由守衛（JWT）', () => {
  it('未登入進 /orders 會被導向登入頁', async () => {
    renderApp('/orders');
    expect(await screen.findByRole('heading', { name: '登入' })).toBeInTheDocument();
  });
  it('表單驗證：Email 格式錯誤不會呼叫 API', async () => {
    renderApp('/login');
    await loginViaUi('abc', '123456');
    expect(await screen.findByRole('alert')).toHaveTextContent('請輸入正確的 Email');
    expect(localStorage.getItem(TOKEN_KEY)).toBeNull();
  });
  it('登入失敗（密碼錯）顯示後端訊息，不存 token', async () => {
    renderApp('/login');
    await loginViaUi('user@demo.com', 'wrong-password');
    expect(await screen.findByRole('alert')).toHaveTextContent('Email 或密碼錯誤');
    expect(localStorage.getItem(TOKEN_KEY)).toBeNull();
  });
  it('登入成功：存入 token、導覽列顯示姓名與「我的訂單」', async () => {
    renderApp('/login');
    await loginViaUi('user@demo.com', 'user1234');
    expect(await screen.findByText('我的訂單')).toBeInTheDocument();
    expect(localStorage.getItem(TOKEN_KEY)).toMatch(/^.+\..+\..+$/);
    expect(screen.queryByText('後台')).not.toBeInTheDocument();
  });
  it('一般 USER 直接進 /admin/products 會看到 403', async () => {
    const { token, user } = await shopApi.login({ email: 'user@demo.com', password: 'user1234' });
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem('shop.user', JSON.stringify(user));
    renderApp('/admin/products');
    expect(await screen.findByRole('alert')).toHaveTextContent('403');
  });
  it('ADMIN 登入後導覽列出現「後台」', async () => {
    renderApp('/login');
    await loginViaUi('admin@demo.com', 'admin1234');
    expect(await screen.findByText('後台')).toBeInTheDocument();
  });
  it('無效或過期的 token 啟動時會被清掉（視為未登入）', async () => {
    localStorage.setItem(TOKEN_KEY, 'bad.token.value');
    renderApp('/');
    await screen.findByText('手沖咖啡豆 200g');
    expect(screen.getByRole('link', { name: '登入' })).toBeInTheDocument();
    expect(localStorage.getItem(TOKEN_KEY)).toBeNull();
  });
});

describe('購物車與結帳', () => {
  it('加入購物車後徽章與合計更新', async () => {
    renderApp('/');
    const user = userEvent.setup();
    await screen.findByText('手沖咖啡豆 200g');
    const btn = screen.getByText('手沖咖啡豆 200g').closest('article').querySelector('button');
    await user.click(btn);
    await user.click(btn);
    expect(screen.getByTestId('cart-count')).toHaveTextContent('2');
    await user.click(screen.getByRole('link', { name: /購物車/ }));
    expect(screen.getByTestId('cart-total')).toHaveTextContent('960');
  });
  it('完整流程：登入 → 加入 → 結帳 → 訂單頁看到訂單且購物車清空', async () => {
    renderApp('/login');
    const user = await loginViaUi('user@demo.com', 'user1234');
    await screen.findByText('我的訂單');
    await user.click(screen.getByRole('link', { name: '商品' }));
    await screen.findByText('帆布托特包');
    await user.click(screen.getByText('帆布托特包').closest('article').querySelector('button'));
    await user.click(screen.getByRole('link', { name: /購物車/ }));
    await user.click(screen.getByRole('button', { name: '結帳' }));
    expect(await screen.findByText('下單成功！')).toBeInTheDocument();
    expect(await screen.findByText(/訂單 #1/)).toBeInTheDocument();
    expect(screen.getByTestId('cart-count')).toHaveTextContent('0');
  });
  it('庫存不足（409）：顯示訊息、購物車保留、不建立訂單', async () => {
    renderApp('/login');
    const user = await loginViaUi('user@demo.com', 'user1234');
    await screen.findByText('我的訂單');
    await user.click(screen.getByRole('link', { name: '商品' }));
    await screen.findByText('不鏽鋼保溫杯');
    await user.click(screen.getByText('不鏽鋼保溫杯').closest('article').querySelector('button'));
    await user.click(screen.getByRole('link', { name: /購物車/ }));
    // 在前端加入購物車之後，別人先買走了庫存
    const token = localStorage.getItem(TOKEN_KEY);
    expect(token).toBeTruthy();
    await shopApi.createOrder({ items: [{ productId: 3, quantity: 3 }] });
    await user.click(screen.getByRole('button', { name: '結帳' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('庫存不足');
    expect(screen.getByTestId('cart-count')).toHaveTextContent('1');
    expect(await shopApi.listOrders()).toHaveLength(1); // 只有「別人」那一筆
  });
  it('未登入按結帳 → 導向登入頁', async () => {
    renderApp('/');
    const user = userEvent.setup();
    await screen.findByText('帆布托特包');
    await user.click(screen.getByText('帆布托特包').closest('article').querySelector('button'));
    await user.click(screen.getByRole('link', { name: /購物車/ }));
    await user.click(screen.getByRole('button', { name: '登入後結帳' }));
    expect(await screen.findByRole('heading', { name: '登入' })).toBeInTheDocument();
  });
});

describe('後台商品管理', () => {
  it('ADMIN 可以下架商品', async () => {
    renderApp('/login');
    const user = await loginViaUi('admin@demo.com', 'admin1234');
    await user.click(await screen.findByRole('link', { name: '後台' }));
    const row = (await screen.findByText('帆布托特包')).closest('tr');
    await user.click(row.querySelector('button')); // 第一顆按鈕 = 下架
    await waitFor(() => expect(screen.getByText('帆布托特包').closest('tr')).toHaveTextContent('下架'));
  });
});

describe('後台全部訂單', () => {
  it('ADMIN 看得到所有會員的訂單、筆數與累計金額；一般會員看不到入口', async () => {
    // 先以一般會員身分下一筆訂單（直接呼叫 API，token 手動放進 localStorage）
    const u = await shopApi.login({ email: 'user@demo.com', password: 'user1234' });
    localStorage.setItem(TOKEN_KEY, u.token);
    await shopApi.createOrder({ items: [{ productId: 3, quantity: 1 }] });
    localStorage.removeItem(TOKEN_KEY);

    renderApp('/login');
    const user = await loginViaUi('admin@demo.com', 'admin1234');
    await user.click(await screen.findByRole('link', { name: '全部訂單' }));
    expect(await screen.findByTestId('order-summary')).toHaveTextContent('共 1 筆訂單');
    expect(screen.getByText('user@demo.com')).toBeInTheDocument();
    expect(screen.getByText(/不鏽鋼保溫杯 × 1/)).toBeInTheDocument();
  });
});

describe('後台商品編輯與管理員導覽列', () => {
  it('ADMIN 可以編輯商品的名稱、價格與庫存，列表即時更新', async () => {
    renderApp('/login');
    const user = await loginViaUi('admin@demo.com', 'admin1234');
    await user.click(await screen.findByRole('link', { name: '後台' }));
    const row = (await screen.findByText('帆布托特包')).closest('tr');
    await user.click(within(row).getByRole('button', { name: '編輯' }));
    const form = screen.getByRole('form', { name: '編輯商品' });
    const price = within(form).getByLabelText('編輯價格');
    const stock = within(form).getByLabelText('編輯庫存');
    await user.clear(price); await user.type(price, '399');
    await user.clear(stock); await user.type(stock, '77');
    await user.click(within(form).getByRole('button', { name: '儲存' }));
    await waitFor(() => expect(screen.getByText('帆布托特包').closest('tr')).toHaveTextContent('399'));
    expect(screen.getByText('帆布托特包').closest('tr')).toHaveTextContent('77');
    expect(screen.queryByRole('form', { name: '編輯商品' })).not.toBeInTheDocument();
  });
  it('管理員的導覽列沒有「我的訂單」，但有「後台」與「全部訂單」', async () => {
    renderApp('/login');
    await loginViaUi('admin@demo.com', 'admin1234');
    expect(await screen.findByRole('link', { name: '全部訂單' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: '我的訂單' })).not.toBeInTheDocument();
  });
});

describe('後台新增商品', () => {
  it('新增時可填說明，列表會顯示該說明', async () => {
    renderApp('/login');
    const user = await loginViaUi('admin@demo.com', 'admin1234');
    await user.click(await screen.findByRole('link', { name: '後台' }));
    await user.type(await screen.findByLabelText('商品名稱'), '測試杯墊');
    await user.type(screen.getByLabelText('價格'), '120');
    await user.type(screen.getByLabelText('庫存'), '5');
    await user.type(screen.getByLabelText('商品說明'), '軟木材質、防滑');
    await user.click(screen.getByRole('button', { name: '新增商品' }));
    const row = (await screen.findByText('測試杯墊')).closest('tr');
    expect(row).toHaveTextContent('軟木材質、防滑');
  });
});

describe('管理員沒有購物車功能', () => {
  it('管理員看不到購物車圖示與「加入購物車」按鈕；直接進 /cart 會被導回首頁', async () => {
    renderApp('/login');
    await loginViaUi('admin@demo.com', 'admin1234');
    await screen.findByText('帆布托特包');
    expect(screen.queryByTestId('cart-count')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: '加入購物車' })).not.toBeInTheDocument();
  });
  it('管理員直接開 /cart 會導回首頁', async () => {
    const { token, user } = await shopApi.login({ email: 'admin@demo.com', password: 'admin1234' });
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem('shop.user', JSON.stringify(user));
    renderApp('/cart');
    expect(await screen.findByText('帆布托特包')).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: /購物車/ })).not.toBeInTheDocument();
  });
});
