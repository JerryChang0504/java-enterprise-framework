import { useState } from 'react';

/**
 * 新增會員表單元件。
 * 受控輸入姓名／Email，送出時呼叫父層傳入的 onCreate，並處理提交中與錯誤訊息狀態。
 * @param {Object} props
 * @param {(name: string, email: string) => Promise<void>} props.onCreate - 新增會員的非同步 callback
 * @returns {JSX.Element} 新增會員的表單
 */
function MemberForm({ onCreate }) {
  /** name／email 是受控輸入框目前的值。 */
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  /** submitting 代表表單是否正在送出中（避免重複送出）。 */
  const [submitting, setSubmitting] = useState(false);
  /** formError 是送出失敗時要顯示給使用者看的錯誤訊息。 */
  const [formError, setFormError] = useState(null);

  /**
   * 處理表單送出：呼叫 onCreate 新增會員，成功後清空輸入框，失敗則顯示錯誤訊息。
   * @param {React.FormEvent<HTMLFormElement>} e - 表單送出事件
   * @returns {Promise<void>}
   */
  async function handleSubmit(e) {
    e.preventDefault();
    if (!name.trim() || !email.trim()) return;

    setSubmitting(true);
    setFormError(null);
    try {
      await onCreate(name.trim(), email.trim());
      setName('');
      setEmail('');
    } catch (err) {
      // 後端用 Bean Validation 檢查格式，失敗會回 4xx，這裡顯示給使用者看
      setFormError(err?.response?.data?.message ?? '新增失敗，請確認欄位格式');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
      <input
        value={name}
        onChange={(e) => setName(e.target.value)}
        placeholder="姓名"
      />
      <input
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        placeholder="Email"
        type="email"
      />
      <button type="submit" disabled={submitting}>
        {submitting ? '新增中...' : '新增會員'}
      </button>
      {formError && <span style={{ color: '#d63031' }}>{formError}</span>}
    </form>
  );
}

export default MemberForm;
