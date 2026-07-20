package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    private final List<Account> accounts = new ArrayList<>();
    private final CustomerService customerService;

    public AccountService(CustomerService customerService) {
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

        accounts.add(account);

        return Optional.of(account);
    }

    public Optional<Account> findAccountById(Long id) {
        return accounts.stream()
                .filter(account -> account.getId().equals(id))
                .findFirst();
    }

    public Optional<Account> deposit(
            Long accountId,
            BigDecimal amount
    ) {
        Optional<Account> account =
                findAccountById(accountId);

        if (account.isEmpty()) {
            return Optional.empty();
        }

        Account foundAccount = account.get();
        foundAccount.deposit(amount);

        return Optional.of(foundAccount);
    }

    public Optional<Account> withdraw(
            Long accountId,
            BigDecimal amount
    ) {
        Optional<Account> account =
                findAccountById(accountId);

        if (account.isEmpty()) {
            return Optional.empty();
        }

        Account foundAccount = account.get();
        foundAccount.withdraw(amount);

        return Optional.of(foundAccount);
    }
}