import { makeFakeJwt, decodeJwt } from '../utils/jwt.js';

/** 假資料庫：商品。 */
let products;
/** 假資料庫：分類（標籤）。 */
let categories;
/** 假資料庫：使用者（密碼明文只因為這是假的）。 */
let users;
/** 假資料庫：訂單。 */
let orders;
/** 假資料庫：重設密碼的 token（token -> 會員 id 與到期時間）。 */
let resetTokens;
/** 流水號。 */
let seq;

/**
 * 重設假資料庫為初始狀態（測試每個案例前會呼叫）。
 */
export function resetMockDb() {
  categories = [
    { id: 1, name: '咖啡' },
    { id: 2, name: '器具' },
    { id: 3, name: '配件' },
    { id: 4, name: '生活' },
  ];
  /** 依 id 清單取出分類物件（不存在的 id 略過）。 */
  const tags = (...ids) => categories.filter((c) => ids.includes(c.id));
  products = [
    { id: 1, name: '手沖咖啡豆 200g', price: 480, quantity: 25, online: true, description: '淺焙耶加雪菲，花香明亮。', categories: tags(1) },
    { id: 2, name: '陶瓷濾杯組', price: 650, quantity: 10, online: true, description: '附濾紙 40 張，適合 1~2 人。', categories: tags(1, 2) },
    { id: 3, name: '不鏽鋼保溫杯', price: 890, quantity: 3, online: true, description: '500ml，保冷 24 小時。', categories: tags(2, 4) },
    { id: 4, name: '帆布托特包', price: 360, quantity: 40, online: true, description: '厚磅帆布，可機洗。', categories: tags(3, 4) },
    { id: 5, name: '限量聯名筆記本', price: 220, quantity: 0, online: true, description: '已售完，等待補貨。', categories: tags(4) },
    { id: 6, name: '舊款杯墊（已下架）', price: 90, quantity: 15, online: false, description: '', categories: tags(4) },
  ];
  users = [
    { id: 1, email: 'user@demo.com', password: 'user1234', name: '小明', role: 'USER' },
    { id: 2, email: 'admin@demo.com', password: 'admin1234', name: '管理員', role: 'ADMIN' },
  ];
  resetTokens = new Map();
  orders = [];
  seq = { user: 3, product: 7, order: 1, category: 5 };
}
resetMockDb();

/**
 * 測試用：取得某個 Email 最近一次申請產生的重設 token（真後端把連結印在 log，這裡讓測試拿得到）。
 * @param {string} email 會員 Email
 * @returns {string|undefined} token；沒申請過就是 undefined
 */
export function peekResetToken(email) {
  const u = users.find((x) => x.email === email);
  return [...resetTokens.entries()].filter(([, v]) => v.userId === u?.id).map(([k]) => k).pop();
}

/**
 * 組出一個 axios 回應物件；status >= 400 時 axios 會自動轉成 rejected。
 * @param {object} config axios 設定
 * @param {number} status HTTP 狀態碼
 * @param {*} data 回應內容
 * @returns {Promise<object>} 成功時 resolve，失敗時 reject（模擬真實 axios 行為）
 */
function reply(config, status, data) {
  const response = { data, status, statusText: String(status), headers: {}, config, request: {} };
  if (status >= 400) {
    const err = new Error(`Request failed with status code ${status}`);
    err.config = config;
    err.response = response;
    return Promise.reject(err);
  }
  return Promise.resolve(response);
}

/**
 * 構造 {code,message} 錯誤回應。
 * @param {object} config axios 設定
 * @param {number} status 狀態碼
 * @param {string} code 錯誤代碼
 * @param {string} message 錯誤訊息
 * @returns {Promise<object>} rejected promise
 */
const fail = (config, status, code, message) => reply(config, status, { code, message });

/**
 * 從 Authorization 標頭解出目前登入的使用者。
 * @param {object} config axios 設定
 * @returns {object|null} 使用者；沒帶、過期或亂寫就回傳 null
 */
function authUser(config) {
  const h = config.headers?.Authorization || config.headers?.get?.('Authorization');
  if (!h || !h.startsWith('Bearer ')) return null;
  const p = decodeJwt(h.slice(7));
  if (!p || p.exp * 1000 <= Date.now()) return null;
  return users.find((u) => u.id === Number(p.sub)) || null;
}

/**
 * 假後端：實作 axios adapter 介面，依 method + path 模擬規格 §4 的 10 支 API
 * （含 401/403/404/409 錯誤）。讓前端不用後端也能完整開發與測試。
 * @param {object} config axios 請求設定
 * @returns {Promise<object>} axios 回應
 */
