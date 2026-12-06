/**
 * 請求狀態提示橫幅元件。
 * components/ 放的是可重用、跟特定頁面無關的 UI 元件；
 * 依 loading／error 狀態顯示對應提示，兩者皆無時不渲染任何內容。
 * @param {Object} props
 * @param {boolean} props.loading - 是否正在載入中
 * @param {Error|null} props.error - 請求錯誤物件，無錯誤則為 null
 * @returns {JSX.Element|null} 載入中或錯誤提示文字，正常狀態回傳 null
 */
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
