package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.TransactionType;
import com.jpbelon.fincore.dto.response.TransactionResponse;
import com.jpbelon.fincore.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }

    @GetMapping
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
                transactionService
                        .getAllTransactions(
                                type,
                                pageable
                        );

        return ResponseEntity.ok(transactions);
    }
}