import { useMembers } from './hooks/useMembers.js';
import MemberForm from './components/MemberForm.jsx';
import MemberList from './components/MemberList.jsx';

/**
 * 根元件：示範前端串接真實後端 RESTful API。
 * 透過 useMembers() 取得會員清單狀態與新增／刪除方法，組合 MemberForm 與 MemberList。
 * @returns {JSX.Element} 會員管理頁面
 */
function App() {
  const { members, loading, error, addMember, deleteMember } = useMembers();

  return (
    <div style={{ maxWidth: 560, margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>Unit 17：會員管理（串接後端 API）</h1>
      <p style={{ color: '#636e72' }}>
        這個頁面呼叫的是 <code>examples/unit-06-restful-api</code> 跑在
        <code> http://localhost:8080</code> 的真實 Spring Boot 後端。
        請先依照該範例的 README 啟動後端，再執行這個前端專案。
      </p>

      <MemberForm onCreate={addMember} />

      {loading && <p>載入中...</p>}
      {error && (
        <p style={{ color: '#d63031' }}>
          呼叫後端失敗：{error.message}
          　請確認 unit-06-restful-api 是否已在 http://localhost:8080 啟動，
          以及是否發生 CORS 問題（見 README 說明）。
        </p>
      )}
      {!loading && !error && <MemberList members={members} onDelete={deleteMember} />}
    </div>
  );
}

export default App;
