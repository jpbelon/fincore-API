package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.dto.request.CreateCustomerRequest;
import com.jpbelon.fincore.dto.response.CustomerResponse;
import com.jpbelon.fincore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(
            CustomerService customerService
    ) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
           @Valid @RequestBody CreateCustomerRequest request
    ) {
        Customer savedCustomer =
                customerService.createCustomer(
                        request.name(),
                        request.email()
                );

        CustomerResponse response =
                CustomerResponse.from(savedCustomer);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>>
    getAllCustomers() {

        List<CustomerResponse> responses =
                customerService
                        .getAllCustomers()
                        .stream()
                        .map(CustomerResponse::from)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse>
    findCustomerById(
            @PathVariable Long id
    ) {
        Optional<Customer> customer =
                customerService.findCustomerById(id);

        if (customer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CustomerResponse response =
                CustomerResponse.from(customer.get());

        return ResponseEntity.ok(response);
    }
}