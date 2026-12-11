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
    <section className="auth card mx-auto my-4 overflow-hidden" style={{ maxWidth: 820 }}>
      <div className="row g-0">
        <div className="auth-side col-md-5 d-none d-md-flex flex-column align-items-center justify-content-center text-center p-4" aria-hidden="true">
          <span className="auth-icon">🛍️</span>
          <p className="fw-bold mt-3 mb-0">註冊只要三個欄位，馬上開始選購。</p>
        </div>
        <div className="col-md-7 p-4 p-md-5">
          <h1 className="h3 fw-bold mb-3">註冊</h1>
          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          <form onSubmit={submit} noValidate>
            <div className="mb-3"><label className="form-label w-100">姓名<input className="form-control mt-1" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label></div>
            <div className="mb-3"><label className="form-label w-100">Email<input className="form-control mt-1" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label></div>
            <div className="mb-3"><label className="form-label w-100">密碼<input className="form-control mt-1" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label></div>
            <button className="btn btn-accent w-100 py-2" type="submit">建立帳號</button>
          </form>
          <p className="text-secondary mt-3 mb-0">已有帳號？<Link to="/login">登入</Link></p>
        </div>
      </div>
    </section>
  );
}
