import { useCallback, useState } from 'react';
import { Modal } from 'react-bootstrap';
import { shopApi } from '../api/shopApi.js';
import { errorMessage } from '../api/http.js';
import { useAsync } from '../components/useAsync.js';

/**
 * /admin/categories 後台分類管理：新增、改名、刪除商品分類（標籤）。
 * 商品與分類是多對多，所以刪除分類不會刪商品，只是商品少了這個標籤。
 * 路由由 RequireAuth admin 保護；後端仍會再驗證 ADMIN 角色。
 * @returns {JSX.Element} 後台分類頁
 */
export default function AdminCategoriesPage() {
  const load = useCallback(() => shopApi.listCategories(), []);
  const { data, loading, error, reload } = useAsync(load);
  const [name, setName] = useState('');
  const [msg, setMsg] = useState('');
  /** 正在改名的分類 { id, name }；null 表示沒有在改名。 */
  const [editing, setEditing] = useState(null);
  /** 等待二次確認刪除的分類 id；null 表示沒有。 */
  const [confirmId, setConfirmId] = useState(null);

  /**
   * 執行一個後台動作，成功後重新載入，失敗顯示錯誤。
   * @param {() => Promise<*>} fn 要執行的 API 呼叫
   */
  async function run(fn) {
    setMsg('');
    try { await fn(); await reload(); } catch (e) { setMsg(errorMessage(e)); }
  }

  /**
   * 送出新增分類表單。
   * @param {Event} e 表單事件
   */
  function create(e) {
    e.preventDefault();
    run(async () => { await shopApi.adminCreateCategory({ name }); setName(''); });
  }

  /**
   * 送出改名表單，成功後關閉視窗。
   * @param {Event} e 表單事件
   */
  function saveEdit(e) {
    e.preventDefault();
    run(async () => { await shopApi.adminUpdateCategory(editing.id, { name: editing.name }); setEditing(null); });
  }

  /**
   * 確認刪除某個分類。
   * @param {number} id 分類 id
   */
  function remove(id) {
    setConfirmId(null);
    run(() => shopApi.adminDeleteCategory(id));
  }

  return (
    <section>
      <h1 className="h3 fw-bold mb-3">後台：分類管理</h1>
      <p className="text-secondary">一個商品可以有多個分類（標籤）。刪除分類不會刪除商品，只是商品少了這個標籤。</p>
      {msg && !editing && <div className="alert alert-danger" role="alert">{msg}</div>}
      <Modal show={Boolean(editing)} onHide={() => { setEditing(null); setMsg(''); }} centered animation={false}>
        {editing && (
          <form onSubmit={saveEdit} aria-label="修改分類">
            <Modal.Header closeButton><Modal.Title as="h2" className="h5">修改分類 #{editing.id}</Modal.Title></Modal.Header>
            <Modal.Body className="d-grid gap-3">
              {msg && <div className="alert alert-danger mb-0" role="alert">{msg}</div>}
              <label className="form-label mb-0">名稱
                <input className="form-control mt-1" aria-label="分類名稱" maxLength={30} value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} required />
              </label>
            </Modal.Body>
            <Modal.Footer>
              <button className="btn btn-outline-secondary" type="button" onClick={() => { setEditing(null); setMsg(''); }}>取消</button>
              <button className="btn btn-primary" type="submit">儲存</button>
            </Modal.Footer>
          </form>
        )}
      </Modal>
      <form className="card card-body mb-4 row g-2 flex-row mx-0" onSubmit={create} aria-label="新增分類">
        <div className="col-md-9"><input className="form-control" aria-label="新分類名稱" placeholder="新分類名稱（最多 30 字）" maxLength={30} value={name} onChange={(e) => setName(e.target.value)} required /></div>
        <div className="col-md-3"><button className="btn btn-primary w-100" type="submit">新增分類</button></div>
      </form>
      {loading && <p className="text-secondary">載入中…</p>}
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {data && data.length === 0 && <p className="text-secondary">還沒有分類</p>}
      {data && data.length > 0 && (
        <div className="table-responsive"><table className="table table-hover align-middle bg-white border">
          <thead><tr><th>ID</th><th>名稱</th><th /></tr></thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td><td>{c.name}</td>
                <td className="text-nowrap text-end">
                  {confirmId === c.id ? (
                    <>
                      <span className="me-2 small text-danger">確定刪除「{c.name}」？</span>
                      <button className="btn btn-danger btn-sm me-2" onClick={() => remove(c.id)}>確定刪除</button>
                      <button className="btn btn-outline-secondary btn-sm" onClick={() => setConfirmId(null)}>取消</button>
                    </>
                  ) : (
                    <>
                      <button className="btn btn-outline-secondary btn-sm me-2" onClick={() => { setMsg(''); setEditing({ id: c.id, name: c.name }); }}>改名</button>
                      <button className="btn btn-outline-danger btn-sm" onClick={() => setConfirmId(c.id)}>刪除</button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table></div>
      )}
    </section>
  );
}
