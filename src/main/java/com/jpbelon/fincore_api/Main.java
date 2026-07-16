package com.jpbelon.fincore_api;

import com.jpbelon.fincore_api.domain.Account;
import com.jpbelon.fincore_api.domain.Customer;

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

        System.out.println("Customer name: " + customer.getName());
        System.out.println("Account number: " + account.getAccountNumber());
        System.out.println("Balance: " + account.getBalance());
        System.out.println("Account owner: " + account.getCustomer().getName());
    }
}
