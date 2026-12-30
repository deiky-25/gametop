package com.gametop.model;

/** Customer — turunan User yang melakukan pemesanan top-up. */
public class Customer extends User {

    public Customer() {
        super(UserRole.CUSTOMER);
    }

    @Override
    public String getDashboardPath() {
        return "/transactions";
    }

    @Override
    public UserRole getRole() {
        return UserRole.CUSTOMER;
    }
}
