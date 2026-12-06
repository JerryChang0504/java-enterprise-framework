import { useState } from 'react';

function MemberForm({ onCreate }) {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [formError, setFormError] = useState(null);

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
