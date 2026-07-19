package com.jpbelon.fincore.controller.request;

public record CreateAccountRequest(
        String accountNumber,
        Long customerId
) {
}