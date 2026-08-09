package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.dto.request.TransferRequest;
import com.jpbelon.fincore.dto.response.TransferResponse;
import com.jpbelon.fincore.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
@Tag(
        name = "Transfers",
        description = "Bank transfer endpoints"
)
public class TransferController {

    private final TransferService transferService;

    public TransferController(
            TransferService transferService
    ) {
        this.transferService = transferService;
    }

    @PostMapping
    @Operation(
            summary = "Transfer money",
            description = "Transfers an amount from one bank account to another."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transfer completed successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid transfer or insufficient balance"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Source or destination account not found"
            )
    })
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