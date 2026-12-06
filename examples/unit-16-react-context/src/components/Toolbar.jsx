import { useTheme } from '../context/ThemeContext.jsx';
import UserBadge from './UserBadge.jsx';

/**
 * 工具列元件。
 * 本身不需要知道 theme 是怎麼算出來的，只要呼叫 useTheme() 就能拿到，
 * 不需要父層一路把 theme props 傳下來（這就是 Context 解決的「prop drilling」問題）。
 * @returns {JSX.Element} 顯示使用者徽章與主題切換按鈕的工具列
 */
function Toolbar() {
  const { theme, toggleTheme } = useTheme();

  return (
    <div
      style={{
        padding: '1rem',
        background: theme === 'light' ? '#dfe6e9' : '#2d3436',
        color: theme === 'light' ? '#2d3436' : '#dfe6e9',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
      }}
    >
      <UserBadge />
      <button onClick={toggleTheme}>
        切換成 {theme === 'light' ? '深色' : '淺色'} 主題
      </button>
    </div>
  );
}

export default Toolbar;
