package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.dto.request.AmountRequest;
import com.jpbelon.fincore.dto.request.CreateAccountRequest;
import com.jpbelon.fincore.dto.response.AccountResponse;
import com.jpbelon.fincore.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(
            AccountService accountService
    ) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
           @Valid @RequestBody CreateAccountRequest request
    ) {
        Optional<Account> account =
                accountService.createAccount(
                        request.accountNumber(),
                        request.customerId()
                );

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        AccountResponse response =
                AccountResponse.from(account.get());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> findAccountById(
            @PathVariable Long id
    ) {
        Optional<Account> account =
                accountService.findAccountById(id);

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                AccountResponse.from(account.get())
        );
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable Long id,
            @Valid @RequestBody AmountRequest request
    ) {
        Optional<Account> account =
                accountService.deposit(
                        id,
                        request.amount()
                );

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                AccountResponse.from(account.get())
        );
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable Long id,
            @Valid @RequestBody AmountRequest request
    ) {
        Optional<Account> account =
                accountService.withdraw(
                        id,
                        request.amount()
                );

        if (account.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                AccountResponse.from(account.get())
        );
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<Transaction>> getStatement(
            @PathVariable Long id
    ) {
        Optional<List<Transaction>> transactions =
                accountService.getStatement(id);

        if (transactions.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(transactions.get());
    }
}