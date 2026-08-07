package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.dto.request.CreateCustomerRequest;
import com.jpbelon.fincore.dto.response.CustomerResponse;
import com.jpbelon.fincore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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