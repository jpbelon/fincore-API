package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.dto.request.CreateCustomerRequest;
import com.jpbelon.fincore.dto.response.CustomerResponse;
import com.jpbelon.fincore.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customers")
@Tag(
        name = "Customers",
        description = "Customer management endpoints"
)
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(
            CustomerService customerService
    ) {
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(
            summary = "Create a customer",
            description = "Creates a new customer in the system."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Customer created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Email is already registered"
            )
    })
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid
            @RequestBody
            CreateCustomerRequest request
    ) {

        Customer customer =
                customerService.createCustomer(
                        request.name(),
                        request.email()
                );

        CustomerResponse response =
                CustomerResponse.from(customer);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "List customers",
            description = "Returns all registered customers. Admin access only."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Customers returned successfully"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Administrator permission required"
            )
    })
    public ResponseEntity<List<CustomerResponse>>
    getAllCustomers() {

        List<CustomerResponse> customers =
                customerService
                        .getAllCustomers()
                        .stream()
                        .map(CustomerResponse::from)
                        .toList();

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Find customer by ID",
            description = "Returns a customer using its unique identifier."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Customer found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public ResponseEntity<CustomerResponse>
    findCustomerById(
            @PathVariable Long id
    ) {

        Customer customer =
                customerService.findCustomerById(id);

        CustomerResponse response =
                CustomerResponse.from(customer);

        return ResponseEntity.ok(response);
    }
}