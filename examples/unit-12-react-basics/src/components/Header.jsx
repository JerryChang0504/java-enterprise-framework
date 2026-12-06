/**
 * 網站標題列元件。
 * 一個很單純的元件：只負責顯示網站標題，不需要任何 props。
 * @returns {JSX.Element} 顯示標題文字的 <header>
 */
function Header() {
  return (
    <header style={{ padding: '1rem', background: '#2d3436', color: 'white' }}>
      <h1 style={{ margin: 0 }}>我的個人簡介</h1>
    </header>
  );
}

export default Header;
