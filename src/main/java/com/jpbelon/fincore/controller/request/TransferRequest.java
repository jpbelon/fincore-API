package com.jpbelon.fincore.controller.request;

import java.math.BigDecimal;

public record TransferRequest(
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount
) {
}