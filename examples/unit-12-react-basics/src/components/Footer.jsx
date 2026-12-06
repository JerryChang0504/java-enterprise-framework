/**
 * 頁尾元件。
 * 示範 children props：標籤內夾的內容會被當成 props.children 傳進來，
 * 讓使用端可以自由決定頁尾要顯示什麼文字，而不用額外定義一個具名 prop。
 * @param {Object} props
 * @param {React.ReactNode} props.children - 要顯示在頁尾的內容
 * @returns {JSX.Element} 置中顯示 children 的 <footer>
 */
function Footer({ children }) {
  return (
    <footer style={{ textAlign: 'center', padding: '1rem', color: '#b2bec3' }}>
      {children}
    </footer>
  );
}

export default Footer;
