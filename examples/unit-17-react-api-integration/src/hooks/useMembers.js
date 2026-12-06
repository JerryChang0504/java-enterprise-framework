import { useCallback, useEffect, useState } from 'react';
import { memberApi } from '../services/apiClient.js';

/**
 * 封裝「會員清單」的查詢 + 新增 + 刪除，統一管理 loading/error 狀態，
 * 延續 unit-14 學過的 useFetch 概念，差別是這裡除了查詢（讀），
 * 還有新增、刪除（寫），寫入成功後要重新查詢一次，讓畫面跟後端資料保持同步。
 *
 * @returns {{
 *   members: Array<{id: number, name: string, email: string}>,
 *   loading: boolean,
 *   error: Error|null,
 *   addMember: (name: string, email: string) => Promise<void>,
 *   deleteMember: (id: number) => Promise<void>
 * }} 會員清單狀態與新增／刪除方法
 */
export function useMembers() {
  /** members 是目前的會員清單。 */
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  /**
   * 重新向後端查詢會員清單，並更新 loading/error/members 三個狀態。
   * 用 useCallback 包裹，避免每次渲染都產生新的函式參考，導致 useEffect 不斷重跑。
   * @returns {Promise<void>}
   */
  const reload = useCallback(() => {
    setLoading(true);
    setError(null);
    return memberApi
      .list()
      .then((data) => setMembers(data))
      .catch((err) => setError(err))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  /**
   * 新增一筆會員，成功後重新查詢清單。
   * @param {string} name - 會員姓名
   * @param {string} email - 會員 Email
   * @returns {Promise<void>}
   */
  async function addMember(name, email) {
    await memberApi.create({ name, email });
    await reload(); // 後端資料變化不會自動反映到前端，寫入成功後要主動重新查詢
  }

  /**
   * 刪除指定 id 的會員，成功後重新查詢清單。
   * @param {number} id - 要刪除的會員 id
   * @returns {Promise<void>}
   */
  async function deleteMember(id) {
    await memberApi.remove(id);
    await reload();
  }

  return { members, loading, error, addMember, deleteMember };
}