export async function mockAdapter(config) {
  await new Promise((r) => setTimeout(r, 120)); // 模擬網路延遲
  // 故障模擬（練習錯誤畫面用）：在瀏覽器 Console 執行
  //   localStorage.setItem('mock.fail', '500')      → 所有 API 回 500（含追蹤碼）
  //   localStorage.setItem('mock.fail', 'network')  → 模擬連不到伺服器
  //   localStorage.removeItem('mock.fail')          → 恢復正常
  const simulate = localStorage.getItem('mock.fail');
  if (simulate === 'network') {
    const err = new Error('Network Error');
    err.config = config;
    return Promise.reject(err);
  }
  if (simulate === '500') {
    return reply(config, 500, { code: 'INTERNAL_ERROR', message: '系統發生錯誤，請稍後再試', traceId: 'a1b2c3d4' });
  }
  const method = config.method.toLowerCase();
  const path = config.url.replace(/^\/api/, '').split('?')[0];
  const body = config.data ? JSON.parse(config.data) : {};
  const params = config.params || {};
  const me = authUser(config);
  let m;

  if (method === 'get' && path === '/version') {
    return reply(config, 200, { version: 'mock', commit: 'mock', branch: 'mock', buildTime: 'mock' });
  }
  if (method === 'post' && path === '/auth/register') {
    if (!body.email || !body.password || !body.name) return fail(config, 400, 'VALIDATION_ERROR', '欄位不可為空');
    if (users.some((u) => u.email === body.email)) return fail(config, 409, 'EMAIL_DUPLICATED', '此 Email 已被註冊');
    users.push({ id: seq.user++, role: 'USER', ...body });
    return reply(config, 201, null);
  }
  if (method === 'post' && path === '/auth/forgot-password') {
    if (!/^\S+@\S+\.\S+$/.test(body.email || '')) return fail(config, 400, 'VALIDATION_ERROR', 'Email 格式不正確');
    const u = users.find((x) => x.email === body.email.trim().toLowerCase());
    if (u) {
      [...resetTokens.entries()].forEach(([k, v]) => { if (v.userId === u.id) resetTokens.delete(k); });
      const token = `mock-reset-${Math.random().toString(36).slice(2)}${Date.now().toString(36)}`;
      resetTokens.set(token, { userId: u.id, expiresAt: Date.now() + 15 * 60 * 1000 });
      // 對應真後端「把連結印在 log」：假後端印在瀏覽器 Console
      console.info(`【教學版】${u.email} 的密碼重設連結：${window.location.origin}/reset-password?token=${token}`);
    }
    // 不論 Email 有沒有註冊都回同一句話
    return reply(config, 200, { message: '若此 Email 已註冊，重設連結已產生（教學版請看後端 log）' });
  }
  if (method === 'post' && path === '/auth/reset-password') {
    if ((body.password || '').length < 6) return fail(config, 400, 'VALIDATION_ERROR', '密碼至少 6 碼');
    const t = resetTokens.get(body.token);
    if (!t || t.expiresAt <= Date.now()) return fail(config, 400, 'INVALID_RESET_TOKEN', '重設連結無效或已過期，請重新申請');
    users.find((x) => x.id === t.userId).password = body.password;
    resetTokens.delete(body.token);
    return reply(config, 200, { message: '密碼已更新，請用新密碼登入' });
  }
  if (method === 'post' && path === '/auth/login') {
    const u = users.find((x) => x.email === body.email && x.password === body.password);
    if (!u) return fail(config, 401, 'BAD_CREDENTIALS', 'Email 或密碼錯誤');
    const expiresIn = 3600;
    const token = makeFakeJwt({ sub: String(u.id), role: u.role, exp: Math.floor(Date.now() / 1000) + expiresIn });
    return reply(config, 200, { token, expiresIn, user: { id: u.id, email: u.email, name: u.name, role: u.role } });
  }
  if (method === 'get' && path === '/categories') return reply(config, 200, categories);
  if (method === 'get' && path === '/products') {
    const kw = (params.keyword || '').toLowerCase();
    const size = Number(params.size) || 6;
    const page = Number(params.page) || 0;
    const cat = params.category ? Number(params.category) : null;
    const all = products.filter((p) => p.online && p.name.toLowerCase().includes(kw)
      && (cat === null || p.categories.some((c) => c.id === cat)));
    return reply(config, 200, {
      content: all.slice(page * size, page * size + size),
      page, size, totalElements: all.length, totalPages: Math.max(1, Math.ceil(all.length / size)),
    });
  }
  if (method === 'get' && (m = path.match(/^\/products\/(\d+)$/))) {
    const p = products.find((x) => x.id === Number(m[1]) && x.online);
    return p ? reply(config, 200, p) : fail(config, 404, 'NOT_FOUND', '找不到商品');
  }

  // ---- 以下都需要登入 ----
  if (!me) return fail(config, 401, 'UNAUTHORIZED', '請先登入');

  if (method === 'post' && path === '/orders') {
    const items = body.items || [];
    if (items.length === 0) return fail(config, 400, 'VALIDATION_ERROR', '購物車是空的');
    // 先全部檢查再扣庫存 = 模擬單一 Transaction：任何一項不足整筆不成立
    for (const it of items) {
      const p = products.find((x) => x.id === it.productId);
      if (!p) return fail(config, 404, 'NOT_FOUND', `商品 ${it.productId} 不存在`);
      if (p.quantity < it.quantity) return fail(config, 409, 'STOCK_NOT_ENOUGH', `「${p.name}」庫存不足（剩 ${p.quantity}）`);
    }
    const lines = items.map((it) => {
      const p = products.find((x) => x.id === it.productId);
      p.quantity -= it.quantity;
      return { productId: p.id, productName: p.name, quantity: it.quantity, unitPrice: p.price };
    });
    const order = {
      id: seq.order++, userId: me.id, status: 'CREATED', createdAt: new Date().toISOString(),
      totalAmount: lines.reduce((s, l) => s + l.unitPrice * l.quantity, 0), items: lines,
    };
    orders.push(order);
    return reply(config, 201, order);
  }
  if (method === 'get' && path === '/orders') {
    return reply(config, 200, orders.filter((o) => o.userId === me.id).reverse());
  }
  if (method === 'get' && (m = path.match(/^\/orders\/(\d+)$/))) {
    const o = orders.find((x) => x.id === Number(m[1]));
    if (!o) return fail(config, 404, 'NOT_FOUND', '找不到訂單');
    return o.userId === me.id ? reply(config, 200, o) : fail(config, 403, 'FORBIDDEN', '不能看別人的訂單');
  }

  // ---- 以下需要 ADMIN ----
  if (path.startsWith('/admin/')) {
    if (me.role !== 'ADMIN') return fail(config, 403, 'FORBIDDEN', '需要管理員權限');
    if (method === 'get' && path === '/admin/products') return reply(config, 200, products);
    if (method === 'get' && path === '/admin/orders') {
      const withUser = (o) => {
        const u = users.find((x) => x.id === o.userId);
        return { ...o, userEmail: u?.email, userName: u?.name };
      };
      return reply(config, 200, [...orders].reverse().map(withUser));
    }
    if (method === 'post' && path === '/admin/categories') {
      const name = (body.name || '').trim();
      if (!name) return fail(config, 400, 'VALIDATION_ERROR', '分類名稱不可為空');
      if (categories.some((c) => c.name === name)) return fail(config, 409, 'CONFLICT', `分類「${name}」已存在`);
      const c = { id: seq.category++, name };
      categories.push(c);
      return reply(config, 201, c);
    }
    if ((m = path.match(/^\/admin\/categories\/(\d+)$/))) {
      const c = categories.find((x) => x.id === Number(m[1]));
      if (!c) return fail(config, 404, 'NOT_FOUND', '找不到分類');
      if (method === 'put') {
        const name = (body.name || '').trim();
        if (!name) return fail(config, 400, 'VALIDATION_ERROR', '分類名稱不可為空');
        if (categories.some((x) => x.id !== c.id && x.name === name)) return fail(config, 409, 'CONFLICT', `分類「${name}」已存在`);
        c.name = name;
        return reply(config, 200, c);
      }
      if (method === 'delete') {
        categories = categories.filter((x) => x.id !== c.id);
        products.forEach((p) => { p.categories = p.categories.filter((x) => x.id !== c.id); });
        return reply(config, 204, null);
      }
    }
    if (method === 'post' && path === '/admin/products') {
      if (!body.name || !(body.price >= 0)) return fail(config, 400, 'VALIDATION_ERROR', '名稱與價格必填');
      const { categoryIds = [], ...rest } = body;
      const missing = categoryIds.some((id) => !categories.some((c) => c.id === id));
      if (missing) return fail(config, 404, 'NOT_FOUND', '有些分類不存在');
      const p = { id: seq.product++, online: true, description: '', quantity: 0, ...rest, categories: categories.filter((c) => categoryIds.includes(c.id)) };
      products.push(p);
      return reply(config, 201, p);
    }
    if ((m = path.match(/^\/admin\/products\/(\d+)(\/online)?$/))) {
      const p = products.find((x) => x.id === Number(m[1]));
      if (!p) return fail(config, 404, 'NOT_FOUND', '找不到商品');
      if (method === 'put' && !m[2]) {
        const { categoryIds = [], ...rest } = body;
        if (categoryIds.some((id) => !categories.some((c) => c.id === id))) return fail(config, 404, 'NOT_FOUND', '有些分類不存在');
        return reply(config, 200, Object.assign(p, rest, { id: p.id, categories: categories.filter((c) => categoryIds.includes(c.id)) }));
      }
      if (method === 'patch' && m[2]) return reply(config, 200, Object.assign(p, { online: !!body.online }));
    }
  }
  return fail(config, 404, 'NOT_FOUND', `mock 未實作 ${method.toUpperCase()} ${path}`);
}
