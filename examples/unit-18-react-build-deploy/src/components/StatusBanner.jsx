// components/ 放的是可重用、跟特定頁面無關的 UI 元件。
function StatusBanner({ loading, error }) {
  if (loading) return <p>載入中...</p>;
  if (error) {
    return (
      <p style={{ color: '#d63031' }}>
        呼叫後端失敗：{error.message}（請確認 unit-06-restful-api 是否已啟動）
      </p>
    );
  }
  return null;
}

export default StatusBanner;
