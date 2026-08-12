package com.jpbelon.fincore.domain;

import com.jpbelon.fincore.exception.AccountBlockedException;
import com.jpbelon.fincore.exception.InsufficientBalanceException;
import com.jpbelon.fincore.exception.InvalidAmountException;
import com.jpbelon.fincore.exception.InvalidTransferException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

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

    @Column(nullable = false)
    private boolean blocked = false;

    protected Account() {
        this.balance = BigDecimal.ZERO;
    }

    public Account(
            String accountNumber,
            Customer customer
    ) {
        this();
        this.accountNumber = accountNumber;
        this.customer = customer;
    }

    public void deposit(BigDecimal amount) {

        ensureNotBlocked();

        credit(amount);
    }

    public void withdraw(BigDecimal amount) {

        ensureNotBlocked();

        debit(amount);
    }

    public void transferTo(
            Account destinationAccount,
            BigDecimal amount
    ) {

        if (destinationAccount == null) {
            throw new InvalidTransferException(
                    "Destination account must not be null."
            );
        }

        ensureNotBlocked();
        destinationAccount.ensureNotBlocked();

        if (
                this == destinationAccount ||
                        (
                                this.id != null &&
                                        this.id.equals(destinationAccount.id)
                        )
        ) {

            throw new InvalidTransferException(
                    "Source and destination accounts must be different."
            );
        }

        debit(amount);

        destinationAccount.credit(amount);
    }

    public void block() {
        this.blocked = true;
    }

    private void ensureNotBlocked() {

        if (blocked) {
            throw new AccountBlockedException(
                    "Account is blocked."
            );
        }
    }

    private void credit(BigDecimal amount) {

        validateAmount(amount);

        balance = balance.add(amount);
    }

    private void debit(BigDecimal amount) {

        validateAmount(amount);

        if (amount.compareTo(balance) > 0) {

            throw new InsufficientBalanceException(
                    "Insufficient balance to complete the operation."
            );
        }

        balance = balance.subtract(amount);
    }

    private void validateAmount(BigDecimal amount) {

        if (
                amount == null ||
                        amount.compareTo(BigDecimal.ZERO) <= 0
        ) {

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

    public boolean isBlocked() {
        return blocked;
    }
}