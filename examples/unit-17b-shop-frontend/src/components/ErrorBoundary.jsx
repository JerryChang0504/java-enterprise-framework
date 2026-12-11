import React from 'react';

/**
 * 錯誤邊界：包住整個畫面，任何元件在「渲染時」丟出例外都不會讓整頁變白，
 * 而是顯示友善的錯誤畫面與「重新整理」按鈕。
 * 注意：
 * - 錯誤邊界只能用 class 元件寫（React 目前沒有對應的 Hook）。
 * - 它抓不到事件處理函式、非同步（API 失敗）裡的錯誤；那些要用 try/catch 顯示在頁面上（見各頁面的 alert）。
 */
export default class ErrorBoundary extends React.Component {
  /**
   * 建立元件。
   * @param {object} props 屬性（children 為被保護的畫面）
   */
  constructor(props) {
    super(props);
    this.state = { error: null };
  }

  /**
   * 子元件丟出例外時，React 會呼叫它來更新狀態。
   * @param {Error} error 例外
   * @returns {{error: Error}} 新的 state
   */
  static getDerivedStateFromError(error) {
    return { error };
  }

  /**
   * 記錄錯誤（正式專案可在這裡把錯誤送到監控服務）。
   * @param {Error} error 例外
   * @param {{componentStack: string}} info 發生位置的元件堆疊
   */
  componentDidCatch(error, info) {
    console.error('畫面渲染失敗：', error, info.componentStack);
  }

  /**
   * 沒錯誤就顯示子畫面，有錯誤就顯示備援畫面。
   * @returns {JSX.Element} 畫面
   */
  render() {
    if (!this.state.error) return this.props.children;
    return (
      <section className="card card-body mx-auto my-4 text-center" style={{ maxWidth: 520 }} role="alert">
        <h1 className="h3 fw-bold">糟糕，畫面出錯了</h1>
        <p className="text-secondary">這個問題不是你的操作造成的。請重新整理頁面；若仍發生，請把下面的訊息回報給管理員。</p>
        <p className="small text-secondary">{String(this.state.error.message)}</p>
        <button className="btn btn-primary" onClick={() => window.location.reload()}>重新整理</button>
      </section>
    );
  }
}
