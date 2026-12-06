/**
 * 個人簡介卡片元件。
 * 透過 Props 接收資料，而不是把姓名、頭銜寫死在元件內部，
 * 這樣同一個元件就可以重複用來顯示不同的人。
 * @param {Object} props
 * @param {string} props.name - 顯示的姓名
 * @param {string} props.title - 顯示的職稱／頭銜
 * @param {string} props.bio - 一段自我介紹文字
 * @param {string[]} props.skills - 技能清單，會以項目符號列表渲染
 * @returns {JSX.Element} 包含姓名、頭銜、簡介與技能列表的卡片
 */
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
