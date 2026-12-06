package com.juitlearn.example.unit07.entity;

/**
 * 客戶資料的純 POJO（非 JPA Entity）。
 * 本單元用 JdbcTemplate 手動對應資料列到這個物件，不透過 ORM 自動映射。
 */
public class Customer {

    /** 客戶主鍵（由資料庫自動遞增產生）。 */
    private Long id;

    /** 客戶姓名。 */
    private String name;

    /** 客戶電話。 */
    private String phone;

    /** 無參數建構子，供框架／工具使用。 */
    public Customer() {
    }

    /**
     * 建立一筆客戶資料。
     *
     * @param id    客戶 id
     * @param name  客戶姓名
     * @param phone 客戶電話
     */
    public Customer(Long id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    /**
     * 取得客戶 id。
     *
     * @return 客戶主鍵
     */
    public Long getId() {
        return id;
    }

    /**
     * 取得客戶姓名。
     *
     * @return 客戶姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 取得客戶電話。
     *
     * @return 客戶電話
     */
    public String getPhone() {
        return phone;
    }
}
