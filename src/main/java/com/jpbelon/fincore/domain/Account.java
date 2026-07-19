package com.jpbelon.fincore.domain;

import com.jpbelon.fincore.exception.InsufficientBalanceException;
import com.jpbelon.fincore.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Account {

    private static Long nextId = 1L;

    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private Customer customer;
    private List<Transaction> transactions;

    public Account(String accountNumber, Customer customer) {
        this.id = nextId++;
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO;
        this.customer = customer;
        this.transactions = new ArrayList<>();
    }

    public void deposit(BigDecimal amount) {
        credit(amount, TransactionType.DEPOSIT);
    }

    public void withdraw(BigDecimal amount) {
        debit(amount, TransactionType.WITHDRAWAL);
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

        debit(amount, TransactionType.TRANSFER_OUT);
        destinationAccount.credit(amount, TransactionType.TRANSFER_IN);
    }

    private void credit(
            BigDecimal amount,
            TransactionType transactionType
    ) {
        validateAmount(amount);

        balance = balance.add(amount);
        addTransaction(transactionType, amount);
    }

    private void debit(
            BigDecimal amount,
            TransactionType transactionType
    ) {
        validateAmount(amount);

        if (amount.compareTo(balance) > 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance to complete the operation."
            );
        }

        balance = balance.subtract(amount);
        addTransaction(transactionType, amount);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidAmountException(
                    "Amount must be greater than zero."
            );
        }
    }

    private void addTransaction(
            TransactionType type,
            BigDecimal amount
    ) {
        Transaction transaction = new Transaction(type, amount);
        transactions.add(transaction);
    }

    public void showStatement() {
        System.out.println(
                "Statement for account: " + accountNumber
        );

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }

        System.out.println("Current balance: " + balance);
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

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }
}