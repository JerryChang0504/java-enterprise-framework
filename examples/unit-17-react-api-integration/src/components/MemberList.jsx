/**
 * 會員清單元件。
 * 顯示所有會員，沒有資料時顯示提示文字；每筆會員都有刪除按鈕。
 * @param {Object} props
 * @param {Array<{id: number, name: string, email: string}>} props.members - 會員清單
 * @param {(id: number) => void} props.onDelete - 刪除指定會員的 callback
 * @returns {JSX.Element} 會員清單或「無資料」提示
 */
function MemberList({ members, onDelete }) {
  if (members.length === 0) {
    return <p style={{ color: '#b2bec3' }}>目前沒有會員資料。</p>;
  }

  return (
    <ul style={{ listStyle: 'none', padding: 0 }}>
      {members.map((member) => (
        <li
          key={member.id}
          style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', padding: '0.4rem 0' }}
        >
          <span style={{ flex: 1 }}>
            {member.name}（{member.email}）
          </span>
          <button onClick={() => onDelete(member.id)}>刪除</button>
        </li>
      ))}
    </ul>
  );
}

export default MemberList;
