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
