package com.jpbelon.fincore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateAccountRequest(

        @Schema(
                description = "Unique account number",
                example = "0001"
        )
        @NotBlank(message = "Account number is required")
        String accountNumber,

        @Schema(
                description = "ID of the account owner",
                example = "1"
        )
        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId

) {
}