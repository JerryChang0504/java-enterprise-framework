import { useFetch } from './hooks/useFetch.js';

/**
 * 公開測試 API（JSONPlaceholder）的使用者清單端點，用來示範 useFetch 的用法。
 * 注意：這個範例需要連得到網際網路才能真的看到資料；
 * 在沒有網路的環境下執行，畫面會停在「發生錯誤」，這是預期行為而非程式有錯。
 */
const USERS_API = 'https://jsonplaceholder.typicode.com/users';

/**
 * 根元件：示範自訂 Hook useFetch 的實際用法。
 * 呼叫 useFetch(USERS_API) 取得 loading/error/data 三種狀態並分別渲染對應畫面。
 * @returns {JSX.Element} 依請求狀態顯示載入中、錯誤訊息或使用者清單
 */
function App() {
  const { data: users, loading, error } = useFetch(USERS_API);

  return (
    <div style={{ maxWidth: 560, margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>Unit 14：useFetch 自訂 Hook</h1>

      {loading && <p>載入中...</p>}

      {error && (
        <p style={{ color: '#d63031' }}>
          發生錯誤：{error.message}（請確認目前環境是否能連上網際網路）
        </p>
      )}

      {!loading && !error && users && (
        <ul>
          {users.map((user) => (
            <li key={user.id}>
              <strong>{user.name}</strong>（{user.email}）
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default App;
