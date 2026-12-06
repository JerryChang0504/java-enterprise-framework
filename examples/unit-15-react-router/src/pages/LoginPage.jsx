import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

// 簡易登入頁：這裡沒有真正的後端驗證，只是把帳號存進 localStorage
// 模擬「登入成功」，搭配 RequireAuth 做路由保護的練習。
function LoginPage() {
  const [username, setUsername] = useState('');
  const navigate = useNavigate();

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
