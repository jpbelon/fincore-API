package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.domain.TransactionType;
import com.jpbelon.fincore.exception.AccountNotFoundException;
import com.jpbelon.fincore.exception.CustomerNotFoundException;
import com.jpbelon.fincore.exception.ForbiddenOperationException;
import com.jpbelon.fincore.repository.AccountRepository;
import com.jpbelon.fincore.repository.CustomerRepository;
import com.jpbelon.fincore.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account createAccount(
            String accountNumber,
            Long customerId
    ) {

        Customer customer =
                customerRepository
                        .findById(customerId)
                        .orElseThrow(
                                () ->
                                        new CustomerNotFoundException(
                                                customerId
                                        )
                        );

        Account account =
                new Account(
                        accountNumber,
                        customer
                );

        return accountRepository.save(account);
    }

    public Account findAccountById(Long id) {

        return accountRepository
                .findById(id)
                .orElseThrow(
                        () ->
                                new AccountNotFoundException(id)
                );
    }

    public Account findOwnAccountById(
            Long accountId,
            String authenticatedEmail
    ) {

        Account account =
                findAccountById(accountId);

        validateOwnership(
                account,
                authenticatedEmail
        );

        return account;
    }

    @Transactional
    public Account deposit(
            Long accountId,
            BigDecimal amount,
            String authenticatedEmail
    ) {

        Account account =
                findOwnAccountById(
                        accountId,
                        authenticatedEmail
                );

        account.deposit(amount);

        Account savedAccount =
                accountRepository.save(account);

        transactionRepository.save(
                new Transaction(
                        TransactionType.DEPOSIT,
                        amount,
                        savedAccount
                )
        );

        return savedAccount;
    }

    @Transactional
    public Account withdraw(
            Long accountId,
            BigDecimal amount,
            String authenticatedEmail
    ) {

        Account account =
                findOwnAccountById(
                        accountId,
                        authenticatedEmail
                );

        account.withdraw(amount);

        Account savedAccount =
                accountRepository.save(account);

        transactionRepository.save(
                new Transaction(
                        TransactionType.WITHDRAWAL,
                        amount,
                        savedAccount
                )
        );

        return savedAccount;
    }

    public List<Transaction> getStatement(
            Long accountId
    ) {

        if (!accountRepository.existsById(accountId)) {

            throw new AccountNotFoundException(
                    accountId
            );
        }

        return transactionRepository
                .findByAccountIdOrderByDateAsc(
                        accountId
                );
    }

    public List<Transaction> getOwnStatement(
            Long accountId,
            String authenticatedEmail
    ) {

        findOwnAccountById(
                accountId,
                authenticatedEmail
        );

        return getStatement(accountId);
    }

    @Transactional
    public Account blockAccount(Long accountId) {

        Account account =
                findAccountById(accountId);

        account.block();

        return accountRepository.save(account);
    }

    private void validateOwnership(
            Account account,
            String authenticatedEmail
    ) {

        String ownerEmail =
                account
                        .getCustomer()
                        .getEmail();

        if (!ownerEmail.equalsIgnoreCase(
                authenticatedEmail
        )) {

            throw new ForbiddenOperationException(
                    "You cannot access another customer's account."
            );
        }
    }
}