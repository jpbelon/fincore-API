package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.exception.CustomerNotFoundException;
import com.jpbelon.fincore.exception.DuplicateEmailException;
import com.jpbelon.fincore.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(
            CustomerRepository customerRepository
    ) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(
            String name,
            String email
    ) {
        if (customerRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }

        Customer customer =
                new Customer(name, email);

        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer findCustomerById(Long id) {
        return customerRepository
                .findById(id)
                .orElseThrow(
                        () -> new CustomerNotFoundException(id)
                );
    }
}