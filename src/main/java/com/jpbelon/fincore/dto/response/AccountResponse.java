package com.jpbelon.fincore.dto.response;

import com.jpbelon.fincore.domain.Account;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        BigDecimal balance,
        CustomerResponse customer,
        boolean blocked
) {

    public static AccountResponse from(
            Account account
    ) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                CustomerResponse.from(
                        account.getCustomer()
                ),
                account.isBlocked()
        );
    }
}