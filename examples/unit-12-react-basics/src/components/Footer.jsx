// Footer 示範 children props：標籤內夾的內容會被當成 props.children 傳進來。
function Footer({ children }) {
  return (
    <footer style={{ textAlign: 'center', padding: '1rem', color: '#b2bec3' }}>
      {children}
    </footer>
  );
}

export default Footer;
