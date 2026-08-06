package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService customerService;

    public AccountService(
            AccountRepository accountRepository,
            CustomerService customerService
    ) {
        this.accountRepository = accountRepository;
        this.customerService = customerService;
    }

    public Optional<Account> createAccount(
            String accountNumber,
            Long customerId
    ) {
        Optional<Customer> customer =
                customerService.findCustomerById(customerId);

        if (customer.isEmpty()) {
            return Optional.empty();
        }

        Account account = new Account(
                accountNumber,
                customer.get()
        );

        Account savedAccount =
                accountRepository.save(account);

        return Optional.of(savedAccount);
    }

    public Optional<Account> findAccountById(Long id) {
        return accountRepository.findById(id);
    }

    public Optional<Account> deposit(
            Long accountId,
            BigDecimal amount
    ) {
        Optional<Account> account =
                accountRepository.findById(accountId);

        if (account.isEmpty()) {
            return Optional.empty();
        }

        Account foundAccount = account.get();

        foundAccount.deposit(amount);

        Account savedAccount =
                accountRepository.save(foundAccount);

        return Optional.of(savedAccount);
    }

    public Optional<Account> withdraw(
            Long accountId,
            BigDecimal amount
    ) {
        Optional<Account> account =
                accountRepository.findById(accountId);

        if (account.isEmpty()) {
            return Optional.empty();
        }

        Account foundAccount = account.get();

        foundAccount.withdraw(amount);

        Account savedAccount =
                accountRepository.save(foundAccount);

        return Optional.of(savedAccount);
    }

    public Account saveAccount(Account account) {
        return accountRepository.save(account);
    }
}