import { useState } from 'react';
import { Link } from 'react-router-dom';
import { shopApi } from '../api/shopApi.js';
import { errorMessage } from '../api/http.js';

/**
 * /forgot-password 忘記密碼：輸入 Email 申請重設連結。
 * 不論 Email 有沒有註冊都顯示同一句話（避免被拿來試探帳號）；教學版的連結不寄信，而是印在後端 log。
 * @returns {JSX.Element} 申請頁
 */
export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [done, setDone] = useState(false);
  const [busy, setBusy] = useState(false);

  /**
   * 送出申請；先做前端驗證，再呼叫 API。
   * @param {Event} e 表單事件
   */
  async function submit(e) {
    e.preventDefault();
    if (!/^\S+@\S+\.\S+$/.test(email)) return setError('請輸入正確的 Email');
    if (busy) return;
    setBusy(true);
    setError('');
    try {
      await shopApi.forgotPassword(email.trim());
      setDone(true);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="auth card mx-auto my-4 p-4 p-md-5" style={{ maxWidth: 520 }}>
      <h1 className="h3 fw-bold mb-3">忘記密碼</h1>
      {done ? (
        <>
          <div className="alert alert-success" role="status">
            若此 Email 已註冊，重設連結已產生。<br />
            <span className="small">教學版不寄信：連結印在<strong>後端的 log</strong>（假後端模式則在瀏覽器 Console），15 分鐘內有效。</span>
          </div>
          <Link to="/login">← 回登入</Link>
        </>
      ) : (
        <>
          <p className="text-secondary">輸入註冊時的 Email，我們會產生一個重設密碼的連結。</p>
          {error && <div className="alert alert-danger" role="alert">{error}</div>}
          <form onSubmit={submit} noValidate>
            <label className="form-label w-100 mb-3">Email
              <input className="form-control mt-1" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
            </label>
            <button className="btn btn-accent w-100 py-2" type="submit" disabled={busy}>產生重設連結</button>
          </form>
          <p className="mt-3 mb-0"><Link to="/login">← 回登入</Link></p>
        </>
      )}
    </section>
  );
}
