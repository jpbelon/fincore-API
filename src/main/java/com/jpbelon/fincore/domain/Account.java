package com.jpbelon.fincore.domain;

import com.jpbelon.fincore.exception.InsufficientBalanceException;
import com.jpbelon.fincore.exception.InvalidAmountException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Transient
    private List<Transaction> transactions;

    protected Account() {
        this.balance = BigDecimal.ZERO;
        this.transactions = new ArrayList<>();
    }

    public Account(String accountNumber, Customer customer) {
        this();
        this.accountNumber = accountNumber;
        this.customer = customer;
    }

    public void deposit(BigDecimal amount) {
        credit(amount, TransactionType.DEPOSIT);
    }

    public void withdraw(BigDecimal amount) {
        debit(amount, TransactionType.WITHDRAWAL);
    }

    public void transferTo(
            Account destinationAccount,
            BigDecimal amount
    ) {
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

        destinationAccount.credit(
                amount,
                TransactionType.TRANSFER_IN
        );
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
        Transaction transaction =
                new Transaction(type, amount);

        transactions.add(transaction);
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