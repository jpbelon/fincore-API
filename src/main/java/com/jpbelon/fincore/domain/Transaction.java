package com.jpbelon.fincore.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private static Long nextId = 1L;

    private Long id;
    private TransactionType type;
    private BigDecimal amount;
    private LocalDateTime date;

    public Transaction(TransactionType type, BigDecimal amount) {
        this.id = nextId++;
        this.type = type;
        this.amount = amount;
        this.date = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", type=" + type +
                ", amount=" + amount +
                ", date=" + date +
                '}';
    }
}