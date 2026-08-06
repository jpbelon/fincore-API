package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.dto.request.TransferRequest;
import com.jpbelon.fincore.dto.response.TransferResponse;
import com.jpbelon.fincore.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(
            TransferService transferService
    ) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(
            @Valid @RequestBody TransferRequest request
    ) {
        Optional<Account> sourceAccount =
                transferService.transfer(
                        request.sourceAccountId(),
                        request.destinationAccountId(),
                        request.amount()
                );

        if (sourceAccount.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        TransferResponse response =
                TransferResponse.from(
                        sourceAccount.get(),
                        request.destinationAccountId(),
                        request.amount()
                );

        return ResponseEntity.ok(response);
    }
}