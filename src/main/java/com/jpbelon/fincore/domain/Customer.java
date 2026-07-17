package com.jpbelon.fincore.domain;

public class Customer {

    private static Long nextId = 1L;

    private Long id;
    private String name;
    private String email;

    public Customer() {
        this.id = nextId++;
    }

    public Customer(String name, String email) {
        this();
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}