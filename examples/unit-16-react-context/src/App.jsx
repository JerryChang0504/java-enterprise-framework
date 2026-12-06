import { ThemeProvider, useTheme } from './context/ThemeContext.jsx';
import { AuthProvider } from './context/AuthContext.jsx';
import Toolbar from './components/Toolbar.jsx';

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

// Provider 的巢狀順序原則上不影響功能，這裡習慣把「全域性更高」的放外層。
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
