package com.juitlearn.example.unit10.entity;

/**
 * CSV 匯入的一筆會員資料，純 POJO，不是 JPA Entity、也不會被持久化。
 * 本單元的重點是 Spring Batch 的讀取／轉換／輸出流程本身，Writer 目前只是印到 Console。
 */
public class MemberRecord {

    /** 會員姓名（來自 CSV，Processor 階段會去除前後空白）。 */
    private String name;

    /** 會員 Email（來自 CSV，Processor 階段會轉成小寫）。 */
    private String email;

    /**
     * 取得姓名。
     *
     * @return 會員姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 更新姓名。
     *
     * @param name 新的姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 取得 Email。
     *
     * @return 會員 Email
     */
    public String getEmail() {
        return email;
    }

    /**
     * 更新 Email。
     *
     * @param email 新的 Email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 方便在 Writer 印出 Console 時直接看到內容。
     *
     * @return 包含 name／email 的字串表示
     */
    @Override
    public String toString() {
        return "MemberRecord{name='" + name + "', email='" + email + "'}";
    }
}
