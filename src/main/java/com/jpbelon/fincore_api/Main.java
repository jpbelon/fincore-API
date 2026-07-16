package com.jpbelon.fincore_api;

import com.jpbelon.fincore_api.domain.Account;
import com.jpbelon.fincore_api.domain.Customer;
import com.jpbelon.fincore_api.exception.InsufficientBalanceException;
import com.jpbelon.fincore_api.exception.InvalidAmountException;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Customer firstCustomer = new Customer(
                1L,
                "Joao Belon",
                "joao@email.com"
        );

        Customer secondCustomer = new Customer(
                2L,
                "Maria Silva",
                "maria@email.com"
        );

        Account sourceAccount = new Account(
                1L,
                "0001",
                firstCustomer
        );

        Account destinationAccount = new Account(
                2L,
                "0002",
                secondCustomer
        );

        try {
            sourceAccount.deposit(new BigDecimal("1000.00"));
            destinationAccount.deposit(new BigDecimal("500.00"));

            System.out.println("Balances before transfer:");
            System.out.println(
                    "Source account: " + sourceAccount.getBalance()
            );
            System.out.println(
                    "Destination account: " + destinationAccount.getBalance()
            );

            sourceAccount.transferTo(
                    destinationAccount,
                    new BigDecimal("300.00")
            );

            System.out.println();
            System.out.println("Balances after transfer:");
            System.out.println(
                    "Source account: " + sourceAccount.getBalance()
            );
            System.out.println(
                    "Destination account: " + destinationAccount.getBalance()
            );

        } catch (InvalidAmountException |
                 InsufficientBalanceException |
                 IllegalArgumentException exception) {

            System.out.println(
                    "Operation failed: " + exception.getMessage()
            );
        }
    }
}
