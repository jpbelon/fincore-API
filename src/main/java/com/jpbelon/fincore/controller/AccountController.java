package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.dto.request.AmountRequest;
import com.jpbelon.fincore.dto.request.CreateAccountRequest;
import com.jpbelon.fincore.dto.response.AccountResponse;
import com.jpbelon.fincore.dto.response.TransactionResponse;
import com.jpbelon.fincore.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
            @Valid
            @RequestBody
            CreateAccountRequest request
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
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(
            summary = "Find own account by ID",
            description = "Returns the authenticated customer's bank account."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Account found"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Account does not belong to authenticated customer"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    public ResponseEntity<AccountResponse> findAccountById(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Account account =
                accountService.findOwnAccountById(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(
                AccountResponse.from(account)
        );
    }

    @PostMapping("/{id}/deposit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable Long id,
            @Valid
            @RequestBody
            AmountRequest request,
            Authentication authentication
    ) {

        Account account =
                accountService.deposit(
                        id,
                        request.amount(),
                        authentication.getName()
                );

        return ResponseEntity.ok(
                AccountResponse.from(account)
        );
    }

    @PostMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable Long id,
            @Valid
            @RequestBody
            AmountRequest request,
            Authentication authentication
    ) {

        Account account =
                accountService.withdraw(
                        id,
                        request.amount(),
                        authentication.getName()
                );

        return ResponseEntity.ok(
                AccountResponse.from(account)
        );
    }

    @GetMapping("/{id}/transactions")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(
            summary = "Get own account statement",
            description = "Returns the authenticated customer's transaction history."
    )
    public ResponseEntity<List<TransactionResponse>>
    getStatement(
            @PathVariable Long id,
            Authentication authentication
    ) {

        List<TransactionResponse> transactions =
                accountService
                        .getOwnStatement(
                                id,
                                authentication.getName()
                        )
                        .stream()
                        .map(TransactionResponse::from)
                        .toList();

        return ResponseEntity.ok(
                transactions
        );
    }

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Block account",
            description = "Blocks a bank account. Admin access only."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Account blocked successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator permission required"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    public ResponseEntity<AccountResponse> blockAccount(
            @PathVariable Long id
    ) {

        Account account =
                accountService.blockAccount(id);

        return ResponseEntity.ok(
                AccountResponse.from(account)
        );
    }
}