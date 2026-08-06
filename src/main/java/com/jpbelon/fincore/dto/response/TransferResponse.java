package com.jpbelon.fincore.dto.response;

import com.jpbelon.fincore.domain.Account;

import java.math.BigDecimal;

public record TransferResponse(
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount,
        BigDecimal sourceBalance
) {

    public static TransferResponse from(
            Account sourceAccount,
            Long destinationAccountId,
            BigDecimal amount
    ) {
        return new TransferResponse(
                sourceAccount.getId(),
                destinationAccountId,
                amount,
                sourceAccount.getBalance()
        );
    }
}