package com.jpbelon.fincore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateCustomerRequest(

        @Schema(
                description = "Customer name",
                example = "John Silva"
        )
        @NotBlank(message = "Name is required")
        String name,

        @Schema(
                description = "Customer email",
                example = "john@email.com"
        )
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email

) {
}