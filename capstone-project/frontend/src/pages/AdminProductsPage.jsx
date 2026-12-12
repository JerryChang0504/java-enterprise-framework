import { useCallback, useState } from 'react';
import { shopApi } from '../api/shopApi.js';
import { errorMessage } from '../api/http.js';
import { useAsync } from '../components/useAsync.js';
import { formatPrice } from '../utils/jwt.js';

/** 新增表單的初始值。 */
const EMPTY = { name: '', price: '', quantity: '', description: '' };

/**
 * /admin/products 後台商品管理（F7）：新增商品、編輯名稱/價格/庫存/說明、上/下架。
 * 路由由 RequireAuth admin 保護；後端仍會再驗證 ADMIN 角色。
 * @returns {JSX.Element} 後台頁
 */
export default function AdminProductsPage() {
  const load = useCallback(() => shopApi.adminListProducts(), []);
  const { data, loading, error, reload } = useAsync(load);
  const [form, setForm] = useState(EMPTY);
  const [msg, setMsg] = useState('');
  /** 正在編輯的商品（表單值皆為字串）；null 表示沒有在編輯。 */
  const [editing, setEditing] = useState(null);

  /**
   * 執行一個後台動作，成功後重新載入，失敗顯示錯誤。
   * @param {() => Promise<*>} fn 要執行的 API 呼叫
   */
  async function run(fn) {
    setMsg('');
    try { await fn(); await reload(); } catch (e) { setMsg(errorMessage(e)); }
  }

  /**
   * 送出新增商品表單。
   * @param {Event} e 表單事件
   */
  function create(e) {
    e.preventDefault();
    run(async () => {
      await shopApi.adminCreateProduct({
        name: form.name, description: form.description,
        price: Number(form.price), quantity: Number(form.quantity || 0),
      });
      setForm(EMPTY);
    });
  }

  /**
   * 開始編輯某個商品：把目前的值帶進編輯表單。
   * @param {object} p 商品
   */
  function startEdit(p) {
    setMsg('');
    setEditing({ id: p.id, name: p.name, price: String(p.price), quantity: String(p.quantity), description: p.description || '' });
  }

  /**
   * 送出編輯表單：呼叫修改商品 API（PUT），成功後關閉表單並重新載入列表。
   * @param {Event} e 表單事件
   */
  function saveEdit(e) {
    e.preventDefault();
    run(async () => {
      await shopApi.adminUpdateProduct(editing.id, {
        name: editing.name, description: editing.description,
        price: Number(editing.price), quantity: Number(editing.quantity),
      });
      setEditing(null);
    });
  }

  return (
    <section>
      <h1 className="h3 fw-bold mb-3">後台：商品管理</h1>
      {msg && <div className="alert alert-danger" role="alert">{msg}</div>}
      {editing && (
        <form className="card card-body mb-4 row g-2 flex-row mx-0 border-primary" onSubmit={saveEdit} aria-label="編輯商品">
          <div className="col-12 fw-bold">編輯商品 #{editing.id}</div>
          <div className="col-md-4"><input className="form-control" aria-label="編輯名稱" value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} required /></div>
          <div className="col-md-2"><input className="form-control" aria-label="編輯價格" type="number" min="0" value={editing.price} onChange={(e) => setEditing({ ...editing, price: e.target.value })} required /></div>
          <div className="col-md-2"><input className="form-control" aria-label="編輯庫存" type="number" min="0" value={editing.quantity} onChange={(e) => setEditing({ ...editing, quantity: e.target.value })} required /></div>
          <div className="col-md-4"><input className="form-control" aria-label="編輯說明" placeholder="說明" value={editing.description} onChange={(e) => setEditing({ ...editing, description: e.target.value })} /></div>
          <div className="col-12 d-flex gap-2">
            <button className="btn btn-primary" type="submit">儲存</button>
            <button className="btn btn-outline-secondary" type="button" onClick={() => setEditing(null)}>取消</button>
          </div>
        </form>
      )}
      <form className="card card-body mb-4 row g-2 flex-row mx-0" onSubmit={create}>
        <div className="col-md-3"><input className="form-control" aria-label="商品名稱" placeholder="名稱" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></div>
        <div className="col-md-2"><input className="form-control" aria-label="價格" type="number" min="0" placeholder="價格" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required /></div>
        <div className="col-md-2"><input className="form-control" aria-label="庫存" type="number" min="0" placeholder="庫存" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} /></div>
        <div className="col-md-3"><input className="form-control" aria-label="商品說明" placeholder="說明" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></div>
        <div className="col-md-2"><button className="btn btn-primary w-100" type="submit">新增商品</button></div>
      </form>
      {loading && <p className="text-secondary">載入中…</p>}
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {data && (
        <div className="table-responsive"><table className="table table-hover align-middle bg-white border">
          <thead><tr><th>ID</th><th>名稱</th><th>說明</th><th>價格</th><th>庫存</th><th>狀態</th><th /></tr></thead>
          <tbody>
            {data.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td><td>{p.name}</td><td className="text-secondary small">{p.description}</td><td>{formatPrice(p.price)}</td><td>{p.quantity}</td>
                <td><span className={p.online ? 'badge text-bg-success' : 'badge text-bg-secondary'}>{p.online ? '上架' : '下架'}</span></td>
                <td className="text-nowrap">
                  <button className="btn btn-outline-primary btn-sm me-2" onClick={() => run(() => shopApi.adminSetOnline(p.id, !p.online))}>
                    {p.online ? '下架' : '上架'}
                  </button>
                  <button className="btn btn-outline-secondary btn-sm" onClick={() => startEdit(p)}>編輯</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table></div>
      )}
    </section>
  );
}
