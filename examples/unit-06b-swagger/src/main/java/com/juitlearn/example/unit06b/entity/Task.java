package com.juitlearn.example.unit06b.entity;

/**
 * 純粹放在記憶體裡的待辦事項，不接資料庫——本單元的重點是 Swagger／OpenAPI
 * 文件化的機制本身，刻意不混入 JPA／DB 的複雜度。
 */
public class Task {

    private Long id;
    private String title;
    private boolean done;

    public Task() {
    }

    public Task(Long id, String title, boolean done) {
        this.id = id;
        this.title = title;
        this.done = done;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
