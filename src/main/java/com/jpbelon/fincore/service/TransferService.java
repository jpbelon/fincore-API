package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TransferService {

    private final AccountService accountService;

    public TransferService(AccountService accountService) {
        this.accountService = accountService;
    }

    @Transactional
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

        Account foundSourceAccount =
                sourceAccount.get();

        Account foundDestinationAccount =
                destinationAccount.get();

        foundSourceAccount.transferTo(
                foundDestinationAccount,
                amount
        );

        Account savedSourceAccount =
                accountService.saveAccount(
                        foundSourceAccount
                );

        Account savedDestinationAccount =
                accountService.saveAccount(
                        foundDestinationAccount
                );

        Transaction transferOut =
                new Transaction(
                        TransactionType.TRANSFER_OUT,
                        amount,
                        savedSourceAccount
                );

        Transaction transferIn =
                new Transaction(
                        TransactionType.TRANSFER_IN,
                        amount,
                        savedDestinationAccount
                );

        accountService.saveTransaction(transferOut);
        accountService.saveTransaction(transferIn);

        return Optional.of(savedSourceAccount);
    }
}