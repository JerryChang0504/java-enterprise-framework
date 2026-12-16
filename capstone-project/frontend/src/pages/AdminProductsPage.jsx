import { useCallback, useState } from 'react';
import { Modal } from 'react-bootstrap';
import { shopApi } from '../api/shopApi.js';
import { errorMessage } from '../api/http.js';
import CategoryPicker from '../components/CategoryPicker.jsx';
import { useAsync } from '../components/useAsync.js';
import { formatPrice } from '../utils/jwt.js';

/** 新增表單的初始值。 */
const EMPTY = { name: '', price: '', quantity: '', description: '', categoryIds: [] };

/**
 * /admin/products 後台商品管理（F7）：新增商品、編輯名稱/價格/庫存/說明（在前置視窗 Modal 中編輯）、上/下架。
 * 路由由 RequireAuth admin 保護；後端仍會再驗證 ADMIN 角色。
 * @returns {JSX.Element} 後台頁
 */
export default function AdminProductsPage() {
  const load = useCallback(() => shopApi.adminListProducts(), []);
  const { data, loading, error, reload } = useAsync(load);
  /** 全部分類，供新增與編輯時勾選。 */
  const loadCategories = useCallback(() => shopApi.listCategories(), []);
  const { data: categories } = useAsync(loadCategories);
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
        price: Number(form.price), quantity: Number(form.quantity || 0), categoryIds: form.categoryIds,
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
    setEditing({ id: p.id, name: p.name, price: String(p.price), quantity: String(p.quantity), description: p.description || '',
      categoryIds: (p.categories || []).map((c) => c.id) });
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
        price: Number(editing.price), quantity: Number(editing.quantity), categoryIds: editing.categoryIds,
      });
      setEditing(null);
    });
  }

  return (
    <section>
      <h1 className="h3 fw-bold mb-3">後台：商品管理</h1>
      {msg && <div className="alert alert-danger" role="alert">{msg}</div>}
      {/* 編輯商品：前置視窗（Modal）。animation={false} 讓關閉立即生效，測試也不必等轉場。 */}
      <Modal show={Boolean(editing)} onHide={() => setEditing(null)} centered animation={false}>
        {editing && (
          <form onSubmit={saveEdit} aria-label="編輯商品">
            <Modal.Header closeButton>
              <Modal.Title as="h2" className="h5">編輯商品 #{editing.id}</Modal.Title>
            </Modal.Header>
            <Modal.Body className="d-grid gap-3">
              {/* 遮罩蓋住頁面最上方的錯誤訊息，所以失敗訊息也要顯示在視窗內 */}
              {msg && <div className="alert alert-danger mb-0" role="alert">{msg}</div>}
              <label className="form-label mb-0">名稱
                <input className="form-control mt-1" aria-label="編輯名稱" value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} required />
              </label>
              <div className="row g-3">
                <label className="form-label mb-0 col-6">價格
                  <input className="form-control mt-1" aria-label="編輯價格" type="number" min="0" value={editing.price} onChange={(e) => setEditing({ ...editing, price: e.target.value })} required />
                </label>
                <label className="form-label mb-0 col-6">庫存
                  <input className="form-control mt-1" aria-label="編輯庫存" type="number" min="0" value={editing.quantity} onChange={(e) => setEditing({ ...editing, quantity: e.target.value })} required />
                </label>
              </div>
              <label className="form-label mb-0">說明
                <input className="form-control mt-1" aria-label="編輯說明" placeholder="說明" value={editing.description} onChange={(e) => setEditing({ ...editing, description: e.target.value })} />
              </label>
              <div>
                <div className="form-label">分類（可複選）</div>
                <CategoryPicker categories={categories} value={editing.categoryIds} label="編輯分類" onChange={(ids) => setEditing({ ...editing, categoryIds: ids })} />
              </div>
            </Modal.Body>
            <Modal.Footer>
              <button className="btn btn-outline-secondary" type="button" onClick={() => setEditing(null)}>取消</button>
              <button className="btn btn-primary" type="submit">儲存</button>
            </Modal.Footer>
          </form>
        )}
      </Modal>
      <form className="card card-body mb-4 row g-2 flex-row mx-0" onSubmit={create}>
        <div className="col-md-3"><input className="form-control" aria-label="商品名稱" placeholder="名稱" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></div>
        <div className="col-md-2"><input className="form-control" aria-label="價格" type="number" min="0" placeholder="價格" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required /></div>
        <div className="col-md-2"><input className="form-control" aria-label="庫存" type="number" min="0" placeholder="庫存" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} /></div>
        <div className="col-md-3"><input className="form-control" aria-label="商品說明" placeholder="說明" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></div>
        <div className="col-md-2"><button className="btn btn-primary w-100" type="submit">新增商品</button></div>
        <div className="col-12">
          <CategoryPicker categories={categories} value={form.categoryIds} label="新增分類" onChange={(ids) => setForm({ ...form, categoryIds: ids })} />
        </div>
      </form>
      {loading && <p className="text-secondary">載入中…</p>}
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {data && (
        <div className="table-responsive"><table className="table table-hover align-middle bg-white border">
          <thead><tr><th>ID</th><th>名稱</th><th>說明</th><th>分類</th><th>價格</th><th>庫存</th><th>狀態</th><th /></tr></thead>
          <tbody>
            {data.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td><td>{p.name}</td><td className="text-secondary small">{p.description}</td><td>{(p.categories || []).map((c) => <span key={c.id} className="badge rounded-pill text-bg-light border me-1">{c.name}</span>)}</td><td>{formatPrice(p.price)}</td><td>{p.quantity}</td>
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
