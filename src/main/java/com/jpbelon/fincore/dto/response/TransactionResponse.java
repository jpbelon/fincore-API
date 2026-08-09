package com.jpbelon.fincore.dto.response;

import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        LocalDateTime date,
        Long accountId
) {

    public static TransactionResponse from(
            Transaction transaction
    ) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getDate(),
                transaction.getAccount().getId()
        );
    }
}