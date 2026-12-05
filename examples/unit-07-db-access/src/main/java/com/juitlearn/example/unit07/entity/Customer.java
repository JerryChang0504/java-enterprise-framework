package com.juitlearn.example.unit07.entity;

public class Customer {
    private Long id;
    private String name;
    private String phone;

    public Customer() {
    }

    public Customer(Long id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}
