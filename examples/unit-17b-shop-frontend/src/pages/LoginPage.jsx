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

  /**
   * 送出登入；先做前端驗證，再呼叫 API。
   * @param {Event} e 表單事件
   */
  async function submit(e) {
    e.preventDefault();
    const msg = validateLogin(form);
    if (msg) return setError(msg);
    try {
      await login(form.email, form.password);
      navigate(location.state?.from || '/', { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  /**
   * 教學用：一鍵帶入示範帳號。
   * @param {string} email 帳號
   * @param {string} password 密碼
   */
  const fill = (email, password) => { setForm({ email, password }); setError(''); };

  return (
    <section className="auth">
      <div className="auth-side" aria-hidden="true">
        <span className="auth-icon">☕</span>
        <p>登入後可以下單、查看自己的訂單。</p>
      </div>
      <div className="auth-form">
        <h1>登入</h1>
        {error && <p className="alert error" role="alert">{error}</p>}
        <form onSubmit={submit} noValidate>
          <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
          <label>密碼<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
          <button className="btn block" type="submit">登入</button>
        </form>
        <p className="muted">還沒有帳號？<Link to="/register">註冊</Link></p>
        <div className="demo">
          <p>教學用示範帳號</p>
          <button type="button" className="btn ghost small" onClick={() => fill('user@demo.com', 'user1234')}>帶入會員帳號</button>
          <button type="button" className="btn ghost small" onClick={() => fill('admin@demo.com', 'admin1234')}>帶入管理員帳號</button>
        </div>
      </div>
    </section>
  );
}
