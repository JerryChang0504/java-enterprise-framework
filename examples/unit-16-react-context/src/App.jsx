import { ThemeProvider, useTheme } from './context/ThemeContext.jsx';
import { AuthProvider } from './context/AuthContext.jsx';
import Toolbar from './components/Toolbar.jsx';

/**
 * 頁面主要內容元件。
 * 透過 useTheme() 取得目前主題，依主題切換背景與文字顏色。
 * @returns {JSX.Element} 說明本單元 Context 用法的主要內容區塊
 */
function PageBody() {
  const { theme } = useTheme();
  return (
    <main
      style={{
        minHeight: '60vh',
        padding: '2rem',
        background: theme === 'light' ? '#fff' : '#111',
        color: theme === 'light' ? '#2d3436' : '#dfe6e9',
      }}
    >
      <h1>Unit 16：Context API 狀態管理</h1>
      <p>
        主題（深色／淺色）與登入會員資訊都透過 Context 提供，
        <code>Toolbar</code> 跟 <code>UserBadge</code> 不需要從 <code>App</code> 一路接收 props，
        直接呼叫 <code>useTheme()</code> / <code>useAuth()</code> 就能拿到目前的狀態。
      </p>
    </main>
  );
}

/**
 * 根元件：示範 ThemeProvider 與 AuthProvider 兩個 Context 的巢狀使用。
 * Provider 的巢狀順序原則上不影響功能，這裡習慣把「全域性更高」的放外層。
 * @returns {JSX.Element} 包裹好兩層 Context Provider 的應用程式畫面
 */
function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <Toolbar />
        <PageBody />
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
