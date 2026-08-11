package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.exception.AccountNotFoundException;
import com.jpbelon.fincore.exception.CustomerNotFoundException;
import com.jpbelon.fincore.exception.ForbiddenOperationException;
import com.jpbelon.fincore.repository.AccountRepository;
import com.jpbelon.fincore.repository.CustomerRepository;
import com.jpbelon.fincore.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private Account account;

    @Mock
    private Customer customer;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldCreateAccountSuccessfully() {

        // Arrange
        Long customerId = 1L;
        String accountNumber = "123456";

        when(
                customerRepository.findById(customerId)
        ).thenReturn(
                Optional.of(customer)
        );

        when(
                accountRepository.save(
                        any(Account.class)
                )
        ).thenReturn(account);

        // Act
        Account result =
                accountService.createAccount(
                        accountNumber,
                        customerId
                );

        // Assert
        assertSame(
                account,
                result
        );

        verify(customerRepository)
                .findById(customerId);

        verify(accountRepository)
                .save(
                        any(Account.class)
                );
    }

    @Test
    void shouldThrowExceptionWhenCreatingAccountForMissingCustomer() {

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
                        accountService.createAccount(
                                "123456",
                                customerId
                        )
        );

        verifyNoInteractions(
                accountRepository,
                transactionRepository
        );
    }

    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {

        // Arrange
        Long accountId = 999L;

        when(
                accountRepository.findById(accountId)
        ).thenReturn(
                Optional.empty()
        );

        // Act + Assert
        assertThrows(
                AccountNotFoundException.class,
                () ->
                        accountService.findAccountById(
                                accountId
                        )
        );
    }

    @Test
    void shouldDepositSuccessfullyAndRegisterTransaction() {

        // Arrange
        Long accountId = 1L;

        BigDecimal amount =
                new BigDecimal("500.00");

        String authenticatedEmail =
                "joao@email.com";

        when(
                accountRepository.findById(accountId)
        ).thenReturn(
                Optional.of(account)
        );

        when(
                account.getCustomer()
        ).thenReturn(customer);

        when(
                customer.getEmail()
        ).thenReturn(authenticatedEmail);

        when(
                accountRepository.save(account)
        ).thenReturn(account);

        // Act
        Account result =
                accountService.deposit(
                        accountId,
                        amount,
                        authenticatedEmail
                );

        // Assert
        assertSame(
                account,
                result
        );

        verify(account)
                .deposit(amount);

        verify(accountRepository)
                .save(account);

        verify(transactionRepository)
                .save(
                        any(Transaction.class)
                );
    }

    @Test
    void shouldThrowExceptionWhenAccountDoesNotBelongToUser() {

        // Arrange
        Long accountId = 1L;

        BigDecimal amount =
                new BigDecimal("500.00");

        when(
                accountRepository.findById(accountId)
        ).thenReturn(
                Optional.of(account)
        );

        when(
                account.getCustomer()
        ).thenReturn(customer);

        when(
                customer.getEmail()
        ).thenReturn(
                "maria@email.com"
        );

        // Act + Assert
        assertThrows(
                ForbiddenOperationException.class,
                () ->
                        accountService.deposit(
                                accountId,
                                amount,
                                "joao@email.com"
                        )
        );

        verify(
                account,
                never()
        ).deposit(amount);

        verify(
                accountRepository,
                never()
        ).save(
                any(Account.class)
        );

        verify(
                transactionRepository,
                never()
        ).save(
                any(Transaction.class)
        );
    }

    @Test
    void shouldBlockAccountSuccessfully() {

        // Arrange
        Long accountId = 1L;

        when(
                accountRepository.findById(accountId)
        ).thenReturn(
                Optional.of(account)
        );

        when(
                accountRepository.save(account)
        ).thenReturn(account);

        // Act
        Account result =
                accountService.blockAccount(
                        accountId
                );

        // Assert
        assertSame(
                account,
                result
        );

        verify(account)
                .block();

        verify(accountRepository)
                .save(account);
    }
}