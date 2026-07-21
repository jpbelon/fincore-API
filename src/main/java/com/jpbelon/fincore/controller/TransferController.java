package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.controller.request.TransferRequest;
import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.service.TransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<Account> transfer(
            @RequestBody TransferRequest request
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

        return ResponseEntity.ok(sourceAccount.get());
    }
}