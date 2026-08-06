package com.jpbelon.fincore.repository;

import com.jpbelon.fincore.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountIdOrderByDateAsc(
            Long accountId
    );
}