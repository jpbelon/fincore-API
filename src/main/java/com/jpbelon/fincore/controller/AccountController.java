package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.dto.request.AmountRequest;
import com.jpbelon.fincore.dto.request.CreateAccountRequest;
import com.jpbelon.fincore.dto.response.AccountResponse;
import com.jpbelon.fincore.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
        name = "Accounts",
        description = "Bank account management endpoints"
)
public class AccountController {

    private final AccountService accountService;

    public AccountController(
            AccountService accountService
    ) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(
            summary = "Create an account",
            description = "Creates a new bank account for an existing customer."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Account created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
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
    @Operation(
            summary = "Find account by ID",
            description = "Returns a bank account using its unique identifier."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Account found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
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
    @Operation(
            summary = "Deposit money",
            description = "Deposits an amount into the specified bank account."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Deposit completed successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid deposit amount"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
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
    @Operation(
            summary = "Withdraw money",
            description = "Withdraws an amount from the specified bank account."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Withdrawal completed successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid amount or insufficient balance"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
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
    @Operation(
            summary = "Get account statement",
            description = "Returns the transaction history of a bank account."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Account transactions returned successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    public ResponseEntity<List<Transaction>> getStatement(
            @PathVariable Long id
    ) {

        List<Transaction> transactions =
                accountService.getStatement(id);

        return ResponseEntity.ok(transactions);
    }
}