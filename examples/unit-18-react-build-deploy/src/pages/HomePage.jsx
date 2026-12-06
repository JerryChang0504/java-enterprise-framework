import { useMembers } from '../hooks/useMembers.js';
import StatusBanner from '../components/StatusBanner.jsx';

/**
 * 首頁頁面元件。
 * pages/ 放的是「對應一個畫面／路由」的頁面元件，內部會組合 components/ 的零件、
 * 呼叫 hooks/ 的邏輯，這一層只負責「排版組裝」，實際邏輯都下放到 hooks 與 services。
 * @returns {JSX.Element} 顯示會員清單（含載入中／錯誤狀態）的首頁
 */
function HomePage() {
  const { members, loading, error } = useMembers();

  return (
    <div style={{ maxWidth: 560, margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>Unit 18：專案架構與部署基礎</h1>
      <p style={{ color: '#636e72' }}>
        這個專案把前面單元學到的片段，重新整理進
        <code> components/ </code>、<code> pages/ </code>、<code> hooks/ </code>、
        <code> services/ </code> 資料夾，示範「依職責分資料夾」的慣例。
      </p>

      <StatusBanner loading={loading} error={error} />

      {!loading && !error && (
        <ul>
          {members.map((member) => (
            <li key={member.id}>{member.name}（{member.email}）</li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default HomePage;
