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
        @NotNull
        @Positive
        Long sourceAccountId,

        @Schema(
                description = "Destination account ID",
                example = "2"
        )
        @NotNull
        @Positive
        Long destinationAccountId,

        @Schema(
                description = "Amount to transfer",
                example = "300.00"
        )
        @NotNull
        @Positive
        BigDecimal amount

) {
}