package com.juitlearn.example.unit03b.before;

import java.util.Objects;

/**
 * 「手寫版」學生資料。完全不用 Lombok，getter／setter／建構子／
 * toString／equals／hashCode 都自己打——用來跟同一套套件下
 * {@link com.juitlearn.example.unit03b.after.Student} 的 Lombok 版對照，
 * 感受樣板程式碼的量差了多少。
 */
public class Student {

    /** 學號。 */
    private Long id;

    /** 姓名。 */
    private String name;

    /** 就讀科系。 */
    private String major;

    /** 無參數建構子，供框架／工具使用。 */
    public Student() {
    }

    /**
     * 建立一筆學生資料。
     *
     * @param id    學號
     * @param name  姓名
     * @param major 就讀科系
     */
    public Student(Long id, String name, String major) {
        this.id = id;
        this.name = name;
        this.major = major;
    }

    /**
     * 取得學號。
     *
     * @return 學號
     */
    public Long getId() {
        return id;
    }

    /**
     * 更新學號。
     *
     * @param id 新的學號
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 取得姓名。
     *
     * @return 姓名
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
     * 取得就讀科系。
     *
     * @return 就讀科系
     */
    public String getMajor() {
        return major;
    }

    /**
     * 更新就讀科系。
     *
     * @param major 新的科系
     */
    public void setMajor(String major) {
        this.major = major;
    }

    /**
     * 判斷兩筆學生資料是否相等（依 id／name／major 全部比對）。
     *
     * @param o 要比較的物件
     * @return 兩者是否相等
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Student)) {
            return false;
        }
        Student student = (Student) o;
        return Objects.equals(id, student.id)
                && Objects.equals(name, student.name)
                && Objects.equals(major, student.major);
    }

    /**
     * 產生雜湊碼，與 {@link #equals(Object)} 比對的欄位一致。
     *
     * @return 雜湊碼
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, name, major);
    }

    /**
     * 產生這筆學生資料的字串表示，方便印出來除錯。
     *
     * @return 字串表示
     */
    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', major='" + major + "'}";
    }
}
