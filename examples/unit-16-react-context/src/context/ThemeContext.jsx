import { createContext, useContext, useState } from 'react';

// createContext 的參數是「預設值」，只有在完全沒有 Provider 包住時才會用到。
const ThemeContext = createContext(null);

export function ThemeProvider({ children }) {
  const [theme, setTheme] = useState('light');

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

// 包成一個 useTheme() Hook，使用端不需要自己 import useContext + ThemeContext 兩個東西。
export function useTheme() {
  const ctx = useContext(ThemeContext);
  if (!ctx) {
    throw new Error('useTheme 必須在 <ThemeProvider> 內使用');
  }
  return ctx;
}
