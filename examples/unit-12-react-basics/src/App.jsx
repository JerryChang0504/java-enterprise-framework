import Header from './components/Header.jsx';
import ProfileCard from './components/ProfileCard.jsx';
import Footer from './components/Footer.jsx';

/**
 * 根元件：個人簡介頁面。
 * 原本可以寫成一整坨 HTML，這裡拆成 Header / ProfileCard / Footer
 * 三個各司其職的元件，並透過 Props 把實際內容傳進 ProfileCard，
 * 讓它可以重複使用在不同的人身上。
 * @returns {JSX.Element} 由 Header、ProfileCard、Footer 組成的頁面
 */
function App() {
  return (
    <div>
      <Header />
      <ProfileCard
        name="王小明"
        title="前端工程師"
        bio="喜歡把複雜的畫面拆解成簡單、可重用的元件。"
        skills={['JavaScript', 'React', 'CSS']}
      />
      <Footer>© 2026 juitlearn - Unit 12 練習</Footer>
    </div>
  );
}

export default App;
