package com.jpbelon.fincore_api;

import com.jpbelon.fincore_api.domain.Account;
import com.jpbelon.fincore_api.domain.Customer;
import com.jpbelon.fincore_api.exception.InsufficientBalanceException;
import com.jpbelon.fincore_api.exception.InvalidAmountException;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer(
                1L,
                "Joao Belon",
                "joao@email.com"
        );

        Account account = new Account(
                1L,
                "0001",
                customer
        );

        try {
            account.deposit(new BigDecimal("1000.00"));

            System.out.println(
                    "Balance after deposit: " + account.getBalance()
            );

            account.withdraw(new BigDecimal("300.00"));

            System.out.println(
                    "Balance after withdrawal: " + account.getBalance()
            );

        } catch (InvalidAmountException |
                 InsufficientBalanceException exception) {

            System.out.println("Operation failed: " + exception.getMessage());
        }
    }
}
