import { createContext, useContext, useState } from 'react';

/**
 * 主題 Context。createContext 的參數是「預設值」，只有在完全沒有 Provider
 * 包住時才會用到；這裡的 value 形狀為 {theme: 'light'|'dark', toggleTheme: () => void}。
 */
const ThemeContext = createContext(null);

/**
 * 主題（Theme）狀態提供者元件。
 * 管理 light/dark 主題狀態，透過 Context 往下傳給所有子孫元件，
 * 不需要一層層手動傳遞 props。
 * @param {Object} props
 * @param {React.ReactNode} props.children - 需要存取主題狀態的子孫元件
 * @returns {JSX.Element} 提供主題 Context 的 Provider
 */
export function ThemeProvider({ children }) {
  /** theme 是目前的主題，值為 'light' 或 'dark'。 */
  const [theme, setTheme] = useState('light');

  /**
   * 切換主題（light <-> dark）。
   * @returns {void}
   */
  function toggleTheme() {
    setTheme((prev) => (prev === 'light' ? 'dark' : 'light'));
  }

  // value 物件裡放狀態本身跟改變狀態的方法，子孫元件透過 useTheme() 都能直接拿到。
  return (
    <ThemeContext.Provider value={{ theme, toggleTheme }}>
      {children}
    </ThemeContext.Provider>
  );
}

/**
 * 自訂 Hook：存取主題 Context。
 * 包成一個 useTheme() Hook，使用端不需要自己 import useContext + ThemeContext 兩個東西；
 * 若在 ThemeProvider 之外使用則主動拋出錯誤，方便及早發現誤用。
 * @returns {{theme: 'light'|'dark', toggleTheme: () => void}} 目前主題與切換主題的方法
 */
export function useTheme() {
  const ctx = useContext(ThemeContext);
  if (!ctx) {
    throw new Error('useTheme 必須在 <ThemeProvider> 內使用');
  }
  return ctx;
}
