import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { shopApi } from '../api/shopApi.js';
import { errorMessage } from '../api/http.js';

/**
 * /reset-password?token=… 重設密碼：用重設連結裡的 token 設定新密碼，成功後導向登入頁。
 * token 無效、已用過或過期時顯示後端訊息，並提供重新申請的連結。
 * @returns {JSX.Element} 重設頁
 */
export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const token = params.get('token') || '';
  const navigate = useNavigate();
  const [form, setForm] = useState({ password: '', confirm: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  /**
   * 送出新密碼；先在前端檢查長度與兩次輸入是否一致。
   * @param {Event} e 表單事件
   */
  async function submit(e) {
    e.preventDefault();
    if (form.password.length < 6) return setError('密碼至少 6 碼');
    if (form.password !== form.confirm) return setError('兩次輸入的密碼不一致');
    if (busy) return;
    setBusy(true);
    setError('');
    try {
      await shopApi.resetPassword(token, form.password);
      navigate('/login', { replace: true, state: { notice: '密碼已更新，請用新密碼登入' } });
    } catch (err) {
      setError(errorMessage(err));
      setBusy(false);
    }
  }

  if (!token) {
    return (
      <section className="auth card mx-auto my-4 p-4 p-md-5" style={{ maxWidth: 520 }}>
        <div className="alert alert-danger" role="alert">缺少重設連結的 token，請從忘記密碼重新申請。</div>
        <Link to="/forgot-password">申請重設連結</Link>
      </section>
    );
  }

  return (
    <section className="auth card mx-auto my-4 p-4 p-md-5" style={{ maxWidth: 520 }}>
      <h1 className="h3 fw-bold mb-3">設定新密碼</h1>
      {error && (
        <div className="alert alert-danger" role="alert">
          {error} <Link to="/forgot-password">重新申請</Link>
        </div>
      )}
      <form onSubmit={submit} noValidate>
        <label className="form-label w-100 mb-3">新密碼
          <input className="form-control mt-1" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
        </label>
        <label className="form-label w-100 mb-3">再輸入一次
          <input className="form-control mt-1" type="password" value={form.confirm} onChange={(e) => setForm({ ...form, confirm: e.target.value })} />
        </label>
        <button className="btn btn-accent w-100 py-2" type="submit" disabled={busy}>更新密碼</button>
      </form>
    </section>
  );
}
