package com.jpbelon.fincore.repository;

import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountIdOrderByDateAsc(
            Long accountId
    );

    Page<Transaction> findByType(
            TransactionType type,
            Pageable pageable
    );
}