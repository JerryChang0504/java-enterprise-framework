// ProfileCard 透過 Props 接收資料，而不是把姓名、頭銜寫死在元件內部，
// 這樣同一個元件就可以重複用來顯示不同的人。
// 解構寫法 function ProfileCard({ name, title, bio, skills }) 比 props.name 更易讀。
function ProfileCard({ name, title, bio, skills }) {
  return (
    <section
      style={{
        maxWidth: 480,
        margin: '2rem auto',
        padding: '1.5rem',
        border: '1px solid #dfe6e9',
        borderRadius: 8,
      }}
    >
      <h2 style={{ marginTop: 0 }}>{name}</h2>
      <p style={{ color: '#636e72', fontWeight: 'bold' }}>{title}</p>
      <p>{bio}</p>
      <ul>
        {/* 列表渲染：每個項目都要給穩定、唯一的 key，這裡用技能名稱本身當 key */}
        {skills.map((skill) => (
          <li key={skill}>{skill}</li>
        ))}
      </ul>
    </section>
  );
}

export default ProfileCard;
