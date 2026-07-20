package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.controller.request.AmountRequest;
import com.jpbelon.fincore.controller.request.CreateAccountRequest;
import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(
            @RequestBody CreateAccountRequest request
    ) {
        Optional<Account> account =
                accountService.createAccount(
                        request.accountNumber(),
                        request.customerId()
                );

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(account.get());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> findAccountById(
            @PathVariable Long id
    ) {
        Optional<Account> account =
                accountService.findAccountById(id);

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(account.get());
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable Long id,
            @RequestBody AmountRequest request
    ) {
        Optional<Account> account =
                accountService.deposit(
                        id,
                        request.amount()
                );

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(account.get());
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable Long id,
            @RequestBody AmountRequest request
    ) {
        Optional<Account> account =
                accountService.withdraw(
                        id,
                        request.amount()
                );

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(account.get());
    }
}