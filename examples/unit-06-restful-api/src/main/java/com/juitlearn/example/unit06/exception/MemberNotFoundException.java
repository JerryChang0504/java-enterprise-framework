package com.juitlearn.example.unit06.exception;

/** 查詢或操作不存在的會員 id 時丟出的自訂例外，由 {@link GlobalExceptionHandler} 統一處理成 404。 */
public class MemberNotFoundException extends RuntimeException {

    /**
     * 建立例外並附上會員 id，方便組成錯誤訊息。
     *
     * @param id 查無資料的會員 id
     */
    public MemberNotFoundException(Long id) {
        super("找不到 id=" + id + " 的會員");
    }
}
