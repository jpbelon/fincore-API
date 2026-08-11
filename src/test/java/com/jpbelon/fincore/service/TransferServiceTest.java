package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.domain.Transaction;
import com.jpbelon.fincore.exception.AccountNotFoundException;
import com.jpbelon.fincore.exception.ForbiddenOperationException;
import com.jpbelon.fincore.exception.InsufficientBalanceException;
import com.jpbelon.fincore.exception.InvalidAmountException;
import com.jpbelon.fincore.exception.InvalidTransferException;
import com.jpbelon.fincore.repository.AccountRepository;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private Account sourceAccount;

    @Mock
    private Account destinationAccount;

    @Mock
    private Customer customer;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldTransferSuccessfully() {

        // Arrange
        Long sourceAccountId = 1L;
        Long destinationAccountId = 2L;

        BigDecimal amount =
                new BigDecimal("300.00");

        String authenticatedEmail =
                "joao@email.com";

        when(
                accountRepository.findById(
                        sourceAccountId
                )
        ).thenReturn(
                Optional.of(sourceAccount)
        );

        when(
                accountRepository.findById(
                        destinationAccountId
                )
        ).thenReturn(
                Optional.of(destinationAccount)
        );

        when(
                sourceAccount.getCustomer()
        ).thenReturn(customer);

        when(
                customer.getEmail()
        ).thenReturn(authenticatedEmail);

        when(
                accountRepository.save(
                        sourceAccount
                )
        ).thenReturn(sourceAccount);

        when(
                accountRepository.save(
                        destinationAccount
                )
        ).thenReturn(destinationAccount);

        // Act
        Account result =
                transferService.transfer(
                        sourceAccountId,
                        destinationAccountId,
                        amount,
                        authenticatedEmail
                );

        // Assert
        assertSame(
                sourceAccount,
                result
        );

        verify(sourceAccount)
                .transferTo(
                        destinationAccount,
                        amount
                );

        verify(accountRepository)
                .save(sourceAccount);

        verify(accountRepository)
                .save(destinationAccount);

        verify(
                transactionRepository,
                times(2)
        ).save(
                any(Transaction.class)
        );
    }

    @Test
    void shouldThrowExceptionWhenSourceAccountDoesNotExist() {

        // Arrange
        Long sourceAccountId = 999L;
        Long destinationAccountId = 2L;

        BigDecimal amount =
                new BigDecimal("300.00");

        String authenticatedEmail =
                "joao@email.com";

        when(
                accountRepository.findById(
                        sourceAccountId
                )
        ).thenReturn(
                Optional.empty()
        );

        // Act + Assert
        assertThrows(
                AccountNotFoundException.class,
                () ->
                        transferService.transfer(
                                sourceAccountId,
                                destinationAccountId,
                                amount,
                                authenticatedEmail
                        )
        );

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
    void shouldThrowExceptionWhenBalanceIsInsufficient() {

        // Arrange
        Long sourceAccountId = 1L;
        Long destinationAccountId = 2L;

        BigDecimal amount =
                new BigDecimal("1000.00");

        String authenticatedEmail =
                "joao@email.com";

        when(
                accountRepository.findById(
                        sourceAccountId
                )
        ).thenReturn(
                Optional.of(sourceAccount)
        );

        when(
                accountRepository.findById(
                        destinationAccountId
                )
        ).thenReturn(
                Optional.of(destinationAccount)
        );

        when(
                sourceAccount.getCustomer()
        ).thenReturn(customer);

        when(
                customer.getEmail()
        ).thenReturn(authenticatedEmail);

        doThrow(
                new InsufficientBalanceException(
                        "Insufficient balance to complete the operation."
                )
        )
                .when(sourceAccount)
                .transferTo(
                        destinationAccount,
                        amount
                );

        // Act + Assert
        assertThrows(
                InsufficientBalanceException.class,
                () ->
                        transferService.transfer(
                                sourceAccountId,
                                destinationAccountId,
                                amount,
                                authenticatedEmail
                        )
        );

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
    void shouldThrowExceptionWhenAmountIsInvalid() {

        // Arrange
        Long sourceAccountId = 1L;
        Long destinationAccountId = 2L;

        BigDecimal amount =
                new BigDecimal("-100.00");

        String authenticatedEmail =
                "joao@email.com";

        when(
                accountRepository.findById(
                        sourceAccountId
                )
        ).thenReturn(
                Optional.of(sourceAccount)
        );

        when(
                accountRepository.findById(
                        destinationAccountId
                )
        ).thenReturn(
                Optional.of(destinationAccount)
        );

        when(
                sourceAccount.getCustomer()
        ).thenReturn(customer);

        when(
                customer.getEmail()
        ).thenReturn(authenticatedEmail);

        doThrow(
                new InvalidAmountException(
                        "Amount must be greater than zero."
                )
        )
                .when(sourceAccount)
                .transferTo(
                        destinationAccount,
                        amount
                );

        // Act + Assert
        assertThrows(
                InvalidAmountException.class,
                () ->
                        transferService.transfer(
                                sourceAccountId,
                                destinationAccountId,
                                amount,
                                authenticatedEmail
                        )
        );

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
    void shouldThrowExceptionWhenSourceAndDestinationAreTheSame() {

        // Arrange
        Long accountId = 1L;

        BigDecimal amount =
                new BigDecimal("300.00");

        String authenticatedEmail =
                "joao@email.com";

        // Act + Assert
        assertThrows(
                InvalidTransferException.class,
                () ->
                        transferService.transfer(
                                accountId,
                                accountId,
                                amount,
                                authenticatedEmail
                        )
        );

        verifyNoInteractions(
                accountRepository,
                transactionRepository
        );
    }

    @Test
    void shouldThrowExceptionWhenSourceAccountDoesNotBelongToUser() {

        // Arrange
        Long sourceAccountId = 1L;
        Long destinationAccountId = 2L;

        BigDecimal amount =
                new BigDecimal("300.00");

        when(
                accountRepository.findById(
                        sourceAccountId
                )
        ).thenReturn(
                Optional.of(sourceAccount)
        );

        when(
                accountRepository.findById(
                        destinationAccountId
                )
        ).thenReturn(
                Optional.of(destinationAccount)
        );

        when(
                sourceAccount.getCustomer()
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
                        transferService.transfer(
                                sourceAccountId,
                                destinationAccountId,
                                amount,
                                "joao@email.com"
                        )
        );

        verify(
                sourceAccount,
                never()
        ).transferTo(
                destinationAccount,
                amount
        );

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
}