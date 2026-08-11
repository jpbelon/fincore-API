package com.jpbelon.fincore.domain;

import com.jpbelon.fincore.exception.InsufficientBalanceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {

        Customer customer =
                new Customer(
                        "Joao",
                        "joao@email.com"
                );

        account =
                new Account(
                        "123456",
                        customer
                );
    }

    @Test
    void shouldDepositValidAmount() {

        // Arrange
        BigDecimal amount =
                new BigDecimal("1000.00");

        // Act
        account.deposit(amount);

        // Assert
        assertEquals(
                new BigDecimal("1000.00"),
                account.getBalance()
        );
    }

    @Test
    void shouldWithdrawValidAmount() {

        // Arrange
        account.deposit(
                new BigDecimal("1000.00")
        );

        BigDecimal withdrawalAmount =
                new BigDecimal("300.00");

        // Act
        account.withdraw(
                withdrawalAmount
        );

        // Assert
        assertEquals(
                new BigDecimal("700.00"),
                account.getBalance()
        );
    }

    @Test
    void shouldThrowExceptionWhenBalanceIsInsufficient() {

        // Arrange
        account.deposit(
                new BigDecimal("500.00")
        );

        BigDecimal withdrawalAmount =
                new BigDecimal("1000.00");

        // Act + Assert
        assertThrows(
                InsufficientBalanceException.class,
                () ->
                        account.withdraw(
                                withdrawalAmount
                        )
        );
    }
}