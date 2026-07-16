package com.jpbelon.fincore_api.domain;

import com.jpbelon.fincore_api.exception.InsufficientBalanceException;
import com.jpbelon.fincore_api.exception.InvalidAmountException;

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

    public void deposit(BigDecimal amount) {
        validateAmount(amount);

        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);

        if (amount.compareTo(balance) > 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance to complete the withdrawal."
            );
        }

        balance = balance.subtract(amount);
    }

    public void transferTo(Account destinationAccount, BigDecimal amount) {
        if (destinationAccount == null) {
            throw new IllegalArgumentException(
                    "Destination account must not be null."
            );
        }

        if (this == destinationAccount) {
            throw new IllegalArgumentException(
                    "Source and destination accounts must be different."
            );
        }

        withdraw(amount);
        destinationAccount.deposit(amount);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero."
            );
        }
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