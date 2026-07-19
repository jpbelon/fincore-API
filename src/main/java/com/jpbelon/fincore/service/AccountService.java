package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import org.springframework.stereotype.Service;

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
}