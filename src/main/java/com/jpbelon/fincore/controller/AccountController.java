package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.controller.request.CreateAccountRequest;
import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}