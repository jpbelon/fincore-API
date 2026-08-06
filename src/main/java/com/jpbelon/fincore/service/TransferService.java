package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TransferService {

    private final AccountService accountService;

    public TransferService(AccountService accountService) {
        this.accountService = accountService;
    }

    public Optional<Account> transfer(
            Long sourceAccountId,
            Long destinationAccountId,
            BigDecimal amount
    ) {
        Optional<Account> sourceAccount =
                accountService.findAccountById(sourceAccountId);

        Optional<Account> destinationAccount =
                accountService.findAccountById(destinationAccountId);

        if (sourceAccount.isEmpty()
                || destinationAccount.isEmpty()) {

            return Optional.empty();
        }

        Account foundSourceAccount = sourceAccount.get();

        Account foundDestinationAccount =
                destinationAccount.get();

        foundSourceAccount.transferTo(
                foundDestinationAccount,
                amount
        );

        accountService.saveAccount(foundSourceAccount);
        accountService.saveAccount(foundDestinationAccount);

        return Optional.of(foundSourceAccount);
    }
}