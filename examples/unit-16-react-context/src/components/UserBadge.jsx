import { useAuth } from '../context/AuthContext.jsx';

// 跟 Toolbar 同一層被渲染，但各自只關心自己要用的 Context，互不干擾。
function UserBadge() {
  const { member, login, logout } = useAuth();

  if (!member) {
    return <button onClick={() => login('王小明')}>模擬登入（王小明）</button>;
  }

  return (
    <span>
      歡迎，{member.name}
      <button onClick={logout}>登出</button>
    </span>
  );
}

export default UserBadge;
