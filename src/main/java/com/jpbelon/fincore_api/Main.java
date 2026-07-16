package com.jpbelon.fincore_api;

import com.jpbelon.fincore_api.domain.Customer;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer(
                1L,
                "Joao Belon",
                "joao@email.com"
        );

        System.out.println(customer);

        System.out.println("Customer ID: " + customer.getId());
        System.out.println("Customer name: " + customer.getName());
        System.out.println("Customer email: " + customer.getEmail());
    }
}
