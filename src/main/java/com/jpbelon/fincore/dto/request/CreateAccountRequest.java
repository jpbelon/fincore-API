package com.jpbelon.fincore.dto.request;

public record CreateAccountRequest(
        String accountNumber,
        Long customerId
) {
}