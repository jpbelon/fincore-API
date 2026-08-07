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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

        Account account =
                accountService.createAccount(
                        request.accountNumber(),
                        request.customerId()
                );

        AccountResponse response =
                AccountResponse.from(account);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> findAccountById(
            @PathVariable Long id
    ) {

        Account account =
                accountService.findAccountById(id);

        AccountResponse response =
                AccountResponse.from(account);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable Long id,
            @Valid @RequestBody AmountRequest request
    ) {

        Account account =
                accountService.deposit(
                        id,
                        request.amount()
                );

        AccountResponse response =
                AccountResponse.from(account);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable Long id,
            @Valid @RequestBody AmountRequest request
    ) {

        Account account =
                accountService.withdraw(
                        id,
                        request.amount()
                );

        AccountResponse response =
                AccountResponse.from(account);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<Transaction>> getStatement(
            @PathVariable Long id
    ) {

        List<Transaction> transactions =
                accountService.getStatement(id);

        return ResponseEntity.ok(transactions);
    }
}