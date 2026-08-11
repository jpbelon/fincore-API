package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.exception.CustomerNotFoundException;
import com.jpbelon.fincore.exception.DuplicateEmailException;
import com.jpbelon.fincore.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerSuccessfully() {

        // Arrange
        String name = "Joao";
        String email = "joao@email.com";

        Customer savedCustomer =
                new Customer(
                        name,
                        email
                );

        when(
                customerRepository.existsByEmail(email)
        ).thenReturn(false);

        when(
                customerRepository.save(
                        any(Customer.class)
                )
        ).thenReturn(savedCustomer);

        // Act
        Customer result =
                customerService.createCustomer(
                        name,
                        email
                );

        // Assert
        assertSame(
                savedCustomer,
                result
        );

        verify(customerRepository)
                .existsByEmail(email);

        verify(customerRepository)
                .save(
                        any(Customer.class)
                );
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        String email = "joao@email.com";

        when(
                customerRepository.existsByEmail(email)
        ).thenReturn(true);

        // Act + Assert
        assertThrows(
                DuplicateEmailException.class,
                () ->
                        customerService.createCustomer(
                                "Joao",
                                email
                        )
        );

        verify(
                customerRepository,
                never()
        ).save(
                any(Customer.class)
        );
    }

    @Test
    void shouldFindCustomerById() {

        // Arrange
        Long customerId = 1L;

        Customer customer =
                new Customer(
                        "Joao",
                        "joao@email.com"
                );

        when(
                customerRepository.findById(customerId)
        ).thenReturn(
                Optional.of(customer)
        );

        // Act
        Customer result =
                customerService.findCustomerById(
                        customerId
                );

        // Assert
        assertSame(
                customer,
                result
        );

        verify(customerRepository)
                .findById(customerId);
    }

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {

        // Arrange
        Long customerId = 999L;

        when(
                customerRepository.findById(customerId)
        ).thenReturn(
                Optional.empty()
        );

        // Act + Assert
        assertThrows(
                CustomerNotFoundException.class,
                () ->
                        customerService.findCustomerById(
                                customerId
                        )
        );
    }
}