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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(
            summary = "Transfer money",
            description = "Transfers money from an account owned by the authenticated customer."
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
                    responseCode = "403",
                    description = "Source account does not belong to authenticated customer"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Source or destination account not found"
            )
    })
    public ResponseEntity<TransferResponse> transfer(
            @Valid
            @RequestBody
            TransferRequest request,
            Authentication authentication
    ) {

        Account sourceAccount =
                transferService.transfer(
                        request.sourceAccountId(),
                        request.destinationAccountId(),
                        request.amount(),
                        authentication.getName()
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