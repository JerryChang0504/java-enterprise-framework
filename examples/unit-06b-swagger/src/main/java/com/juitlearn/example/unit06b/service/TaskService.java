package com.juitlearn.example.unit06b.service;

import com.juitlearn.example.unit06b.entity.Task;
import com.juitlearn.example.unit06b.exception.TaskNotFoundException;
import com.juitlearn.example.unit06b.store.TaskStore;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 待辦事項業務邏輯服務。
 * Controller 不直接碰儲存細節，都透過這層呼叫 {@link TaskStore}。
 */
@Service
public class TaskService {

    /** 記憶體內的待辦事項儲存（本單元刻意不接資料庫）。 */
    private final TaskStore taskStore;

    /**
     * 以建構子注入 {@link TaskStore}。
     *
     * @param taskStore 記憶體儲存
     */
    public TaskService(TaskStore taskStore) {
        this.taskStore = taskStore;
    }

    /**
     * 查詢所有待辦事項。
     *
     * @return 所有待辦事項 Entity 的清單
     */
    public List<Task> listAll() {
        return taskStore.findAll();
    }

    /**
     * 依 id 查詢單一待辦事項，查不到就丟出 {@link TaskNotFoundException}。
     *
     * @param id 待辦事項流水號
     * @return 對應的待辦事項 Entity
     */
    public Task get(Long id) {
        Task task = taskStore.findById(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    /**
     * 新增一筆待辦事項。
     *
     * @param title 標題
     * @param done  是否已完成
     * @return 儲存後的待辦事項 Entity（含伺服器產生的 id）
     */
    public Task create(String title, boolean done) {
        return taskStore.save(new Task(null, title, done));
    }

    /**
     * 整筆覆蓋更新指定 id 的待辦事項。
     *
     * @param id    要更新的待辦事項流水號
     * @param title 新的標題
     * @param done  新的完成狀態
     * @return 更新後的待辦事項 Entity
     */
    public Task update(Long id, String title, boolean done) {
        if (!taskStore.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        Task updated = new Task(id, title, done);
        return taskStore.save(updated);
    }

    /**
     * 刪除指定 id 的待辦事項，查不到就丟出 {@link TaskNotFoundException}。
     *
     * @param id 要刪除的待辦事項流水號
     */
    public void delete(Long id) {
        if (!taskStore.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskStore.deleteById(id);
    }
}
