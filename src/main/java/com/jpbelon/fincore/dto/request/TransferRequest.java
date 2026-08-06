package com.jpbelon.fincore.dto.request;

import java.math.BigDecimal;

public record TransferRequest(
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount
) {
}