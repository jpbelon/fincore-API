package com.jpbelon.fincore.dto.request;

import java.math.BigDecimal;

public record AmountRequest(
        BigDecimal amount
) {
}