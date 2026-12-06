import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

/**
 * 簡易登入頁面元件。
 * 這裡沒有真正的後端驗證，只是把帳號存進 localStorage 模擬「登入成功」，
 * 搭配 RequireAuth 做路由保護的練習。
 * @returns {JSX.Element} 包含帳號輸入框與登入按鈕的表單頁面
 */
function LoginPage() {
  /** username 是受控輸入框目前輸入的帳號文字。 */
  const [username, setUsername] = useState('');
  const navigate = useNavigate();

  /**
   * 處理登入表單送出：將帳號寫入 localStorage 模擬登入成功，並導回首頁。
   * @param {React.FormEvent<HTMLFormElement>} e - 表單送出事件
   * @returns {void}
   */
  function handleSubmit(e) {
    e.preventDefault();
    if (!username.trim()) return;
    localStorage.setItem('mockUser', username.trim());
    navigate('/'); // 登入成功後，程式化導覽回清單頁
  }

  return (
    <div style={{ maxWidth: 360, margin: '4rem auto', fontFamily: 'sans-serif' }}>
      <h1>登入</h1>
      <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        <input
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          placeholder="輸入任意帳號即可登入"
        />
        <button type="submit">登入</button>
      </form>
    </div>
  );
}

export default LoginPage;
