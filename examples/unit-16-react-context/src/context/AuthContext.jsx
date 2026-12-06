import { createContext, useContext, useState } from 'react';

const AuthContext = createContext(null);

// 模擬登入會員資訊：跟 unit-15 的 localStorage 寫法不同，
// 這裡改用 Context 示範「跨元件層級共享資料」的另一種做法。
// unit-17 串接真實後端後，這裡的 login() 會換成真正呼叫 API 驗證帳密。
export function AuthProvider({ children }) {
  const [member, setMember] = useState(null); // null 代表尚未登入

  function login(name) {
    setMember({ name });
  }

  function logout() {
    setMember(null);
  }

  return (
    <AuthContext.Provider value={{ member, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth 必須在 <AuthProvider> 內使用');
  }
  return ctx;
}
