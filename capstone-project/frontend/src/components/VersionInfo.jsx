import { useEffect, useState } from 'react';
import { shopApi } from '../api/shopApi.js';

/**
 * 頁尾的版本資訊：前端版本與 git commit 是建置時寫死的；後端版本則呼叫 GET /api/version 取得。
 * 回報問題時把這兩行一起提供，就能對應到正確的程式碼。
 * 後端連不上時不影響頁面，只顯示「無法取得」。
 * @returns {JSX.Element} 版本資訊
 */
export default function VersionInfo() {
  const [backend, setBackend] = useState(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    shopApi.version().then(setBackend).catch(() => setFailed(true));
  }, []);

  return (
    <div className="version" data-testid="version-info">
      <p>前端 v{__APP_VERSION__}（{__GIT_COMMIT__}）</p>
      <p>
        後端{' '}
        {backend ? `v${backend.version}（${backend.commit}）` : failed ? '無法取得' : '讀取中…'}
      </p>
    </div>
  );
}
