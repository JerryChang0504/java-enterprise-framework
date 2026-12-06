package com.juitlearn.example.unit06b.entity;

/**
 * 純粹放在記憶體裡的待辦事項，不接資料庫——本單元的重點是 Swagger／OpenAPI
 * 文件化的機制本身，刻意不混入 JPA／DB 的複雜度。
 */
public class Task {

    /** 待辦事項流水號，由 {@link com.juitlearn.example.unit06b.store.TaskStore} 產生。 */
    private Long id;

    /** 待辦事項標題。 */
    private String title;

    /** 是否已完成。 */
    private boolean done;

    /** 無參數建構子，供框架／工具使用。 */
    public Task() {
    }

    /**
     * 建立一筆待辦事項。
     *
     * @param id    流水號
     * @param title 標題
     * @param done  是否已完成
     */
    public Task(Long id, String title, boolean done) {
        this.id = id;
        this.title = title;
        this.done = done;
    }

    /**
     * 取得流水號。
     *
     * @return 待辦事項流水號
     */
    public Long getId() {
        return id;
    }

    /**
     * 取得標題。
     *
     * @return 待辦事項標題
     */
    public String getTitle() {
        return title;
    }

    /**
     * 更新標題。
     *
     * @param title 新的標題
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 取得是否已完成。
     *
     * @return true 表示已完成
     */
    public boolean isDone() {
        return done;
    }

    /**
     * 更新完成狀態。
     *
     * @param done 新的完成狀態
     */
    public void setDone(boolean done) {
        this.done = done;
    }
}
