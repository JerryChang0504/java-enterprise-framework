import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { errorMessage } from '../api/http.js';

/**
 * 驗證登入表單。
 * @param {{email:string,password:string}} v 表單值
 * @returns {string} 錯誤訊息；沒問題回傳空字串
 */
export function validateLogin({ email, password }) {
  if (!/^\S+@\S+\.\S+$/.test(email)) return '請輸入正確的 Email';
  if (password.length < 6) return '密碼至少 6 碼';
  return '';
}

/**
 * /login 登入頁（F1）。成功後回到原本要去的頁面（location.state.from），否則回首頁。
 * @returns {JSX.Element} 登入頁
 */
export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);   // 送出中：避免重複點擊送出兩次登入

  /**
   * 送出登入；先做前端驗證，再呼叫 API。
   * @param {Event} e 表單事件
   */
  async function submit(e) {
    e.preventDefault();
    const msg = validateLogin(form);
    if (msg) return setError(msg);
    if (busy) return;
    setBusy(true);
    try {
      await login(form.email, form.password);
      navigate(location.state?.from || '/', { replace: true });
    } catch (err) {
      setError(errorMessage(err));
      setBusy(false);
    }
  }

  /**
   * 教學用：一鍵帶入示範帳號。
   * @param {string} email 帳號
   * @param {string} password 密碼
   */
  const fill = (email, password) => { setForm({ email, password }); setError(''); };

  return (
    <section className="auth card mx-auto my-4 overflow-hidden" style={{ maxWidth: 820 }}>
      <div className="row g-0">
        <div className="auth-side col-md-5 d-none d-md-flex flex-column align-items-center justify-content-center text-center p-4" aria-hidden="true">
          <span className="auth-icon">☕</span>
          <p className="fw-bold mt-3 mb-0">登入後可以下單、查看自己的訂單。</p>
        </div>
        <div className="col-md-7 p-4 p-md-5">
          <h1 className="h3 fw-bold mb-3">登入</h1>
          {location.state?.notice && !error && <div className="alert alert-success" role="status">{location.state.notice}</div>}
          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          <form onSubmit={submit} noValidate>
            <div className="mb-3">
              <label className="form-label w-100">Email<input className="form-control mt-1" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
            </div>
            <div className="mb-3">
              <label className="form-label w-100">密碼<input className="form-control mt-1" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
            </div>
            <button className="btn btn-accent w-100 py-2" type="submit" disabled={busy}>登入</button>
          </form>
          <p className="mt-3 mb-0 small"><Link to="/forgot-password">忘記密碼？</Link></p>
          <p className="text-secondary mt-3">還沒有帳號？<Link to="/register">註冊</Link></p>
          <div className="demo border-top pt-3 d-flex flex-wrap align-items-center gap-2">
            <span className="small text-secondary me-1">教學用示範帳號</span>
            <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => fill('user@demo.com', 'user1234')}>帶入會員帳號</button>
            <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => fill('admin@demo.com', 'admin1234')}>帶入管理員帳號</button>
          </div>
        </div>
      </div>
    </section>
  );
}
