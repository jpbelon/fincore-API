package com.jpbelon.fincore_api;

import com.jpbelon.fincore_api.domain.Account;
import com.jpbelon.fincore_api.domain.Customer;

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

        System.out.println("Initial balance: " + account.getBalance());

        boolean depositCompleted =
                account.deposit(new BigDecimal("1000.00"));

        System.out.println("Deposit completed: " + depositCompleted);
        System.out.println("Balance after deposit: " + account.getBalance());

        boolean withdrawalCompleted =
                account.withdraw(new BigDecimal("300.00"));

        System.out.println("Withdrawal completed: " + withdrawalCompleted);
        System.out.println("Balance after withdrawal: " + account.getBalance());
    }
}
