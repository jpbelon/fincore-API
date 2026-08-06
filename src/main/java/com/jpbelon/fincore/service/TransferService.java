package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;
import com.jpbelon.fincore.repository.AccountRepository;
import com.jpbelon.fincore.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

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
    public Optional<Account> transfer(
            Long sourceAccountId,
            Long destinationAccountId,
            BigDecimal amount
    ) {
        Optional<Account> sourceAccount =
                accountRepository.findById(sourceAccountId);

        Optional<Account> destinationAccount =
                accountRepository.findById(destinationAccountId);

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

        Account savedSourceAccount =
                accountRepository.save(foundSourceAccount);

        Account savedDestinationAccount =
                accountRepository.save(
                        foundDestinationAccount
                );

        Transaction transferOut = new Transaction(
                TransactionType.TRANSFER_OUT,
                amount,
                savedSourceAccount
        );

        Transaction transferIn = new Transaction(
                TransactionType.TRANSFER_IN,
                amount,
                savedDestinationAccount
        );

        transactionRepository.save(transferOut);
        transactionRepository.save(transferIn);

        return Optional.of(savedSourceAccount);
    }
}