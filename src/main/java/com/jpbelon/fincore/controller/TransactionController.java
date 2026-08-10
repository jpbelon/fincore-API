package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.TransactionType;
import com.jpbelon.fincore.dto.response.TransactionResponse;
import com.jpbelon.fincore.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@Tag(
        name = "Transactions",
        description = "Transaction query endpoints"
)
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "List transactions",
            description = "Returns global transactions using pagination, sorting and optional type filtering. Admin access only."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transactions returned successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator permission required"
            )
    })
    public ResponseEntity<Page<TransactionResponse>>
    getAllTransactions(

            @RequestParam(required = false)
            TransactionType type,

            @PageableDefault(
                    size = 10,
                    sort = "date",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        Page<TransactionResponse> transactions =
                transactionService.getAllTransactions(
                        type,
                        pageable
                );

        return ResponseEntity.ok(
                transactions
        );
    }
}