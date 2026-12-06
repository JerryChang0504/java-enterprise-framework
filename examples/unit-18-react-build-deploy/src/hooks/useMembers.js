import { useEffect, useState } from 'react';
import { memberApi } from '../services/apiClient.js';

// hooks/ 資料夾放的是跟畫面無關、可重用的狀態邏輯，
// 延續 unit-14／unit-17 學過的 loading/error/data 三態模式。
export function useMembers() {
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    memberApi
      .list()
      .then((data) => {
        if (!cancelled) setMembers(data);
      })
      .catch((err) => {
        if (!cancelled) setError(err);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return { members, loading, error };
}
