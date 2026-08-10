package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;
import com.jpbelon.fincore.exception.AccountNotFoundException;
import com.jpbelon.fincore.exception.ForbiddenOperationException;
import com.jpbelon.fincore.exception.InvalidTransferException;
import com.jpbelon.fincore.repository.AccountRepository;
import com.jpbelon.fincore.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransferService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Account transfer(
            Long sourceAccountId,
            Long destinationAccountId,
            BigDecimal amount,
            String authenticatedEmail
    ) {

        if (sourceAccountId.equals(
                destinationAccountId
        )) {

            throw new InvalidTransferException(
                    "Source and destination accounts must be different."
            );
        }

        Account sourceAccount =
                accountRepository
                        .findById(sourceAccountId)
                        .orElseThrow(
                                () ->
                                        new AccountNotFoundException(
                                                sourceAccountId
                                        )
                        );

        Account destinationAccount =
                accountRepository
                        .findById(destinationAccountId)
                        .orElseThrow(
                                () ->
                                        new AccountNotFoundException(
                                                destinationAccountId
                                        )
                        );

        String ownerEmail =
                sourceAccount
                        .getCustomer()
                        .getEmail();

        if (!ownerEmail.equalsIgnoreCase(
                authenticatedEmail
        )) {

            throw new ForbiddenOperationException(
                    "You cannot transfer money from another customer's account."
            );
        }

        sourceAccount.transferTo(
                destinationAccount,
                amount
        );

        Account savedSourceAccount =
                accountRepository.save(
                        sourceAccount
                );

        Account savedDestinationAccount =
                accountRepository.save(
                        destinationAccount
                );

        transactionRepository.save(
                new Transaction(
                        TransactionType.TRANSFER_OUT,
                        amount,
                        savedSourceAccount
                )
        );

        transactionRepository.save(
                new Transaction(
                        TransactionType.TRANSFER_IN,
                        amount,
                        savedDestinationAccount
                )
        );

        return savedSourceAccount;
    }
}