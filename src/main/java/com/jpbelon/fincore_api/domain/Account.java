package com.jpbelon.fincore_api.domain;

import java.math.BigDecimal;

public class Account {

    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private Customer customer;

    public Account(Long id, String accountNumber, Customer customer) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO;
        this.customer = customer;
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Customer getCustomer() {
        return customer;
    }
}