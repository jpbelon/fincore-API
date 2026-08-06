package com.jpbelon.fincore.dto.request;

public record CreateCustomerRequest(
        String name,
        String email
) {
}