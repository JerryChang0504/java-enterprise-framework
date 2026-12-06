package com.juitlearn.example.unit06b.exception;

/** 查詢或操作不存在的待辦事項 id 時丟出的自訂例外，由 {@link GlobalExceptionHandler} 統一處理成 404。 */
public class TaskNotFoundException extends RuntimeException {

    /**
     * 建立例外並附上待辦事項 id，方便組成錯誤訊息。
     *
     * @param id 查無資料的待辦事項流水號
     */
    public TaskNotFoundException(Long id) {
        super("找不到 id=" + id + " 的待辦事項");
    }
}
