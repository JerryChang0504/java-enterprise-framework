import { createContext, useContext, useState } from 'react';

/**
 * 登入會員資訊 Context，預設值 null。
 * Provider 提供的 value 形狀為
 * {member: {name: string}|null, login: (name: string) => void, logout: () => void}。
 */
const AuthContext = createContext(null);

/**
 * 登入會員資訊提供者元件。
 * 模擬登入會員資訊：跟 unit-15 的 localStorage 寫法不同，這裡改用 Context
 * 示範「跨元件層級共享資料」的另一種做法；unit-17 串接真實後端後，
 * 這裡的 login() 會換成真正呼叫 API 驗證帳密。
 * @param {Object} props
 * @param {React.ReactNode} props.children - 需要存取登入狀態的子孫元件
 * @returns {JSX.Element} 提供登入會員 Context 的 Provider
 */
export function AuthProvider({ children }) {
  /** member 代表目前登入的會員物件 {name: string}；null 代表尚未登入。 */
  const [member, setMember] = useState(null); // null 代表尚未登入

  /**
   * 模擬登入：直接以輸入的名稱設定為目前會員。
   * @param {string} name - 登入的會員名稱
   * @returns {void}
   */
  function login(name) {
    setMember({ name });
  }

  /**
   * 登出：清除目前登入的會員狀態。
   * @returns {void}
   */
  function logout() {
    setMember(null);
  }

  return (
    <AuthContext.Provider value={{ member, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

/**
 * 自訂 Hook：存取登入會員 Context。
 * 若在 AuthProvider 之外使用則主動拋出錯誤，方便及早發現誤用。
 * @returns {{member: {name: string}|null, login: (name: string) => void, logout: () => void}} 目前登入會員與登入／登出方法
 */
export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth 必須在 <AuthProvider> 內使用');
  }
  return ctx;
}
