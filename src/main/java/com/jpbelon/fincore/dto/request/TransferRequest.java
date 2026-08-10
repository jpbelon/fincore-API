package com.jpbelon.fincore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(

        @Schema(
                description = "Source account ID",
                example = "1"
        )
        @NotNull(message = "Source account ID is required")
        @Positive(message = "Source account ID must be positive")
        Long sourceAccountId,

        @NotNull(message = "Destination account ID is required")
        @Positive(message = "Destination account ID must be positive")
        Long destinationAccountId,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount

) {
}