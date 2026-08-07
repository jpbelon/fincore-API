package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.dto.request.TransferRequest;
import com.jpbelon.fincore.dto.response.TransferResponse;
import com.jpbelon.fincore.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        Account sourceAccount =
                transferService.transfer(
                        request.sourceAccountId(),
                        request.destinationAccountId(),
                        request.amount()
                );

        TransferResponse response =
                TransferResponse.from(
                        sourceAccount,
                        request.destinationAccountId(),
                        request.amount()
                );

        return ResponseEntity.ok(response);
    }
}