package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;
import com.jpbelon.fincore.dto.response.TransactionResponse;
import com.jpbelon.fincore.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository
    ) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAllTransactions(
            TransactionType type,
            Pageable pageable
    ) {

        Page<Transaction> transactions;

        if (type == null) {
            transactions =
                    transactionRepository.findAll(pageable);
        } else {
            transactions =
                    transactionRepository.findByType(
                            type,
                            pageable
                    );
        }

        return transactions.map(
                TransactionResponse::from
        );
    }
}