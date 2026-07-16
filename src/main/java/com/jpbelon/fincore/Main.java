package com.jpbelon.fincore;

import com.jpbelon.fincore.domain.Account;
import com.jpbelon.fincore.domain.Customer;
import com.jpbelon.fincore.exception.InsufficientBalanceException;
import com.jpbelon.fincore.exception.InvalidAmountException;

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
            sourceAccount.deposit(
                    new BigDecimal("1000.00")
            );

            sourceAccount.withdraw(
                    new BigDecimal("200.00")
            );

            sourceAccount.transferTo(
                    destinationAccount,
                    new BigDecimal("300.00")
            );

            System.out.println();
            sourceAccount.showStatement();

            System.out.println();
            destinationAccount.showStatement();

        } catch (InvalidAmountException |
                 InsufficientBalanceException |
                 IllegalArgumentException exception) {

            System.out.println(
                    "Operation failed: " + exception.getMessage()
            );
        }
    }
}
