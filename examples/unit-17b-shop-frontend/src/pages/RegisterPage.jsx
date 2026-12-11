import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { errorMessage } from '../api/http.js';

/**
 * /register 註冊頁（F1）。409 Email 重複會顯示後端訊息；成功導向登入頁。
 * @returns {JSX.Element} 註冊頁
 */
export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');

  /**
   * 送出註冊。
   * @param {Event} e 表單事件
   */
  async function submit(e) {
    e.preventDefault();
    if (!form.name.trim()) return setError('請輸入姓名');
    if (!/^\S+@\S+\.\S+$/.test(form.email)) return setError('請輸入正確的 Email');
    if (form.password.length < 6) return setError('密碼至少 6 碼');
    try {
      await register(form);
      navigate('/login');
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <section className="auth">
      <div className="auth-side" aria-hidden="true">
        <span className="auth-icon">🛍️</span>
        <p>註冊只要三個欄位，馬上開始選購。</p>
      </div>
      <div className="auth-form">
      <h1>註冊</h1>
      {error && <p className="alert error" role="alert">{error}</p>}
      <form onSubmit={submit} noValidate>
        <label>姓名<input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label>
        <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label>密碼<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        <button className="btn" type="submit">建立帳號</button>
      </form>
      <p className="muted">已有帳號？<Link to="/login">登入</Link></p>
      </div>
    </section>
  );
}
